package PaooGame.UI;

import javax.swing.*;
import java.util.List;

public class LoadDialog {
    public static String promptForLoadName(List<String> saveNames) {
        if (saveNames.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nu există salvări disponibile.");
            return null;
        }
        String selected = (String) JOptionPane.showInputDialog(
                null,
                "Selectează o salvare:",
                "Încarcă joc",
                JOptionPane.PLAIN_MESSAGE,
                null,
                saveNames.toArray(),
                saveNames.get(0));
        return selected; // poate fi null dacă se apasă Cancel
    }
}
