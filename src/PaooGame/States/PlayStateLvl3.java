package PaooGame.States;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.Items.FinalEnemy;
import PaooGame.Items.WeaponFP;
import PaooGame.RefLinks;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;

public class PlayStateLvl3 extends State{
    private Camera camera;
    private WeaponFP hero;
    private FinalEnemy slayer;

    public PlayStateLvl3(RefLinks refLink) {
        super(refLink);
        camera = new Camera(0, 0, refLink.GetWidth(), refLink.GetHeight(), 1);
        hero = new WeaponFP(refLink, (float) refLink.GetWidth() /2, (float) refLink.GetHeight() / 2, camera);
        slayer = new FinalEnemy(refLink, (float) refLink.GetWidth() /2, (float) refLink.GetHeight() / 2.5f, camera);
    }

    @Override
    public void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
        hero.Update();
        slayer.Update();
    }

    @Override
    public void Draw(Graphics g) {
        g.clearRect(0, 0, refLink.GetWidth(), refLink.GetHeight()); // Curăță ecranul
        System.out.println("PlayStateLvl3 is drawing!");
        g.drawImage(Assets.bg_lvl3, 0,0,null);
        slayer.Draw(g);
        hero.Draw(g);
    }
}
