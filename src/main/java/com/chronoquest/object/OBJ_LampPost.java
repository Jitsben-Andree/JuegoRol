package com.chronoquest.object;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_LampPost extends SuperObject {

    public OBJ_LampPost() {
        name = "LampPost";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/decoration/lamp_post.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        collision = false;
    }
}
