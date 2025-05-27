package PaooGame.Items;

import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;

public class EnemyFactory implements Factory{
    @Override
    public Character createEnemy(String type, RefLinks refLink, float x, float y, Camera camera, Character hero) {
        switch (type) {
            case "EnemyRifle":
                return new EnemyRifle(refLink, x, y, camera, hero.GetX(), hero.GetY());
            case "EnemyRocket":
                return new EnemyRocket(refLink, x, y, 80, 80, camera, hero);
            case "Asteroid":
                return new Asteroid(refLink, x, y, 100, 100, camera, hero.GetX(), hero.GetY(), hero);
            default:
                throw new IllegalArgumentException("Unknown enemy type: " + type);
        }
    }
}