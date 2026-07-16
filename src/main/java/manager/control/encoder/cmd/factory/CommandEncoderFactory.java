package manager.control.encoder.cmd.factory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import manager.control.encoder.cmd.CommandEncoder;
import manager.control.encoder.key.EncoderKey;
import manager.control.encoder.payload.EncodedCommand;
import manager.control.model.cmd.SwitchCommand;
import manager.device.model.entity.DeviceEntity;
import manager.exception.model.UnsupportedConfigurationException;

@Component
public class CommandEncoderFactory {

    private final Map<EncoderKey, CommandEncoder> encoders;

    public CommandEncoderFactory(List<CommandEncoder> encoderBeans) {
        Map<EncoderKey, CommandEncoder> registry = new HashMap<>();
        for (CommandEncoder encoder : encoderBeans) {
            EncoderKey key = encoder.key();
            registry.put(key, encoder);
        }
        this.encoders = Map.copyOf(registry);
    }

    public EncodedCommand encode(DeviceEntity device, SwitchCommand command) {
        EncoderKey key = new EncoderKey(
                device.getGateway().getProtocol(),
                device.getType());
        CommandEncoder encoder = encoders.get(key);
        if (encoder == null) {
            throw new UnsupportedConfigurationException(
                    "No encoder registered for " + key);
        }
        return encoder.encode(device, command);
    }


}