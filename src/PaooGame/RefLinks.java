package PaooGame;

import PaooGame.Input.KeyManager;
import PaooGame.Input.MouseManager;
import PaooGame.Maps.MapLvl1;
import PaooGame.Maps.MapLvlInterm;

import javax.swing.*;

/*! \class public class RefLinks
    \brief Clasa ce retine o serie de referinte ale unor elemente pentru a fi usor accesibile.

    Altfel ar trebui ca functiile respective sa aiba o serie intreaga de parametri si ar ingreuna programarea.
 */
public class RefLinks
{
    private Game game;          /*!< Referinta catre obiectul Game.*/
    private MapLvl1 mapLvl1;            /*!< Referinta catre harta curenta.*/
    private MapLvlInterm mapLvlInterm;            /*!< Referinta catre harta curenta.*/
    private MouseManager mouseManager;
    private String saveName;

    /*! \fn public RefLinks(Game game)
        \brief Constructorul de initializare al clasei.

        \param game Referinta catre obiectul game.
     */
    public RefLinks(Game game)
    {
        this.game = game;
    }

    /*! \fn public KeyManager GetKeyManager()
        \brief Returneaza referinta catre managerul evenimentelor de tastatura.
     */
    public KeyManager GetKeyManager()
    {
        return game.GetKeyManager();
    }

    /*! \fn public KeyManager GetKeyManager()
        \brief Returneaza referinta catre managerul evenimentelor de mouse.
     */

    public MouseManager GetMouseManager() { return game.GetMouseManager(); }

    /*! \fn public int GetWidth()
        \brief Returneaza latimea ferestrei jocului.
     */
    public int GetWidth()
    {
        return game.GetWidth();
    }

    /*! \fn public int GetHeight()
        \brief Returneaza inaltimea ferestrei jocului.
     */
    public int GetHeight()
    {
        return game.GetHeight();
    }

    public JFrame GetWindowFrame() {
        return game.GetWindowFrame();
    }


    /*! \fn public Game GetGame()
        \brief Intoarce referinta catre obiectul Game.
     */
    public Game GetGame()
    {
        return game;
    }

    /*! \fn public void SetGame(Game game)
        \brief Seteaza referinta catre un obiect Game.

        \param game Referinta obiectului Game.
     */
    public void SetGame(Game game)
    {
        this.game = game;
    }

    /*! \fn public Map GetMap()
        \brief Intoarce referinta catre harta curenta.
     */
    public MapLvl1 GetMap()
    {
        return mapLvl1;
    }

    public MapLvlInterm GetMapInterm()
    {
        return mapLvlInterm;
    }

    /*! \fn public void SetMap(Map map)
        \brief Seteaza referinta catre harta curenta.

        \param map Referinta catre harta curenta.
     */
    public void SetMap(MapLvl1 mapLvl1)
    {
        this.mapLvl1 = mapLvl1;
    }

    public void SetMap(MapLvlInterm mapLvl)
    {
        this.mapLvlInterm = mapLvl;
    }

    public void setSaveName(String saveName) {
        this.saveName = saveName;
    }

    public String getSaveName() {
        return saveName;
    }
}
