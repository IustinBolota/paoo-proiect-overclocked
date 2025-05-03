package PaooGame.States;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.Items.Asteroid;
import PaooGame.Items.AsteroidExplosion;
import PaooGame.Items.HeroRocket;
import PaooGame.Items.Projectile;
import PaooGame.RefLinks;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PlayStateLvl2 extends State{
    private HeroRocket heroRocket;
    private Camera camera;
    private List<Projectile> projectiles;
    private List<Asteroid> asteroids;
    private List<AsteroidExplosion> asteroid_explosions;
    private long lastSpawnTime = 0;
    private long spawnCooldown = 1000; // în milisecunde

    public PlayStateLvl2(RefLinks refLink) {
        super(refLink);
        camera = new Camera(0, 0, refLink.GetWidth(), refLink.GetHeight(), 1.5);
        heroRocket = new HeroRocket(refLink, (float) refLink.GetWidth(), (float) refLink.GetHeight() * 1.5f, 80, 80, camera);
        projectiles = new ArrayList<Projectile>();
        asteroids = new ArrayList<Asteroid>();
        asteroid_explosions = new ArrayList<AsteroidExplosion>();
    }

    @Override
    public void Update() throws UnsupportedAudioFileException, LineUnavailableException, IOException {
        System.out.println("PlayStateLvl2 is updating!");
        refLink.GetKeyManager().Update(); // actualizeaza starea tastelor
        heroRocket.Update();
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastSpawnTime >= spawnCooldown) {
            spawnAsteroid();
            lastSpawnTime = currentTime;
        }

        for(int i=0; i<projectiles.size(); i++){
            Projectile projectile = projectiles.get(i);
            for(Asteroid asteroid : asteroids){
                if(asteroid.isAlive() && projectile.getBounds().intersects(asteroid.getBounds())){
                    asteroid.takeHit();
                    projectile.setInactive();
                    break;
                }
            }
            if(!projectile.isActive()){
                projectiles.remove(projectile);
                i--;
            }
        }

        for (Asteroid asteroid : asteroids) {
            asteroid.Update();
            if(!asteroid.isRemoved() && asteroid.hitTarget()){
                heroRocket.takeHit();
                asteroid.setRemoved(true);
            }
        }

        for(Asteroid asteroid: asteroids){
            if(!asteroid.isAlive() && !asteroid.isExploding()){
                asteroid_explosions.add(new AsteroidExplosion(asteroid.GetX(), asteroid.GetY(), camera, Assets.asteroidExplosion));
                asteroid.setExploding(true);
            }
        }

        for(int i=0; i<asteroids.size(); i++){
            Asteroid asteroid = asteroids.get(i);
            if(!asteroid.isAlive() && asteroid.isExploding()){
                asteroids.remove(asteroid);
                break;
            }
        }

        for(int i=0; i<asteroid_explosions.size(); i++){
            asteroid_explosions.get(i).Update();
            if(asteroid_explosions.get(i).isDead()){
                asteroid_explosions.remove(i);
                i--;
            }
        }

        camera.setPosition((int) heroRocket.GetX() - (double) refLink.GetWidth() / 2, (int) heroRocket.GetY() - (double) refLink.GetHeight() / 2, 2 * refLink.GetWidth(), 2 * refLink.GetHeight());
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

        // Desenează racheta
        heroRocket.Draw(g);

        for (Asteroid asteroid : asteroids) {
            asteroid.Draw(g);
        }

        for(AsteroidExplosion explosion : asteroid_explosions){
            explosion.Draw(g);
        }
    }

    public void addProjectile(Projectile projectile) {
        projectiles.add(projectile);
    }

    private void spawnAsteroid() {
        int minX = (int) camera.getX();
        int maxX = (int) (camera.getX() + refLink.GetWidth());

        int randomX = minX + (int)(Math.random() * (maxX - minX));
        int y = (int) camera.getY() - 100; // apare deasupra ferestrei

        Asteroid asteroid = new Asteroid(refLink, randomX, y, 100, 100, camera, heroRocket.GetX(), heroRocket.GetY(), heroRocket);
        asteroids.add(asteroid);
    }

}
