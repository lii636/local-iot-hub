package manager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ManagerApplication {
    public static void main(String[] args) {
        SpringApplication.run(ManagerApplication.class);
    }


    // TODO list
    // TODO POST
    //
    // 1. extend and review CRUD of /device
    // 1.1 switch to response entity class for controller
    // 2. add DeviceState to entity
    // 3. make GlobalExceptionHandler

    // 4. make a scheme of actual light control
    // 4.1 scheduled updates of devices status / mega D sends them to the server
    // !!! once it has a clear frontend and basic functionality of controlling light switches deploy to mini-pc
    // the port should be accessed externally

}
