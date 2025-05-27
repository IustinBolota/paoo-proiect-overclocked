package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;
import org.w3c.dom.css.Rect;

import javax.sound.sampled.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

/*! \class public class RifleShot extends Item
    \brief Implementeaza notiunea de glont.

    Elementele suplimentare pe care le aduce fata de clasa de baza sunt:
        imaginea (acest atribut poate fi ridicat si in clasa de baza)
        deplasarea
        sursa
        tinta
        distanta maxima la care poate ajunge
 */
public class RifleShot extends Item{
    private BufferedImage image;  /*!< Referinta catre imaginea glontului.*/
    private Camera camera;
    protected float speed;  /*!< Retine viteza de deplasare glontului.*/
    protected float xMove;  /*!< Retine noua pozitie a glontului pe axa X.*/
    private final int animationSpeed = 10;  /*!< Număr de Update-uri între cadre.*/
    private final Character shooter;    /*!< Retine caracterul care a tras glontul.*/
    private Character target;   /*!< Retine caracterul care e tinta pentru glont.*/
    private float range;    /*!< Retine distanta maxima pe care o poate parcurge glontul.*/
    private AudioInputStream audio_stream = AudioSystem.getAudioInputStream(new File("res/sounds/gun_sound_effect.wav"));
    private Clip audio_effect = AudioSystem.getClip();


    /*! \fn public RifleShot(RefLinks refLink, float y, int width, int height, Camera camera, Character shooter, Character target)
        \brief Constructorul de initializare al clasei RifleShot.

        \param refLink Referinta catre obiectul shortcut (obiect ce retine o serie de referinte din program).
        \param x Pozitia initiala pe axa X a glontului.
        \param y Pozitia initiala pe axa Y a glontului.
        \param width Latimea imaginii glontului
        \param height Inaltimea imaginii glontului
        \param shooter Caracterul care a tras glontul
        \param target Caracterul care este tinta glontului
     */
    public RifleShot(RefLinks refLink, float y, int width, int height, Camera camera, Character shooter, Character target) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        super(refLink, shooter.GetX() - (float) Tile.TILE_WIDTH / 2, y, width, height);
        if(shooter.isFacingRight()){
            this.x = shooter.GetX() + (float) Tile.TILE_WIDTH;
        }
        this.camera = camera;
        this.shooter = shooter;
        this.target = target;
        this.range = 6 * Tile.TILE_WIDTH;
        image = Assets.rifleShot;
        speed = 5.0f;
        if(this.shooter.isFacingRight()) {
            System.out.println("Shooter facing right");
            this.xMove = speed;
        }
        else {
            System.out.println("Shooter facing left");
            this.xMove = -speed;
        }

        audio_effect.open(audio_stream);
        audio_effect.start();
    }


    /*! \fn public void Move()
        \brief Modifica pozitia glontului
     */
    public void Move()
    {
        ///Modifica pozitia caracterului pe axa X.
        ///Modifica pozitia caracterului pe axa Y.
        MoveX();
    }

    /*! \fn public void MoveX()
        \brief Modifica pozitia glontului pe axa X.
     */
    public void MoveX()
    {
        ///Aduna la pozitia curenta numarul de pixeli cu care trebuie sa se deplaseze pe axa X.
        int tileFront = (int)((x + width + xMove) / Tile.TILE_WIDTH);
        int tileCenterY = (int)((y + (float) height / 2) / Tile.TILE_HEIGHT);
        if((refLink.GetMap().GetTile(tileFront, tileCenterY) == null) || (tileFront < refLink.GetMap().getWidth() &&
                !refLink.GetMap().GetTile(tileFront, tileCenterY).IsSolid())) {
            x += xMove;
            range -= xMove;
            System.out.println(refLink.GetMap().GetTile(tileFront, tileCenterY));
        }
        else {
            xMove = 0; // nu mai poate inainta
            x = tileFront * Tile.TILE_WIDTH - width;
        }
    }


    /*! \fn public void Update()
        \brief Actualizeaza pozitia glontului
     */
    @Override
    public void Update() {
        Move();
    }


    /*! \fn public void Draw(Graphics g)
        \brief Randeaza/deseneaza glontul in noua pozitie.

        \brief g Contextul grafic in care trebuie efectuata desenarea eroului.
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
        //g.fillRect((int)(x + bounds.x - camera.getX()), (int)(y + bounds.y - camera.getY()), bounds.width, bounds.height);
    }

    @Override
    public String getType() {
        return "RifleShot";
    }


    /*! \fn public boolean hitTarget()
        \brief Returneaza true daca glontul a atins tinta
     */
    public boolean hitTarget(){
        if (target == null)
            return false;

        Rectangle targetBounds = this.target.getBounds();
        Rectangle bulletBounds = new Rectangle((int) x, (int) y, width, height);
        return bulletBounds.intersects(targetBounds);
    }

    /*! \fn public boolean isOutOfBounds()
        \brief Verifică dacă glonțul a ieșit de pe harta sau din range
     */
    public boolean isOutOfBounds() {
        return x < 0 || x > refLink.GetMap().getWidth() || y < 0 || y > refLink.GetMap().getHeight() || range <= 0;
    }


    /*! \fn public boolean isOutOfBounds()
        \brief Verifică dacă glonțul este activ
     */
    public boolean isActive() {
        return xMove != 0;
    }

    public void setInactive() {
        xMove=0;
    }

    public Character getShooter() {
        return shooter;
    }

    public Character getTarget() {
        return target;
    }

}
