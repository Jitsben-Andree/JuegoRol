package com.chronoquest.core;

import com.chronoquest.entity.NPC_Woman;
import com.chronoquest.object.*;

public class AssetSetter {

    GamePanel gp;

    public AssetSetter(GamePanel gp) {
        this.gp = gp;
    }

    public void setObject(int level) {
        if (level == 0) {
            // ... (GRECIA - Sin cambios)
            int i = 0;
            gp.obj[i] = new OBJ_TimeMachine(); gp.obj[i].worldX = 5 * gp.tileSize; gp.obj[i++].worldY = 4 * gp.tileSize;
            gp.obj[i] = new OBJ_Door(); gp.obj[i].worldX = 6 * gp.tileSize; gp.obj[i++].worldY = 8 * gp.tileSize;
            gp.obj[i] = new OBJ_Bush(); gp.obj[i].worldX = 6 * gp.tileSize; gp.obj[i++].worldY = 12 * gp.tileSize;
            gp.obj[i] = new OBJ_RuinsColumn(); gp.obj[i].worldX = 30 * gp.tileSize; gp.obj[i++].worldY = 6 * gp.tileSize;
            gp.obj[i] = new OBJ_Chest(); gp.obj[i].worldX = 38 * gp.tileSize; gp.obj[i++].worldY = 7 * gp.tileSize;
            gp.obj[i] = new OBJ_Chest(); gp.obj[i].worldX = 30 * gp.tileSize; gp.obj[i++].worldY = 40 * gp.tileSize;

        } else if (level == 1) {
            // ... (INDUSTRIAL - Sin cambios)
            int i = 0;
            gp.obj[i] = new OBJ_Chest(); gp.obj[i].worldX = 6 * gp.tileSize; gp.obj[i++].worldY = 6 * gp.tileSize;
            gp.obj[i] = new OBJ_Chest(); gp.obj[i].worldX = 35 * gp.tileSize; gp.obj[i++].worldY = 35 * gp.tileSize;
            gp.obj[i] = new OBJ_TimeMachine(); gp.obj[i].worldX = 45 * gp.tileSize; gp.obj[i++].worldY = 5 * gp.tileSize;
            gp.obj[i] = new OBJ_Door(); gp.obj[i].worldX = 45 * gp.tileSize; gp.obj[i++].worldY = 7 * gp.tileSize;
            gp.obj[i] = new OBJ_LampPost(); gp.obj[i].worldX = 15 * gp.tileSize; gp.obj[i++].worldY = 15 * gp.tileSize;
            gp.obj[i] = new OBJ_LampPost(); gp.obj[i].worldX = 26 * gp.tileSize; gp.obj[i++].worldY = 20 * gp.tileSize;
            gp.obj[i] = new OBJ_LampPost(); gp.obj[i].worldX = 35 * gp.tileSize; gp.obj[i++].worldY = 15 * gp.tileSize;
            gp.obj[i] = new OBJ_GearPile(); gp.obj[i].worldX = 25 * gp.tileSize; gp.obj[i++].worldY = 10 * gp.tileSize;
            gp.obj[i] = new OBJ_GearPile(); gp.obj[i].worldX = 8 * gp.tileSize; gp.obj[i++].worldY = 20 * gp.tileSize;

        } else if (level == 2) {
            // --- NIVEL 2: FUTURO DISTÓPICO ---
            int i = 0;

            // 1. SALA DE SERVIDORES (Oeste) - Aquí está la LLAVE
            // Coordenada X=8, Y=25 (En el mapa visual se ve como una sala a la izquierda)
            gp.obj[i] = new OBJ_Chest();
            gp.obj[i].worldX = 8 * gp.tileSize;
            gp.obj[i++].worldY = 25 * gp.tileSize;

            // 2. SALA DE DATOS (Este) - Cofre Bonus
            // Coordenada X=42, Y=25 (Sala derecha)
            gp.obj[i] = new OBJ_Chest();
            gp.obj[i].worldX = 42 * gp.tileSize;
            gp.obj[i++].worldY = 25 * gp.tileSize;

            // 3. NÚCLEO CENTRAL (Norte) - Meta Final
            // Coordenada X=25, Y=5 (Arriba al centro)
            gp.obj[i] = new OBJ_TimeMachine();
            gp.obj[i].worldX = 25 * gp.tileSize;
            gp.obj[i++].worldY = 5 * gp.tileSize;

            // Firewall (Puerta) protegiendo el núcleo en Y=9 (antes del núcleo)
            gp.obj[i] = new OBJ_Door();
            gp.obj[i].worldX = 25 * gp.tileSize;
            gp.obj[i++].worldY = 9 * gp.tileSize;
        }
    }

    public void setNPC(int level) {
        if (level == 0) {
            gp.npc[0] = new NPC_Woman(gp, level);
            gp.npc[0].worldX = gp.tileSize * 20; gp.npc[0].worldY = gp.tileSize * 15;
        } else if (level == 1) {
            gp.npc[0] = new NPC_Woman(gp, level);
            gp.npc[0].worldX = gp.tileSize * 8; gp.npc[0].worldY = gp.tileSize * 8;
        } else if (level == 2) {

            gp.npc[0] = new NPC_Woman(gp, level);
            gp.npc[0].worldX = gp.tileSize * 25;
            gp.npc[0].worldY = gp.tileSize * 32;
        }
    }
}