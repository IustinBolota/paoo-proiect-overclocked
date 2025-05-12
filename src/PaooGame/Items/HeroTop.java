package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.Maps.MapLvlInterm;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;

import java.awt.*;
import java.awt.image.BufferedImage;

public class HeroTop extends Character {
    private BufferedImage image;
    private Camera camera;

    public HeroTop(RefLinks refLink, float x, float y, Camera camera) {
        super(refLink, x, y, Character.DEFAULT_CREATURE_WIDTH, Character.DEFAULT_CREATURE_HEIGHT);
        this.camera = camera;
        image = Assets.heroTop;

        // coliziuni – opțional, dacă vei avea pereți sau obstacole
        normalBounds.x = 16;
        normalBounds.y = 16;
        normalBounds.width = 16;
        normalBounds.height = 32;
    }

    @Override
    public void Update() {
        GetInput();
        MoveX();
        MoveY();

        // poți adăuga aici logica de interacțiune cu powerups mai târziu
    }

    private void GetInput() {
        xMove = 0;
        yMove = 0;

        if (refLink.GetKeyManager().up)
            yMove = -speed;
        if (refLink.GetKeyManager().down)
            yMove = speed;
        if (refLink.GetKeyManager().left)
            xMove = -speed;
        if (refLink.GetKeyManager().right)
            xMove = speed;
    }

    @Override
    public void MoveX() {
        int tileHeight = refLink.GetMapInterm().getTileHeight();
        int tileWidth = refLink.GetMapInterm().getTileWidth();

        // Calculează poziția verticală a centrului caracterului în tile-uri
        int tileCenterY = (int)((y + (float) height / 2) / tileHeight);

        if (xMove > 0) { // se mișcă spre dreapta
            int tileFront = (int)((x + width + xMove) / tileWidth);
            Tile tileInFront = refLink.GetMapInterm().GetTile(tileFront, tileCenterY);

            if ((tileInFront == null || !tileInFront.IsSolid()) && canMove) {
                if (x + xMove >= 0 && x + xMove + width <= refLink.GetMapInterm().getWidth()) {
                    x += xMove;
                }
            } else {
                xMove = 0;
                x = tileFront * tileWidth - width;
            }
        } else if (xMove < 0) { // se mișcă spre stânga
            int tileBack = (int)((x + xMove) / tileWidth);
            Tile tileInBack = refLink.GetMapInterm().GetTile(tileBack, tileCenterY);

            if ((tileInBack == null || !tileInBack.IsSolid()) && canMove) {
                if (x + xMove >= 0 && x + xMove + width <= refLink.GetMapInterm().getWidth()) {
                    x += xMove;
                }
            } else {
                xMove = 0;
                x = (tileBack + 1) * tileWidth;
            }
        }
    }


    @Override
    public void MoveY() {
        int tileHeight = refLink.GetMapInterm().getTileHeight();
        int tileWidth = refLink.GetMapInterm().getTileWidth();

        // Calculează poziția orizontală a centrului caracterului în tile-uri
        int tileCenterX = (int)((x + (float) width / 2) / tileWidth);

        if (yMove < 0) { // Se mișcă în sus
            int tileUp = (int)((y + yMove) / tileHeight);
            Tile tileAbove = refLink.GetMapInterm().GetTile(tileCenterX, tileUp);

            if ((tileAbove == null || !tileAbove.IsSolid()) && canMove) {
                if (y + yMove >= 0) {
                    y += yMove;
                }
            } else {
                yMove = 0;
                y = (tileUp + 1) * tileHeight;
            }
        } else if (yMove > 0) { // Se mișcă în jos
            int tileDown = (int)((y + height + yMove) / tileHeight);
            Tile tileBelow = refLink.GetMapInterm().GetTile(tileCenterX, tileDown);

            if ((tileBelow == null || !tileBelow.IsSolid()) && canMove) {
                if (y + yMove + height <= refLink.GetMapInterm().getHeight()) {
                    y += yMove;
                }
            } else {
                yMove = 0;
                y = tileDown * tileHeight - height;
            }
        }
    }



    @Override
    public void Draw(Graphics g) {
        g.drawImage(image,
                (int)(x - camera.getX()),
                (int)(y - camera.getY()),
                width,
                height,
                null);

        // pentru debug hitbox:
        // g.setColor(Color.red);
        // g.drawRect((int)(x + bounds.x - camera.getX()), (int)(y + bounds.y - camera.getY()), bounds.width, bounds.height);
    }

    @Override
    public int getTileinFront(){
        // Calculează noua poziție a caracterului pe axa X
        int tileFront = (int)((x + width + xMove) / Tile.TILE_WIDTH);
        int tileCenterY = (int)((y + (float) height / 2) / Tile.TILE_HEIGHT);

        // Verifică dacă tile-ul din fața caracterului este valid și dacă nu este solid
        Tile tileInFront = refLink.GetMapInterm().GetTile(tileFront, tileCenterY);

        if(tileInFront != null)
            return tileInFront.GetId();
        return 0;
    }
}
