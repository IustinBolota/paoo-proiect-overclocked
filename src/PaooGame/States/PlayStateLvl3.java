package PaooGame.States;

import PaooGame.GameSaveManager;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.Items.*;
import PaooGame.RefLinks;
import PaooGame.UI.GameOverPopup;
import PaooGame.UI.PauseMenu;
import PaooGame.UI.SaveDialog;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

public class PlayStateLvl3 extends State{
    private Camera camera;
    private WeaponFP hero;
    private FinalEnemy slayer;
    private ArrayList<Bullet> bullets;
    private FinalEnemyDeath enemyDying;

    private GameOverPopup gameOverPopup;
    private PauseMenu pauseMenu;

    public PlayStateLvl3(RefLinks refLink) {
        super(refLink);
        setPaused(false);
        camera = new Camera(0, 0, refLink.GetWidth(), refLink.GetHeight(), 1);
        hero = new WeaponFP(refLink, (float) refLink.GetWidth() /2, (float) refLink.GetHeight() / 2, camera);
        slayer = new FinalEnemy(refLink, (float) refLink.GetWidth() /2, (float) refLink.GetHeight() / 2.5f, camera, hero);
        hero.setEnemy(slayer);
        bullets = new ArrayList<Bullet>();

        gameOverPopup = new GameOverPopup(refLink);
        pauseMenu = new PauseMenu(refLink);
    }

    @Override
    public void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
        // apasare tasta Esc
        if (refLink.GetKeyManager().esc) {
            pauseMenu.togglePause();
            refLink.GetKeyManager().keys[KeyEvent.VK_ESCAPE] = false;
        }
        if (pauseMenu.isPaused()) return;

        if (!isPaused()) {
            hero.Update();
            if(!hero.isAlive())
            {
                setPaused(true);
            }
            if(!slayer.isAlive() && !slayer.isDying())
            {
                enemyDying=new FinalEnemyDeath(slayer.GetX(), slayer.GetY(), camera, Assets.slayerDying, slayer.GetWidth(), slayer.GetHeight());
                setPaused(true);
            }
            slayer.Update();
            for(int i=0; i<bullets.size(); i++){
                Bullet bullet = bullets.get(i);
                if(bullet.getShooter() == slayer && bullet.getBounds().intersects(hero.getBounds())){
                    bullet.setInactive();
                    hero.takeHit();
                }
                if(bullet.getShooter() == hero && (bullet.getBounds().intersects(slayer.getBounds()) || bullet.GetY() <= (float) refLink.GetHeight() / 2)){
                    bullet.setInactive();
                    slayer.takeHit();
                }
                if(!bullet.isActive())
                {
                    bullets.remove(bullet);
                    i--;
                }
            }
            for(Bullet bullet : bullets){
                bullet.Update();
            }
        }
        if(enemyDying!=null)
            enemyDying.Update();
    }

    @Override
    public void Draw(Graphics g) {
        g.clearRect(0, 0, refLink.GetWidth(), refLink.GetHeight()); // Curăță ecranul
        System.out.println("PlayStateLvl3 is drawing!");
        g.drawImage(Assets.bg_lvl3, -(int)camera.getX(), -(int)camera.getY(), refLink.GetWidth(), refLink.GetHeight(), null);
        if(slayer.isAlive())
            slayer.Draw(g);
        for(Bullet bullet : bullets){
            bullet.Draw(g);
        }
        if((!hero.isAlive() && isPaused()) || (!slayer.isAlive() && isPaused())){
            gameOverPopup.setActive(true);
            gameOverPopup.Draw(g);
        }
        if(hero.isAlive())
            hero.Draw(g);
        if(enemyDying!=null)
            enemyDying.Draw(g);
        // se deseneaza meniul de pauza
        pauseMenu.Draw(g);
    }

    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }

    public void onMouseClick(int x, int y) throws IOException {
        if (gameOverPopup.isActive()) {
            GameOverPopup.ButtonType type = gameOverPopup.checkClick(x, y);
            switch (type) {
                case MENU:
                    gameOverPopup.setActive(false);
                    State.SetState(new MenuState(refLink));
                    break;
                case RESTART:
                    gameOverPopup.setActive(false);
                    State.SetState(new PlayStateLvl3(refLink));
                    break;
                default:
                    break;
            }
        }

        PauseMenu.Action action = pauseMenu.handleMouseClick(x, y);
        switch (action) {
            case RESUME:
                pauseMenu.togglePause();
                break;
            case RESTART:
                State.SetState(new PlayStateLvl3(refLink));
                break;
            case SAVE :String saveName = SaveDialog.promptForSaveName();
                if (saveName != null && !saveName.trim().isEmpty()) {
                    new GameSaveManager().saveGame(saveName, 3, hero.GetX(), hero.GetY(), hero.getHitsTaken());
                }
                break;
        }
    }

    public void loadHeroState(float heroX, float heroY, int hits) {
        hero.SetPosition(heroX, heroY);
        hero.setHitsTaken(hits);
    }
}
