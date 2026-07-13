package manager.device.model.attributes;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum DeviceType {
    SIMPLE_LIGHT(DeviceCategory.LIGHT, false),
    DIMMABLE_LIGHT(DeviceCategory.LIGHT, true);

    private final DeviceCategory category;
    private final boolean supportsLevel;


}
