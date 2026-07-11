package manager.light.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import manager.light.controller.GenericAction;

@Service
@Transactional
public class LightsService {

    public void lightAction(String name, GenericAction action) {
    }
}
