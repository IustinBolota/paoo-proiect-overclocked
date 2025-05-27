package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.States.PlayStateLvl2;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class EnemyRocket extends Character{
    private BufferedImage image;    /*!< Referinta catre imaginea curenta a rachetei eroului.*/

    private int animationFrame = 0;
    private int frameCounter = 0;
    private final int animationSpeed = 10; // număr de Update-uri între cadre
    private Camera camera;
    private long lastShotTime = 0;        // Timpul ultimei trageri
    private long shotCooldown = 400;     // Cooldown de 1000ms = 1s
    private int hitsTaken = 0;
    private int maxHits = 3;
    protected float speed;
    private boolean alive = true;
    private boolean exploding = false;
    private boolean removed = false;
    private Character target;
    private List<Projectile> projectiles = new ArrayList<Projectile>();

    public EnemyRocket(RefLinks refLink, float x, float y, int width, int height, Camera camera, Character target) {
        super(refLink, x, y, width, height);
        this.image = Assets.enemyRocket;
        this.camera = camera;
        this.target = target;
        speed = 1.0f;
        yMove = -speed;
        this.life=maxHits;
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

        for(int i=0; i<projectiles.size(); i++){
            projectiles.get(i).Update();
            if(!projectiles.get(i).isActive()){
                projectiles.get(i).setInactive();
                projectiles.remove(projectiles.get(i));
                i--;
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

        for(Projectile p : projectiles){
            p.Draw(g);
        }

        ///doar pentru debug daca se doreste vizualizarea dreptunghiului de coliziune altfel se vor comenta urmatoarele doua linii
        //g.setColor(Color.blue);
        //g.fillRect((int)(x + bounds.x), (int)(y + bounds.y), bounds.width, bounds.height);

    }

    public boolean canShootNow() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastShotTime >= shotCooldown) {
            lastShotTime = currentTime;
            return true;
        }
        return false;
    }

    public void takeHit() {
        hitsTaken++;
        if (hitsTaken >= maxHits) {
            alive = false;
        }
    }

    public void detectTarget(){
        if(Math.abs(x - target.GetX()) < 20 && (y - target.GetY()) <= refLink.GetHeight() && (y - target.GetY()) > 0 && canShootNow()){
            Projectile projectile = new Projectile(refLink, x + 25, y - 10, 32, 32, this.camera, null, this);
            ((PlayStateLvl2) refLink.GetGame().getCurrentState()).addProjectile(projectile);
            projectiles.add(projectile);
        }
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean value){
        alive = value;
    }

    public boolean isExploding(){
        return exploding;
    }

    public void setExploding(boolean value){
        exploding = value;
    }

    @Override
    public String getType(){
        return "EnemyRocket";
    }

}
