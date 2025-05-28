package PaooGame.UI;

import java.awt.*;
import java.util.List;

public class CharacterDialogBox extends DialogBox {
    private Image portrait;
    private String speaker;

    public CharacterDialogBox(List<String> messages, int screenWidth, int screenHeight, Image portrait, String speaker) {
        super(messages, screenWidth, screenHeight);
        this.portrait = portrait;
        this.speaker = speaker;
    }

    @Override
    public void draw(Graphics g) {
        if (!isActive()) return;

        // Desenează background
        g.setColor(new Color(0, 0, 0, 200));
        g.fillRoundRect(50, getY(), getWidth(), getHeight(), 20, 20);

        g.setColor(Color.WHITE);
        g.drawRoundRect(50, getY(), getWidth(), getHeight(), 20, 20);

        // Desenează portret
        if (portrait != null) {
            g.drawImage(portrait, 60, getY() + 10, 80, 80, null);
        }

        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.setColor(Color.YELLOW);
        g.drawString(speaker, 150, getY() + 25); // Numele

        // Desenează textul dialogului
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.setColor(Color.WHITE);

        String message = getCurrentMessage();
        int visibleLength = Math.min(getCurrentCharIndex(), message.length());
        g.drawString(message.substring(0, visibleLength), 150, getY() + 55);
    }

    // Ai nevoie să expui unele câmpuri din DialogBox (le facem protected sau cu getter)
}
