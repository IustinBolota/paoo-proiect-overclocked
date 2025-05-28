package PaooGame.States;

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
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class PlayStateLvl2 extends State{
    private HeroRocket heroRocket;
    private Camera camera;
    private List<Projectile> projectiles;
    private List<Asteroid> asteroids;
    private List<Explosion> asteroid_explosions;
    private List<EnemyRocket> enemies;
    private List<Explosion> enemies_destructions;
    private Explosion heroExplosion;
    private long lastSpawnTimeAsteroids = 0;
    private long spawnCooldownAsteroids = 1000; // în milisecunde
    private long lastSpawnTimeEnemies = 0;
    private long spawnCooldownEnemies = 2000; // în milisecunde
    private long gameTime = 120000;
    private long startTime;

    private HealthHeart healthBar;
    private DialogBox dialogBox;
    private CharacterDialogBox characterDialogBox;
    private CharacterDialogBox radioDialogBox;

    private GameOverPopup gameOverPopup;
    private PauseMenu pauseMenu;

    private long gameOverTime = 0;
    private final long GAME_OVER_DELAY = 500; // delay in milisecunde (1000ms = 1 sec)
    private int score=0;

    public PlayStateLvl2(RefLinks refLink) {
        super(refLink);
        setPaused(false);
        camera = new Camera(0, 0, refLink.GetWidth(), refLink.GetHeight(), 1.5);
        heroRocket = new HeroRocket(refLink, (float) refLink.GetWidth(), (float) refLink.GetHeight() * 1.5f, 80, 80, camera);
        projectiles = new ArrayList<Projectile>();
        asteroids = new ArrayList<Asteroid>();
        asteroid_explosions = new ArrayList<Explosion>();
        enemies = new ArrayList<EnemyRocket>();

        GameSaveManager gsm = new GameSaveManager();
        ArrayList<EnemyRocket> loadedEnemies = gsm.loadRockets(refLink.getSaveName(), 2, refLink, camera, heroRocket);
        enemies.addAll(loadedEnemies);
        ArrayList<Asteroid> loadedAsteroids = gsm.loadAsterois(refLink.getSaveName(), 2, refLink, camera, heroRocket);
        asteroids.addAll(loadedAsteroids);
        
        healthBar = new HealthHeart(heroRocket, 5);
        enemies_destructions = new ArrayList<Explosion>();
        gameOverPopup = new GameOverPopup(refLink);
        pauseMenu = new PauseMenu(refLink);
        startTime = System.currentTimeMillis();

        java.util.List<String> level2IntroCharacter = List.of(
                "Pfiu...am ajuns la navă. Am scăpat, cel puțin pentru moment...",
                "Dar de aici începe partea grea. Trebuie să găsesc drumul spre cel care a orchestrat tot haosul ăsta.",
                "Prea multe semne, prea multe victime... și prea puține răspunsuri.",
                "Dacă informațiile pe care le-am interceptat sunt corecte, centrul comenzii e undeva dincolo de câmpul ăsta de patrulare.",
                "Navigația automată e inutilă... trebuie s-o fac pe cont propriu. Asta nu e doar o misiune. E personal."
        );

        characterDialogBox = new CharacterDialogBox(
                level2IntroCharacter,
                refLink.GetWidth(), refLink.GetHeight(),
                Assets.heroStandingRight, // imaginea personajului care vorbeste
                "Kael" // numele personajului
        );

        java.util.List<String> level2radio = List.of(
                "Atenție, toate unitățile din vectorul 7-Gamma. Ținta a decolat. Repet: Ținta a decolat.",
                "Nu lăsați nava să părăsească sectorul. Ordinul suprem este eliminarea.",
                "Nu ezitați. Nicio captură, nicio negociere. Dacă trece de zona 3, suntem expuși."
        );

        radioDialogBox = new CharacterDialogBox(
                level2radio,
                refLink.GetWidth(), refLink.GetHeight(),
                Assets.radio, // imaginea personajului care vorbeste
                "Radio" // numele personajului
        );

        java.util.List<String> level2Text = List.of(
                "În acest nivel poți să te deplasezi cu WASD și poți împușca în față cu K.",
                "Apasă SPACE pentru a continua..."
        );
        dialogBox = new DialogBox(level2Text, refLink.GetWidth(), refLink.GetHeight());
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
            System.out.println("PlayStateLvl2 is updating!");
            refLink.GetKeyManager().Update(); // actualizeaza starea tastelor
            heroRocket.Update();
            long currentTime = System.currentTimeMillis();
            if(currentTime - startTime >= gameTime){
                PlayStateLvlInterm new_lvl=new PlayStateLvlInterm(refLink);
                new_lvl.setScore(score);
                State.SetState(new_lvl);
                return;
            }
            if (currentTime - lastSpawnTimeAsteroids >= spawnCooldownAsteroids) {
                spawnAsteroid();
                lastSpawnTimeAsteroids = currentTime;
            }


            if (currentTime - lastSpawnTimeEnemies >= spawnCooldownEnemies) {
                spawnEnemies();
                lastSpawnTimeEnemies = currentTime;
            }

            for (int i = 0; i < projectiles.size(); i++) {
                Projectile projectile = projectiles.get(i);
                for (Asteroid asteroid : asteroids) {
                    if (asteroid.isAlive() && projectile.getBounds().intersects(asteroid.getBounds())) {
                        asteroid.takeHit();
                        if(projectile.getShooter() == heroRocket)
                            score+=10;
                        projectile.setInactive();
                        break;
                    }
                }
                if (projectile.getShooter() != heroRocket && projectile.getBounds().intersects(heroRocket.getBounds())) {
                    heroRocket.takeHit();
                    score-=5;
                    projectile.setInactive();
                }
                for (EnemyRocket enemyRocket : enemies) {
                    if (enemyRocket.isAlive() && projectile.getShooter() != enemyRocket && projectile.getBounds().intersects(enemyRocket.getBounds())) {
                        enemyRocket.takeHit();
                        projectile.setInactive();
                        break;
                    }
                }
                if (!projectile.isActive()) {
                    projectiles.remove(projectile);
                    i--;
                }
            }

            for (Asteroid asteroid : asteroids) {
                asteroid.Update();
                if (!asteroid.isRemoved() && asteroid.hitTarget()) {
                    heroRocket.takeHit();
                    asteroid.setRemoved(true);
                }
            }

            for (Asteroid asteroid : asteroids) {
                if (asteroid.isAlive() && heroRocket.getBounds().intersects(asteroid.getBounds())) {
                    asteroid.setAlive(false);
                    asteroid.setRemoved(true);
                    score+=10;
                }
            }

            for (Asteroid asteroid : asteroids) {
                if (!asteroid.isAlive() && !asteroid.isExploding()) {
                    asteroid_explosions.add(new Explosion(asteroid.GetX(), asteroid.GetY(), camera, Assets.asteroidExplosion));
                    asteroid.setExploding(true);
                }
            }

            for (EnemyRocket enemy : enemies) {
                if (!enemy.isAlive() && !enemy.isExploding()) {
                    enemies_destructions.add(new Explosion(enemy.GetX(), enemy.GetY(), camera, Assets.enemyRocketDestruction));
                    enemy.setExploding(true);
                }
            }

            for (int i = 0; i < enemies.size(); i++) {
                EnemyRocket enemy = enemies.get(i);
                if (!enemy.isAlive() && enemy.isExploding()) {
                    score+=20;
                    enemies.remove(enemy);
                    break;
                }
            }

            for (int i = 0; i < asteroids.size(); i++) {
                Asteroid asteroid = asteroids.get(i);
                if (!asteroid.isAlive() && asteroid.isExploding()) {
                    asteroids.remove(asteroid);
                    break;
                }
            }

            for (int i = 0; i < enemies_destructions.size(); i++) {
                enemies_destructions.get(i).Update();
                if (enemies_destructions.get(i).isDead()) {
                    enemies_destructions.remove(i);
                    i--;
                }
            }

            for (EnemyRocket enemy : enemies) {
                enemy.Update();
                enemy.detectTarget();
            }

            if (!heroRocket.isAlive() && !heroRocket.isExploding()) {
                heroExplosion = new Explosion(heroRocket.GetX(), heroRocket.GetY(), camera, Assets.heroRocketExplosion);
                heroRocket.setExploding(true);
                setPaused(true);
                gameOverTime = System.currentTimeMillis();
            }

            if (heroRocket.isExploding()) {
                heroExplosion.Update();
            }

            if (!heroRocket.isAlive() && !heroRocket.isRemoved() && heroRocket.isExploding()) {
                heroRocket.setRemoved(true);
            }

            for (EnemyRocket enemy : enemies) {
                if (enemy.isAlive() && heroRocket.getBounds().intersects(enemy.getBounds())) {
                    heroRocket.takeHit();
                    enemy.setAlive(false);
                }
            }

            camera.setPosition((int) heroRocket.GetX() - (double) refLink.GetWidth() / 2, (int) heroRocket.GetY() - (double) refLink.GetHeight() / 2, 2 * refLink.GetWidth(), 2 * refLink.GetHeight());
        }
        if (heroRocket.isExploding()) {
            heroExplosion.Update();
        }
        // Update pentru explozii, se face si dupa ce jocul a intrat in modul de pauza
        for (int i = 0; i < asteroid_explosions.size(); i++) {
            asteroid_explosions.get(i).Update();
            if (asteroid_explosions.get(i).isDead()) {
                asteroid_explosions.remove(i);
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

        if (radioDialogBox != null && radioDialogBox.isActive()) {
            radioDialogBox.update();

            if (refLink.GetKeyManager().space) {
                radioDialogBox.skipOrNext();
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
        g.clearRect(0, 0, refLink.GetWidth(), refLink.GetHeight()); // Curăță ecranul
        System.out.println("PlayStateLvl2 is drawing!");

        // Desenează fundalul cu mișcare inversă față de camera
        g.drawImage(Assets.bg_lvl2,
                (int) -camera.getX(),  // Mișcarea fundalului inversă față de camera
                (int) -camera.getY(),  // Mișcarea fundalului inversă față de camera
                refLink.GetWidth() * 2,
                refLink.GetHeight() * 3,
                null);

        if(heroRocket.isAlive()) {
            // Desenează racheta
            heroRocket.Draw(g);
        }

        if(heroRocket.isExploding()){
            heroExplosion.Draw(g);
        }

        // Deseneaza healthbar-ul
        healthBar.Draw(g);

        for (Asteroid asteroid : asteroids) {
            asteroid.Draw(g);
        }

        for(Explosion explosion : asteroid_explosions){
            explosion.Draw(g);
        }

        for(EnemyRocket enemy : enemies){
            enemy.Draw(g);
        }

        for(Explosion destruction : enemies_destructions){
            destruction.Draw(g);
        }

        if (!heroRocket.isAlive() && isPaused() && System.currentTimeMillis() - gameOverTime >= GAME_OVER_DELAY) {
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
        characterDialogBox = null;

        if (radioDialogBox != null && radioDialogBox.isActive()) {
            radioDialogBox.draw(g);
            setPaused(true);
            return; // opreste desenarea gameplay-ului cat timp e activ dialogul
        }
        radioDialogBox = null;

        if (dialogBox != null && dialogBox.isActive()) {
            dialogBox.draw(g);
            setPaused(true);
            return; // opreste desenarea gameplay-ului cat timp e activ dialogul
        }
        setPaused(false);
        dialogBox = null;
    }

    public void addProjectile(Projectile projectile) {
        projectiles.add(projectile);
    }

    private void spawnAsteroid() {
        int minX = (int) camera.getX();
        int maxX = (int) (camera.getX() + refLink.GetWidth());

        int randomX = minX + (int)(Math.random() * (maxX - minX));
        int y = (int) camera.getY() - 100; // apare deasupra ferestrei
        Factory factory = new EnemyFactory();
        Asteroid asteroid = (Asteroid) factory.createEnemy("Asteroid" ,refLink, randomX, y, camera, heroRocket);
        asteroids.add(asteroid);
    }

    private void spawnEnemies() {
        int minX = (int) camera.getX();
        int maxX = (int) (camera.getX() + refLink.GetWidth());

        int randomX = minX + (int)(Math.random() * (maxX - minX));
        int y = (int) camera.getY() + refLink.GetHeight() + 100; // apare deasupra ferestrei

        Factory factory = new EnemyFactory();
        EnemyRocket enemy = (EnemyRocket) factory.createEnemy("EnemyRocket", refLink, randomX, y,camera, heroRocket);
        enemies.add(enemy);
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
                    State.SetState(new PlayStateLvl2(refLink));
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
                State.SetState(new PlayStateLvl2(refLink));
                break;
            case SAVE :String saveName = refLink.getSaveName();
                if (saveName != null && !saveName.trim().isEmpty()) {
                    GameSaveManager gsm = new GameSaveManager();
                    gsm.saveGame(saveName, 2, heroRocket.GetX(), heroRocket.GetY(), heroRocket.getHitsTaken(), score);

                    ArrayList<EnemyRocket> aliveRockets = new ArrayList<>();
                    for (EnemyRocket enemy : enemies) {
                        if (enemy.isAlive() && !enemy.isExploding()) {
                            aliveRockets.add(enemy);
                        }
                    }
                    gsm.saveRockets(saveName, 2, aliveRockets);

                    ArrayList<Asteroid> aliveAsteroids = new ArrayList<>();
                    for (Asteroid enemy : asteroids) {
                        if (enemy.isAlive() && !enemy.isExploding()) {
                            aliveAsteroids.add(enemy);
                        }
                    }
                    gsm.saveAsteroids(saveName, 2, aliveAsteroids);

                    JOptionPane.showMessageDialog(null, "Joc salvat cu succes!", "Salvare", JOptionPane.INFORMATION_MESSAGE);
                }
                break;
        }
    }

    public void loadHeroState(float heroX, float heroY, int hits) {
        heroRocket.SetPosition(heroX, heroY);
        heroRocket.setHitsTaken(hits);
    }

    public void setScore(int value)
    {
        score=value;
    }
}
