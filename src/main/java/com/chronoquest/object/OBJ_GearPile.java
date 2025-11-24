package com.chronoquest.object;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_GearPile extends SuperObject {

    public OBJ_GearPile() {
        name = "GearPile";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/decoration/gear_pile.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        collision = false;
    }
}
