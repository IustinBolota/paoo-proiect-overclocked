package PaooGame.States;

import PaooGame.Game;
import PaooGame.GameSaveManager;
import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.Items.*;
import PaooGame.RefLinks;
import PaooGame.UI.*;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clasa care reprezintă starea de joc activă pentru nivelul 3.
 * Conține toată logica de gameplay și desenare specifică acestui nivel.
 */
public class PlayStateLvl3 extends State {
    // Camera care urmărește eroul
    private Camera camera;

    // Eroul controlat de jucător
    private WeaponFP hero;

    // Inamicul final din nivelul 3
    private FinalEnemy slayer;

    // Listă de gloanțe active pe ecran
    private ArrayList<Bullet> bullets;

    // Animație de moarte a inamicului
    private FinalEnemyDeath enemyDying;

    // UI pentru Game Over
    private GameOverPopup gameOverPopup;

    // Meniu de pauză
    private PauseMenu pauseMenu;

    // Bare de viață pentru erou și inamic
    private HealthBar healthHero;
    private HealthBar healthEnemy;

    // Timer pentru întârziere după Game Over
    private long gameOverTime = 0;
    private final long GAME_OVER_DELAY = 500; // Delay în milisecunde

    // Damage-ul personalizat în funcție de power-up-uri
    private double damageEnemy = 1;
    private double damageHero = 1;

    // Scorul curent al jucătorului
    private int score = 0;

    // Dialoguri pentru erou și inamic
    private CharacterDialogBox heroDialogBox;
    private CharacterDialogBox enemyDialogBox;
    private CharacterDialogBox heroDialogSpare_Kill;
    private boolean endingReady=false;

    /**
     * Constructorul clasei PlayStateLvl3.
     * Inițializează toți actorii, elementele UI și camera pentru nivelul 3.
     */
    public PlayStateLvl3(RefLinks refLink) {
        super(refLink);
        setPaused(false);
        camera = new Camera(0, 0, refLink.GetWidth(), refLink.GetHeight(), 1);

        hero = new WeaponFP(refLink, (float) refLink.GetWidth() / 2, (float) refLink.GetHeight() / 2, camera);
        GameSaveManager gsm = new GameSaveManager();
        slayer = gsm.loadSlayer(refLink.getSaveName(), 3, refLink, camera, hero);

        if (slayer == null)
            slayer = new FinalEnemy(refLink, (float) refLink.GetWidth() / 2.5f, (float) refLink.GetHeight() / 2.5f, camera, hero);

        hero.setEnemy(slayer);
        bullets = new ArrayList<>();

        gameOverPopup = new GameOverPopup(refLink);
        pauseMenu = new PauseMenu(refLink);

        healthHero = new HealthBar(hero, 30, 20, Assets.healthbar_hero);
        healthEnemy = new HealthBar(slayer, refLink.GetWidth() - 235, 20, Assets.healthbar_enemy);

        // Dialog pentru inamic
        List<String> level3Enemy = List.of(
                "Te-ai descurcat mai bine decât am crezut…Ai supraviețuit paznicilor, ai navigat prin câmpul de asteroizi… chiar ai trecut și labirintul.",
                "Dar aici se termină totul. Nu te întorci de unde-ai venit.",
                "Tu nu ești erou. Ești doar o umbră a trecutului meu.",
                "Dacă ai ști cine ești cu adevărat… poate n-ai mai ridica arma.",
                "Încă mai poți pleca. Lasă trecutul să moară. Trăiește."
        );
        enemyDialogBox = new CharacterDialogBox(level3Enemy, refLink.GetWidth(), refLink.GetHeight(), Assets.slayerIdle, "Arkhon");

        // Dialog pentru erou
        List<String> level3Hero = List.of(
                "Nu am venit aici pentru glorie. Nici pentru răzbunare. Am venit pentru adevăr.",
                "Știu acum cine sunt… și știu ce-ai făcut.",
                "Asta nu e doar confruntarea noastră. E judecata ta. Pregătește-te."
        );
        heroDialogBox = new CharacterDialogBox(level3Hero, refLink.GetWidth(), refLink.GetHeight(), Assets.heroStandingRight, "Kael");

        java.util.List<String> level3Hero_Spare_Kill = List.of(
                "Tot ce mi-ai luat, tot ce-ai distrus… n-o pot schimba.",
                "Dar pot alege ce fel de om sunt.",
                "Asta e moștenirea mea. Nu a ta."
        );

        heroDialogSpare_Kill = new CharacterDialogBox(
                level3Hero_Spare_Kill,
                refLink.GetWidth(), refLink.GetHeight(),
                Assets.heroStandingRight, // imaginea personajului care vorbeste
                "Kael" // numele personajului
        );

        heroDialogSpare_Kill.setActive(false);
    }

