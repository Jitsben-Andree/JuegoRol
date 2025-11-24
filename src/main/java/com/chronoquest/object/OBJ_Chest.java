package com.chronoquest.object;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class OBJ_Chest extends SuperObject {

    public BufferedImage imageOpen;

    public OBJ_Chest() {
        name = "Chest";
        collision = true;
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/objects/chest_closed.png"));
            imageOpen = ImageIO.read(getClass().getResourceAsStream("/objects/chest_open.png"));
        } catch (IOException e) {
            System.out.println("Error cargando imagen de cofre");
            e.printStackTrace();
        }
    }

    // Método para cambiar el estado visual
    public void setOpened() {
        this.image = imageOpen;
        this.collision = false; // Ya no choca cuando está abierto
        this.name = "ChestOpened"; // Cambiamos el nombre para que no se pueda interactuar de nuevo
    }
}