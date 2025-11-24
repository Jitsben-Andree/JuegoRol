package com.chronoquest.entity;

import com.chronoquest.core.GamePanel;
import com.chronoquest.object.OBJ_Chest;
import com.chronoquest.util.KeyHandler;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Graphics2D; // Importante para el efecto visual
import java.awt.Rectangle;
import java.io.IOException;

public class Player extends Entity {

    KeyHandler keyH;
    public final int screenX;
    public final int screenY;

    public boolean hasKey = false;
    public int energy = 0;
    public int maxEnergy = 100;

    // --- SISTEMA DE DAÑO ---
    public boolean invincible = false;
    public int invincibleCounter = 0;

    public Player(GamePanel gp, KeyHandler keyH) {
        super(gp);
        this.keyH = keyH;

        screenX = gp.screenWidth / 2 - (gp.tileSize / 2);
        screenY = gp.screenHeight / 2 - (gp.tileSize / 2);

        solidArea = new Rectangle();
        solidArea.x = 8;
        solidArea.y = 16;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 32;
        solidArea.height = 32;

        setDefaultValues();
        getPlayerImage();
    }

    public void setDefaultValues() {
        speed = 4;
        direction = "down";
        restoreLife();
        hasKey = false;
        energy = 0;
        invincible = false; // Resetear invencibilidad
    }

    public void restoreLife() {
        maxLife = 6;
        life = maxLife;
    }

    public void getPlayerImage() {
        // ... (Mismo código de carga de imágenes) ...
        try {
            up1 = ImageIO.read(getClass().getResourceAsStream("/player/player_up_1.png"));
            up2 = ImageIO.read(getClass().getResourceAsStream("/player/player_up_2.png"));
            up3 = ImageIO.read(getClass().getResourceAsStream("/player/player_up_3.png"));
            down1 = ImageIO.read(getClass().getResourceAsStream("/player/player_down_1.png"));
            down2 = ImageIO.read(getClass().getResourceAsStream("/player/player_down_2.png"));
            down3 = ImageIO.read(getClass().getResourceAsStream("/player/player_down_3.png"));
            left1 = ImageIO.read(getClass().getResourceAsStream("/player/player_left_1.png"));
            left2 = ImageIO.read(getClass().getResourceAsStream("/player/player_left_2.png"));
            left3 = ImageIO.read(getClass().getResourceAsStream("/player/player_left_3.png"));
            right1 = ImageIO.read(getClass().getResourceAsStream("/player/player_right_1.png"));
            right2 = ImageIO.read(getClass().getResourceAsStream("/player/player_right_2.png"));
            right3 = ImageIO.read(getClass().getResourceAsStream("/player/player_right_3.png"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update() {
        if (keyH.upPressed || keyH.downPressed || keyH.leftPressed || keyH.rightPressed || keyH.enterPressed) {

            if (keyH.upPressed) direction = "up";
            else if (keyH.downPressed) direction = "down";
            else if (keyH.leftPressed) direction = "left";
            else if (keyH.rightPressed) direction = "right";

            collisionOn = false;
            gp.cChecker.checkTile(this);

            int objIndex = gp.cChecker.checkObject(this, true);
            interactObject(objIndex);

            int npcIndex = gp.cChecker.checkEntity(this, gp.npc);
            interactNPC(npcIndex);

            // --- CHEQUEO DE EVENTOS DE TERRENO ---
            checkHazard();

            if (!collisionOn && !keyH.enterPressed) {
                switch (direction) {
                    case "up": worldY -= speed; break;
                    case "down": worldY += speed; break;
                    case "left": worldX -= speed; break;
                    case "right": worldX += speed; break;
                }
            }
            gp.keyH.enterPressed = false;

            spriteCounter++;
            if (spriteCounter > 10) {
                if (spriteNum == 1) spriteNum = 2;
                else if (spriteNum == 2) spriteNum = 3;
                else if (spriteNum == 3) spriteNum = 1;
                spriteCounter = 0;
            }
        }

        // Lógica de Invencibilidad (fuera del if de teclas para que cuente siempre)
        if (invincible) {
            invincibleCounter++;
            if (invincibleCounter > 60) { // 1 segundo de invencibilidad (60 frames)
                invincible = false;
                invincibleCounter = 0;
            }
        }
    }

    // Nuevo método para detectar baldosas peligrosas
    public void checkHazard() {
        // Calcular la baldosa central bajo el jugador
        int x = worldX + solidArea.x + solidArea.width/2;
        int y = worldY + solidArea.y + solidArea.height/2;

        int col = x / gp.tileSize;
        int row = y / gp.tileSize;

        // Protección contra límites del mapa
        if(col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) return;

        int tileNum = gp.tileM.mapTileNum[col][row];

        // SI ES TILE 33 (Residuos Tóxicos)
        if (tileNum == 33) {
            if (!invincible) {
                life -= 1;
                invincible = true;
                gp.ui.showMessage("¡El ácido quema! -1 Vida");

                if (life <= 0) {
                    gp.gameState = gp.gameOverState;
                }
            }
        }
    }

    public void interactObject(int i) {
        if (i != 999 && gp.keyH.enterPressed) {
            String objectName = gp.obj[i].name;

            switch (objectName) {
                case "Chest":
                    gp.currentQuestion = gp.triviaManager.getQuestion();
                    if (gp.currentQuestion != null) {
                        gp.gameState = gp.triviaState;
                        gp.currentObjIndex = i;
                    }
                    break;

                case "Door":
                    if (hasKey) {
                        gp.obj[i] = null;
                        gp.ui.showMessage("¡Acceso concedido!");
                    } else {
                        gp.ui.showMessage("Necesitas una Tarjeta de Acceso.");
                    }
                    break;

                case "TimeMachine":
                    if (energy >= maxEnergy) {
                        gp.nextLevel();
                    } else {
                        gp.ui.showMessage("¡Energía insuficiente! (" + energy + "/" + maxEnergy + ")");
                    }
                    break;
            }
        }
    }

    public void handleChestReward(int i) {
        if (gp.obj[i] instanceof OBJ_Chest) {
            OBJ_Chest chest = (OBJ_Chest)gp.obj[i];
            chest.setOpened();

            for (int p = 0; p < 8; p++) {
                int xd = (int)(Math.random() * 6) - 3;
                int yd = (int)(Math.random() * 6) - 3;
                gp.particleList.add(new Particle(gp, chest, "sparkle", 1, 30, xd, yd));
            }

            if (!hasKey) {
                hasKey = true;
                gp.ui.showMessage("¡Correcto! TARJETA obtenida.");
            } else {
                gp.ui.showMessage("¡Correcto! +Datos y Vida.");
                life = Math.min(life + 2, maxLife);
            }
        }
    }

    public void interactNPC(int i) {
        if (gp.keyH.enterPressed) {
            if (i != 999) {
                gp.gameState = gp.dialogueState;
                gp.currentSpeaker = gp.npc[i];
                gp.currentSpeaker.speak();
            }
        }
    }

    public void draw(Graphics2D g2) {
        // EFECTO VISUAL DE DAÑO: El jugador parpadea cuando es invencible
        if (invincible) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f)); // 70% transparente
        }

        super.draw(g2);

        // Resetear opacidad
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }
}