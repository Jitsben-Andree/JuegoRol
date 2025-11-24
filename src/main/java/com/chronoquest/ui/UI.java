package com.chronoquest.ui;

import com.chronoquest.core.GamePanel;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

public class UI {

    GamePanel gp;
    Font pixelFont;

    // IMÁGENES
    BufferedImage titleBackground, heart_full, heart_half, heart_empty;
    BufferedImage dialogBox, victoryBackground, gameOverBackground;
    BufferedImage energyBarFrame, energyBarFill, portraitPlayer, keyIcon;

    public boolean messageOn = false;
    public String message = "";
    int messageCounter = 0;
    public String currentDialogue = "";

    public int commandNum = 0;

    public UI(GamePanel gp) {
        this.gp = gp;

        try {
            InputStream is = getClass().getResourceAsStream("/font/pixel_font.ttf");
            pixelFont = Font.createFont(Font.TRUETYPE_FONT, is).deriveFont(40f);
            titleBackground = ImageIO.read(getClass().getResourceAsStream("/backgrounds/title_bg.png"));
            heart_full = ImageIO.read(getClass().getResourceAsStream("/ui/heart_full.png"));
            heart_empty = ImageIO.read(getClass().getResourceAsStream("/ui/heart_empty.png"));
            dialogBox = ImageIO.read(getClass().getResourceAsStream("/ui/dialog_box.png"));
            victoryBackground = ImageIO.read(getClass().getResourceAsStream("/backgrounds/victory_bg.png"));
            try { gameOverBackground = ImageIO.read(getClass().getResourceAsStream("/backgrounds/game_over_bg.png")); } catch(Exception e){}
            try { energyBarFrame = ImageIO.read(getClass().getResourceAsStream("/ui/energy_bar_frame.png")); } catch(Exception e){}
            try { energyBarFill = ImageIO.read(getClass().getResourceAsStream("/ui/energy_bar_fill.png")); } catch(Exception e){}
            try { portraitPlayer = ImageIO.read(getClass().getResourceAsStream("/ui/portrait_player.png")); } catch(Exception e){}
            try { keyIcon = ImageIO.read(getClass().getResourceAsStream("/objects/key_card.png")); } catch(Exception e){}

        } catch (FontFormatException | IOException e) {
            System.out.println("Error al cargar assets de UI.");
            e.printStackTrace();
            pixelFont = new Font("Arial", Font.PLAIN, 40);
        }
    }

    public void showMessage(String text) {
        message = text;
        messageOn = true;
    }

    public void draw(Graphics2D g2) {
        g2.setFont(pixelFont);
        g2.setColor(Color.WHITE);

        if (gp.gameState == gp.titleState) {
            drawTitleScreen(g2);
        }
        else {
            if (gp.gameState == gp.playState || gp.gameState == gp.pauseState || gp.gameState == gp.dialogueState || gp.gameState == gp.triviaState) {
                drawPlayerLife(g2);
                drawEnergyBar(g2);
                drawInventory(g2);
            }

            if (gp.gameState == gp.pauseState) drawPauseScreen(g2);
            if (gp.gameState == gp.dialogueState) drawDialogueScreen(g2);
            if (gp.gameState == gp.triviaState) drawTriviaScreen(g2);
            if (gp.gameState == gp.introState) drawIntroDialogue(g2);
            if (gp.gameState == gp.victoryState) drawVictoryScreen(g2);
            if (gp.gameState == gp.gameOverState) drawGameOverScreen(g2);
        }

        if (messageOn) {
            g2.setFont(g2.getFont().deriveFont(24F));
            int x = gp.tileSize / 2;
            int y = gp.tileSize * 5;
            g2.setColor(Color.BLACK);
            g2.drawString(message, x + 2, y + 2);
            g2.setColor(Color.WHITE);
            g2.drawString(message, x, y);
            messageCounter++;
            if (messageCounter > 120) {
                messageCounter = 0;
                messageOn = false;
            }
        }
    }

    private void drawMultilineText(Graphics2D g2, String text, int x, int y, int maxWidth) {
        FontMetrics fm = g2.getFontMetrics();
        String[] manualLines = text.split("\n");

        for (String manualLine : manualLines) {
            String[] words = manualLine.split(" ");
            String currentLine = "";
            for (String word : words) {
                String testLine = currentLine + word + " ";
                int width = fm.stringWidth(testLine);
                if (width > maxWidth) {
                    g2.drawString(currentLine, x, y);
                    currentLine = word + " ";
                    y += 35;
                } else {
                    currentLine = testLine;
                }
            }
            g2.drawString(currentLine, x, y);
            y += 35;
        }
    }

