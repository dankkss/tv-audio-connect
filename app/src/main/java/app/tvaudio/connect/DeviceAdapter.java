package app.tvaudio.connect;

import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.bluetooth.BluetoothProfile;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.content.ContextCompat;
import android.content.res.ColorStateList;

public class DeviceAdapter extends RecyclerView.Adapter<DeviceAdapter.DeviceViewHolder> {

    private static final String TAG = "DeviceAdapter";
    private List<BluetoothDevice> devices = new ArrayList<>();
    private OnDeviceActionListener listener;
    private BluetoothManagerHelper btHelper;

    public interface OnDeviceActionListener {
        void onConnect(BluetoothDevice device);
        void onDisconnect(BluetoothDevice device);
        void onToggleDefault(BluetoothDevice device);
    }

    public DeviceAdapter(BluetoothManagerHelper btHelper, OnDeviceActionListener listener) {
        this.btHelper = btHelper;
        this.listener = listener;
    }

    public void setDevices(List<BluetoothDevice> newDevices) {
        this.devices = newDevices;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_device, parent, false);
        return new DeviceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceViewHolder holder, int position) {
        BluetoothDevice device = devices.get(position);
        Context context = holder.itemView.getContext();
        String deviceName = context.getString(R.string.unknown_device);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED) {
            try {
                String name = device.getName();
                if (name != null) deviceName = name;
            } catch (SecurityException e) {
                deviceName = context.getString(R.string.unknown_device);
            }
        } else {
            deviceName = context.getString(R.string.unknown_device);
        }

        holder.nameText.setText(deviceName);
        holder.deviceTypeText.setText(deviceTypeLabel(context, device));
        holder.deviceIcon.setImageResource(iconForDevice(device));
        holder.deviceIcon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(
                context, tintForDevice(device))));

        String defaultAddress = DevicePrefs.getDefaultDeviceAddress(context);
        boolean isDefault = (defaultAddress != null && defaultAddress.equalsIgnoreCase(device.getAddress()));
        holder.defaultTag.setVisibility(isDefault ? View.VISIBLE : View.GONE);

        int state = btHelper.getConnectionState(device);
        boolean isConnected = (state == BluetoothProfile.STATE_CONNECTED);
        boolean isConnecting = (state == BluetoothProfile.STATE_CONNECTING);

        int batteryLevel = btHelper.getBatteryLevel(device);
        if (isConnected && batteryLevel >= 0) {
            holder.batteryTag.setVisibility(View.VISIBLE);
            holder.batteryTag.setText(batteryLevel + "%");
            int batteryColor;
            if (batteryLevel > 50) {
                batteryColor = ContextCompat.getColor(context, R.color.status_ready);
            } else if (batteryLevel > 20) {
                batteryColor = ContextCompat.getColor(context, R.color.status_warning);
            } else {
                batteryColor = ContextCompat.getColor(context, R.color.status_error);
            }
            holder.batteryTag.setTextColor(batteryColor);
        } else {
            holder.batteryTag.setVisibility(View.GONE);
        }

        if (isConnected) {
            holder.statusTag.setVisibility(View.VISIBLE);
            holder.statusTag.setText(R.string.status_connected);
            holder.connectButton.setVisibility(View.GONE);
            holder.disconnectButton.setVisibility(View.VISIBLE);
        } else if (isConnecting) {
            holder.statusTag.setVisibility(View.VISIBLE);
            holder.statusTag.setText(R.string.status_connecting);
            holder.connectButton.setVisibility(View.GONE);
            holder.disconnectButton.setVisibility(View.VISIBLE);
            holder.disconnectButton.setEnabled(false);
        } else {
            holder.statusTag.setVisibility(View.GONE);
            holder.connectButton.setVisibility(View.VISIBLE);
            holder.disconnectButton.setVisibility(View.GONE);
        }

        holder.connectButton.setContentDescription(context.getString(R.string.connect_device_description, deviceName));
        holder.disconnectButton.setContentDescription(context.getString(R.string.disconnect_device_description, deviceName));

        // Set content description on the card itself for TalkBack accessibility
        StringBuilder actionDescription = new StringBuilder();
        if (isDefault) {
            actionDescription.append(context.getString(R.string.tag_default)).append(" ");
        }
        if (isConnected) {
            actionDescription.append(context.getString(R.string.disconnect_device_description, deviceName));
            if (batteryLevel >= 0) {
                actionDescription.append(", ").append(
                        context.getString(R.string.battery_level_description, batteryLevel));
            }
        } else if (isConnecting) {
            actionDescription.append(context.getString(R.string.status_connecting)).append(" ").append(deviceName);
        } else {
            actionDescription.append(context.getString(R.string.connect_device_description, deviceName));
        }
        holder.itemView.setContentDescription(actionDescription.toString());

        // Make the entire card clickable for better TV navigation
        holder.itemView.setFocusable(true);
        holder.itemView.setClickable(true);
        holder.itemView.setOnClickListener(v -> {
            if (isConnected) {
                android.util.Log.d(TAG, "Card clicked (Disconnect): " + device.getName());
                if (listener != null) listener.onDisconnect(device);
            } else if (!isConnecting) {
                android.util.Log.d(TAG, "Card clicked (Connect): " + device.getName());
                if (listener != null) listener.onConnect(device);
            }
        });

        // Long-click to set or clear default device
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onToggleDefault(device);
                return true;
            }
            return false;
        });

        // Remove individual button click listeners to avoid conflicts
        holder.connectButton.setOnClickListener(null);
        holder.connectButton.setClickable(false);
        holder.connectButton.setFocusable(false);

        holder.disconnectButton.setOnClickListener(null);
        holder.disconnectButton.setClickable(false);
        holder.disconnectButton.setFocusable(false);
    }

    @Override
    public int getItemCount() {
        return devices.size();
    }

    static class DeviceViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        TextView deviceTypeText;
        ImageView deviceIcon;
        TextView defaultTag;
        TextView statusTag;
        TextView batteryTag;
        MaterialButton connectButton;
        MaterialButton disconnectButton;

        public DeviceViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.device_name);
            deviceTypeText = itemView.findViewById(R.id.device_type);
            deviceIcon = itemView.findViewById(R.id.device_icon);
            defaultTag = itemView.findViewById(R.id.default_tag);
            statusTag = itemView.findViewById(R.id.status_tag);
            batteryTag = itemView.findViewById(R.id.battery_tag);
            connectButton = itemView.findViewById(R.id.btn_connect);
            disconnectButton = itemView.findViewById(R.id.btn_disconnect);
        }
    }
    private int deviceClass(BluetoothDevice device) {
        try {
            BluetoothClass btClass = device.getBluetoothClass();
            return btClass != null ? btClass.getDeviceClass() : -1;
        } catch (Exception ignored) {
            return -1;
        }
    }

    private int majorClass(BluetoothDevice device) {
        try {
            BluetoothClass btClass = device.getBluetoothClass();
            return btClass != null ? btClass.getMajorDeviceClass() : -1;
        } catch (Exception ignored) {
            return -1;
        }
    }

    private int iconForDevice(BluetoothDevice device) {
        int major = majorClass(device);
        int deviceClass = deviceClass(device);
        if (major == BluetoothClass.Device.Major.PERIPHERAL) {
            return R.drawable.ic_remote;
        }
        if (major == BluetoothClass.Device.Major.AUDIO_VIDEO) {
            if (deviceClass == BluetoothClass.Device.AUDIO_VIDEO_LOUDSPEAKER) {
                return R.drawable.ic_speaker;
            }
            return R.drawable.ic_headphones;
        }
        return R.drawable.ic_device;
    }

    private int tintForDevice(BluetoothDevice device) {
        int major = majorClass(device);
        if (major == BluetoothClass.Device.Major.PERIPHERAL) {
            return R.color.text_muted;
        }
        if (major == BluetoothClass.Device.Major.AUDIO_VIDEO) {
            return deviceClass(device) == BluetoothClass.Device.AUDIO_VIDEO_LOUDSPEAKER
                    ? R.color.colorSecondary : R.color.colorPrimary;
        }
        return R.color.text_muted;
    }

    private int deviceTypeLabel(Context context, BluetoothDevice device) {
        int major = majorClass(device);
        int deviceClass = deviceClass(device);
        if (major == BluetoothClass.Device.Major.PERIPHERAL) {
            return R.string.device_type_remote;
        }
        if (major == BluetoothClass.Device.Major.AUDIO_VIDEO) {
            return deviceClass == BluetoothClass.Device.AUDIO_VIDEO_LOUDSPEAKER
                    ? R.string.device_type_speaker : R.string.device_type_headphones;
        }
        return R.string.device_type_other;
    }

}
