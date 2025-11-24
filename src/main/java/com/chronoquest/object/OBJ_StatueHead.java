package com.chronoquest.object;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_StatueHead extends SuperObject {

    public OBJ_StatueHead() {
        name = "StatueHead";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/decoration/statue_head.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        collision = false;
    }
}
