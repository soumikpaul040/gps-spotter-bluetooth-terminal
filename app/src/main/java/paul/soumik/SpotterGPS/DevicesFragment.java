package paul.soumik.SpotterGPS;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.ListFragment;

import java.util.ArrayList;
import java.util.Collections;

public class DevicesFragment extends ListFragment {

    private BluetoothAdapter bluetoothAdapter;
    private final ArrayList<BluetoothDevice> listItems = new ArrayList<>();
    private ArrayAdapter<BluetoothDevice> listAdapter;
    ActivityResultLauncher<String> requestBluetoothPermissionLauncherForRefresh;
    private Menu menu;
    private boolean permissionMissing;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);

        // Initialize Bluetooth adapter
        if(getActivity() != null && getActivity().getPackageManager().hasSystemFeature(PackageManager.FEATURE_BLUETOOTH)) {
            bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        }

        // Initialize permission launcher
        requestBluetoothPermissionLauncherForRefresh = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                granted -> {
                    if (granted) {
                        refresh();
                    } else {
                        setEmptyText("Bluetooth permission denied\nGrant permission in Settings to use this app");
                    }
                });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_devices, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        try {
            // Initialize the adapter with null checks
            if (getActivity() == null) return;

            listAdapter = new ArrayAdapter<BluetoothDevice>(getActivity(), R.layout.device_list_item, listItems) {
                @NonNull
                @Override
                public View getView(int position, View view, @NonNull ViewGroup parent) {
                    if (position >= listItems.size()) return view != null ? view : new View(getContext());

                    BluetoothDevice device = listItems.get(position);
                    if (device == null) return view != null ? view : new View(getContext());

                    if (view == null && getActivity() != null) {
                        view = getActivity().getLayoutInflater().inflate(R.layout.device_list_item, parent, false);
                    }
                    if (view == null) return new View(getContext());

                    TextView text1 = view.findViewById(R.id.text1);
                    TextView text2 = view.findViewById(R.id.text2);

                    try {
                        @SuppressLint("MissingPermission") String deviceName = device.getName();
                        if (text1 != null) text1.setText(deviceName != null ? deviceName : "Unknown Device");
                        if (text2 != null) text2.setText(device.getAddress() != null ? device.getAddress() : "Unknown Address");
                    } catch (SecurityException e) {
                        if (text1 != null) text1.setText("Permission Required");
                        if (text2 != null) text2.setText("Grant Bluetooth permissions");
                    }

                    return view;
                }
            };

            // Set the adapter
            setListAdapter(listAdapter);

            // Set welcome message
            setEmptyText("🔵 Spotter GPS\n\nTap menu (⋮) > REFRESH to scan for devices");

        } catch (Exception e) {
            e.printStackTrace();
            if (getActivity() != null) {
                setEmptyText("Error initializing device list\nTap REFRESH to try again");
            }
        }
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, MenuInflater inflater) {
        this.menu = menu;
        inflater.inflate(R.menu.menu_devices, menu);
        // Always show refresh button so users can refresh the list
        menu.findItem(R.id.bt_refresh).setVisible(true);
        if(bluetoothAdapter == null)
            menu.findItem(R.id.bt_settings).setEnabled(false);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Don't automatically refresh on resume to avoid permission dialog loops
        // User can manually refresh using the menu
        simpleRefresh();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.bt_settings) {
            Intent intent = new Intent();
            intent.setAction(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS);
            startActivity(intent);
            return true;
        } else if (id == R.id.bt_refresh) {
            // Check permissions and request if needed
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && getActivity() != null) {
                boolean hasPermission = getActivity().checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
                if (!hasPermission) {
                    requestBluetoothPermissionLauncherForRefresh.launch(Manifest.permission.BLUETOOTH_CONNECT);
                    return true;
                }
            }
            refresh();
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }

    @SuppressLint("MissingPermission")
    void refresh() {
        try {
            listItems.clear();
            if(bluetoothAdapter != null && getActivity() != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    permissionMissing = getActivity().checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED;
                    if(menu != null && menu.findItem(R.id.bt_refresh) != null)
                        menu.findItem(R.id.bt_refresh).setVisible(permissionMissing);
                }
                if(!permissionMissing) {
                    try {
                        for (BluetoothDevice device : bluetoothAdapter.getBondedDevices()) {
                            if (device != null && device.getType() != BluetoothDevice.DEVICE_TYPE_LE) {
                                listItems.add(device);
                            }
                        }
                        Collections.sort(listItems, BluetoothUtil::compareTo);
                    } catch (SecurityException e) {
                        setEmptyText("Bluetooth permission denied\nGrant permission in Settings");
                        return;
                    }
                }
            }

            // Update UI messages
            if(bluetoothAdapter == null)
                setEmptyText("Bluetooth not supported on this device");
            else if(!bluetoothAdapter.isEnabled())
                setEmptyText("Bluetooth is disabled\nPlease enable Bluetooth and tap REFRESH");
            else if(permissionMissing)
                setEmptyText("Bluetooth permission required\nTap REFRESH to grant permission");
            else if(listItems.isEmpty())
                setEmptyText("No paired Bluetooth devices found\nPair a device in Settings and tap REFRESH");

            if (listAdapter != null) {
                listAdapter.notifyDataSetChanged();
            }
        } catch (Exception e) {
            e.printStackTrace();
            setEmptyText("Error scanning for devices\nTap REFRESH to try again");
        }
    }

    // Simple refresh that doesn't trigger permission dialogs
    private void simpleRefresh() {
        listItems.clear();

        if(bluetoothAdapter == null) {
            setEmptyText("❌ Bluetooth not supported\nThis device doesn't have Bluetooth capability");
        } else if(!bluetoothAdapter.isEnabled()) {
            setEmptyText("📴 Bluetooth is OFF\nEnable Bluetooth in settings and tap REFRESH (⋮)");
        } else {
            setEmptyText("🔍 Ready to scan\nTap REFRESH (⋮) to find Bluetooth devices\n\nEnsure devices are paired first in Android Settings");
        }

        if (listAdapter != null) {
            listAdapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onListItemClick(@NonNull ListView l, @NonNull View v, int position, long id) {
        try {
            if (position >= 0 && position < listItems.size()) {
                BluetoothDevice device = listItems.get(position);
                if (device != null && device.getAddress() != null) {
                    Bundle args = new Bundle();
                    args.putString("device", device.getAddress());
                    Fragment fragment = new TerminalFragment();
                    fragment.setArguments(args);
                    getParentFragmentManager().beginTransaction()
                        .replace(R.id.fragment, fragment, "terminal")
                        .addToBackStack(null)
                        .commit();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Show error to user
            if (getActivity() != null) {
                android.widget.Toast.makeText(getActivity(),
                    "Error connecting to device",
                    android.widget.Toast.LENGTH_SHORT).show();
            }
        }
    }
}
