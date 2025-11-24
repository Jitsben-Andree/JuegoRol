package com.chronoquest.object;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_RuinsColumn extends SuperObject {

    public OBJ_RuinsColumn() {
        name = "RuinsColumn";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/decoration/ruins_column.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        collision = false;
    }
}
