package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.States.PlayStateLvl1;
import PaooGame.Tiles.Tile;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/*! \class public class Hero extends Character
    \brief Implementeaza notiunea de erou/player (caracterul controlat de jucator).

    Elementele suplimentare pe care le aduce fata de clasa de baza sunt:
        imaginea (acest atribut poate fi ridicat si in clasa de baza)
        deplasarea
        atacul (nu este implementat momentan)
        dreptunghiul de coliziune
 */
public class Hero extends Character
{
    private BufferedImage image;    /*!< Referinta catre imaginea curenta a eroului.*/

    private int animationFrame = 0;
    private int frameCounter = 0;
    private final int animationSpeed = 10; // număr de Update-uri între cadre
    private Camera camera;
    private List<RifleShot> bullets = new ArrayList<>(); // Gloantele pe care le-a tras eroul
    private long lastShotTime = 0;        // Timpul ultimei trageri
    private long shotCooldown = 400;     // Cooldown de 1000ms = 1s
    private int hitsTaken = 0;
    private int maxHits = 9;
    private boolean alive = true;
    private boolean exploding = false;
    private boolean removed = false;


    /*! \fn public Hero(RefLinks refLink, float x, float y)
        \brief Constructorul de initializare al clasei Hero.

        \param refLink Referinta catre obiectul shortcut (obiect ce retine o serie de referinte din program).
        \param x Pozitia initiala pe axa X a eroului.
        \param y Pozitia initiala pe axa Y a eroului.
     */
    public Hero(RefLinks refLink, float x, float y, Camera camera)
    {
            ///Apel al constructorului clasei de baza
        super(refLink, x,y, Character.DEFAULT_CREATURE_WIDTH, Character.DEFAULT_CREATURE_HEIGHT);
        this.camera = camera;
            ///Seteaza imaginea de start a eroului
        image = Assets.heroStandingRight;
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
        bullets = new ArrayList<>();
    }

    /*! \fn public void Update()
        \brief Actualizeaza pozitia si imaginea eroului.
     */
    @Override
    public void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
            ///Verifica daca a fost apasata o tasta
        GetInput();
            ///Actualizeaza pozitia
        Move();
            ///Actualizeaza imaginea

        frameCounter++;

        if (!onGround) {

            if (facingRight) {
                image = Assets.heroJumpRight[animationFrame%Assets.heroJumpRight.length];
                if (frameCounter >= animationSpeed) {
                    frameCounter = 0;
                    animationFrame = (animationFrame + 1) % Assets.heroJumpRight.length;
                }
            } else {
                image = Assets.heroJumpLeft[animationFrame%Assets.heroJumpLeft.length];
                if (frameCounter >= animationSpeed) {
                    frameCounter = 0;
                    animationFrame = (animationFrame + 1) % Assets.heroJumpLeft.length;
                }
            }
        } else if(xMove > 0)
        {
            facingRight = true;
            image = Assets.heroWalkRight[animationFrame];
            if (frameCounter >= animationSpeed) {
                frameCounter = 0;
                animationFrame = (animationFrame + 1) % Assets.heroWalkRight.length;
            }
        }
        else if(xMove < 0) {
            facingRight = false;
            image = Assets.heroWalkLeft[animationFrame];
            if (frameCounter > animationSpeed) {
                frameCounter = 0;
                animationFrame = (animationFrame + 1) % Assets.heroWalkLeft.length;
            }
        }
        else {
            image = facingRight ? Assets.heroStandingRight : Assets.heroStandingLeft;
            frameCounter = 0;
            animationFrame = 0;
        }

        for(int i = 0; i<bullets.size(); i++){
            bullets.get(i).Update();
            if(bullets.get(i).isOutOfBounds() || !bullets.get(i).isActive()){
                bullets.get(i).setInactive();
                bullets.remove(bullets.get(i));
                i--;
            }
        }

        // limitare pe axa X
        int mapWidthPixels = refLink.GetMap().getWidth() * Tile.TILE_WIDTH;
        float maxX = mapWidthPixels - this.width;

        if (x < 0) {
            x = 0;
        } else if (x > maxX) {
            x = maxX;
        }

        //System.out.println("xMove: " + xMove + " yMove: " + yMove);
    }

    /*! \fn private void GetInput()
        \brief Verifica daca a fost apasata o tasta din cele stabilite pentru controlul eroului.
     */
    private void GetInput() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
            ///Implicit eroul nu trebuie sa se deplaseze daca nu este apasata o tasta
        xMove = 0;
        yMove = 0;
            ///Verificare apasare tasta "sus"
        if(refLink.GetKeyManager().up && onGround && !jumping) // fac saritura doar daca sunt pe sol
        {
            yMove = jumpStrength;
            jumping = true;
            onGround = false;
            animationFrame = 0;  // resetare animatie de saritura
            frameCounter = 0;
        }
            ///Verificare apasare tasta "jos"
        if(refLink.GetKeyManager().down && onGround)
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

            /// Verificare apasare tasta "K" - shoot
        if(refLink.GetKeyManager().k && canShootNow())
        {
            System.out.println("Eroul a impuscat");
            RifleShot bullet = new RifleShot(refLink, y + (float) Tile.TILE_WIDTH /2.5f, 24, 24, camera, this, null);
            ((PlayStateLvl1) refLink.GetGame().getPlayState()).addBullet(bullet);
            bullets.add(bullet);
        }
    }

    /*! \fn public void Draw(Graphics g)
        \brief Randeaza/deseneaza eroul in noua pozitie.

        \brief g Contextul grafi in care trebuie efectuata desenarea eroului.
     */
    @Override
    public void Draw(Graphics g)
    {
        g.drawImage(image,
                (int)(x - camera.getX()),
                (int)(y - camera.getY()),
                width,
                height,
                null);

        for(RifleShot bullet : bullets){
            bullet.Draw(g);
        }

            ///doar pentru debug daca se doreste vizualizarea dreptunghiului de coliziune altfel se vor comenta urmatoarele doua linii
        //g.setColor(Color.blue);
        //g.fillRect((int)(x + bounds.x - camera.getX()), (int)(y + bounds.y - camera.getY()), bounds.width, bounds.height);
    }


    /*! \fn public boolean canShootNow()
        \brief Returneaza true daca eroul poate sa traga(a trecut timpul de cooldown dupa ultimul glont tras).
     */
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

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public boolean isExploding() {
        return exploding;
    }

    public void setExploding(boolean exploding) {
        this.exploding = exploding;
    }

    public boolean isRemoved() {
        return removed;
    }

    public void setRemoved(boolean removed) {
        this.removed = removed;
    }

    public int getHitsTaken() {
        return hitsTaken;
    }

}
