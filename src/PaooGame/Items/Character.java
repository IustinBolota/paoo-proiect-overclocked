package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;

/*! \class public abstract class Character extends Item
    \brief Defineste notiunea abstracta de caracter/individ/fiinta din joc.

    Notiunea este definita doar de viata, viteza de deplasare si distanta cu care trebuie sa se
    miste/deplaseze in urma calculelor.
 */
public abstract class Character extends Item
{
    public static final int DEFAULT_LIFE            = 10;   /*!< Valoarea implicita a vietii unui caracter.*/
    public static final float DEFAULT_SPEED         = 3.0f; /*!< Viteza implicita a unu caracter.*/
    public static final int DEFAULT_CREATURE_WIDTH  = 50;   /*!< Latimea implicita a imaginii caracterului.*/
    public static final int DEFAULT_CREATURE_HEIGHT = 50;   /*!< Inaltimea implicita a imaginii caracterului.*/

    protected int life;     /*!< Retine viata caracterului.*/
    protected float speed;  /*!< Retine viteza de deplasare caracterului.*/
    protected float xMove;  /*!< Retine noua pozitie a caracterului pe axa X.*/
    protected float yMove;  /*!< Retine noua pozitie a caracterului pe axa Y.*/

    protected final float gravity = 2f;
    protected boolean onGround = false;
    protected float jumpStrength = -40f;
    protected boolean jumping = false;
    protected boolean facingRight = true;
    protected boolean canMove = true;

    protected int hitsTaken = 0;
    protected int maxHits = 9;
    protected boolean alive = true;


    /*! \fn public Character(RefLinks refLink, float x, float y, int width, int height)
        \brief Constructor de initializare al clasei Character

        \param refLink Referinta catre obiectul shortcut (care retine alte referinte utile/necesare in joc).
        \param x Pozitia de start pa axa X a caracterului.
        \param y Pozitia de start pa axa Y a caracterului.
        \param width Latimea imaginii caracterului.
        \param height Inaltimea imaginii caracterului.
     */
    public Character(RefLinks refLink, float x, float y, int width, int height)
    {
            ///Apel constructor la clasei de baza
        super(refLink, x,y, width, height);
            //Seteaza pe valorile implicite pentru viata, viteza si distantele de deplasare
        life    = DEFAULT_LIFE;
        speed   = DEFAULT_SPEED;
        xMove   = 2;
        yMove   = 2;
    }

    /*! \fn public void Move()
        \brief Modifica pozitia caracterului
     */
    public void Move()
    {
            ///Modifica pozitia caracterului pe axa X.
            ///Modifica pozitia caracterului pe axa Y.
        MoveX();
        MoveY();
    }

    /*! \fn public void MoveX()
        \brief Modifica pozitia caracterului pe axa X.
     */
    public void MoveX() {
        // Calculează noua poziție a caracterului pe axa X
        int tileCenterY = (int)((y + (float) height / 2) / Tile.TILE_HEIGHT);

        if (xMove > 0) { // se misca spre dreapta
            int tileFront = (int)((x + width + xMove) / Tile.TILE_WIDTH);
            Tile tileInFront = refLink.GetMap().GetTile(tileFront, tileCenterY);

            // tile-ul din fața caracterului este valid și dacă nu este solid
            if ((tileInFront == null || !tileInFront.IsSolid()) && canMove) {
                // Verifică dacă nu depaseste marginea dreaptă a hartii
                if (x + xMove >= 0 && x + xMove + width <= refLink.GetMap().getWidth()) {
                    x += xMove;
                }
            } else {
                xMove = 0; // Oprește caracterul dacă întâlnește un tile solid
                x = tileFront * Tile.TILE_WIDTH - width;
            }
        } else if (xMove < 0) { // se misca spre stanga
            int tileBack = (int)((x + xMove) / Tile.TILE_WIDTH);
            Tile tileInBack = refLink.GetMap().GetTile(tileBack, tileCenterY);

            // tile-ul din spatele caracterului este valid și dacă nu este solid
            if ((tileInBack == null || !tileInBack.IsSolid()) && canMove) {
                if (x + xMove >= 0 && x + xMove + width <= refLink.GetMap().getWidth()) {
                    x += xMove;
                }
            } else {
                xMove = 0; // Oprește caracterul dacă întâlnește un tile solid
                x = (tileBack + 1) * Tile.TILE_WIDTH; // ajustare sa fie fix langa perete
            }
        }
    }

