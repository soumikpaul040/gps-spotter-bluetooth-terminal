package paul.soumik.SpotterGPS;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayDeque;
import java.util.Arrays;

public class TerminalFragment extends Fragment implements ServiceConnection, SerialListener {

    private enum Connected { False, Pending, True }

    private String deviceAddress;
    private SerialService service;

    private RecyclerView messagesRecyclerView;
    private ChatAdapter chatAdapter;
    private TextInputEditText sendText;
    private FloatingActionButton sendBtn;
    private TextUtil.HexWatcher hexWatcher;

    private Connected connected = Connected.False;
    private boolean initialStart = true;
    private boolean hexEnabled = false;
    private boolean pendingNewline = false;
    private String newline = TextUtil.newline_crlf;

    /*
     * Lifecycle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        Bundle args = getArguments();
        if (args != null) {
            deviceAddress = args.getString("device");
            if (deviceAddress == null || deviceAddress.isEmpty()) {
                // Handle case where device address is null or empty
                if (getActivity() != null) {
                    Toast.makeText(getActivity(), "Invalid device address", Toast.LENGTH_SHORT).show();
                    getActivity().onBackPressed();
                }
                return;
            }
        } else {
            // Handle case where no device address is provided
            if (getActivity() != null) {
                Toast.makeText(getActivity(), "No device selected", Toast.LENGTH_SHORT).show();
                getActivity().onBackPressed();
            }
            return;
        }
    }

    @Override
    public void onDestroy() {
        if (connected != Connected.False)
            disconnect();
        if (getActivity() != null) {
            getActivity().stopService(new Intent(getActivity(), SerialService.class));
        }
        super.onDestroy();
    }

    @Override
    public void onStart() {
        super.onStart();
        if(service != null)
            service.attach(this);
        else if (getActivity() != null)
            getActivity().startService(new Intent(getActivity(), SerialService.class)); // prevents service destroy on unbind from recreated activity caused by orientation change
    }

    @Override
    public void onStop() {
        if(service != null && getActivity() != null && !getActivity().isChangingConfigurations())
            service.detach();
        super.onStop();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Activity) {
            Activity activity = (Activity) context;
            Intent serviceIntent = new Intent(activity, SerialService.class);
            activity.bindService(serviceIntent, this, Context.BIND_AUTO_CREATE);
        }
    }

    @Override
    public void onDetach() {
        try {
            if (getActivity() != null) {
                getActivity().unbindService(this);
            }
        } catch(Exception ignored) {}
        super.onDetach();
    }

    @Override
    public void onResume() {
        super.onResume();
        if(initialStart && service != null && getActivity() != null) {
            initialStart = false;
            getActivity().runOnUiThread(this::connect);
        }
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder binder) {
        service = ((SerialService.SerialBinder) binder).getService();
        service.attach(this);
        if(initialStart && isResumed() && getActivity() != null) {
            initialStart = false;
            getActivity().runOnUiThread(this::connect);
        }
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        service = null;
    }

    /*
     * UI
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        try {
            View view = inflater.inflate(R.layout.fragment_terminal, container, false);

            // Initialize RecyclerView
            messagesRecyclerView = view.findViewById(R.id.messages_recycler_view);
            if (messagesRecyclerView != null) {
                chatAdapter = new ChatAdapter();
                LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
                layoutManager.setStackFromEnd(true);
                messagesRecyclerView.setLayoutManager(layoutManager);
                messagesRecyclerView.setAdapter(chatAdapter);
            }

            // Initialize input components
            sendText = view.findViewById(R.id.send_text);
            if (sendText != null) {
                hexWatcher = new TextUtil.HexWatcher(sendText);
                hexWatcher.enable(hexEnabled);
                sendText.addTextChangedListener(hexWatcher);
                sendText.setHint(hexEnabled ? "HEX mode" : "Type a message...");
            }

            sendBtn = view.findViewById(R.id.send_btn);
            if (sendBtn != null) {
                sendBtn.setOnClickListener(v -> {
                    if (sendText != null) {
                        send(sendText.getText().toString());
                    }
                });
            }

            return view;
        } catch (Exception e) {
            e.printStackTrace();
            // Return a simple view if there's an error
            View errorView = new View(getContext());
            if (getActivity() != null) {
                Toast.makeText(getActivity(), "Error loading terminal interface", Toast.LENGTH_SHORT).show();
            }
            return errorView;
        }
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.menu_terminal, menu);
    }

    public void onPrepareOptionsMenu(@NonNull Menu menu) {
        menu.findItem(R.id.hex).setChecked(hexEnabled);

        // Show/hide connect/disconnect buttons based on connection state
        menu.findItem(R.id.connect).setVisible(connected == Connected.False);
        menu.findItem(R.id.disconnect).setVisible(connected != Connected.False);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            menu.findItem(R.id.backgroundNotification).setChecked(service != null && service.areNotificationsEnabled());
        } else {
            menu.findItem(R.id.backgroundNotification).setChecked(true);
            menu.findItem(R.id.backgroundNotification).setEnabled(false);
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.connect) {
            connect();
            return true;
        } else if (id == R.id.disconnect) {
            disconnect();
            return true;
        } else if (id == R.id.clear) {
            chatAdapter.clearMessages();
            return true;
        } else if (id == R.id.newline) {
            String[] newlineNames = getResources().getStringArray(R.array.newline_names);
            String[] newlineValues = getResources().getStringArray(R.array.newline_values);
            int pos = java.util.Arrays.asList(newlineValues).indexOf(newline);
            AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
            builder.setTitle("Newline");
            builder.setSingleChoiceItems(newlineNames, pos, (dialog, item1) -> {
                newline = newlineValues[item1];
                dialog.dismiss();
            });
            builder.create().show();
            return true;
        } else if (id == R.id.hex) {
            hexEnabled = !hexEnabled;
            sendText.setText("");
            hexWatcher.enable(hexEnabled);
            sendText.setHint(hexEnabled ? "HEX mode" : "Type a message...");
            item.setChecked(hexEnabled);
            return true;
        } else if (id == R.id.backgroundNotification) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (!service.areNotificationsEnabled() && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 0);
                } else {
                    showNotificationSettings();
                }
            }
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    /*
     * Serial + UI
     */
    private void connect() {
        try {
            if (getActivity() == null || service == null) {
                if (getActivity() != null) {
                    Toast.makeText(getActivity(), "Service not ready", Toast.LENGTH_SHORT).show();
                }
                return;
            }

            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (bluetoothAdapter == null) {
                if (getActivity() != null) {
                    Toast.makeText(getActivity(), "Bluetooth not supported", Toast.LENGTH_SHORT).show();
                }
                return;
            }

            BluetoothDevice device = bluetoothAdapter.getRemoteDevice(deviceAddress);
            status("connecting...");
            connected = Connected.Pending;
            getActivity().invalidateOptionsMenu(); // Refresh menu to hide connect button while connecting
            SerialSocket socket = new SerialSocket(getActivity().getApplicationContext(), device);
            service.connect(socket);
        } catch (Exception e) {
            onSerialConnectError(e);
        }
    }

