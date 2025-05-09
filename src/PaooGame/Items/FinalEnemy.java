package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class FinalEnemy extends Character{
    private BufferedImage image;    /*!< Referinta catre imaginea curenta a rachetei eroului.*/

    private int animationFrame = 0;
    private int frameCounter = 0;
    private final int animationSpeed = 10; // număr de Update-uri între cadre
    private Camera camera;
    private float xStart;  // limita din stanga a zonei de miscare
    private float xEnd;  //  limita din dreapta a zonei de miscare
    private boolean movingRight = false;

    public FinalEnemy(RefLinks refLink, float x, float y, Camera camera) {
        super(refLink, x, y, (int) (refLink.GetWidth()/2.5), (int) (refLink.GetHeight()/2.5));
        this.camera = camera;
        this.image = Assets.slayerIdle;
        this.xStart = x - (float) refLink.GetWidth() /2;
        this.xEnd = refLink.GetWidth() - width;
        this.speed = 1.0f;

        ///Stabilieste pozitia relativa si dimensiunea dreptunghiului de coliziune, starea implicita(normala)
        normalBounds.x = 16;
        normalBounds.y = 16;
        normalBounds.width = 16;
        normalBounds.height = 32;

        ///Stabilieste pozitia relativa si dimensiunea dreptunghiului de coliziune, starea de atac
        attackBounds.x = 10;
        attackBounds.y = 10;
        attackBounds.width = 38;
        attackBounds.height = 38;
    }

    @Override
    public void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
        if(x>=xEnd) {
            movingRight = false;
        }
        else if(x<=xStart){
            movingRight = true;
        }

        xMove = movingRight ? speed : -speed;
        if((x + xMove) >= 0 && (x + xMove) <= (refLink.GetWidth() - width))
            x+=xMove;
        frameCounter++;
        if (xMove != 0) {
            image = Assets.slayerWalk[animationFrame];
            if (frameCounter >= animationSpeed) {
                frameCounter = 0;
                animationFrame = (animationFrame + 1) % Assets.slayerWalk.length;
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

        ///doar pentru debug daca se doreste vizualizarea dreptunghiului de coliziune altfel se vor comenta urmatoarele doua linii
        //g.setColor(Color.blue);
        //g.fillRect((int)(x + bounds.x), (int)(y + bounds.y), bounds.width, bounds.height);
    }
}
