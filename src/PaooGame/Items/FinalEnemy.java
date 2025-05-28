package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.States.PlayStateLvl1;
import PaooGame.States.PlayStateLvl3;
import PaooGame.Tiles.Tile;
import jdk.jfr.Frequency;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class FinalEnemy extends Character{
    private BufferedImage image;    /*!< Referinta catre imaginea curenta a rachetei eroului.*/

    private int animationFrame = 0;
    private int frameCounter = 0;
    private final int animationSpeed = 10; // număr de Update-uri între cadre
    private Camera camera;
    private float xStart;  // limita din stanga a zonei de miscare
    private float xEnd;  //  limita din dreapta a zonei de miscare
    private boolean movingRight = false;
    private Character hero;
    private List<Bullet> bullets = new ArrayList<>();
    private long lastShotTime = 0;        // Timpul ultimei trageri
    private long shotCooldown = 400;     // Cooldown de 1000ms = 1s
    private boolean dying = false;

    private double health = 10;
    //private int hitsTaken = 0;

    public FinalEnemy(RefLinks refLink, float x, float y, Camera camera, Character hero) {
        super(refLink, x, y, (int) (refLink.GetWidth()/2.5), (int) (refLink.GetHeight()/2.5));
        this.camera = camera;
        this.image = Assets.slayerIdle;
        this.xStart = x - (float) refLink.GetWidth() /2;
        this.xEnd = refLink.GetWidth() - width;
        this.speed = 1.0f;
        this.hero=hero;
        //this.maxHits=20;
        //this.life=maxHits;

        ///Stabilieste pozitia relativa si dimensiunea dreptunghiului de coliziune, starea implicita(normala)
        normalBounds.x = this.width/4;
        normalBounds.y = this.height / 3;
        normalBounds.width = width / 2;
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
        frameCounter++;
        xMove = movingRight ? speed : -speed;
        if(Math.abs(x-hero.GetX())<=20) {
            xMove = 0;
            image = Assets.slayerAttack[animationFrame % Assets.slayerAttack.length];
            if (frameCounter >= animationSpeed) {
                frameCounter = 0;
                animationFrame = (animationFrame + 1) % Assets.slayerAttack.length;
            }
            if(this.canShootNow()) {
                Bullet bullet = new Bullet(refLink, x + (float) width / 2.5f, y + (float) height / 2, 72, 72, camera, this, hero, Assets.bulletDown, false);
                ((PlayStateLvl3) refLink.GetGame().getCurrentState()).addBullet(bullet);
                bullets.add(bullet);
                return;
            }
        }
        if((x + xMove) >= 0 && (x + xMove) <= (refLink.GetWidth() - width))
            x+=xMove;
        if (xMove != 0) {
            image = Assets.slayerWalk[animationFrame];
            if (frameCounter >= animationSpeed) {
                frameCounter = 0;
                animationFrame = (animationFrame + 1) % Assets.slayerWalk.length;
            }
        }
    }

    public void takeDamage(double amount) {
        health -= amount;
        setHealth(health);
        hitsTaken++;
        if (health <= 0) {
            System.out.println("Enemy died!");
            setAlive(false);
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
//        g.setColor(Color.blue);
//        g.fillRect((int)(x + bounds.x), (int)(y + bounds.y), bounds.width, bounds.height);
    }

    @Override
    public String getType() {
        return "FinalEnemy";
    }

    public boolean canShootNow() {
        if (isDying())
            return false;
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastShotTime >= shotCooldown) {
            lastShotTime = currentTime;
            return true;
        }
        return false;
    }

    public double GetHealth() { return health; }
    public int getHitsTaken() { return hitsTaken; }
    public void setHitsTaken(int hits) { hitsTaken = hits; }

    public boolean isDying(){
        return dying;
    }

    public void setDying(boolean value){
        dying=value;
    }
}
