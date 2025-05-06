package PaooGame.UI;

import PaooGame.Graphics.Assets;
import PaooGame.RefLinks;
import PaooGame.States.MenuState;
import PaooGame.States.State;

import java.awt.*;
import java.awt.event.KeyEvent;

public class PauseMenu {
    private boolean isPaused = false;
    private int width = 384, height = 200;
    private int x, y;
    private RefLinks refLink;

    private Rectangle resumeButton;
    private Rectangle restartButton;
    private Rectangle saveButton;

    public PauseMenu(RefLinks refLink) {
        int buttonWidth = 150, buttonHeight = 40;
        //width = (int)(width * 1.2f);
        //height = (int)(height * 1.2f);
        int x = (refLink.GetWidth() - width) / 2;
        int y = (refLink.GetHeight() - height) / 2;
        resumeButton = new Rectangle(refLink.GetWidth() / 2 - 80, refLink.GetHeight() / 2 - 80, buttonWidth, buttonHeight);
        restartButton = new Rectangle(refLink.GetWidth() / 2 - 80, refLink.GetHeight() / 2, buttonWidth, buttonHeight);
        saveButton = new Rectangle(refLink.GetWidth() / 2 - 80, refLink.GetHeight() / 2 + 80, buttonWidth, buttonHeight);
        this.refLink = refLink;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public void togglePause() {
        isPaused = !isPaused;
    }

    public void Draw(Graphics g) {
        // nu desenez meniu de pauza cand isPaused nu e setat, cand sunt in Main Menu sau cand popup ul de game over e activ
        if (!isPaused || (refLink.GetGame().getCurrentState() instanceof MenuState) || ((State) refLink.GetGame().getCurrentState()).isPaused()) return;

        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(0,0, refLink.GetWidth(),refLink.GetHeight());

        //imaginile pentru butoane
        g.drawImage(Assets.buttonPopup, resumeButton.x, resumeButton.y, resumeButton.width, resumeButton.height, null);
        g.drawImage(Assets.buttonPopup, restartButton.x, restartButton.y, restartButton.width, restartButton.height, null);
        g.drawImage(Assets.buttonPopup, saveButton.x, saveButton.y, saveButton.width, saveButton.height, null);

        // textul de pe butoane
        Font font = loadCustomFont("fonts/TitleFont.ttf", 20f);
        g.setFont(font);
        g.setColor(Color.BLACK);

        String resumeText = "RESUME";
        FontMetrics fm = g.getFontMetrics();
        int mtx = resumeButton.x + (resumeButton.width - fm.stringWidth(resumeText))/2;
        int mty = resumeButton.y + (resumeButton.height + fm.getAscent())/2 - 4;
        g.drawString(resumeText, mtx, mty);

        String restartText = "RESTART";
        int rtx = restartButton.x + (restartButton.width - fm.stringWidth(restartText))/2;
        int rty = restartButton.y + (restartButton.height + fm.getAscent())/2 - 4;
        g.drawString(restartText, rtx, rty);

        String saveText = "SAVE";
        int stx = saveButton.x + (saveButton.width - fm.stringWidth(saveText))/2;
        int sty = saveButton.y + (saveButton.height + fm.getAscent())/2 - 4;
        g.drawString(saveText, stx, sty);
    }

    public enum Action {
        NONE, RESUME, RESTART, SAVE
    }

    public Action handleMouseClick(int x, int y) {
        if (!isPaused) return Action.NONE;

        if (resumeButton.contains(x, y)) return Action.RESUME;
        if (restartButton.contains(x, y)) return Action.RESTART;
        if (saveButton.contains(x, y)) return Action.SAVE;

        return Action.NONE;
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
