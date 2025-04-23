package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;

import java.awt.*;
import java.awt.image.BufferedImage;

/*! \class public class Hero extends Character
    \brief Implementeaza notiunea de erou/player (caracterul controlat de jucator).

    Elementele suplimentare pe care le aduce fata de clasa de baza sunt:
        imaginea (acest atribut poate fi ridicat si in clasa de baza)
        deplasarea
        atacul (nu este implementat momentan)
        dreptunghiul de coliziune
 */
public class Enemy extends Character
{
    private BufferedImage image;    /*!< Referinta catre imaginea curenta a eroului.*/

    private boolean facingRight = false;
    private int animationFrame = 0;
    private int frameCounter = 0;
    private final int animationSpeed = 10; // număr de Update-uri între cadre
    private Camera camera;
    private float xStart;  // limita din stanga a zonei de miscare
    private float xEnd;  //  limita din dreapta a zonei de miscare
    private boolean movingRight = false;


    /*! \fn public Hero(RefLinks refLink, float x, float y)
        \brief Constructorul de initializare al clasei Hero.

        \param refLink Referinta catre obiectul shortcut (obiect ce retine o serie de referinte din program).
        \param x Pozitia initiala pe axa X a eroului.
        \param y Pozitia initiala pe axa Y a eroului.
     */
    public Enemy(RefLinks refLink, float x, float y, Camera camera)
    {
        ///Apel al constructorului clasei de baza
        super(refLink, x,y, Character.DEFAULT_CREATURE_WIDTH, Character.DEFAULT_CREATURE_HEIGHT);
        this.camera = camera;
        this.xStart = x;
        this.xEnd = x+ 6* Tile.TILE_WIDTH;
        ///Seteaza imaginea de start a eroului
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
        \brief Actualizeaza pozitia si imaginea eroului.
     */
    @Override
    public void Update()
    {
        if(x>=xEnd) {
            movingRight = false;
        }
        else if(x<=xStart){
            movingRight = true;
        }

        xMove = movingRight ? speed : -speed;
        ///Actualizeaza pozitia
        Move();
        ///Actualizeaza imaginea

        frameCounter++;
        if(xMove > 0)
        {
            facingRight = true;
            image = Assets.enemyWalkRight[animationFrame];
            if (frameCounter >= animationSpeed) {
                frameCounter = 0;
                animationFrame = (animationFrame + 1) % Assets.enemyWalkRight.length;
            }
        }
        else if(xMove < 0) {
            facingRight = false;
            image = Assets.enemyWalkLeft[animationFrame];
            if (frameCounter > animationSpeed) {
                frameCounter = 0;
                animationFrame = (animationFrame + 1) % Assets.enemyWalkLeft.length;
            }
        }
        else {
            image = facingRight ? Assets.enemyStandingRight : Assets.enemyStandingLeft;
            frameCounter = 0;
            animationFrame = 0;
        }

        System.out.println("xMove: " + xMove + " yMove: " + yMove);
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
}
