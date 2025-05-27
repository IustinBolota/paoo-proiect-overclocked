package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.States.PlayStateLvl3;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class WeaponFP extends Character{
    private BufferedImage image;    /*!< Referinta catre imaginea curenta a eroului.*/

    private int animationFrame = 0;
    private int frameCounter = 0;
    private final int animationSpeed = 2; // număr de Update-uri între cadre
    private Camera camera;
    private boolean isShooting = false;
    private long lastShotTime = 0;        // Timpul ultimei trageri
    private long shotCooldown = 400;     // Cooldown de 1000ms = 1s
    private List<Bullet> bullets = new ArrayList<>();
    private Character enemy = null;

    private double health = 10;
    private int hitsTaken = 0;

    public WeaponFP(RefLinks refLink, float x, float y, Camera camera) {
        super(refLink, x,y, refLink.GetWidth()/2, refLink.GetHeight()/2);
        this.camera = camera;
        ///Seteaza imaginea de start a eroului
        image = Assets.weaponIdle;
        this.maxHits = 50;
        this.life=maxHits;
        normalBounds.x = this.width/4;
        normalBounds.y = this.height / 6 * 5;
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
        GetInput();
        ///Actualizeaza pozitia
        if((x + xMove) >= 0 && (x + xMove) <= (refLink.GetWidth() - width))
            x+=xMove;
        frameCounter++;
        ///Actualizeaza imaginea
        if(xMove!=0){
            image = Assets.weaponWalk[animationFrame];
            if (frameCounter >= animationSpeed) {
                frameCounter = 0;
                animationFrame = (animationFrame + 1) % Assets.weaponWalk.length;
            }
        }
        if(isShooting){
            image = Assets.weaponFire[animationFrame % Assets.weaponFire.length];
            if(image == Assets.weaponFire[7]){
                isShooting = false;
            }
            if (frameCounter >= animationSpeed) {
                frameCounter = 0;
                animationFrame = (animationFrame + 1) % Assets.weaponFire.length;
            }
        }
    }

    private void GetInput() {
        ///Implicit eroul nu trebuie sa se deplaseze daca nu este apasata o tasta
        xMove = 0;
        yMove = 0;
        ///Verificare apasare tasta "left"
        if(refLink.GetKeyManager().left)
        {
            xMove = -speed;
        }
        ///Verificare apasare tasta "dreapta"
        if(refLink.GetKeyManager().right)
        {
            xMove = speed;
        }

        if(refLink.GetKeyManager().k){
            isShooting = true;
            xMove = 0;
            if(this.canShootNow()) {
                Bullet bullet = new Bullet(refLink, x + (float) width / 2.2f, y + (float) height / 2, 72, 72, camera, this, enemy, Assets.bulletUp, true);
                ((PlayStateLvl3) refLink.GetGame().getCurrentState()).addBullet(bullet);
                bullets.add(bullet);
            }
        }
    }

    public void takeDamage(double amount) {
        health -= amount;
        hitsTaken++;
        if (health <= 0) {
            // moare
            System.out.println("Hero died!");
            // Poți activa gameOverPopup aici sau notifici PlayState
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
        return "WeaponFP";
    }

    public boolean canShootNow() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastShotTime >= shotCooldown) {
            lastShotTime = currentTime;
            return true;
        }
        return false;
    }

    public void setEnemy(Character character){
        this.enemy = character;
    }
    public double GetHealth() { return health; }
    public int getHitsTaken() { return hitsTaken; }
    public void setHitsTaken(int hits) { hitsTaken = hits; }
    public boolean isAlive() {
        return !(health <= 0);
    }
}
