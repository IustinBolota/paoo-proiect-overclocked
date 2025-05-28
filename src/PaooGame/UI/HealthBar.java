package PaooGame.UI;

import PaooGame.Items.Character;

import java.awt.*;
import java.awt.image.BufferedImage;

public class HealthBar {
    private Character character;
    private int x, y;
    private BufferedImage[] heartSprites;

    public HealthBar(Character character, int x, int y, BufferedImage[] heartSprites) {
        this.character = character;
        this.x = x;
        this.y = y;
        this.heartSprites = heartSprites;
    }

    public void Draw(Graphics g) {
        int hitsTaken = character.getHitsTaken();
        int stage = Math.min(hitsTaken, 9); // max 9 (bara complet goala)

        if (stage == 9 && character.getHealth() > 0)
            g.drawImage(heartSprites[8], x, y, 200, 70, null);
        else
            g.drawImage(heartSprites[stage], x, y, 200, 70, null);
    }
}
