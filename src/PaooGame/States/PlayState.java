package PaooGame.States;


import PaooGame.Graphics.Assets;
import PaooGame.Graphics.Camera;
import PaooGame.Items.EnemyRifle;
import PaooGame.Items.Explosion;
import PaooGame.Items.Hero;
import PaooGame.Items.RifleShot;
import PaooGame.Maps.MapLvl1;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

/*! \class public class PlayState extends State
    \brief Implementeaza/controleaza jocul.
 */
public class PlayState extends State
{
    private Hero hero;  /*!< Referinta catre obiectul animat erou (controlat de utilizator).*/
    private MapLvl1 mapLvl1;    /*!< Referinta catre harta curenta.*/
    private Camera camera;
    private EnemyRifle[] enemies_r;    /*!< Referinta catre obiectul animat EnemyRifle.*/
    private ArrayList<RifleShot> bullets;
    private ArrayList<Explosion> explosions = new ArrayList<>();

    /*! \fn public PlayState(RefLinks refLink)
        \brief Constructorul de initializare al clasei

        \param refLink O referinta catre un obiect "shortcut", obiect ce contine o serie de referinte utile in program.
     */
    public PlayState(RefLinks refLink) throws IOException {
        ///Apel al constructorului clasei de baza
        super(refLink);
        ///Construieste harta jocului
        mapLvl1 = new MapLvl1(refLink);
        ///Referinta catre harta construita este setata si in obiectul shortcut pentru a fi accesibila si in alte clase ale programului.
        refLink.SetMap(mapLvl1);
        System.out.println("Map width:"+ mapLvl1.getWidth()+"\nMap height:"+ mapLvl1.getHeight());
        ///Construieste eroul
        camera = new Camera(0, 0, refLink.GetWidth(), refLink.GetHeight(), 1.0);
        hero = new Hero(refLink,100, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -10) * Tile.TILE_HEIGHT - (int) camera.getY(), camera);
        enemies_r = new EnemyRifle[4];
        bullets = new ArrayList<>();
        enemies_r[0] = new EnemyRifle(refLink, 300, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -10) * Tile.TILE_HEIGHT - (int) camera.getY(), camera, hero.getX(), hero.getY());
        enemies_r[1] = new EnemyRifle(refLink, 25 * Tile.TILE_WIDTH, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -13) * Tile.TILE_HEIGHT - (int) camera.getY(), camera, hero.getX(), hero.getY());
        enemies_r[2] = new EnemyRifle(refLink, 40 * Tile.TILE_WIDTH, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -9) * Tile.TILE_HEIGHT - (int) camera.getY(), camera, hero.getX(), hero.getY());
        enemies_r[3] = new EnemyRifle(refLink, 80 * Tile.TILE_WIDTH, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -10) * Tile.TILE_HEIGHT - (int) camera.getY(), camera, hero.getX(), hero.getY());
    }

    /*! \fn public void Update()
        \brief Actualizeaza starea curenta a jocului.
     */
    @Override
    public void Update()
    {
        System.out.println("PlayState is updating!");
        refLink.GetKeyManager().Update(); // actualizeaza starea tastelor
        mapLvl1.Update();
        hero.Update();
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
                        //explosions.add(new Explosion(heroTarget.getX(), heroTarget.getY(), camera, Assets.explosionHero));
                        System.out.println("!!!!!!!!!!!!!!!!!!!!!!!GAME OVERRR!!!!!");
                        /// TO DO: SE REIA JOCUL DE LA INCEPUTUL NIVELULUI
                    }
                }
            }
            // daca shooter-ul este eroul
            else if (bullets.get(i).getShooter() instanceof Hero) {
                for (EnemyRifle enemy: enemies_r) {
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

            /*
            for (int j = 0; j < explosions.size(); j++) {
                explosions.get(j).Update();
                if (explosions.get(j).isDead()) {
                    explosions.remove(j);
                    j--;
                }
            }*/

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

        // Update pentru explozii
        for (int i = 0; i < explosions.size(); i++) {
            explosions.get(i).Update();
            if (explosions.get(i).isDead()) {
                explosions.remove(i);
                i--;
            }
        }

        for (int i = 0; i < enemies_r.length; i++) {
            EnemyRifle enemy = enemies_r[i];
            if (!enemy.isAlive() && enemy.isExploding()) {
                // scot inamicul dupa ce a terminat explozia
                removeEnemy(enemy);
                break; // sa nu se strice array-ul in timp ce se itereaza
            }
        }

        camera.setPosition((int)hero.GetX() -100, (int)hero.GetY(), mapLvl1.getWidth(), mapLvl1.getHeight());

    }

    private void removeEnemy(EnemyRifle enemy) {
        for(int i = 0; i < enemies_r.length; i++) {
            if(enemies_r[i] == enemy) {
                // elimina inamicul din array
                EnemyRifle[] newArray = new EnemyRifle[enemies_r.length - 1];
                System.arraycopy(enemies_r, 0, newArray, 0, i);
                System.arraycopy(enemies_r, i+1, newArray, i, enemies_r.length - i - 1);
                enemies_r = newArray;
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
        System.out.println("PlayState is drawing!");
        mapLvl1.MapDraw(g, camera);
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

        if (!hero.isAlive()) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            g.drawString("GAME OVER", refLink.GetWidth()/2 - 120, refLink.GetHeight()/2);
        }

        for (Explosion explosion: explosions) {
            explosion.Draw(g);
        }
    }

    public void addBullet(RifleShot bullet) {
        bullets.add(bullet);
    }
}