package PaooGame.UI;

import PaooGame.Graphics.Assets;
import PaooGame.Items.Character;
import PaooGame.Items.Hero;

import java.awt.*;

public class HealthHeart {
    private Hero hero;
    private Character character;
    private int heartsCount; // numarul de inimi
    private int hitsPerHeart = 3; // cate hituri distrug o inima

    private int x = 20, y = 20; // pozitia pe ecran
    private int heartWidth = 32, heartHeight = 32;

    public HealthHeart(Character character, int heartsCount) {
        this.character = character;
        this.heartsCount = heartsCount;
    }

    public void Draw(Graphics g) {
        int hitsTaken = character.getHitsTaken();
        for (int i = 0; i < heartsCount; i++) {
            int heartX = x + i * (heartWidth + 5);

            int hitsForThisHeart = hitsTaken - i * hitsPerHeart;

            int heartStage;
            if (hitsForThisHeart <= 0) {
                heartStage = 0; // inima plina
            } else if (hitsForThisHeart == 1) {
                heartStage = 1; // inima semi-plina
            } else if (hitsForThisHeart == 2) {
                heartStage = 2; // inima semi-goala
            } else {
                heartStage = 3; // inima goala
            }

            g.drawImage(Assets.hearts[heartStage], heartX, y, heartWidth, heartHeight, null);
        }
    }
}