    private void disconnect() {
        connected = Connected.False;
        if (service != null) {
            service.disconnect();
        }
        if (getActivity() != null) {
            getActivity().invalidateOptionsMenu(); // Refresh menu to show connect button
        }
    }

    private void send(String str) {
        if(connected != Connected.True) {
            if (getActivity() != null) {
                Toast.makeText(getActivity(), "not connected", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        if(str.trim().isEmpty()) {
            return;
        }
        try {
            String msg;
            byte[] data;
            if(hexEnabled) {
                StringBuilder sb = new StringBuilder();
                TextUtil.toHexString(sb, TextUtil.fromHexString(str));
                TextUtil.toHexString(sb, newline.getBytes());
                msg = sb.toString();
                data = TextUtil.fromHexString(msg);
            } else {
                msg = str;
                data = (str + newline).getBytes();
            }

            // Add sent message to chat
            ChatMessage sentMessage = new ChatMessage(msg, ChatMessage.TYPE_SENT);
            chatAdapter.addMessage(sentMessage);
            messagesRecyclerView.scrollToPosition(chatAdapter.getItemCount() - 1);

            // Clear input field
            sendText.setText("");

            if (service != null) {
                service.write(data);
            }
        } catch (Exception e) {
            onSerialIoError(e);
        }
    }

    private void receive(ArrayDeque<byte[]> datas) {
        StringBuilder combinedMessage = new StringBuilder();

        for (byte[] data : datas) {
            if (hexEnabled) {
                combinedMessage.append(TextUtil.toHexString(data)).append('\n');
            } else {
                String msg = new String(data);
                if (newline.equals(TextUtil.newline_crlf) && msg.length() > 0) {
                    // don't show CR as ^M if directly before LF
                    msg = msg.replace(TextUtil.newline_crlf, TextUtil.newline_lf);
                    // special handling if CR and LF come in separate fragments
                    if (pendingNewline && msg.charAt(0) == '\n') {
                        // Remove the previous CR
                        if (combinedMessage.length() >= 2) {
                            combinedMessage.delete(combinedMessage.length() - 2, combinedMessage.length());
                        }
                    }
                    pendingNewline = msg.charAt(msg.length() - 1) == '\r';
                }
                combinedMessage.append(TextUtil.toCaretString(msg, newline.length() != 0));
            }
        }

        // Add received message to chat if not empty
        String finalMessage = combinedMessage.toString().trim();
        if (!finalMessage.isEmpty()) {
            ChatMessage receivedMessage = new ChatMessage(finalMessage, ChatMessage.TYPE_RECEIVED);
            chatAdapter.addMessage(receivedMessage);
            messagesRecyclerView.scrollToPosition(chatAdapter.getItemCount() - 1);
        }
    }

    private void status(String str) {
        ChatMessage statusMessage = new ChatMessage(str, ChatMessage.TYPE_STATUS);
        chatAdapter.addMessage(statusMessage);
        messagesRecyclerView.scrollToPosition(chatAdapter.getItemCount() - 1);
    }

    /*
     * starting with Android 14, notifications are not shown in notification bar by default when App is in background
     */

    private void showNotificationSettings() {
        Intent intent = new Intent();
        intent.setAction("android.settings.APP_NOTIFICATION_SETTINGS");
        intent.putExtra("android.provider.extra.APP_PACKAGE", getActivity().getPackageName());
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if(Arrays.equals(permissions, new String[]{Manifest.permission.POST_NOTIFICATIONS}) &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !service.areNotificationsEnabled())
            showNotificationSettings();
    }

    /*
     * SerialListener
     */
    @Override
    public void onSerialConnect() {
        status("connected");
        connected = Connected.True;
        if (getActivity() != null) {
            getActivity().invalidateOptionsMenu(); // Refresh menu to show disconnect button
        }
    }

    @Override
    public void onSerialConnectError(Exception e) {
        status("connection failed: " + e.getMessage());
        disconnect();
        if (getActivity() != null) {
            getActivity().invalidateOptionsMenu(); // Refresh menu to show connect button
        }
    }

    @Override
    public void onSerialRead(byte[] data) {
        ArrayDeque<byte[]> datas = new ArrayDeque<>();
        datas.add(data);
        receive(datas);
    }

    public void onSerialRead(ArrayDeque<byte[]> datas) {
        receive(datas);
    }

    @Override
    public void onSerialIoError(Exception e) {
        status("connection lost: " + e.getMessage());
        disconnect();
        if (getActivity() != null) {
            getActivity().invalidateOptionsMenu(); // Refresh menu to show connect button
        }
    }

}
