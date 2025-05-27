package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;

import java.awt.*;
import java.awt.image.BufferedImage;

/*! \class public class EnemyRifle extends Character
    \brief Implementeaza notiunea de inamic.

    Elementele suplimentare pe care le aduce fata de clasa de baza sunt:
        imaginea (acest atribut poate fi ridicat si in clasa de baza)
        deplasarea
        atacul
        dreptunghiul de coliziune
        limitele de deplasare
        pozitia eroului
        detectia eroului
 */
public class EnemyRifle extends Character
{
    private BufferedImage image;    /*!< Referinta catre imaginea curenta a eroului.*/

    private int animationFrame = 0;
    private int frameCounter = 0;
    private final int animationSpeed = 15; // număr de Update-uri între cadre
    private Camera camera;
    private float xStart;  // limita din stanga a zonei de miscare
    private float xEnd;  //  limita din dreapta a zonei de miscare
    private boolean movingRight = false;
    private boolean bullet = false;
    private boolean exploding = false;


    private float heroX;
    private float heroY;
    private boolean detectHero = false;

    private long lastShotTime = 0;        // Timpul ultimei trageri
    private long shotCooldown = 500;     // Cooldown de 1000ms = 1s

    private int hitsTaken = 0;
    private boolean alive = true;



    /*! \fn public public EnemyRifle(RefLinks refLink, float x, float y, Camera camera, float heroX, float heroY)
        \brief Constructorul de initializare al clasei EnemyRifle.

        \param refLink Referinta catre obiectul shortcut (obiect ce retine o serie de referinte din program).
        \param x Pozitia initiala pe axa X a inamicului.
        \param y Pozitia initiala pe axa Y a inamicului.
        \param heroX Pozitia initiala a eroului pe axa X.
        \param heroY Pozitia initiala a eroului pe axa Y.
     */
    public EnemyRifle(RefLinks refLink, float x, float y, Camera camera, float heroX, float heroY)
    {
        ///Apel al constructorului clasei de baza
        super(refLink, x,y, Character.DEFAULT_CREATURE_WIDTH, Character.DEFAULT_CREATURE_HEIGHT);
        this.camera = camera;
        this.maxHits = 3;
        this.life = this.maxHits;
        this.xStart = x;
        this.xEnd = xStart+ 5* Tile.TILE_WIDTH;
        this.heroX = heroX;
        this.heroY = heroY;
        this.speed = 1.0f;
        ///Seteaza imaginea de start a inamicului
        image = Assets.enemyStandingLeft;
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

    /*! \fn public void Update()
        \brief Actualizeaza pozitia si imaginea inamicului.
     */
    @Override
    public void Update()
    {
        if(x>=xEnd) {
            movingRight = false;
            facingRight = false;
        }
        else if(x<=xStart){
            movingRight = true;
            facingRight = true;
        }
        detectHero();
        if(detectHero) {
            bullet = true;
            xMove = 0;
            image = facingRight ? Assets.enemyStandingRight : Assets.enemyStandingLeft;
            return; // nu se mișcă cât timp e idle
        }
            bullet = false;
            xMove = movingRight ? speed : -speed;
            Move();

            frameCounter++;
            if (xMove > 0) {
                facingRight = true;
                image = Assets.enemyWalkRight[animationFrame];
                if (frameCounter >= animationSpeed) {
                    frameCounter = 0;
                    animationFrame = (animationFrame + 1) % Assets.enemyWalkRight.length;
                }
            } else if (xMove < 0) {
                facingRight = false;
                image = Assets.enemyWalkLeft[animationFrame];
                if (frameCounter >= animationSpeed) {
                    frameCounter = 0;
                    animationFrame = (animationFrame + 1) % Assets.enemyWalkLeft.length;
                }
            } else {
                image = facingRight ? Assets.enemyStandingRight : Assets.enemyStandingLeft;
                frameCounter = 0;
                animationFrame = 0;
            }

            System.out.println("xMove: " + xMove + " yMove: " + yMove);
    }

    /*! \fn public void detectHero()
        \brief Detecteaza daca eroul s-a apropiat la o anumita de inamic.
     */
    private void detectHero(){
        int tileEnemyX = (int)x / Tile.TILE_WIDTH;
        int tileHeroX = (int)heroX / Tile.TILE_WIDTH;
        if(Math.abs(y - heroY) < (float) Tile.TILE_HEIGHT / 2){
            if(tileHeroX - tileEnemyX >= 0 && tileHeroX - tileEnemyX <= 4){
                detectHero = true;
                facingRight = true;
                System.out.println("Hero detected");
            }
            else if(tileEnemyX - tileHeroX > 0 && tileEnemyX - tileHeroX <= 4){
                detectHero = true;
                facingRight = false;
                System.out.println("Hero detected");
            }
            else{
                detectHero = false;
            }
        }
        else{
            detectHero = false;
        }
    }

    /*! \fn public void updateHeroPosition(float heroX, float heroY)
        \brief Actualizeaza pozitia eroului

        \brief heroX Noua pozitie a eroului pe axa X
        \brief heroY Noua pozitie a eroului pe axa Y
     */
    public void updateHeroPosition(float heroX, float heroY) {
        this.heroX = heroX;
        this.heroY = heroY;
    }

    /*! \fn public void Draw(Graphics g)
        \brief Randeaza/deseneaza inamicul in noua pozitie.

        \brief g Contextul grafic in care trebuie efectuata desenarea inamicului.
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

        ///doar pentru debug daca se doreste vizualizarea dreptunghiului de coliziune altfel se vor comenta urmatoarele doua linii
        //g.setColor(Color.blue);
        //g.fillRect((int)(x + bounds.x), (int)(y + bounds.y), bounds.width, bounds.height);
    }


    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public boolean isShooting() {
        return bullet;
    }

    public void setBullet(boolean state){
        bullet = state;
    }


    /*! \fn public boolean canShootNow()
        \brief Returneaza true daca inamicul poate sa traga(a trecut timpul de cooldown dupa ultimul glont tras).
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
        if (hitsTaken >= 3) {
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

    @Override
    public String getType() {
        return "EnemyRifle";
    }

    public void setxStart(float val){ xStart = val; }

    public void setxEnd(){ this.xEnd = xStart+ 5* Tile.TILE_WIDTH;}

    public float getxStart(){ return xStart; }
}
