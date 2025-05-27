package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class Asteroid extends Character{
    private BufferedImage image;    /*!< Referinta catre imaginea curenta a asteroidului.*/

    private int animationFrame = 0;
    private int frameCounter = 0;
    private final int animationSpeed = 15; // număr de Update-uri între cadre
    protected float speed;
    private Camera camera;
    private boolean exploding = false;
    private int hitsTaken = 0;
    private boolean alive = true;
    private float heroX;
    private float heroY;
    private float yMove;
    private Character target;
    private boolean removed = false;

    public Asteroid(RefLinks refLink, float x, float y, int width, int height, Camera camera, float heroX, float heroY, Character target) {
        super(refLink, x, y, width, height);
        this.camera = camera;
        this.heroX = heroX;
        this.heroY = heroY;
        this.target = target;
        image = Assets.asteroid;
        speed = 2.0f;
        yMove = speed;

        ///Stabilieste pozitia relativa si dimensiunea dreptunghiului de coliziune, starea implicita(normala)
        normalBounds.x = 16;
        normalBounds.y = 16;
        normalBounds.width = 32;
        normalBounds.height = 32;

        ///Stabilieste pozitia relativa si dimensiunea dreptunghiului de coliziune, starea de atac
        attackBounds.x = 10;
        attackBounds.y = 10;
        attackBounds.width = 38;
        attackBounds.height = 38;
    }

    @Override
    public void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
        y+=yMove;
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

    public boolean hitTarget(){
        if (target == null)
            return false;

        Rectangle targetBounds = this.target.getBounds();
        Rectangle asteroidBounds = new Rectangle((int) x, (int) y, width, height);
        return asteroidBounds.intersects(targetBounds);
    }

    public boolean isRemoved() {
        return removed;
    }

    public void setRemoved(boolean value){
        removed = value;
    }

    public void takeHit() {
        hitsTaken++;
        if (hitsTaken >= 4) {
            alive = false;
        }
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean isExploding() {
        return exploding;
    }

    public void setExploding(boolean exploding) {
        this.exploding = exploding;
    }

    public void setAlive(boolean value){
        alive = value;
    }

    @Override
    public String getType(){
        return "Asteroid";
    }
}
