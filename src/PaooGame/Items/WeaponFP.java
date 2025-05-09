package PaooGame.Items;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class WeaponFP extends Character{
    private BufferedImage image;    /*!< Referinta catre imaginea curenta a eroului.*/

    private int animationFrame = 0;
    private int frameCounter = 0;
    private final int animationSpeed = 2; // număr de Update-uri între cadre
    private Camera camera;
    private boolean isShooting = false;

    public WeaponFP(RefLinks refLink, float x, float y, Camera camera) {
        super(refLink, x,y, refLink.GetWidth()/2, refLink.GetHeight()/2);
        this.camera = camera;
        ///Seteaza imaginea de start a eroului
        image = Assets.weaponIdle;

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
    }
}