    public void drawGameOverScreen(Graphics2D g2) {
        if (gameOverBackground != null) {
            g2.drawImage(gameOverBackground, 0, 0, gp.screenWidth, gp.screenHeight, null);
        } else {
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }

        int x;
        int y;
        String text;
        g2.setFont(pixelFont.deriveFont(Font.BOLD, 80f));

        text = "GAME OVER";
        g2.setColor(Color.BLACK);
        x = getXforCenteredText(text, g2);
        y = gp.tileSize * 4;
        g2.drawString(text, x, y);
        g2.setColor(Color.WHITE);
        g2.drawString(text, x - 4, y - 4);

        // MENÚ GAME OVER
        g2.setFont(pixelFont.deriveFont(Font.BOLD, 30f));

        text = "REINTENTAR (Nivel 0)";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize * 4;
        g2.drawString(text, x, y);
        if (commandNum == 0) {
            g2.drawString(">", x - 40, y);
        }

        text = "SALIR AL TÍTULO";
        x = getXforCenteredText(text, g2);
        y += 55;
        g2.drawString(text, x, y);
        if (commandNum == 1) {
            g2.drawString(">", x - 40, y);
        }
    }

    public void drawVictoryScreen(Graphics2D g2) {
        if (victoryBackground != null) {
            g2.drawImage(victoryBackground, 0, 0, gp.screenWidth, gp.screenHeight, null);
        } else {
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }

        // TÍTULO VICTORIA
        g2.setFont(pixelFont.deriveFont(Font.BOLD, 60F));
        String text = "¡MISIÓN CUMPLIDA!";
        int x = getXforCenteredText(text, g2);
        int y = gp.screenHeight / 2 - (gp.tileSize * 3);

        g2.setColor(Color.YELLOW);
        g2.drawString(text, x, y);

        // SUBTÍTULO
        g2.setFont(pixelFont.deriveFont(Font.PLAIN, 24F));
        g2.setColor(Color.WHITE);
        text = "¡Has salvado la línea temporal!";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize * 1.5;
        g2.drawString(text, x, y);

        // MENÚ VICTORIA
        g2.setFont(pixelFont.deriveFont(Font.BOLD, 30F));
        y += gp.tileSize * 4; // Bajar más para las opciones

        text = "VOLVER AL MENÚ";
        x = getXforCenteredText(text, g2);
        g2.drawString(text, x, y);
        // Solo hay una opción, así que el cursor siempre apunta aquí
        g2.drawString(">", x - 40, y);
    }

    // ... (Resto de métodos sin cambios significativos: drawDialogueScreen, drawTriviaScreen, etc.) ...

