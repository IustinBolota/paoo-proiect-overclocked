package PaooGame.Graphics;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.Buffer;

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
    public static BufferedImage heroStandingRight;
    public static BufferedImage heroStandingLeft;
    public static BufferedImage[] heroWalkRight;
    public static BufferedImage[] heroWalkLeft;
    public static BufferedImage[] heroJumpLeft;
    public static BufferedImage[] heroJumpRight;
    public static BufferedImage enemyStandingRight;
    public static BufferedImage enemyStandingLeft;
    public static BufferedImage[] enemyWalkRight;
    public static BufferedImage[] enemyWalkLeft;
    public static BufferedImage rifleShot;
    public static BufferedImage[] explosionHero;
    public static BufferedImage[] explosionEnemy;
    public static BufferedImage popup;
    public static BufferedImage buttonPopup;
    public static BufferedImage[] hearts;
    public static BufferedImage heroRocket;
    public static BufferedImage bg_lvl2;
    public static BufferedImage[] projectiles_up;
    public static BufferedImage asteroid;
    public static BufferedImage[] asteroidExplosion;
    public static BufferedImage[] damagedRocket;
    public static BufferedImage enemyRocket;
    public static BufferedImage[] enemyRocketDestruction;
    public static BufferedImage[] heroRocketExplosion;
    public static BufferedImage pausedMenu;
    public static BufferedImage weaponIdle;
    public static BufferedImage[] weaponFire;
    public static BufferedImage[] weaponWalk;
    public static BufferedImage slayerIdle;
    public static BufferedImage[] slayerWalk;
    public static BufferedImage[] slayerAttack;
    public static BufferedImage[] slayerDying;
    public static BufferedImage bg_lvl3;
    public static BufferedImage heroTop;
    public static BufferedImage wall;
    public static BufferedImage bulletUp;
    public static BufferedImage bulletDown;
    public static BufferedImage[] heroTopWalk;
    public static BufferedImage door;
    public static BufferedImage[] potions;
    public static BufferedImage[] healthbar_hero;
    public static BufferedImage[] healthbar_enemy;
    public static BufferedImage dungeon;
    public static BufferedImage radio;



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
        bg_lvl3 = ImageLoader.LoadImage("/textures/bg_lvl3.png");

        menuBackground = ImageLoader.LoadImage("/textures/MainMenu.jpeg");

        heroWalkRight = new BufferedImage[8];
        heroWalkLeft = new BufferedImage[8];

        heroStandingLeft = ImageLoader.LoadImage("/textures/hero/standing_left.png");
        heroStandingRight = ImageLoader.LoadImage("/textures/hero/standing_right.png");
        for (int i = 0; i < 8; i++)
            heroWalkRight[i] = ImageLoader.LoadImage("/textures/hero/walk_right_" + i + ".png");
        for (int i = 0; i < 8; i++)
            heroWalkLeft[i] = ImageLoader.LoadImage("/textures/hero/walk_left_" + i + ".png");

        heroJumpLeft = new BufferedImage[2];
        heroJumpRight = new BufferedImage[2];
        for(int i = 0; i < 2; i++)
            heroJumpLeft[i] = ImageLoader.LoadImage("/textures/hero/jump_left_" + i + ".png");
        for(int i = 0; i < 2; i++)
            heroJumpRight[i] = ImageLoader.LoadImage("/textures/hero/jump_right_" + i + ".png");


        enemyWalkRight = new BufferedImage[4];
        enemyWalkLeft = new BufferedImage[4];

        enemyStandingLeft = ImageLoader.LoadImage("/textures/Enemies/hero_idle_rifle__0_left.png");
        enemyStandingRight = ImageLoader.LoadImage("/textures/Enemies/hero_idle_rifle__0_right.png");
        for (int i = 0; i < 4; i++)
            enemyWalkRight[i] = ImageLoader.LoadImage("/textures/Enemies/hero_walk_rifle__" + i + "_right.png");
        for (int i = 0; i < 4; i++)
            enemyWalkLeft[i] = ImageLoader.LoadImage("/textures/Enemies/hero_walk_rifle__" + i + "_left.png");

        rifleShot = ImageLoader.LoadImage("/textures/Enemies/rifle_shot.png");

        SpriteSheet sheet_explosion_hero = new SpriteSheet(ImageLoader.LoadImage("/textures/hero/explosion.png"), 512, 512);
        explosionHero = new BufferedImage[64];
        for (int i = 0; i < 8; i++)
            for (int j = 0; j < 8; j++)
                explosionHero[i * 8 + j] = sheet_explosion_hero.crop(j, i);

        SpriteSheet sheet_explosion_enemy = new SpriteSheet(ImageLoader.LoadImage("/textures/Enemies/explosion.png"), 512, 512);
        explosionEnemy = new BufferedImage[64];
        for (int i = 0; i < 8; i++)
            for (int j = 0; j < 8; j++)
                explosionEnemy[i * 8 + j] = sheet_explosion_enemy.crop(j, i);

        popup = ImageLoader.LoadImage("/textures/popup.png");
        buttonPopup = ImageLoader.LoadImage("/textures/popup_button.png");

        hearts = new BufferedImage[4];
        SpriteSheet sheet_hearts = new SpriteSheet(ImageLoader.LoadImage("/textures/hero/hearts.png"), 17, 17);
        hearts[0] = sheet_hearts.crop(0, 0);
        hearts[1] = sheet_hearts.crop(1, 0);
        hearts[2] = sheet_hearts.crop(3, 0);
        hearts[3] = sheet_hearts.crop(4, 0);

        heroRocket = ImageLoader.LoadImage("/textures/HeroRocket/Main Ship - Base - Full health.png");
        bg_lvl2 = ImageLoader.LoadImage("/textures/background_lvl2.png");

        projectiles_up = new BufferedImage[3];
        SpriteSheet sheet_projectiles_up = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroRocket/Main ship weapon - Projectile - Rocket_up.png"), 32, 32);
        projectiles_up[0] = sheet_projectiles_up.crop(0,0);
        projectiles_up[1] = sheet_projectiles_up.crop(1,0);
        projectiles_up[2] = sheet_projectiles_up.crop(2,0);

        asteroid = ImageLoader.LoadImage("/textures/Asteroid 01 - Base.png");

        asteroidExplosion = new BufferedImage[7];
        SpriteSheet ast_explosion_sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/Asteroid 01 - Explode.png"), 96, 96);
        for(int i=0; i<7; i++){
            asteroidExplosion[i] = ast_explosion_sheet.crop(i,0);
        }

        damagedRocket = new BufferedImage[3];
        damagedRocket[0] = ImageLoader.LoadImage("/textures/HeroRocket/Main Ship - Base - Slight damage.png");
        damagedRocket[1] = ImageLoader.LoadImage("/textures/HeroRocket/Main Ship - Base - Damaged.png");
        damagedRocket[2] = ImageLoader.LoadImage("/textures/HeroRocket/Main Ship - Base - Very damaged.png");

        enemyRocket = ImageLoader.LoadImage("/textures/EnemyRocket/Nairan - Fighter - Base.png");

        enemyRocketDestruction = new BufferedImage[16];
        SpriteSheet destruction_sheet = new SpriteSheet(ImageLoader.LoadImage("/textures/EnemyRocket/Nairan - Fighter -  Destruction.png"), 64, 64);
        for(int i=0; i<16; i++){
            enemyRocketDestruction[i] = destruction_sheet.crop(i, 0);
        }

        SpriteSheet rocket_explosion = new SpriteSheet(ImageLoader.LoadImage("/textures/HeroRocket/hero_explosion.png"), 64, 64);
        heroRocketExplosion = new BufferedImage[5];
        for(int i=0; i<5; i++){
            heroRocketExplosion[i] = rocket_explosion.crop(i+3, 0);
        }

        weaponIdle = ImageLoader.LoadImage("/textures/Weapon/idle.png");

        weaponFire = new BufferedImage[8];
        for(int i=0; i<8; i++){
            int img = i+1;
            weaponFire[i] = ImageLoader.LoadImage("/textures/Weapon/Fire/"+img+".png");
        }

        weaponWalk = new BufferedImage[30];
        for(int i=0; i<30; i++){
            int img = i+1;
            weaponWalk[i] = ImageLoader.LoadImage("/textures/Weapon/Walk/"+img+".png");
        }

        slayerIdle = ImageLoader.LoadImage("/textures/FinalEnemy/SlayerIdle.png");

        slayerWalk = new BufferedImage[4];
        for(int i=0; i<4; i++){
            int img = i+1;
            slayerWalk[i] = ImageLoader.LoadImage("/textures/FinalEnemy/SlayerWalk"+img+".png");
        }

        slayerAttack = new BufferedImage[2];
        for(int i=0; i<2; i++){
            int img = i+1;
            slayerAttack[i] = ImageLoader.LoadImage("/textures/FinalEnemy/SlayerAttack"+img+".png");
        }

        heroTop = ImageLoader.LoadImage("/textures/HeroTopDown/hero.png");
        wall = ImageLoader.LoadImage("/textures/wall.png");

        bulletUp = ImageLoader.LoadImage("/textures/Weapon/bullet_1.png");
        bulletDown = ImageLoader.LoadImage("/textures/Weapon/bullet_3.png");

        heroTopWalk = new BufferedImage[8];
        for (int i = 0; i < 8; i++)
            heroTopWalk[i] = ImageLoader.LoadImage("/textures/HeroTopDown/hero_walk_" + i + ".png");

        door = ImageLoader.LoadImage("/textures/enemy_door.png");

        slayerDying = new BufferedImage[4];
        for(int i=0; i<4; i++) {
            int img=i+1;
            slayerDying[i] = ImageLoader.LoadImage("/textures/FinalEnemy/SlayerDeath" + img + ".png");
        }
        SpriteSheet potions_bg = new SpriteSheet(ImageLoader.LoadImage("/textures/potions.png"), 16, 16);
        potions = new BufferedImage[2];
        potions[0] = potions_bg.crop(1,1); // pt damage luat mai putin
        potions[1] = potions_bg.crop(2, 0); // pt damage mai mare de catre inamic

        SpriteSheet sheet_healthbars = new SpriteSheet(ImageLoader.LoadImage("/textures/healthbars.png"), 16, 48);
        healthbar_hero = new BufferedImage[10];
        healthbar_enemy = new BufferedImage[10];
        for (int i = 0; i < 10; i++) {
            healthbar_hero[i] = sheet_healthbars.crop(0, i);
            healthbar_enemy[i] = sheet_healthbars.crop(1, i);
        }

        dungeon = ImageLoader.LoadImage("/textures/dungeon_2.png");

        radio = ImageLoader.LoadImage("/textures/radio.png");
    }
}
