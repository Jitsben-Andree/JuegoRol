package com.chronoquest.util;

import com.chronoquest.core.GamePanel;
import com.chronoquest.entity.Entity;

public class CollisionChecker {

    GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    public void checkTile(Entity entity) {
        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;

        int entityLeftCol = entityLeftWorldX / gp.tileSize;
        int entityRightCol = entityRightWorldX / gp.tileSize;
        int entityTopRow = entityTopWorldY / gp.tileSize;
        int entityBottomRow = entityBottomWorldY / gp.tileSize;

        int tileNum1, tileNum2;

        switch (entity.direction) {
            case "up":
                entityTopRow = (entityTopWorldY - entity.speed) / gp.tileSize;
                if (entityTopRow < 0) { // Límite superior del mapa
                    entity.collisionOn = true;
                    return;
                }
                break;
            case "down":
                entityBottomRow = (entityBottomWorldY + entity.speed) / gp.tileSize;
                if (entityBottomRow >= gp.maxWorldRow) { // Límite inferior del mapa
                    entity.collisionOn = true;
                    return;
                }
                break;
            case "left":
                entityLeftCol = (entityLeftWorldX - entity.speed) / gp.tileSize;
                if (entityLeftCol < 0) { // Límite izquierdo del mapa
                    entity.collisionOn = true;
                    return;
                }
                break;
            case "right":
                entityRightCol = (entityRightWorldX + entity.speed) / gp.tileSize;
                if (entityRightCol >= gp.maxWorldCol) { // Límite derecho del mapa
                    entity.collisionOn = true;
                    return;
                }
                break;
        }

        // Si no estamos en un borde, ahora comprobamos las baldosas
        // Esta parte es la original, pero ahora está protegida por las comprobaciones de límites.
        switch (entity.direction) {
            case "up":
                tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];
                tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];
                if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                    entity.collisionOn = true;
                }
                break;
            case "down":
                tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow];
                tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];
                if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                    entity.collisionOn = true;
                }
                break;
            case "left":
                tileNum1 = gp.tileM.mapTileNum[entityLeftCol][entityTopRow];
                tileNum2 = gp.tileM.mapTileNum[entityLeftCol][entityBottomRow];
                if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                    entity.collisionOn = true;
                }
                break;
            case "right":
                tileNum1 = gp.tileM.mapTileNum[entityRightCol][entityTopRow];
                tileNum2 = gp.tileM.mapTileNum[entityRightCol][entityBottomRow];
                if (gp.tileM.tile[tileNum1].collision || gp.tileM.tile[tileNum2].collision) {
                    entity.collisionOn = true;
                }
                break;
        }
    }

    public int checkObject(Entity entity, boolean isPlayer) {
        int index = 999;

        for (int i = 0; i < gp.obj.length; i++) {
            if (gp.obj[i] != null) {
                // Predecir la posición del hitbox de la entidad
                int entityFutureX = entity.worldX + entity.solidArea.x;
                int entityFutureY = entity.worldY + entity.solidArea.y;
                
                switch (entity.direction) {
                    case "up": entityFutureY -= entity.speed; break;
                    case "down": entityFutureY += entity.speed; break;
                    case "left": entityFutureX -= entity.speed; break;
                    case "right": entityFutureX += entity.speed; break;
                }

                java.awt.Rectangle futureEntityArea = new java.awt.Rectangle(
                        entityFutureX, entityFutureY, entity.solidArea.width, entity.solidArea.height);

                // Hitbox del objeto
                java.awt.Rectangle objectArea = new java.awt.Rectangle(
                        gp.obj[i].worldX + gp.obj[i].solidArea.x,
                        gp.obj[i].worldY + gp.obj[i].solidArea.y,
                        gp.obj[i].solidArea.width,
                        gp.obj[i].solidArea.height);


                if (futureEntityArea.intersects(objectArea)) {
                    if (gp.obj[i].collision) {
                        entity.collisionOn = true;
                    }
                    if (isPlayer) {
                        index = i;
                    }
                }
            }
        }
        return index;
    }

    public int checkEntity(Entity entity, Entity[] target) {
        int index = 999;

        for (int i = 0; i < target.length; i++) {
            if (target[i] != null && target[i] != entity) {
                // Predecir la posición del hitbox de la entidad
                int entityFutureX = entity.worldX + entity.solidArea.x;
                int entityFutureY = entity.worldY + entity.solidArea.y;

                switch (entity.direction) {
                    case "up": entityFutureY -= entity.speed; break;
                    case "down": entityFutureY += entity.speed; break;
                    case "left": entityFutureX -= entity.speed; break;
                    case "right": entityFutureX += entity.speed; break;
                }

                java.awt.Rectangle futureEntityArea = new java.awt.Rectangle(
                        entityFutureX, entityFutureY, entity.solidArea.width, entity.solidArea.height);

                // Hitbox del objetivo (otro NPC o jugador)
                java.awt.Rectangle targetArea = new java.awt.Rectangle(
                        target[i].worldX + target[i].solidArea.x,
                        target[i].worldY + target[i].solidArea.y,
                        target[i].solidArea.width,
                        target[i].solidArea.height);

                if (futureEntityArea.intersects(targetArea)) {
                    entity.collisionOn = true;
                    index = i;
                }
            }
        }
        return index;
    }
}