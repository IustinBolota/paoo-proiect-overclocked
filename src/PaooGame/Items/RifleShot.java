package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;
import org.w3c.dom.css.Rect;

import java.awt.*;
import java.awt.image.BufferedImage;

public class RifleShot extends Item{
    private BufferedImage image;  /*!< Referinta catre imaginea glontului.*/
    private Camera camera;
    protected float speed;  /*!< Retine viteza de deplasare caracterului.*/
    protected float xMove;  /*!< Retine noua pozitie a caracterului pe axa X.*/
    private final int animationSpeed = 10; // număr de Update-uri între cadre
    private final Character shooter;
    private Character target;
    private float range;



    public RifleShot(RefLinks refLink, float y, int width, int height, Camera camera, Character shooter, Character target){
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
    }

    public void Move()
    {
        ///Modifica pozitia caracterului pe axa X.
        ///Modifica pozitia caracterului pe axa Y.
        MoveX();
    }

    /*! \fn public void MoveX()
        \brief Modifica pozitia caracterului pe axa X.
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

    @Override
    public void Update() {
        Move();
        ///Actualizeaza imaginea

    }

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

    public boolean hitTarget(){
        Rectangle targetBounds = this.target.getBounds();
        Rectangle bulletBounds = new Rectangle((int) x, (int) y, width, height);
        return bulletBounds.intersects(targetBounds);
    }

    public boolean isOutOfBounds() {
        // Verifică dacă glonțul a ieșit de pe ecran
        return x < 0 || x > refLink.GetMap().getWidth() || y < 0 || y > refLink.GetMap().getHeight() || range <= 0;
    }

    public boolean isActive() {
        // Verifică dacă glonțul este activ
        return xMove != 0;
    }

    public void setInactive() {
        xMove=0;
    }

    public Character getShooter() {
        return shooter;
    }
}
