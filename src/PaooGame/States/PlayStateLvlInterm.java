package PaooGame.States;

import PaooGame.Game;
import PaooGame.Graphics.Assets;
import PaooGame.Items.Hero;
import PaooGame.Items.HeroTop;
import PaooGame.Maps.MapLvlInterm;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;
import PaooGame.Graphics.Camera;
import PaooGame.UI.CharacterDialogBox;
import PaooGame.UI.DialogBox;
import PaooGame.UI.GameOverPopup;
import PaooGame.UI.PauseMenu;

import javax.sound.sampled.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;


/**
 * Clasa pentru nivelul intermediar al jocului (labirint).
 */
public class PlayStateLvlInterm extends State {

    private HeroTop hero;
    private MapLvlInterm mapLvlInterm;
    private Camera camera;

    private PauseMenu pauseMenu;

    private boolean powerup1Collected = false;
    private boolean powerup2Collected = false;

    private BufferedImage fogOfWarImage;
    private Graphics2D fogGraphics;
    private final int FOG_RADIUS = 100; // raza de vizibilitate a fog of war-ului

    public static PlayStateLvlInterm instance;

    private DialogBox dialogBox;
    private CharacterDialogBox characterDialogBox;

    public int score=0;

    public PlayStateLvlInterm(RefLinks refLink) throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        ///Apel al constructorului clasei de baza
        super(refLink);
        /// camp static pt instanta de Lvl Interm pt a fi accesibil din Lvl 3
        instance = this;
        ///Construieste harta jocului
        mapLvlInterm = new MapLvlInterm(refLink);
        ///Referinta catre harta construita este setata si in obiectul shortcut pentru a fi accesibila si in alte clase ale programului.
        refLink.SetMap(mapLvlInterm);
        System.out.println("Map width:"+ mapLvlInterm.getWidth()+"\nMap height:"+ mapLvlInterm.getHeight());
        ///Construieste eroul
        camera = new Camera(0, 0, refLink.GetWidth(), refLink.GetHeight(), 1.0);
        hero = new HeroTop(refLink,MapLvlInterm.getPlayerStartX(), MapLvlInterm.getPlayerStartY(), camera);

        pauseMenu = new PauseMenu(refLink);

        // Initializeaza imaginea fog of war
        int mapWidth = mapLvlInterm.getWidth();
        int mapHeight = mapLvlInterm.getHeight();
        fogOfWarImage = new BufferedImage(mapWidth, mapHeight, BufferedImage.TYPE_INT_ARGB);
        fogGraphics = fogOfWarImage.createGraphics();

        // Seteaza toata imaginea neagră
        fogGraphics.setColor(new Color(0, 0, 0, 255));
        fogGraphics.fillRect(0, 0, mapWidth, mapHeight);

        java.util.List<String> level1IntroCharacter = List.of(
                "Am aterizat... Aici se termină totul. Planeta aceasta e pustie, dar simt că mă privește ceva din întuneric.",
                "Clădirea din față pare abandonată, dar... știu că el e aici. Inamicul suprem.",
                "Ușa s-a deschis singură. E o capcană... sau o invitație?",
                "Nu e o clădire obișnuită. Zidurile pulsează. Parcă respiră. E un... labirint.",
                "Trebuie să-l parcurg. Fiecare pas mă apropie de confruntarea finală."
        );

        characterDialogBox = new CharacterDialogBox(
                level1IntroCharacter,
                refLink.GetWidth(), refLink.GetHeight(),
                Assets.heroStandingRight, // imaginea personajului care vorbeste
                "Kael" // numele personajului
        );

        java.util.List<String> level1Intro = List.of(
                "Folosește tastele WASD pentru a te deplasa prin labirint.",
                "Apasă SPACE pentru a continua..."
        );
        dialogBox = new DialogBox(level1Intro, refLink.GetWidth(), refLink.GetHeight());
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

            int centerX = (int)(hero.GetX() + hero.GetWidth() / 2);
            int centerY = (int)(hero.GetY() + hero.GetHeight() / 2);
            int heroTileX = centerX / 50;
            int heroTileY = centerY / 50;


            Tile currentTile = mapLvlInterm.GetTile(heroTileX, heroTileY);

            // daca se intersecteaza cu portalul, trece la nivelul urmator
            if (currentTile != null && currentTile.GetId() == 7) {
                System.out.println("Portal reached at: " + heroTileX + "," + heroTileY);
                PlayStateLvl3 new_lvl=new PlayStateLvl3(refLink);
                new_lvl.setScore(score);
                State.SetState(new_lvl);
                return;
            }

            if (currentTile != null && currentTile.GetId() == 8 && !powerup1Collected) {
                System.out.println("Powerup1 collected at: " + heroTileX + "," + heroTileY);
                powerup1Collected = true;
                mapLvlInterm.removeTileAt(heroTileX, heroTileY);

                Clip clip = AudioSystem.getClip();
                AudioInputStream ais = AudioSystem.getAudioInputStream(new File("res/sounds/item_pick_up.wav"));
                clip.open(ais);
                clip.start();
            }

