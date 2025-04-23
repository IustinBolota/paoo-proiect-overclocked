package PaooGame.States;


import PaooGame.Graphics.Camera;
import PaooGame.Items.Enemy;
import PaooGame.Items.Hero;
import PaooGame.Maps.Map;
import PaooGame.RefLinks;
import PaooGame.Tiles.Tile;

import java.awt.*;
import java.io.IOException;

/*! \class public class PlayState extends State
    \brief Implementeaza/controleaza jocul.
 */
public class PlayState extends State
{
    private Hero hero;  /*!< Referinta catre obiectul animat erou (controlat de utilizator).*/
    private Map map;    /*!< Referinta catre harta curenta.*/
    private Camera camera;
    private Enemy[] enemies;    /*!< Referinta catre obiectul animat enemy.*/

    /*! \fn public PlayState(RefLinks refLink)
        \brief Constructorul de initializare al clasei

        \param refLink O referinta catre un obiect "shortcut", obiect ce contine o serie de referinte utile in program.
     */
    public PlayState(RefLinks refLink) throws IOException {
        ///Apel al constructorului clasei de baza
        super(refLink);
        ///Construieste harta jocului
        map = new Map(refLink);
        ///Referinta catre harta construita este setata si in obiectul shortcut pentru a fi accesibila si in alte clase ale programului.
        refLink.SetMap(map);
        System.out.println("Map width:"+map.getWidth()+"\nMap height:"+map.getHeight());
        ///Construieste eroul
        camera = new Camera(0, 0, refLink.GetWidth(), refLink.GetHeight(), 1.0);
        hero = new Hero(refLink,100, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -10) * Tile.TILE_HEIGHT - (int) camera.getY(), camera);
        enemies = new Enemy[3];
        enemies[0] = new Enemy(refLink, 300, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -10) * Tile.TILE_HEIGHT - (int) camera.getY(), camera);
        enemies[1] = new Enemy(refLink, 25 * Tile.TILE_WIDTH, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -13) * Tile.TILE_HEIGHT - (int) camera.getY(), camera);
        enemies[2] = new Enemy(refLink, 40 * Tile.TILE_WIDTH, (float) (refLink.GetHeight() / Tile.TILE_HEIGHT -9) * Tile.TILE_HEIGHT - (int) camera.getY(), camera);
    }

    /*! \fn public void Update()
        \brief Actualizeaza starea curenta a jocului.
     */
    @Override
    public void Update()
    {
        System.out.println("PlayState is updating!");
        refLink.GetKeyManager().Update(); // actualizeaza starea tastelor
        map.Update();
        hero.Update();
        for(int i=0; i<3; i++) {
            enemies[i].Update();
        }
        camera.setPosition((int)hero.GetX() -100, (int)hero.GetY(), map.getWidth(), map.getHeight());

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
        map.MapDraw(g, camera);
        hero.Draw(g);

        for(int i=0; i<3; i++) {
            enemies[i].Draw(g);
        }
    }
}