    /**
     * Actualizează logica jocului în fiecare frame.
     * Gestionează dialoguri, coliziuni, power-up-uri, damage, scor, pauză și moartea personajelor.
     */
    @Override
    public void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
        if (refLink.GetKeyManager().esc) {
            pauseMenu.togglePause();
            refLink.GetKeyManager().keys[KeyEvent.VK_ESCAPE] = false;
        }
        if (pauseMenu.isPaused()) return;

        if (!isPaused()) {
            if (PlayStateLvlInterm.instance != null && PlayStateLvlInterm.instance.isPowerup1Collected())
                damageEnemy = 1.5;

            if (PlayStateLvlInterm.instance != null && PlayStateLvlInterm.instance.isPowerup2Collected())
                damageHero = 0.75;

            hero.Update();
            if (!hero.isAlive()) setPaused(true);

            slayer.Update();

            for (int i = 0; i < bullets.size(); i++) {
                Bullet bullet = bullets.get(i);
                if (bullet.getShooter() == slayer && bullet.getBounds().intersects(hero.getBounds())) {
                    bullet.setInactive();
                    hero.takeDamage(damageHero);
                    score -= 10;
                    hero.takeHit();
                }
                if (bullet.getShooter() == hero && (bullet.getBounds().intersects(slayer.getBounds()) || bullet.GetY() <= (float) refLink.GetHeight() / 2)) {
                    bullet.setInactive();
                    if(bullet.getBounds().intersects(slayer.getBounds())) {
                        slayer.takeDamage(damageEnemy);
                        score += 10;
                        slayer.takeHit();
                    }
                }
                if (!bullet.isActive()) {
                    bullets.remove(bullet);
                    i--;
                }
            }

            for (Bullet bullet : bullets) bullet.Update();

            if (hero.GetHealth() <= 0) {
                setPaused(true);
                gameOverTime = System.currentTimeMillis();
            }
        }

        if (enemyDying != null)
            enemyDying.Update();


        if (slayer.GetHealth() <= 0 && !slayer.isDying()) {
            enemyDying = new FinalEnemyDeath(slayer.GetX(), slayer.GetY(), camera, Assets.slayerDying, slayer.GetWidth(), slayer.GetHeight());
            slayer.setDying(true);
            heroDialogSpare_Kill.setActive(true);
            score += 40;
            return;
        }

        if (enemyDialogBox != null && enemyDialogBox.isActive()) {
            enemyDialogBox.update();
            if (refLink.GetKeyManager().space) {
                enemyDialogBox.skipOrNext();
                refLink.GetKeyManager().keys[KeyEvent.VK_SPACE] = false;
            }
            return;
        } else {
            setPaused(false);
        }

        if (heroDialogBox != null && heroDialogBox.isActive()) {
            heroDialogBox.update();
            if (refLink.GetKeyManager().space) {
                heroDialogBox.skipOrNext();
                refLink.GetKeyManager().keys[KeyEvent.VK_SPACE] = false;
            }
            return;
        } else {
            setPaused(false);
        }

