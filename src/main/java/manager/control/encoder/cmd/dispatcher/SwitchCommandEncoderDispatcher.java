package manager.control.encoder.cmd.dispatcher;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import manager.control.encoder.cmd.SwitchCommandEncoder;
import manager.control.key.ControlKey;
import manager.control.model.cmd.SwitchCommand;
import manager.device.model.DeviceControlModel;
import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.payload.EncodedCommand;

@Component
public class SwitchCommandEncoderDispatcher {

    private final Map<ControlKey, SwitchCommandEncoder> encoders;

    public SwitchCommandEncoderDispatcher(List<SwitchCommandEncoder> encoderBeans) {
        Map<ControlKey, SwitchCommandEncoder> registry = new HashMap<>();
        for (SwitchCommandEncoder encoder : encoderBeans) {
            ControlKey key = encoder.key();
            if (registry.put(key, encoder) != null) {
                throw new IllegalStateException("Duplicate encoder registered for " + key);
            }
        }
        this.encoders = Map.copyOf(registry);
    }

    public EncodedCommand encode(DeviceControlModel device, SwitchCommand command) {
        ControlKey key = new ControlKey(device.protocol(), device.type());
        SwitchCommandEncoder encoder = encoders.get(key);
        if (encoder == null) {
            throw new UnsupportedConfigurationException("No encoder registered for " + key);
        }
        return encoder.encode(device, command);
    }
}
