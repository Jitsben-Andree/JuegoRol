package com.chronoquest.entity;

import com.chronoquest.core.GamePanel;
import com.chronoquest.object.SuperObject; // IMPORTANTE: Importar SuperObject

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.io.IOException;

public class Particle extends Entity {

    Entity generatorEntity;
    SuperObject generatorObject; // Nuevo campo para objetos
    Color color;
    int size;
    int xd, yd;

    // CONSTRUCTOR 1: Para Entidades (Jugador, NPCs)
    public Particle(GamePanel gp, Entity generator, String type, int speed, int maxLife, int xd, int yd) {
        super(gp);
        this.generatorEntity = generator;
        this.speed = speed;
        this.maxLife = maxLife;
        this.life = maxLife;
        this.xd = xd;
        this.yd = yd;

        // Posición inicial
        int offset = (gp.tileSize / 2) - 8;
        this.worldX = generator.worldX + offset;
        this.worldY = generator.worldY + offset;

        getImage(type);
    }

    // CONSTRUCTOR 2 (NUEVO): Para SuperObjetos (Cofres, Máquinas)
    public Particle(GamePanel gp, SuperObject generator, String type, int speed, int maxLife, int xd, int yd) {
        super(gp);
        this.generatorObject = generator;
        this.speed = speed;
        this.maxLife = maxLife;
        this.life = maxLife;
        this.xd = xd;
        this.yd = yd;

        // Posición inicial
        int offset = (gp.tileSize / 2) - 8;
        this.worldX = generator.worldX + offset;
        this.worldY = generator.worldY + offset;

        getImage(type);
    }

    // Método auxiliar para cargar imágenes y evitar duplicar código
    public void getImage(String type) {
        try {
            switch(type) {
                case "sparkle":
                    up1 = ImageIO.read(getClass().getResourceAsStream("/particles/sparkle.png"));
                    break;
                case "smoke":
                    up1 = ImageIO.read(getClass().getResourceAsStream("/particles/smoke.png"));
                    break;
                case "emote":
                    up1 = ImageIO.read(getClass().getResourceAsStream("/particles/emote_exclamation.png"));
                    break;
                default:
                    color = Color.YELLOW;
                    break;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void update() {
        worldX += xd * speed;
        worldY += yd * speed;

        life--;

        if (life < 0) {
            life = 0;
        }
    }

    public void draw(Graphics2D g2) {
        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;

        float alpha = (float)life / (float)maxLife;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        if (up1 != null) {
            g2.drawImage(up1, screenX, screenY, gp.tileSize/2, gp.tileSize/2, null);
        } else {
            g2.setColor(color);
            g2.fillRect(screenX, screenY, gp.tileSize/2, gp.tileSize/2);
        }

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }
}