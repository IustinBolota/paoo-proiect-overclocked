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

    private WalkAnimationTop walkAnim;
    private float angle; // unghiul de mers


    public HeroTop(RefLinks refLink, float x, float y, Camera camera) {
        super(refLink, x * 50, y * 50, Character.DEFAULT_CREATURE_WIDTH, Character.DEFAULT_CREATURE_HEIGHT);
        this.camera = camera;
        image = Assets.heroTop;

        normalBounds.x = 16;
        normalBounds.y = 16;
        normalBounds.width = 16;
        normalBounds.height = 32;

        walkAnim = new WalkAnimationTop(100, Assets.heroTopWalk); // 100 ms intre frame-uri
    }

    @Override
    public void Update() {
        GetInput();
        if (xMove != 0 || yMove != 0) {
            walkAnim.Update();
            angle = (float) Math.atan2(xMove, -yMove); // stabileste directia de mers
        }
        MoveX();
        MoveY();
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
        BufferedImage currentFrame = (xMove != 0 || yMove != 0) ? walkAnim.getCurrentFrame() : Assets.heroTop;

        Graphics2D g2d = (Graphics2D) g;
        int drawX = (int)(x - camera.getX());
        int drawY = (int)(y - camera.getY());

        g2d.translate(drawX + width / 2, drawY + height / 2);
        g2d.rotate(angle, 0, 0);
        g2d.drawImage(currentFrame, -width / 2, -height / 2, width, height, null);
        g2d.rotate(-angle, 0, 0);
        g2d.translate(-drawX - width / 2, -drawY - height / 2);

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
