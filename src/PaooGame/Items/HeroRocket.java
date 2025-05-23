package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.States.PlayStateLvl2;
import PaooGame.Tiles.Tile;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class HeroRocket extends Character{
    private BufferedImage image;    /*!< Referinta catre imaginea curenta a rachetei eroului.*/

    private int animationFrame = 0;
    private int frameCounter = 0;
    private final int animationSpeed = 10; // număr de Update-uri între cadre
    private Camera camera;
    private long lastShotTime = 0;        // Timpul ultimei trageri
    private long shotCooldown = 400;     // Cooldown de 1000ms = 1s
    //private int hitsTaken = 0;
    private int maxHits = 15;
    private boolean alive = true;
    private boolean exploding = false;
    private boolean removed = false;
    private List<Projectile> projectiles = new ArrayList<Projectile>();

    public HeroRocket(RefLinks refLink, float x, float y, int width, int height, Camera camera) {
        super(refLink, x, y, width, height);
        this.image = Assets.heroRocket;
        this.camera = camera;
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

    /*! \fn private void GetInput()
        \brief Verifica daca a fost apasata o tasta din cele stabilite pentru controlul eroului.
     */
    private void GetInput() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
        ///Implicit eroul nu trebuie sa se deplaseze daca nu este apasata o tasta
        xMove = 0;
        yMove = 0;
        ///Verificare apasare tasta "sus"
        if(refLink.GetKeyManager().up)
        {
            yMove = -speed;
        }
        ///Verificare apasare tasta "jos"
        if(refLink.GetKeyManager().down)
        {
            yMove = speed;
        }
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
        if(refLink.GetKeyManager().k && canShootNow())
        {
            System.out.println("Racheta eroului a impuscat");
            Projectile projectile = new Projectile(refLink, x + 25, y - 10, 32, 32, this.camera, null, this);
            ((PlayStateLvl2) refLink.GetGame().getCurrentState()).addProjectile(projectile);
            projectiles.add(projectile);
        }
    }

    public boolean canShootNow() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastShotTime >= shotCooldown) {
            lastShotTime = currentTime;
            return true;
        }
        return false;
    }

    @Override
    public void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
        GetInput();
        if((x + xMove) >= 0 && (x + xMove) <= (2 * refLink.GetWidth() - width))
            x+=xMove;
        if((y + yMove) >= 0 && (y + yMove) <= (3 * refLink.GetHeight() - height))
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
        //g.fillRect((int)(x + bounds.x - camera.getX()), (int)(y + bounds.y - camera.getY()), bounds.width, bounds.height);
    }

    @Override
    public String getType() {
        return "HeroRocket";
    }

    public void takeHit() {
        hitsTaken++;
        if (hitsTaken >= maxHits) {
            alive = false;
        }
        if (hitsTaken == 4){
            image = Assets.damagedRocket[0];
        }
        if (hitsTaken == 8){
            image = Assets.damagedRocket[1];
        }
        if (hitsTaken == 12){
            image = Assets.damagedRocket[2];
        }
    }

    public boolean isAlive() {
        return alive;
    }

    public boolean isExploding(){
        return exploding;
    }

    public void setExploding(boolean exploding) {
        this.exploding = exploding;
    }

    public boolean isRemoved() {
        return removed;
    }

    public void setRemoved(boolean value){
        removed = value;
    }
}
