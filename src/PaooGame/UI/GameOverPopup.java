package PaooGame.UI;

import PaooGame.Graphics.Assets;
import PaooGame.RefLinks;
import PaooGame.States.MenuState;
import PaooGame.States.PlayStateLvl1;

import java.awt.*;

public class GameOverPopup {
    private final int width = 300, height = 200;
    private int x, y;
    private Rectangle menuButtonBounds;
    private Rectangle restartButtonBounds;
    private boolean active = false;
    private RefLinks refLink;

    public GameOverPopup(RefLinks refLink) {
        x = refLink.GetWidth()/2 - width/2;
        y = refLink.GetHeight()/2 - height/2;
        int buttonWidth = 100, buttonHeight = 40;
        menuButtonBounds = new Rectangle(x + 30, y + 120, buttonWidth, buttonHeight);
        restartButtonBounds = new Rectangle(x + 170, y + 120, buttonWidth, buttonHeight);
        this.refLink = refLink;
    }

    public void setActive(boolean value) {
        active = value;
    }

    public boolean isActive() {
        return active;
    }

    public void Draw(Graphics g) {
        if (!active) return;

        // setez opacitatea background-ului
        g.setColor(new Color(0,0,0,180));
        g.fillRect(0,0, refLink.GetWidth(),refLink.GetHeight());

        // casuta popup
        g.drawImage(Assets.popup, x, y, width, height, null);

        // GAME OVER text centrat
        g.setColor(Color.BLACK);
        Font font = loadCustomFont("fonts/TitleFont.ttf", 20f);
        g.setFont(font);
        String text = "GAME OVER";
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (width - fm.stringWidth(text))/2;
        int ty = y + 100;
        g.drawString(text, tx, ty);

        // imaginile pentru butoane
        g.drawImage(Assets.buttonPopup, menuButtonBounds.x, menuButtonBounds.y, menuButtonBounds.width, menuButtonBounds.height, null);
        g.drawImage(Assets.buttonPopup, restartButtonBounds.x, restartButtonBounds.y, restartButtonBounds.width, restartButtonBounds.height, null);

        // textul de pe butoane
        g.setFont(font);
        g.setColor(Color.BLACK);

        String menuText = "MENU";
        fm = g.getFontMetrics();
        int mtx = menuButtonBounds.x + (menuButtonBounds.width - fm.stringWidth(menuText))/2;
        int mty = menuButtonBounds.y + (menuButtonBounds.height + fm.getAscent())/2 - 4;
        g.drawString(menuText, mtx, mty);

        String restartText = "RESTART";
        int rtx = restartButtonBounds.x + (restartButtonBounds.width - fm.stringWidth(restartText))/2;
        int rty = restartButtonBounds.y + (restartButtonBounds.height + fm.getAscent())/2 - 4;
        g.drawString(restartText, rtx, rty);
    }

    public enum ButtonType { NONE, MENU, RESTART }

    public ButtonType checkClick(int mx, int my) {
        if (!active) return ButtonType.NONE;
        if (menuButtonBounds.contains(mx, my)) return ButtonType.MENU;
        if (restartButtonBounds.contains(mx, my)) return ButtonType.RESTART;
        return ButtonType.NONE;
    }

    private Font loadCustomFont(String path, float size) {
        try {
            Font font = Font.createFont(Font.TRUETYPE_FONT, getClass().getClassLoader().getResourceAsStream(path));
            return font.deriveFont(size);
        } catch (Exception e) {
            e.printStackTrace();
            return new Font("SansSerif", Font.PLAIN, (int) size); // fallback
        }
    }
}