        if (heroDialogSpare_Kill != null && heroDialogSpare_Kill.isActive()) {
            heroDialogSpare_Kill.update();
            endingReady=true;
            if (refLink.GetKeyManager().space) {
                heroDialogSpare_Kill.skipOrNext();
                refLink.GetKeyManager().keys[KeyEvent.VK_SPACE] = false;
            }
            if(heroDialogSpare_Kill.isFinished()){
                heroDialogSpare_Kill.setActive(false);
                GameSaveManager gsm=new GameSaveManager();
                gsm.saveGame(refLink.getSaveName(), 3, hero.GetX(), hero.GetY(), hero.getHitsTaken(), score);
                State.SetState(new MenuState(refLink));
            }
            return; // nu continua cu gameplay-ul pana cand dialogul nu s-a terminat
        }
    }

    /**
     * Desenează toate elementele vizuale ale jocului pe ecran.
     * Include: fundalul, personaje, dialoguri, gloanțe, meniuri și scorul.
     */
    @Override
    public void Draw(Graphics g) {
        g.clearRect(0, 0, refLink.GetWidth(), refLink.GetHeight());
        g.drawImage(Assets.dungeon, -(int) camera.getX(), -(int) camera.getY(), refLink.GetWidth(), refLink.GetHeight(), null);

        if (slayer.isAlive()) slayer.Draw(g);
        if (enemyDying != null) enemyDying.Draw(g);
        if (hero.isAlive()) hero.Draw(g);

        if (enemyDialogBox != null && enemyDialogBox.isActive()) {
            enemyDialogBox.draw(g);
            setPaused(true);
            return;
        }
        setPaused(false);
        enemyDialogBox = null;

        if (heroDialogBox != null && heroDialogBox.isActive()) {
            heroDialogBox.draw(g);
            setPaused(true);
            return;
        }
        setPaused(false);
        heroDialogBox = null;

        for (Bullet bullet : bullets) bullet.Draw(g);

        if ((!hero.isAlive() && isPaused()) || (!slayer.isAlive() && isPaused())) {
            gameOverPopup.setActive(true);
            gameOverPopup.Draw(g);
        }

        pauseMenu.Draw(g);

        healthEnemy.Draw(g);
        healthHero.Draw(g);

        if (endingReady && heroDialogSpare_Kill != null && heroDialogSpare_Kill.isActive()) {
            heroDialogSpare_Kill.draw(g);
            setPaused(true);
            return;
        }

        // Power-up-uri afisate sus pe ecran
        int powerupWidth = 70;
        int yPos = 22;

        if (PlayStateLvlInterm.instance != null && PlayStateLvlInterm.instance.isPowerup1Collected())
            g.drawImage(Assets.potions[0], (refLink.GetWidth() / 2) - powerupWidth - 10, yPos, powerupWidth, powerupWidth, null);

        if (PlayStateLvlInterm.instance != null && PlayStateLvlInterm.instance.isPowerup2Collected())
            g.drawImage(Assets.potions[1], (refLink.GetWidth() / 2) + 10, yPos, powerupWidth, powerupWidth, null);

        if (!hero.isAlive() && isPaused() && System.currentTimeMillis() - gameOverTime >= GAME_OVER_DELAY) {
            gameOverPopup.setActive(true);
            gameOverPopup.Draw(g);
        }

        // Afișează scorul centrat sus
        String scoreText = "Score: " + score;
        Font font = new Font("Arial", Font.BOLD, 24);
        g.setFont(font);
        g.setColor(Color.WHITE);
        int x = (refLink.GetWidth() - g.getFontMetrics(font).stringWidth(scoreText)) / 2;
        g.drawString(scoreText, x, 30);
    }

    /**
     * Adaugă un glonț nou în lista de gloanțe active.
     *
     * @param bullet Glonțul de adăugat.
     */
    public void addBullet(Bullet bullet) {
        bullets.add(bullet);
    }

    /**
     * Gestionează acțiunile utilizatorului la click de mouse.
     * Permite interacțiunea cu meniul Game Over și meniul de pauză.
     */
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
            case SAVE:
                String saveName = refLink.getSaveName();
                if (saveName != null && !saveName.trim().isEmpty()) {
                    GameSaveManager gsm = new GameSaveManager();
                    gsm.saveGame(saveName, 3, hero.GetX(), hero.GetY(), hero.getHitsTaken(), score);
                    gsm.saveSlayer(saveName, 3, slayer);
                    JOptionPane.showMessageDialog(null, "Joc salvat cu succes!", "Salvare", JOptionPane.INFORMATION_MESSAGE);
                }
                break;
        }
    }

    /**
     * Încarcă poziția și starea de viață a eroului dintr-un fișier de salvare.
     */
    public void loadHeroState(float heroX, float heroY, int hits) {
        hero.SetPosition(heroX, heroY);
        hero.setHitsTaken(hits);
    }

    /**
     * Setează scorul curent pentru nivelul 3.
     */
    public void setScore(int value) {
        score = value;
    }
}
