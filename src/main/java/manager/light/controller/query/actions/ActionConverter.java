package manager.light.controller.query.actions;

import manager.exception.model.InvalidQueryParameterException;
import org.springframework.core.convert.converter.Converter;

public class ActionConverter implements Converter<String,Action> {
    @Override
    public Action convert(String source) {
        return
                // TODO turnOn, turnOff
                switch (source){
                    case "toggle"-> Action.TOGGLE;
                    default -> throw new InvalidQueryParameterException("Invalid action query parameter");
                };
    }
}
