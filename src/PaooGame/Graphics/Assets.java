package PaooGame.Graphics;

import java.awt.image.BufferedImage;

/*! \class public class Assets
    \brief Clasa incarca fiecare element grafic necesar jocului.

    Game assets include tot ce este folosit intr-un joc: imagini, sunete, harti etc.
 */
public class Assets
{
    /// Referinte catre elementele grafice (dale) utilizate in joc.
    public static BufferedImage platform;
    public static BufferedImage earth;
    public static BufferedImage rocket_up;
    public static BufferedImage rocket_down;
    public static BufferedImage box;
    public static BufferedImage bg_lv1;
    public static BufferedImage buildings_lv1;
    public static BufferedImage menuBackground;


    /*! \fn public static void Init()
        \brief Functia initializaza referintele catre elementele grafice utilizate.

        Aceasta functie poate fi rescrisa astfel incat elementele grafice incarcate/utilizate
        sa fie parametrizate. Din acest motiv referintele nu sunt finale.
     */
    public static void Init()
    {
            /// Se creaza temporar un obiect SpriteSheet initializat prin intermediul clasei ImageLoader
        SpriteSheet sheet_bg = new SpriteSheet(ImageLoader.LoadImage("/textures/scifi_platformTiles_32x32.png"), 32, 32);

        /// Se obtin subimaginile corespunzatoare elementelor necesare.
        platform = sheet_bg.crop(1,22);
        earth = sheet_bg.crop(30, 6);
        box = sheet_bg.crop(3, 5);

        SpriteSheet sheet_rk = new SpriteSheet(ImageLoader.LoadImage("/textures/LandingCraft.png"), 32, 32);
        rocket_up = sheet_rk.crop(0, 0);
        rocket_down = sheet_rk.crop(0,1);

        bg_lv1 = ImageLoader.LoadImage("/textures/background_lvl1.png");
        buildings_lv1 = ImageLoader.LoadImage("/textures/buildings_lvl1.png");

        menuBackground = ImageLoader.LoadImage("/textures/MainMenu.jpeg");

    }
}
