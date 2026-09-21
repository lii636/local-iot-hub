package manager.control.encoder.cmd.dispatcher;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import manager.control.encoder.cmd.CommandEncoder;
import manager.control.encoder.key.EncoderKey;
import manager.control.model.cmd.SwitchCommand;
import manager.device.model.DeviceControlModel;
import manager.exception.model.UnsupportedConfigurationException;
import manager.gateway.client.payload.EncodedCommand;

@Component
public class CommandEncoderDispatcher {

    private final Map<EncoderKey, CommandEncoder> encoders;

    public CommandEncoderDispatcher(List<CommandEncoder> encoderBeans) {
        Map<EncoderKey, CommandEncoder> registry = new HashMap<>();
        for (CommandEncoder encoder : encoderBeans) {
            EncoderKey key = encoder.key();
            registry.put(key, encoder);
        }
        this.encoders = Map.copyOf(registry);
    }

    public EncodedCommand encode(DeviceControlModel device, SwitchCommand command) {
        EncoderKey key = new EncoderKey(device.protocol(), device.type());
        CommandEncoder encoder = encoders.get(key);
        if (encoder == null) {
            throw new UnsupportedConfigurationException(
                    "No encoder registered for " + key);
        }
        return encoder.encode(device, command);
    }
}
