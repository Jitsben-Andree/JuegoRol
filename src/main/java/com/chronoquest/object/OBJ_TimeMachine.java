package com.chronoquest.object;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_TimeMachine extends SuperObject {
    public OBJ_TimeMachine() {
        name = "TimeMachine";
        try {
            // Asegúrate de tener time_machine.png en /objects/
            image = ImageIO.read(getClass().getResourceAsStream("/objects/time_machine.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        collision = true; // No puedes caminar sobre la máquina
    }
}