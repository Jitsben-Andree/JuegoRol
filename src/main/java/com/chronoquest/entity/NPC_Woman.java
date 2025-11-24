package com.chronoquest.entity;

import com.chronoquest.core.GamePanel;

import javax.imageio.ImageIO;
import java.awt.Rectangle;
import java.awt.Graphics2D;
import java.io.IOException;
import java.util.Random;

public class NPC_Woman extends Entity {

    public NPC_Woman(GamePanel gp, int level) {
        super(gp);

        direction = "down";
        speed = 1;

        solidArea = new Rectangle();
        solidArea.x = 8;
        solidArea.y = 16;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = 32;
        solidArea.height = 32;

        getImage();
        setDialogue(level);
    }

    public void getImage() {
        try {
            up1 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_up_1.png"));
            up2 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_up_2.png"));
            up3 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_up_3.png"));

            down1 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_down_1.png"));
            down2 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_down_2.png"));
            down3 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_down_3.png"));

            left1 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_left_1.png"));
            left2 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_left_2.png"));
            left3 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_left_3.png"));

            right1 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_right_1.png"));
            right2 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_right_2.png"));
            right3 = ImageIO.read(getClass().getResourceAsStream("/npc/woman3_right_3.png"));

        } catch (IOException e) {
            System.out.println("ERROR: No se encontraron las imágenes en /npc/");
            e.printStackTrace();
        }
    }

    public void setDialogue(int level) {
        // --- CARGA DINÁMICA DESDE JSON ---
        // Se conecta al GamePanel -> DialogueManager para obtener el texto correcto
        dialogues = gp.dialogueManager.getNPCDialogues(level);
    }

    public void setAction() {
        actionLockCounter++;

        if (actionLockCounter == 120) {
            Random random = new Random();
            int i = random.nextInt(100) + 1;

            if (i <= 25) {
                direction = "up";
            } else if (i <= 50) {
                direction = "down";
            } else if (i <= 75) {
                direction = "left";
            } else {
                direction = "right";
            }
            actionLockCounter = 0;
        }
    }

    @Override
    public void speak() {
        if (dialogues == null || dialogueIndex >= dialogues.length) {
            dialogueIndex = 0;
        }

        if (dialogues[dialogueIndex] != null) {
            gp.ui.currentDialogue = dialogues[dialogueIndex];
            dialogueIndex++;
        } else {
            // Fallback por seguridad
            gp.ui.currentDialogue = "...";
        }

        switch(gp.player.direction) {
            case "up": direction = "down"; break;
            case "down": direction = "up"; break;
            case "left": direction = "right"; break;
            case "right": direction = "left"; break;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        super.draw(g2);
    }
}