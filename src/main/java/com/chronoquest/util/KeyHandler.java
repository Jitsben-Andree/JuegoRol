package com.chronoquest.util;

import com.chronoquest.core.GamePanel;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class KeyHandler implements KeyListener {

    GamePanel gp;
    public boolean upPressed, downPressed, leftPressed, rightPressed, enterPressed;

    public KeyHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // --- ESTADO: TÍTULO ---
        if (gp.gameState == gp.titleState) {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.commandNum--;
                if(gp.ui.commandNum < 0) gp.ui.commandNum = 1;
            }
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.commandNum++;
                if(gp.ui.commandNum > 1) gp.ui.commandNum = 0;
            }
            if (code == KeyEvent.VK_ENTER) {
                if(gp.ui.commandNum == 0) {
                    gp.restartGame(); // Nueva Aventura: Reinicia todo
                    gp.gameState = gp.introState; // Pasa a la intro
                }
                if(gp.ui.commandNum == 1) {
                    System.exit(0);
                }
            }
        }

        // --- ESTADO: GAME OVER ---
        else if (gp.gameState == gp.gameOverState) {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) {
                gp.ui.commandNum--;
                if(gp.ui.commandNum < 0) gp.ui.commandNum = 1;
            }
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) {
                gp.ui.commandNum++;
                if(gp.ui.commandNum > 1) gp.ui.commandNum = 0;
            }

            if (code == KeyEvent.VK_ENTER) {
                if(gp.ui.commandNum == 0) {
                    // REINTENTAR (Reinicia de 0)
                    gp.restartGame();
                    gp.gameState = gp.playState;
                }
                if(gp.ui.commandNum == 1) {
                    // SALIR AL TÍTULO
                    gp.gameState = gp.titleState;
                    gp.ui.commandNum = 0;
                }
            }
        }

        // --- ESTADO: VICTORIA ---
        else if (gp.gameState == gp.victoryState) {
            // Solo hay una opción: Volver al menú
            if (code == KeyEvent.VK_ENTER) {
                gp.gameState = gp.titleState;
                gp.ui.commandNum = 0; // Resetear cursor del título
            }
        }

        // --- ESTADO: JUGANDO ---
        else if (gp.gameState == gp.playState) {
            if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) upPressed = true;
            if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = true;
            if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) leftPressed = true;
            if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = true;
            if (code == KeyEvent.VK_P) gp.gameState = gp.pauseState;
            if (code == KeyEvent.VK_ENTER) enterPressed = true;
        }

        // --- ESTADO: PAUSA ---
        else if (gp.gameState == gp.pauseState) {
            if (code == KeyEvent.VK_P) {
                gp.gameState = gp.playState;
            }
        }

        // --- ESTADO: DIÁLOGO ---
        else if (gp.gameState == gp.dialogueState) {
            if (code == KeyEvent.VK_ENTER) {
                if (gp.currentSpeaker.dialogueIndex < gp.currentSpeaker.dialogues.length && gp.currentSpeaker.dialogues[gp.currentSpeaker.dialogueIndex] != null) {
                    gp.currentSpeaker.speak();
                } else {
                    gp.gameState = gp.playState;
                    gp.currentSpeaker.dialogueIndex = 0;
                }
            }
        }

        // --- ESTADO: TRIVIA ---
        else if (gp.gameState == gp.triviaState) {
            if (code == KeyEvent.VK_1) gp.checkAnswer(0);
            if (code == KeyEvent.VK_2) gp.checkAnswer(1);
            if (code == KeyEvent.VK_3) gp.checkAnswer(2);
            if (code == KeyEvent.VK_4) gp.checkAnswer(3);
        }

        // --- ESTADO: INTRO ---
        else if (gp.gameState == gp.introState) {
            if (code == KeyEvent.VK_ENTER) {
                gp.introDialogueIndex++;
                if (gp.introDialogueIndex >= gp.introDialogues.length) {
                    gp.gameState = gp.playState;
                    gp.introDialogueIndex = 0;
                }
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) upPressed = false;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = false;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) leftPressed = false;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = false;
        if (code == KeyEvent.VK_ENTER) enterPressed = false;
    }
}