    public void drawDialogueScreen(Graphics2D g2) {
        int x = gp.tileSize * 2;
        int y = gp.tileSize / 2;
        int width = gp.screenWidth - (gp.tileSize * 4);
        int height = gp.tileSize * 4;
        drawSubWindow(x, y, width, height, g2);
        int textX = x + gp.tileSize;
        int textY = y + gp.tileSize;
        int maxTextWidth = width - (gp.tileSize * 2);
        if (portraitPlayer != null) {
            g2.drawImage(portraitPlayer, x + 20, y + 25, 96, 96, null);
            textX += gp.tileSize * 2.5;
            maxTextWidth -= gp.tileSize * 2.5;
        }
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 22F));
        g2.setColor(Color.WHITE);
        drawMultilineText(g2, currentDialogue, textX, textY, maxTextWidth);
    }

    public void drawIntroDialogue(Graphics2D g2) {
        int x = gp.tileSize * 2;
        int y = gp.tileSize / 2;
        int width = gp.screenWidth - (gp.tileSize * 4);
        int height = gp.tileSize * 4;
        drawSubWindow(x, y, width, height, g2);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 22F));
        g2.setColor(Color.WHITE);
        int textX = x + gp.tileSize;
        int textY = y + gp.tileSize;
        int maxTextWidth = width - (gp.tileSize * 2);
        if (gp.introDialogueIndex < gp.introDialogues.length) {
            String dialogue = gp.introDialogues[gp.introDialogueIndex];
            drawMultilineText(g2, dialogue, textX, textY, maxTextWidth);
        }
    }

    public void drawTriviaScreen(Graphics2D g2) {
        Color c = new Color(0,0,0, 140);
        g2.setColor(c);
        g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        if (gp.currentQuestion != null) {
            int x = gp.tileSize;
            int y = gp.tileSize;
            int width = gp.screenWidth - (gp.tileSize * 2);
            int height = gp.screenHeight - (gp.tileSize * 2);
            drawSubWindow(x, y, width, height, g2);
            g2.setColor(Color.WHITE);
            g2.setFont(pixelFont.deriveFont(Font.PLAIN, 22F));
            int textX = x + gp.tileSize;
            int textY = y + gp.tileSize;
            int maxTextWidth = width - (gp.tileSize * 2);
            drawMultilineText(g2, gp.currentQuestion.question, textX, textY, maxTextWidth);
            g2.setFont(pixelFont.deriveFont(Font.BOLD, 24F));
            textY += gp.tileSize * 3;
            for (int i = 0; i < gp.currentQuestion.options.length; i++) {
                String optionText = (i + 1) + ". " + gp.currentQuestion.options[i];
                g2.drawString(optionText, textX, textY);
                textY += gp.tileSize;
            }
        }
    }

    public void drawSubWindow(int x, int y, int width, int height, Graphics2D g2) {
        if (dialogBox != null) {
            g2.drawImage(dialogBox, x, y, width, height, null);
        } else {
            Color c = new Color(0,0,0, 200);
            g2.setColor(c);
            g2.fillRoundRect(x, y, width, height, 35, 35);
            c = new Color(255,255,255);
            g2.setColor(c);
            g2.setStroke(new BasicStroke(5));
            g2.drawRoundRect(x + 5, y + 5, width - 10, height - 10, 25, 25);
        }
    }

    public void drawEnergyBar(Graphics2D g2) {
        if (energyBarFrame == null || energyBarFill == null) return;
        int x = gp.tileSize / 2;
        int y = gp.tileSize * 2;
        g2.drawImage(energyBarFrame, x, y, null);
        double oneScale = (double) energyBarFill.getWidth() / gp.player.maxEnergy;
        int currentBarWidth = (int) (oneScale * gp.player.energy);
        if (currentBarWidth > 0) {
            BufferedImage croppedFill = energyBarFill.getSubimage(0, 0, currentBarWidth, energyBarFill.getHeight());
            g2.drawImage(croppedFill, x, y, null);
        }
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 15F));
        g2.setColor(Color.WHITE);
        g2.drawString("ENERGÍA", x, y - 5);
    }

    public void drawInventory(Graphics2D g2) {
        if (gp.player.hasKey && keyIcon != null) {
            int x = gp.screenWidth - gp.tileSize * 2;
            int y = gp.tileSize / 2;
            g2.setColor(new Color(0,0,0,100));
            g2.fillRoundRect(x, y, gp.tileSize, gp.tileSize, 10, 10);
            g2.drawImage(keyIcon, x, y, gp.tileSize, gp.tileSize, null);
        }
    }

    public void drawPlayerLife(Graphics2D g2) {
        int x = gp.tileSize / 2;
        int y = gp.tileSize / 2;
        for (int i = 0; i < gp.player.maxLife / 2; i++) {
            g2.drawImage(heart_empty, x + (i * gp.tileSize), y, gp.tileSize, gp.tileSize, null);
        }
        int currentLife = gp.player.life;
        for (int i = 0; i < currentLife / 2; i++) {
            g2.drawImage(heart_full, x + (i * gp.tileSize), y, gp.tileSize, gp.tileSize, null);
        }
        if (currentLife % 2 == 1) {
            if (heart_half != null) {
                g2.drawImage(heart_half, x + (currentLife / 2) * gp.tileSize, y, gp.tileSize, gp.tileSize, null);
            }
        }
    }

    public void drawTitleScreen(Graphics2D g2) {
        if (titleBackground != null) {
            g2.drawImage(titleBackground, 0, 0, gp.screenWidth, gp.screenHeight, null);
        } else {
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        }
        g2.setFont(pixelFont.deriveFont(Font.BOLD, 60F));
        String text = "CHRONOQUEST";
        int x = getXforCenteredText(text, g2);
        int y = gp.tileSize * 3;
        g2.setColor(Color.GRAY);
        g2.drawString(text, x + 5, y + 5);
        g2.setColor(Color.WHITE);
        g2.drawString(text, x, y);
        x = gp.screenWidth / 2 - (gp.tileSize);
        y += gp.tileSize * 2;
        g2.drawImage(gp.player.down1, x, y, gp.tileSize * 2, gp.tileSize * 2, null);
        g2.setFont(pixelFont.deriveFont(Font.BOLD, 30F));
        text = "NUEVA AVENTURA";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize * 3.5;
        g2.drawString(text, x, y);
        if(commandNum == 0) g2.drawString(">", x - gp.tileSize, y);
        text = "SALIR";
        x = getXforCenteredText(text, g2);
        y += gp.tileSize;
        g2.drawString(text, x, y);
        if(commandNum == 1) g2.drawString(">", x - gp.tileSize, y);
    }

    public void drawPauseScreen(Graphics2D g2) {
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 80F));
        String text = "PAUSA";
        int x = getXforCenteredText(text, g2);
        int y = gp.screenHeight / 2;
        g2.drawString(text, x, y);
    }

    public int getXforCenteredText(String text, Graphics2D g2) {
        int length = (int)g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        return (gp.screenWidth / 2) - (length / 2);
    }
}