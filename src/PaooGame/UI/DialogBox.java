package PaooGame.UI;

import java.awt.*;
import java.util.List;

public class DialogBox {
    private List<String> messages;
    private int currentIndex;
    private boolean active;

    private int x, y, width, height;
    private Font font;

    private long lastCharTime;
    private int currentCharIndex;
    private final long CHAR_DELAY = 30; // ms per character

    private boolean fullLineShown;
    private boolean finished=false;

    public DialogBox(List<String> messages, int screenWidth, int screenHeight) {
        this.messages = messages;
        this.currentIndex = 0;
        this.active = true;
        this.width = screenWidth - 100;
        this.height = 100;
        this.x = 50;
        this.y = screenHeight - height - 30;
        this.font = new Font("Arial", Font.PLAIN, 18);

        this.lastCharTime = System.currentTimeMillis();
        this.currentCharIndex = 0;
        this.fullLineShown = false;
    }

    public void update() {
        if (!active) return;

        if (!fullLineShown && System.currentTimeMillis() - lastCharTime > CHAR_DELAY) {
            currentCharIndex++;
            lastCharTime = System.currentTimeMillis();

            if (currentCharIndex >= messages.get(currentIndex).length()) {
                fullLineShown = true;
            }
        }
    }

    public void draw(Graphics g) {
        if (!active) return;

        g.setColor(new Color(0, 0, 0, 200));
        g.fillRoundRect(x, y, width, height, 20, 20);

        g.setColor(Color.WHITE);
        g.drawRoundRect(x, y, width, height, 20, 20);

        g.setFont(font);
        g.setColor(Color.WHITE);

        String message = messages.get(currentIndex);
        int visibleLength = Math.min(currentCharIndex, message.length());
        g.drawString(message.substring(0, visibleLength), x + 20, y + 50);
    }

    public void skipOrNext() {
        if (!active) return;

        if (!fullLineShown) {
            // sare direct la sfarsitul liniei
            fullLineShown = true;
            currentCharIndex = messages.get(currentIndex).length();
        } else {
            // trece la următoarea replica
            if (currentIndex < messages.size() - 1) {
                currentIndex++;
                currentCharIndex = 0;
                fullLineShown = false;
                lastCharTime = System.currentTimeMillis();
            } else {
                active = false;
                finished=true;
            }
        }
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    protected int getCurrentCharIndex() {
        return currentCharIndex;
    }

    protected String getCurrentMessage() {
        return messages.get(currentIndex);
    }

    protected int getY() {
        return y;
    }

    protected int getWidth() {
        return width;
    }

    protected int getHeight() {
        return height;
    }

    public boolean isFinished(){return finished;}
}
