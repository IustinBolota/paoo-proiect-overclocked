package PaooGame.States;

import PaooGame.Game;
import PaooGame.Items.Hero;
import PaooGame.Items.HeroTop;
import PaooGame.Maps.MapLvlInterm;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;
import PaooGame.Graphics.Camera;
import PaooGame.UI.GameOverPopup;
import PaooGame.UI.PauseMenu;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.IOException;

/**
 * Clasa pentru nivelul 2 al jocului (labirint).
 */
public class PlayStateLvlInterm extends State {

    private HeroTop hero;
    private MapLvlInterm mapLvlInterm;
    private Camera camera;

    private PauseMenu pauseMenu;

    public PlayStateLvlInterm(RefLinks refLink) throws IOException {
        ///Apel al constructorului clasei de baza
        super(refLink);
        ///Construieste harta jocului
        mapLvlInterm = new MapLvlInterm(refLink);
        ///Referinta catre harta construita este setata si in obiectul shortcut pentru a fi accesibila si in alte clase ale programului.
        refLink.SetMap(mapLvlInterm);
        System.out.println("Map width:"+ mapLvlInterm.getWidth()+"\nMap height:"+ mapLvlInterm.getHeight());
        ///Construieste eroul
        camera = new Camera(0, 0, refLink.GetWidth(), refLink.GetHeight(), 1.0);
        hero = new HeroTop(refLink,MapLvlInterm.getPlayerStartX(), MapLvlInterm.getPlayerStartY(), camera);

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
        refLink.GetKeyManager().Update();
        mapLvlInterm.Update();
        hero.Update();

        // Condiție de trecere la nivelul următor
            int tileFront = hero.getTileinFront();
            System.out.println("Tile in front: " + tileFront);
        if (hero.getTileinFront() == 7) {
            State.SetState(new PlayStateLvl3(refLink));
            return;
        }

        camera.setPosition((int) hero.GetX() - 100, (int) hero.GetY(), mapLvlInterm.getWidth(), mapLvlInterm.getHeight());
        }
    }

    @Override
    public void Draw(Graphics g) {
        g.clearRect(0, 0, refLink.GetWidth(), refLink.GetHeight()); // curata ecranul
        System.out.println("PlayStateLvlInterm is drawing!");
        mapLvlInterm.MapDraw(g, camera);
        hero.Draw(g);

        pauseMenu.Draw(g);
    }

    public void onMouseClick(int x, int y) throws IOException {


        PauseMenu.Action action = pauseMenu.handleMouseClick(x, y);
        switch (action) {
            case RESUME:
                pauseMenu.togglePause();
                break;
            case RESTART:
                State.SetState(new PlayStateLvlInterm(refLink));
                break;
            // case SAVE -> saveGame();
            ///  TODO SAVE GAME
        }
    }
}
