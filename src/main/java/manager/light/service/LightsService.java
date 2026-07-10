package manager.light.service;

import manager.light.controller.query.actions.Action;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LightsService {

    public void lightAction(String name, Action action) {
    }
}
