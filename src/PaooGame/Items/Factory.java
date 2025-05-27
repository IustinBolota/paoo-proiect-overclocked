package PaooGame.Items;

import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;

public interface Factory {
    Character createEnemy(String type, RefLinks refLink, float x, float y, Camera camera, Character hero);
}
