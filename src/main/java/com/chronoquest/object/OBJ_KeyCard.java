package com.chronoquest.object;

import javax.imageio.ImageIO;
import java.io.IOException;

public class OBJ_KeyCard extends SuperObject {

    public OBJ_KeyCard() {
        name = "KeyCard";
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/key_card.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}