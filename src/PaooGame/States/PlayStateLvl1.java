package PaooGame.States;


import PaooGame.Game;
import PaooGame.GameSaveManager;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.Items.*;
import PaooGame.Maps.MapLvl1;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;
import PaooGame.UI.*;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/*! \class public class PlayStateLvl1 extends State
    \brief Implementeaza/controleaza jocul.
 */
public class PlayStateLvl1 extends State
{
    private Hero hero;  /*!< Referinta catre obiectul animat erou (controlat de utilizator).*/
    private MapLvl1 mapLvl1;    /*!< Referinta catre harta curenta.*/
    private Camera camera;
    ArrayList<EnemyRifle> enemies_r;   /*!< Referinta catre obiectul animat EnemyRifle.*/
    private ArrayList<RifleShot> bullets;
    private ArrayList<Explosion> explosions = new ArrayList<>();

    private GameOverPopup gameOverPopup;
    private PauseMenu pauseMenu;

    private long gameOverTime = 0;
    private final long GAME_OVER_DELAY = 500; // delay în milisecunde pentru afișarea Game Over

    private HealthHeart healthBar; // Bara de viață reprezentată grafic
    private int score; // Scorul curent
    private DialogBox dialogBox; // Dialog narativ introductiv
    private CharacterDialogBox characterDialogBox; // Dialog cu portretul personajului


    /*! \fn public PlayStateLvl1(RefLinks refLink)
        \brief Constructorul de initializare al clasei

        \param refLink O referinta catre un obiect "shortcut", obiect ce contine o serie de referinte utile in program.
     */
    public PlayStateLvl1(RefLinks refLink) throws IOException {
        ///Apel al constructorului clasei de baza
        super(refLink);
        score=0;
        ///Construieste harta jocului
        mapLvl1 = new MapLvl1(refLink);
        ///Referinta catre harta construita este setata si in obiectul shortcut pentru a fi accesibila si in alte clase ale programului.
        refLink.SetMap(mapLvl1);
        System.out.println("Map width:"+ mapLvl1.getWidth()+"\nMap height:"+ mapLvl1.getHeight());
        ///Construieste eroul
        camera = new Camera(0, 0, refLink.GetWidth(), refLink.GetHeight(), 1.0);
        hero = new Hero(refLink,100, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -10) * Tile.TILE_HEIGHT - (int) camera.getY(), camera);
        bullets = new ArrayList<>();
//
        enemies_r = new ArrayList<>();
        GameSaveManager gsm = new GameSaveManager();
        ArrayList<EnemyRifle> loadedEnemies = gsm.loadEnemies(refLink.getSaveName(), 1, refLink, camera, hero);
// Golește lista curentă și adaugă toți inamicii încărcați
        enemies_r.addAll(loadedEnemies.isEmpty() ? getDefaultEnemies() : loadedEnemies);

        gameOverPopup = new GameOverPopup(refLink);
        pauseMenu = new PauseMenu(refLink);

        java.util.List<String> level1IntroCharacter = List.of(
                "Ce se întâmplă?",
                "De ce sunt urmărit?",
                "Sunt cumva pe planeta Karnyx?",
                "Hmm...văd o navă în depărtare.",
                "Știu exact cine a facut asta, dar trebuie să ajung la navă mai întăi."
        );

        characterDialogBox = new CharacterDialogBox(
                level1IntroCharacter,
                refLink.GetWidth(), refLink.GetHeight(),
                Assets.heroStandingRight, // imaginea personajului care vorbeste
                "Kael" // numele personajului
        );

        java.util.List<String> level1Intro = List.of(
                "Bine ai venit în Nivelul 1!",
                "Ajută-l pe erou să ajungă la navă.",
                "Folosește tastele WAD pentru a te mișca și tasta K pentru a împușca inamicii.",
                "Dar ține minte: toate acțiunile tale vor avea consecințe! Alegerea e a ta...",
                "Apasă SPACE pentru a continua..."
        );
        dialogBox = new DialogBox(level1Intro, refLink.GetWidth(), refLink.GetHeight());

