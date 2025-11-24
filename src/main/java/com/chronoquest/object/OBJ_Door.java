package com.chronoquest.object;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_Door extends SuperObject {

    public OBJ_Door() {
        name = "Door";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/door_metal.png"));
        } catch (IOException e) {
            System.out.println("Error cargando imagen de puerta");
            e.printStackTrace();
        }
        collision = true;
    }
}
