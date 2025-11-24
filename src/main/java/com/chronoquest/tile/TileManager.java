package com.chronoquest.tile;

import com.chronoquest.core.GamePanel;
import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class TileManager {
    GamePanel gp;
    public Tile[] tile;
    public int mapTileNum[][];

    public TileManager(GamePanel gp) {
        this.gp = gp;
        tile = new Tile[50];
        mapTileNum = new int[gp.maxWorldCol][gp.maxWorldRow];

        getTileImage();
        loadMap("/maps/map01.txt");
    }

    public void getTileImage() {
        // --- 0-9: GRECIA NATURALEZA ---
        setup(0, "greece", "grass_base", false);
        setup(1, "greece", "grass_flower", false);
        setup(2, "greece", "water_deep", true);
        setup(3, "greece", "water_edge", true);
        setup(4, "greece", "dirt_path", false);
        setup(5, "greece", "cliff_wall", true);

        // --- 10-19: GRECIA ARQUITECTURA ---
        setup(10, "greece", "marble_floor", false);

        // --- 20-29: HUB / NAVE ---
        setup(20, "hub", "floor_metal", false);
        setup(21, "hub", "wall_tech", true);

        // --- 30-39: INDUSTRIAL ---
        setup(30, "industrial", "cobblestone", false);
        setup(31, "industrial", "brick_wall", true);
        setup(32, "industrial", "wood_floor", false);
        setup(33, "industrial", "toxic_waste", false);

        // --- 40-49: FUTURO (NUEVO) ---
        setup(40, "future", "tech_grid", true);   // Fondo digital (Vacío/Pared)
        setup(41, "future", "neon_wall", true);   // Pared sólida brillante
        setup(42, "future", "metal_panel", false); // Suelo caminable
    }

    public void setup(int index, String category, String imageName, boolean collision) {
        try {
            tile[index] = new Tile();
            String imagePath = "/tiles/" + category + "/" + imageName + ".png";
            tile[index].image = ImageIO.read(getClass().getResourceAsStream(imagePath));
            tile[index].collision = collision;
        } catch (Exception e) {
            System.out.println("Error cargando tile: " + imageName);
            e.printStackTrace();
        }
    }

    public void loadMap(String filePath) {
        try (InputStream is = getClass().getResourceAsStream(filePath);
             BufferedReader br = new BufferedReader(new InputStreamReader(is))) {

            if (is == null) return;

            for (int row = 0; row < gp.maxWorldRow; row++) {
                String line = br.readLine();
                if (line == null) break;
                String[] numbers = line.trim().split("\\s+");

                for (int col = 0; col < gp.maxWorldCol; col++) {
                    if (col < numbers.length) {
                        try {
                            mapTileNum[col][row] = Integer.parseInt(numbers[col]);
                        } catch (Exception e) {
                            mapTileNum[col][row] = 0;
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void draw(Graphics2D g2) {
        int worldCol = 0;
        int worldRow = 0;

        while (worldCol < gp.maxWorldCol && worldRow < gp.maxWorldRow) {

            int tileNum = mapTileNum[worldCol][worldRow];

            int worldX = worldCol * gp.tileSize;
            int worldY = worldRow * gp.tileSize;
            int screenX = worldX - gp.player.worldX + gp.player.screenX;
            int screenY = worldY - gp.player.worldY + gp.player.screenY;

            if(worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
                    worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
                    worldY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
                    worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

                if (tile[tileNum] != null && tile[tileNum].image != null) {
                    g2.drawImage(tile[tileNum].image, screenX, screenY, gp.tileSize, gp.tileSize, null);
                }
            }
            worldCol++;
            if (worldCol == gp.maxWorldCol) {
                worldCol = 0;
                worldRow++;
            }
        }
    }
}