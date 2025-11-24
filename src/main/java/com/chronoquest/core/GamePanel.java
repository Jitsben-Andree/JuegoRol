package com.chronoquest.core;

import com.chronoquest.data.DialogueManager;
import com.chronoquest.data.TriviaManager;
import com.chronoquest.data.TriviaManager.Question;
import com.chronoquest.entity.Entity;
import com.chronoquest.entity.Particle;
import com.chronoquest.entity.Player;
import com.chronoquest.object.SuperObject;
import com.chronoquest.tile.TileManager;
import com.chronoquest.ui.UI;
import com.chronoquest.util.CollisionChecker;
import com.chronoquest.util.KeyHandler;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;

public class GamePanel extends JPanel implements Runnable {

    public final int originalTileSize = 16;
    public final int scale = 3;
    public final int tileSize = originalTileSize * scale;

    public final int maxScreenCol = 16;
    public final int maxScreenRow = 12;
    public final int screenWidth = tileSize * maxScreenCol;
    public final int screenHeight = tileSize * maxScreenRow;

    public final int maxWorldCol = 50;
    public final int maxWorldRow = 50;

    int FPS = 60;

    public KeyHandler keyH = new KeyHandler(this);
    public CollisionChecker cChecker = new CollisionChecker(this);
    public AssetSetter aSetter = new AssetSetter(this);
    public UI ui = new UI(this);
    public TriviaManager triviaManager = new TriviaManager(this);
    public DialogueManager dialogueManager = new DialogueManager();
    Thread gameThread;

    public Player player = new Player(this, keyH);
    public SuperObject obj[] = new SuperObject[20];
    public Entity npc[] = new Entity[10];
    public TileManager tileM = new TileManager(this);

    public ArrayList<Entity> particleList = new ArrayList<>();

    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int dialogueState = 3;
    public final int triviaState = 4;
    public final int introState = 5;
    public final int victoryState = 6;
    public final int gameOverState = 7;

    public Question currentQuestion;
    public String[] introDialogues;
    public int introDialogueIndex;
    public Entity currentSpeaker;

    public int currentLevel = 0;
    public int currentObjIndex = -1;

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);
    }

    public void setupGame() {
        // Configuración inicial (al abrir el juego)
        restartGame();
        gameState = titleState; // Forzar pantalla de título al inicio
    }

    // --- NUEVO MÉTODO: REINICIO TOTAL ---
    public void restartGame() {
        currentLevel = 0; // Volver a Grecia

        // Resetear Jugador (Vida, Llaves, Energía, Invencibilidad)
        player.setDefaultValues();
        player.invincible = false;

        // Limpiar listas
        particleList.clear();

        // Cargar Mapa 01 (Grecia)
        tileM.loadMap("/maps/map01.txt");

        // Resetear Objetos y NPCs
        aSetter.setObject(0);
        aSetter.setNPC(0);

        // Cargar preguntas iniciales
        triviaManager.loadQuestions("greece");

        // Posición inicial en el Hub de Grecia
        player.worldX = tileSize * 5;
        player.worldY = tileSize * 6;

        // Cargar textos
        introDialogues = dialogueManager.getIntroDialogues();
        introDialogueIndex = 0;
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1000000000 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }
        }
    }

    public void update() {
        if (gameState == playState) {
            player.update();
            for (int i = 0; i < npc.length; i++) {
                if (npc[i] != null) {
                    npc[i].update();
                }
            }
            for (int i = 0; i < particleList.size(); i++) {
                if (particleList.get(i) != null) {
                    if (particleList.get(i).life > 0) {
                        particleList.get(i).update();
                    }
                    if (particleList.get(i).life <= 0) {
                        particleList.remove(i);
                        i--;
                    }
                }
            }
        }
    }

    public void nextLevel() {
        currentLevel++;
        ui.showMessage("Viajando a la siguiente época...");

        for (int i = 0; i < obj.length; i++) obj[i] = null;
        for (int i = 0; i < npc.length; i++) npc[i] = null;
        particleList.clear();

        player.setDefaultValues();

        if (currentLevel == 0) {
            tileM.loadMap("/maps/map01.txt");
            triviaManager.loadQuestions("greece");
            player.worldX = tileSize * 5;
            player.worldY = tileSize * 6;
        }
        else if (currentLevel == 1) {
            tileM.loadMap("/maps/map02.txt");
            triviaManager.loadQuestions("industrial");
            player.worldX = tileSize * 4;
            player.worldY = tileSize * 4;
        }
        else if (currentLevel == 2) {
            tileM.loadMap("/maps/map03.txt");
            triviaManager.loadQuestions("future");
            player.worldX = tileSize * 25;
            player.worldY = tileSize * 36;
        }
        else {
            gameState = victoryState;
            // ui.showMessage("¡Has completado ChronoQuest!"); // Ya no es necesario, la pantalla de victoria lo dice
            return;
        }

        aSetter.setObject(currentLevel);
        aSetter.setNPC(currentLevel);
    }

    public void checkAnswer(int selectedOption) {
        if (gameState == triviaState) {
            if (selectedOption == currentQuestion.correctIndex) {
                player.energy = Math.min(player.maxEnergy, player.energy + 50);
                ui.showMessage("¡Correcto! +50% Energía Temporal.");

                for (int i = 0; i < 5; i++) {
                    int xd = (int)(Math.random() * 3) - 1;
                    int yd = (int)(Math.random() * 3) - 1;
                    if(xd==0 && yd==0) xd = 1;
                    particleList.add(new Particle(this, player, "sparkle", 2, 40, xd, yd));
                }

                if (currentObjIndex != -1) {
                    player.handleChestReward(currentObjIndex);
                    currentObjIndex = -1;
                }

                gameState = playState;

            } else {
                player.life = Math.max(0, player.life - 1);

                if (player.life <= 0) {
                    gameState = gameOverState;
                } else {
                    ui.showMessage("Incorrecto. Pierdes vida. ¡Inténtalo de nuevo!");
                    gameState = playState;
                    currentObjIndex = -1;
                }
            }
            currentQuestion = null;
        }
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if (gameState == titleState) {
            ui.draw(g2);
        }
        else {
            tileM.draw(g2);
            for(int i = 0; i < obj.length; i++) {
                if(obj[i] != null) obj[i].draw(g2, this);
            }
            for(int i = 0; i < npc.length; i++) {
                if(npc[i] != null) npc[i].draw(g2);
            }

            for (int i = 0; i < particleList.size(); i++) {
                if (particleList.get(i) != null) {
                    particleList.get(i).draw(g2);
                }
            }

            player.draw(g2);
            ui.draw(g2);
        }

        g2.dispose();
    }
}