    /*! \fn public void MoveY()
        \brief Modifica pozitia caracterului pe axa Y.
     */
    public void MoveY()
    {
        yMove += gravity; // Aplică gravitația
        onGround = false;

        int tileBelow = (int)((y + height + yMove) / Tile.TILE_HEIGHT);
        int tileCenterX = (int)((x + (float) width / 2) / Tile.TILE_WIDTH);

        if((refLink.GetMap().GetTile(tileCenterX, tileBelow) == null) || (tileBelow < refLink.GetMap().getHeight() &&
                !refLink.GetMap().GetTile(tileCenterX, tileBelow).IsSolid())) {
            y += yMove;
            onGround = false;
            System.out.println(refLink.GetMap().GetTile(tileCenterX, tileBelow));
        } else {
            onGround = true;
            yMove = 0; // nu mai cade
            // ajustează y ca să se alinieze cu tile-ul
            y = tileBelow * Tile.TILE_HEIGHT - height;
            jumping = false;
        }
    }


    /*! \fn public int GetLife()
        \brief Returneaza viata caracterului.
     */
    public int GetLife()
    {
        return life;
    }

    /*! \fn public int GetSpeed()
        \brief Returneaza viteza caracterului.
     */
    public float GetSpeed()
    {
        return speed;
    }

    /*! \fn public void SetLife(int life)
        \brief Seteaza viata caracterului.
     */
    public void SetLife(int life)
    {
        this.life = life;
    }

    /*! \fn public void SetSpeed(float speed)
        \brief
     */
    public void SetSpeed(float speed) {
        this.speed = speed;
    }

    /*! \fn public float GetXMove()
        \brief Returneaza distanta in pixeli pe axa X cu care este actualizata pozitia caracterului.
     */
    public float GetXMove()
    {
        return xMove;
    }

    /*! \fn public float GetYMove()
        \brief Returneaza distanta in pixeli pe axa Y cu care este actualizata pozitia caracterului.
     */
    public float GetYMove()
    {
        return yMove;
    }

    /*! \fn public void SetXMove(float xMove)
        \brief Seteaza distanta in pixeli pe axa X cu care va fi actualizata pozitia caracterului.
     */
    public void SetXMove(float xMove)
    {
        this.xMove = xMove;
    }

    /*! \fn public void SetYMove(float yMove)
        \brief Seteaza distanta in pixeli pe axa Y cu care va fi actualizata pozitia caracterului.
     */
    public void SetYMove(float yMove)
    {
        this.yMove = yMove;
    }

    public boolean isFacingRight() {
        return facingRight;
    }

    public int getTileinFront(){
        // Calculează noua poziție a caracterului pe axa X
        int tileFront = (int)((x + width + xMove) / Tile.TILE_WIDTH);
        int tileCenterY = (int)((y + (float) height / 2) / Tile.TILE_HEIGHT);

        // Verifică dacă tile-ul din fața caracterului este valid și dacă nu este solid
        Tile tileInFront = refLink.GetMap().GetTile(tileFront, tileCenterY);

        if(tileInFront != null)
            return tileInFront.GetId();
        return 0;
    }

    public void takeHit() {
        hitsTaken++;
        life--;
        if (hitsTaken >= maxHits) {
            alive = false;
        }
    }

    public int getHitsTaken() {
        return hitsTaken;
    }

    public boolean isAlive() {
        return alive;
    }

    public void setAlive(boolean alive) {
        this.alive = alive;
    }

    public void setCanMove(boolean value){
        canMove = value;
    }

    public int getHealth() {
        return life;
    }

    public void SetPosition(float x, float y) {
        this.x = x;
        this.y=y;
    }

    public void setHealth(int health) {
        this.life = health;
    }

    public void setHitsTaken(int hits) {
        this.hitsTaken = hits;
    }
}

