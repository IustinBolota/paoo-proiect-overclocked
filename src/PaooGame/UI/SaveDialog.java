package PaooGame.UI;

import javax.swing.*;

public class SaveDialog {
    public static String promptForSaveName() {
        return JOptionPane.showInputDialog(null, "Enter save name:", "Save Game", JOptionPane.PLAIN_MESSAGE);
    }
}