            if (currentTile != null && currentTile.GetId() == 9 && !powerup2Collected) {
                System.out.println("Powerup2 collected at: " + heroTileX + "," + heroTileY);
                powerup2Collected = true;
                mapLvlInterm.removeTileAt(heroTileX, heroTileY);

                Clip clip = AudioSystem.getClip();
                AudioInputStream ais = AudioSystem.getAudioInputStream(new File("res/sounds/item_pick_up.wav"));
                clip.open(ais);
                clip.start();
            }

            // Face transparenta zona circulara in jurul eroului
            fogGraphics.setComposite(AlphaComposite.Clear);
            fogGraphics.fillOval(centerX - FOG_RADIUS, centerY - FOG_RADIUS, 2 * FOG_RADIUS, 2 * FOG_RADIUS);
            fogGraphics.setComposite(AlphaComposite.SrcOver); // reseteaza compunerea


            camera.setPosition((int) hero.GetX() - 100, (int) hero.GetY(), mapLvlInterm.getWidth(), mapLvlInterm.getHeight());
        }

        if (characterDialogBox != null && characterDialogBox.isActive()) {
            characterDialogBox.update();

            if (refLink.GetKeyManager().space) {
                characterDialogBox.skipOrNext();
                refLink.GetKeyManager().keys[KeyEvent.VK_SPACE] = false;
            }
            return; // nu continua cu gameplay-ul pana cand dialogul nu s-a terminat
        }

        if (dialogBox != null && dialogBox.isActive()) {
            dialogBox.update();

            if (refLink.GetKeyManager().space) {
                dialogBox.skipOrNext();
                refLink.GetKeyManager().keys[KeyEvent.VK_SPACE] = false;
            }
            return; // nu continua cu gameplay-ul pana cand dialogul nu s-a terminat
        }
    }

    @Override
    public void Draw(Graphics g) {
        g.clearRect(0, 0, refLink.GetWidth(), refLink.GetHeight()); // curata ecranul
        System.out.println("PlayStateLvlInterm is drawing!");
        mapLvlInterm.MapDraw(g, camera);
        hero.Draw(g);

        // Calculeaza centrul eroului in pixeli
        int centerX = (int)(hero.GetX() + hero.GetWidth() / 2);
        int centerY = (int)(hero.GetY() + hero.GetHeight() / 2);

        RadialGradientPaint rgp = new RadialGradientPaint(
                new Point(centerX, centerY),
                FOG_RADIUS,
                new float[] {0f, 1f},
                new Color[] {new Color(0,0,0,0), new Color(0,0,0,100)}
        );

        fogGraphics.setComposite(AlphaComposite.SrcOver);
        fogGraphics.setPaint(rgp);
        fogGraphics.fillRect(0, 0, fogOfWarImage.getWidth(), fogOfWarImage.getHeight());

        // face transparenta zona circulara din jurul eroului
        fogGraphics.setComposite(AlphaComposite.Clear);
        fogGraphics.fillOval(centerX - FOG_RADIUS, centerY - FOG_RADIUS, 2 * FOG_RADIUS, 2 * FOG_RADIUS);

        // reseteaza compunerea
        fogGraphics.setComposite(AlphaComposite.SrcOver);

        // deseneaza fogOfWarImage pe ecran tinand cont de camera
        g.drawImage(fogOfWarImage,
                (int)-camera.getX(),
                (int)-camera.getY(),
                fogOfWarImage.getWidth(),
                fogOfWarImage.getHeight(),
                null);

        pauseMenu.Draw(g);

        String scoreText = "Score: " + score;
        Font font = new Font("Arial", Font.BOLD, 24);
        g.setFont(font);
        g.setColor(Color.WHITE);

// Calculează poziția X pentru centrare
        FontMetrics metrics = g.getFontMetrics(font);
        int x = (refLink.GetWidth() - metrics.stringWidth(scoreText)) / 2;
        int y = 30; // poziție verticală, sus

        g.drawString(scoreText, x, y);

        if (characterDialogBox != null && characterDialogBox.isActive()) {
            characterDialogBox.draw(g);
            setPaused(true);
            return; // opreste desenarea gameplay-ului cat timp e activ dialogul
        }
        setPaused(false);
        characterDialogBox = null;

        if (dialogBox != null && dialogBox.isActive()) {
            dialogBox.draw(g);
            setPaused(true);
            return; // opreste desenarea gameplay-ului cat timp e activ dialogul
        }
        setPaused(false);
        dialogBox = null;
    }

    public void onMouseClick(int x, int y) throws IOException, UnsupportedAudioFileException, LineUnavailableException {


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

    public boolean isPowerup1Collected() {
        return powerup1Collected;
    }

    public boolean isPowerup2Collected() {
        return powerup2Collected;
    }

    public void setScore(int value){
        score=value;
    }
}
