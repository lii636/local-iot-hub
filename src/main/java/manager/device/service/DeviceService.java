package manager.device.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import manager.device.model.dto.DeviceDTO;
import manager.device.model.entity.DeviceEntity;
import manager.device.model.mapper.DeviceMapper;
import manager.device.repository.DeviceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceMapper deviceMapper;


    public DeviceDTO createDevice(DeviceDTO deviceDTO) {
        DeviceEntity entity = deviceMapper.toEntity(deviceDTO);
        return deviceMapper.toDTO(deviceRepository.save(entity));
    }


    public List<DeviceDTO> getAllDevices() {
        return deviceMapper.toDtoList(deviceRepository.findAll());
    }


    public DeviceDTO getDeviceById(Long id) {
        DeviceEntity entity = deviceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Device not found with id: " + id));
        return deviceMapper.toDTO(entity);
    }


    public void deleteDevice(Long id) {
        if (!deviceRepository.existsById(id)) {
            throw new EntityNotFoundException("Device not found with id: " + id);
        }
        deviceRepository.deleteById(id);
    }

}