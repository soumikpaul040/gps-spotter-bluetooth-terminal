package paul.soumik.SpotterGPS;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private List<ChatMessage> messages = new ArrayList<>();

    @Override
    public int getItemViewType(int position) {
        if (position >= 0 && position < messages.size()) {
            ChatMessage message = messages.get(position);
            return message != null ? message.getType() : ChatMessage.TYPE_STATUS;
        }
        return ChatMessage.TYPE_STATUS;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        try {
            LayoutInflater inflater = LayoutInflater.from(parent.getContext());

            switch (viewType) {
                case ChatMessage.TYPE_SENT:
                    View sentView = inflater.inflate(R.layout.chat_message_sent, parent, false);
                    return new SentMessageViewHolder(sentView);
                case ChatMessage.TYPE_RECEIVED:
                    View receivedView = inflater.inflate(R.layout.chat_message_received, parent, false);
                    return new ReceivedMessageViewHolder(receivedView);
                case ChatMessage.TYPE_STATUS:
                default:
                    View statusView = inflater.inflate(R.layout.chat_message_status, parent, false);
                    return new StatusMessageViewHolder(statusView);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Return a simple status view holder if there's an error
            View errorView = new View(parent.getContext());
            return new StatusMessageViewHolder(errorView);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        try {
            if (position >= 0 && position < messages.size()) {
                ChatMessage message = messages.get(position);
                if (message != null) {
                    if (holder instanceof SentMessageViewHolder) {
                        ((SentMessageViewHolder) holder).bind(message);
                    } else if (holder instanceof ReceivedMessageViewHolder) {
                        ((ReceivedMessageViewHolder) holder).bind(message);
                    } else if (holder instanceof StatusMessageViewHolder) {
                        ((StatusMessageViewHolder) holder).bind(message);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // Handle binding error gracefully
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public void addMessage(ChatMessage message) {
        messages.add(message);
        notifyItemInserted(messages.size() - 1);
    }

    public void clearMessages() {
        messages.clear();
        notifyDataSetChanged();
    }

    static class SentMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageText, messageTime;

        SentMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.message_text);
            messageTime = itemView.findViewById(R.id.message_time);
        }

        void bind(ChatMessage message) {
            if (message != null) {
                if (messageText != null) messageText.setText(message.getMessage() != null ? message.getMessage() : "");
                if (messageTime != null) messageTime.setText(message.getFormattedTime() != null ? message.getFormattedTime() : "");
            }
        }
    }

    static class ReceivedMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageText, messageTime;

        ReceivedMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.message_text);
            messageTime = itemView.findViewById(R.id.message_time);
        }

        void bind(ChatMessage message) {
            if (message != null) {
                if (messageText != null) messageText.setText(message.getMessage() != null ? message.getMessage() : "");
                if (messageTime != null) messageTime.setText(message.getFormattedTime() != null ? message.getFormattedTime() : "");
            }
        }
    }

    static class StatusMessageViewHolder extends RecyclerView.ViewHolder {
        TextView messageText, messageTime;

        StatusMessageViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.message_text);
            messageTime = itemView.findViewById(R.id.message_time);
        }

        void bind(ChatMessage message) {
            if (message != null) {
                if (messageText != null) messageText.setText(message.getMessage() != null ? message.getMessage() : "");
                if (messageTime != null) messageTime.setText(message.getFormattedTime() != null ? message.getFormattedTime() : "");
            }
        }
    }
}
