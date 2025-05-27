package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class Bullet extends Item{
    private BufferedImage image;  /*!< Referinta catre imaginea proiectilului.*/
    private Camera camera;
    protected float speed;  /*!< Retine viteza de deplasare a proiectilului.*/
    protected float yMove;  /*!< Retine noua pozitie a glontului pe axa X.*/
    private final int animationSpeed = 10;  /*!< Număr de Update-uri între cadre.*/
    private final Character shooter;    /*!< Retine caracterul care a tras glontul.*/
    private Character target;   /*!< Retine caracterul care e tinta pentru glont.*/
    private boolean goingUp;


    public Bullet(RefLinks refLink, float x, float y, int width, int height, Camera camera, Character shooter, Character target, BufferedImage image, boolean goingUp) {
        super(refLink, x, y, width, height);
        this.camera = camera;
        this.shooter = shooter;
        this.target = target;
        this.image = image;
        this.goingUp = goingUp;
        speed = 20.0f;
        if(this.goingUp)
            yMove = -speed;
        else
            yMove = speed;
    }

    public void Move()
    {
        y+=yMove;
    }

    @Override
    public void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
        Move();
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
        //g.setColor(Color.blue);
        //g.fillRect((int)(x + bounds.x - camera.getX()), (int)(y + bounds.y - camera.getY()), bounds.width, bounds.height);
    }

    @Override
    public String getType() {
        return "Bullet";
    }

    public boolean hitTarget(){
        if (target == null)
            return false;

        Rectangle targetBounds = this.target.getBounds();
        Rectangle bulletBounds = new Rectangle((int) x, (int) y, width, height);
        return bulletBounds.intersects(targetBounds);
    }

    public void setInactive() {
        yMove=0;
    }

    public boolean isActive(){return (yMove!=0);}

    public Character getShooter(){
        return shooter;
    }
}
