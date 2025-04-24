package PaooGame.States;


import PaooGame.Graphics.Camera;
import PaooGame.Items.EnemyRifle;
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
        for(int i=0; i<4; i++) {
            enemies_r[i].Update();
            enemies_r[i].updateHeroPosition(hero.getX(), hero.getY());
            if (enemies_r[i].isShooting() && enemies_r[i].canShootNow()) {
                bullets.add(new RifleShot(refLink,
                        enemies_r[i].getY() + (float) Tile.TILE_HEIGHT / 2,
                        24, 24,
                        camera,
                        enemies_r[i], hero));
            }
        }
        for (int i = 0; i < bullets.size(); i++) {
            if(bullets.get(i).hitTarget()){
                bullets.get(i).setInactive();
            }
            bullets.get(i).Update();
            if (bullets.get(i).isOutOfBounds() || !bullets.get(i).isActive()) {
                bullets.remove(i);
                i--;
            }
        }
        camera.setPosition((int)hero.GetX() -100, (int)hero.GetY(), mapLvl1.getWidth(), mapLvl1.getHeight());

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
        hero.Draw(g);

        for(int i=0; i<4; i++) {
            enemies_r[i].Draw(g);
        }
        for (int i = 0; i < bullets.size(); i++) {
            bullets.get(i).Draw(g);
        }
    }
}