package com.chronoquest.object;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_Bush extends SuperObject {

    public OBJ_Bush() {
        name = "Bush";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/decoration/bush_green.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        collision = false;
    }
}