        healthBar = new HealthHeart(hero, 3);
        setPaused(false);
    }

    /*! \fn public void Update()
        \brief Actualizeaza starea curenta a jocului.
     */
    @Override
    public void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
        // apasare tasta Esc
        if (refLink.GetKeyManager().esc) {
            pauseMenu.togglePause();
            refLink.GetKeyManager().keys[KeyEvent.VK_ESCAPE] = false;
        }
        if (pauseMenu.isPaused()) return;

        if (!isPaused()) {
            System.out.println("PlayStateLvl1 is updating!");
            refLink.GetKeyManager().Update(); // actualizeaza starea tastelor
            mapLvl1.Update();
            hero.Update();
            if(hero.getTileinFront() == 3 || hero.getTileinFront() == 5) {
                score+=30;
                PlayStateLvl2 next_lvl = new PlayStateLvl2(refLink);
                next_lvl.setScore(score);
                State.SetState(next_lvl);
                return;
            }
            for (EnemyRifle enemy : enemies_r) {
                enemy.Update();
                enemy.updateHeroPosition(hero.getX(), hero.getY());
                if (enemy.isShooting() && enemy.canShootNow()) {
                    bullets.add(new RifleShot(refLink,
                            enemy.getY() + (float) Tile.TILE_HEIGHT / 2,
                            24, 24,
                            camera,
                            enemy, hero));
                }
            }
            for (int i = 0; i < bullets.size(); i++) {
                if (bullets.get(i).hitTarget() && bullets.get(i).getTarget() != null) {
                    bullets.get(i).setInactive();

                    if (bullets.get(i).getTarget() instanceof Hero) {
                        Hero heroTarget = (Hero) bullets.get(i).getTarget();
                        heroTarget.takeHit();

                        if (!heroTarget.isAlive() && !hero.isExploding()) {
                            setPaused(true);
                            gameOverTime = System.currentTimeMillis();

                            System.out.println("GAME OVER!");
                        }
                    }
                }
                // daca shooter-ul este eroul
                else if (bullets.get(i).getShooter() instanceof Hero) {
                    for (EnemyRifle enemy : enemies_r) {
                        if (enemy.isAlive() && bullets.get(i).getBounds().intersects(enemy.getBounds())) {
                            enemy.takeHit();
                            bullets.get(i).setInactive();

                            break; // glontul loveste un singur inamic
                        }
                    }
                }

                bullets.get(i).Update();
                if (bullets.get(i).isOutOfBounds() || !bullets.get(i).isActive()) {
                    bullets.remove(i);
                    i--;
                }


            }

            for(EnemyRifle enemy : enemies_r){
                if(hero.isFacingRight() && hero.getBounds().intersects(enemy.getBounds())){
                    hero.setCanMove(false);
                    break;
                }
                else if(!hero.isFacingRight() && hero.getBounds().intersects(enemy.getBounds())){
                    hero.setCanMove(false);
                    break;
                }
                else{
                    hero.setCanMove(true);
                }
            }

            if (!hero.isAlive() && !hero.isExploding()) {
                explosions.add(new Explosion(hero.getX(), hero.getY(), camera, Assets.explosionHero));
                hero.setExploding(true);
            }

            if (!hero.isAlive() && hero.isExploding() && !hero.isRemoved()) {
                hero.setRemoved(true);
            }


            // Pentru fiecare inamic
            for (EnemyRifle enemy : enemies_r) {
                if (!enemy.isAlive() && !enemy.isExploding()) {
                    explosions.add(new Explosion(enemy.GetX(), enemy.GetY(), camera, Assets.explosionEnemy));
                    enemy.setExploding(true);
                }
            }

            for (int i = 0; i < enemies_r.size(); i++) {
                EnemyRifle enemy = enemies_r.get(i);
                if (!enemy.isAlive() && enemy.isExploding()) {
                    score+=15;
                    removeEnemy(enemy);
                    break;
                }
            }



            // eroul cade in gol
            if (hero.GetY() > 1000) {
                for (int i = 0; i < 8; i++)
                    hero.takeHit();
                setPaused(true);
                gameOverTime = System.currentTimeMillis();
            }

            camera.setPosition((int) hero.GetX() - 100, (int) hero.GetY(), mapLvl1.getWidth(), mapLvl1.getHeight());
        }
        // Update pentru explozii, se face si dupa ce jocul a intrat in modul de pauza
        for (int i = 0; i < explosions.size(); i++) {
            explosions.get(i).Update();
            if (explosions.get(i).isDead()) {
                explosions.remove(i);
                i--;
            }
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

    private void removeEnemy(EnemyRifle enemy) {
        for(EnemyRifle elem : enemies_r) {
            if(elem == enemy) {
                // elimina inamicul din array
                enemies_r.remove(elem);
                break;
            }
        }
    }

    /*! \fn public void Draw(Graphics g)
        \brief Deseneaza (randeaza) pe ecran starea curenta a jocului.

        \param g Contextul grafic in care trebuie sa deseneze starea jocului pe ecran.
     */
    @Override
    public void Draw(Graphics g)
    {
        g.clearRect(0, 0, refLink.GetWidth(), refLink.GetHeight()); // curata ecranul
        System.out.println("PlayStateLvl1 is drawing!");
        mapLvl1.MapDraw(g, camera);
        healthBar.Draw(g);

        if (!hero.isRemoved()) {
            hero.Draw(g);
        }

        for(EnemyRifle enemy: enemies_r) {
            if (enemy.isAlive())
                enemy.Draw(g);
        }
        for (int i = 0; i < bullets.size(); i++) {
            bullets.get(i).Draw(g);
        }

        for (Explosion explosion: explosions) {
            explosion.Draw(g);
        }

        // daca eroul este mort si jocul este pus pe pauza
        if (!hero.isAlive() && isPaused() && System.currentTimeMillis() - gameOverTime >= GAME_OVER_DELAY) {
            gameOverPopup.setActive(true);
            gameOverPopup.Draw(g);
        }

        // se deseneaza meniul de pauza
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

    public void addBullet(RifleShot bullet) {
        bullets.add(bullet);
    }

    public void onMouseClick(int x, int y) throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        if (gameOverPopup.isActive()) {
            GameOverPopup.ButtonType type = gameOverPopup.checkClick(x, y);
            switch (type) {
                case MENU:
                    gameOverPopup.setActive(false);
                    State.SetState(new MenuState(refLink));


                    break;
                case RESTART:
                    gameOverPopup.setActive(false);
                    State.SetState(new PlayStateLvl1(refLink));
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
                State.SetState(new PlayStateLvl1(refLink));
                break;
            case SAVE:
                String saveName = refLink.getSaveName();
                if (saveName != null && !saveName.trim().isEmpty()) {
                    GameSaveManager gsm = new GameSaveManager();
                    gsm.saveGame(saveName, 1, hero.GetX(), hero.GetY(), hero.getHitsTaken(), score);

                    // Filtrare inamici vii
                    ArrayList<EnemyRifle> aliveEnemies = new ArrayList<>();
                    for (EnemyRifle enemy : enemies_r) {
                        if (enemy.isAlive() && !enemy.isExploding()) {
                            aliveEnemies.add(enemy);
                        }
                    }
                    gsm.saveEnemies(saveName, 1, aliveEnemies);

                    JOptionPane.showMessageDialog(null, "Joc salvat cu succes!", "Salvare", JOptionPane.INFORMATION_MESSAGE);
                }
                break;

        }

    }
    public void loadHeroState(float x, float y, int hits) {
        hero.SetPosition(x, y);
        hero.setHitsTaken(hits);
    }

    private ArrayList<EnemyRifle> getDefaultEnemies() {
        ArrayList<EnemyRifle> enemies = new ArrayList<>();
        Factory factory = new EnemyFactory();
        enemies.add((EnemyRifle) factory.createEnemy("EnemyRifle", refLink, 300, calculateY(), camera, hero));
        enemies.add((EnemyRifle) factory.createEnemy("EnemyRifle",refLink, 25 * Tile.TILE_WIDTH, calculateY() - 3 * Tile.TILE_HEIGHT, camera, hero));
        enemies.add((EnemyRifle) factory.createEnemy("EnemyRifle", refLink, 40 * Tile.TILE_WIDTH, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -9) * Tile.TILE_HEIGHT - (int) camera.getY(), camera, hero));
        enemies.add((EnemyRifle) factory.createEnemy("EnemyRifle", refLink, 80 * Tile.TILE_WIDTH, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -10) * Tile.TILE_HEIGHT - (int) camera.getY(), camera, hero));
        return enemies;
    }

    private float calculateY() {
        return (float) (refLink.GetHeight() / Tile.TILE_HEIGHT - 10) * Tile.TILE_HEIGHT - (int) camera.getY();
    }

    public void setScore(int value)
    {
        score=value;
    }
}