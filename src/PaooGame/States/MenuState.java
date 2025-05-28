package PaooGame.States;

import PaooGame.GameSaveManager;
import PaooGame.Graphics.Assets;
import PaooGame.RefLinks;
import PaooGame.UI.LoadDialog;

import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;


/*! \class public class MenuState extends State
    \brief Implementeaza meniul principal al jocului.

    Contine titlul si butoanele pentru selectarea optiunilor.
 */
public class MenuState extends State {
    private JButton newGameBtn, loadGameBtn, leaderboardBtn;
    private JLayeredPane layeredPane;
    private JPanel buttonPanel;
    private JLabel titleLabel1, titleLabel2;
    private AudioInputStream audio_stream = AudioSystem.getAudioInputStream(new File("res/sounds/Saturn.wav"));
    private Clip music = AudioSystem.getClip();


    public MenuState(RefLinks refLink) throws UnsupportedAudioFileException, IOException, LineUnavailableException {
        super(refLink);
        music.open(audio_stream);
        music.start();
    }

    @Override
    public void Update() {
        if (layeredPane == null) {
            initializeUI();
        }
    }

    @Override
    public void Draw(Graphics g) {
        if (g != null) {
            g.drawImage(Assets.menuBackground, 0, 0, refLink.GetWidth(), refLink.GetHeight(), null);
        }
    }

    private void initializeUI() {
        JFrame frame = refLink.GetWindowFrame();
        Container contentPane = frame.getContentPane();
        contentPane.removeAll();

        // se creeaza un layered pane pentru a separa fundalul de butoane
        layeredPane = new JLayeredPane() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(Assets.menuBackground, 0, 0, getWidth(), getHeight(), null);
            }
        };
        layeredPane.setPreferredSize(new Dimension(refLink.GetWidth(), refLink.GetHeight()));

        // se configureaza panoul de butoane
        buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);

        int btnWidth = 280, btnHeight = 80, padding = 5;

        newGameBtn = createButton("New Game", btnWidth, btnHeight);
        loadGameBtn = createButton("Load Game", btnWidth, btnHeight);
        leaderboardBtn = createButton("Leaderboard", btnWidth, btnHeight);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(padding, 0, padding, 0);
        buttonPanel.add(newGameBtn, gbc);
        buttonPanel.add(loadGameBtn, gbc);
        buttonPanel.add(leaderboardBtn, gbc);

        int panelWidth = btnWidth + 2 * padding;
        int panelHeight = 3 * btnHeight + 4 * padding;
        buttonPanel.setBounds(refLink.GetWidth() - panelWidth - 400,
                (refLink.GetHeight() - panelHeight) / 2 + 250,
                panelWidth,
                panelHeight);

        // etichetele titlului
        Font titleFont = loadCustomFont("fonts/TitleFont.ttf", 60f);
        /*
        titleLabel1 = createTitleLabel("THE FORGOTTEN", titleFont, 300, refLink.GetHeight() / 2 + 50);
        titleLabel2 = createTitleLabel("ORBIT", titleFont, 370, refLink.GetHeight() / 2 + 100);
         */

        titleLabel1 = createTitleLabel("THE FORGOTTEN", titleFont, refLink.GetWidth()/5 + 30, refLink.GetHeight()/2+50);
        titleLabel2 = createTitleLabel("ORBIT", titleFont, refLink.GetWidth()/5 + 100, refLink.GetHeight()/2+100);

        // se adauga toate componentele
        layeredPane.add(titleLabel1, JLayeredPane.PALETTE_LAYER);
        layeredPane.add(titleLabel2, JLayeredPane.PALETTE_LAYER);
        layeredPane.add(buttonPanel, JLayeredPane.PALETTE_LAYER);

        frame.setContentPane(layeredPane);
        frame.revalidate();
        frame.repaint();
    }

    private JLabel createTitleLabel(String text, Font font, int x, int y) {
        JLabel label = new JLabel(text, JLabel.CENTER);
        label.setFont(font);
        label.setForeground(Color.WHITE);
        label.setBounds(x, y, refLink.GetWidth(), 100);
        return label;
    }

    private JButton createButton(String text, int width, int height) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(width, height));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Roboto", Font.BOLD, 22));
        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setFont(new Font("Roboto", Font.BOLD, 24));
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent e) {
                button.setFont(new Font("Roboto", Font.BOLD, 22));
            }
        });

        button.addActionListener(e -> {
            if ("New Game".equals(text)) {
                try {
                    String saveName = promptSaveName();
                    if (saveName != null) {
                        refLink.setSaveName(saveName); // setăm în RefLinks
                        State.SetState(new PlayStateLvl1(refLink));
                        startGame();
                    }
                } catch (IOException ex) {
                    throw new RuntimeException("Eroare la inițializarea jocului: " + ex.getMessage());
                }
            }
            if ("Load Game".equals(text)) {
                try {
                    GameSaveManager manager = new GameSaveManager();
                    String loadName = LoadDialog.promptForLoadName(manager.getSaveNames());
                    if (loadName != null) {
                        refLink.setSaveName(loadName);
                        loadGameAndStart(loadName);
                        //startGame();
                    }
                } catch (IOException ex) {
                    throw new RuntimeException("Eroare la încărcarea jocului: " + ex.getMessage());
                }
            }
        });

        return button;
    }

    private void startGame() throws IOException {
        cleanUpUI();
        //State.SetState(new PlayStateLvl1(refLink));

        JFrame frame = refLink.GetWindowFrame();
        Canvas canvas = (Canvas) refLink.GetGame().GetCanvas();

        frame.setContentPane(new JPanel(new BorderLayout()));
        frame.getContentPane().add(canvas, BorderLayout.CENTER);
        frame.pack();
        frame.revalidate();
        frame.repaint();

        SwingUtilities.invokeLater(() -> {
            if (canvas.isDisplayable()) {
                canvas.createBufferStrategy(3);
            } else {
                System.err.println("Canvas nu este afișabil!");
            }
        });
        frame.requestFocusInWindow();
        canvas.requestFocusInWindow();
    }

    private void cleanUpUI() {
        JFrame frame = refLink.GetWindowFrame();
        frame.getContentPane().removeAll();
        frame.setContentPane(new JPanel());
        frame.revalidate();
        frame.repaint();

        layeredPane = null;
        buttonPanel = null;
        titleLabel1 = null;
        titleLabel2 = null;
    }

    private Font loadCustomFont(String path, float size) {
        try {
            Font font = Font.createFont(Font.TRUETYPE_FONT, getClass().getClassLoader().getResourceAsStream(path));
            return font.deriveFont(size);
        } catch (Exception e) {
            System.err.println("Font custom esuat, folosesc fallback.");
            return new Font("SansSerif", Font.PLAIN, (int) size);
        }
    }

    private void loadGameAndStart(String loadName) throws IOException {
        GameSaveManager manager = new GameSaveManager();
        GameSaveManager.SavedGame saved = manager.loadGame(loadName);
        if (saved != null) {
            // Curățăm UI-ul actual
            cleanUpUI();

            if(saved.level==1) {
                // Creează noul PlayState cu datele încărcate
                PlayStateLvl1 newState = new PlayStateLvl1(refLink);
                newState.loadHeroState(saved.heroX, saved.heroY, saved.hitsTaken);
                // Setează noua stare
                newState.setScore(saved.score);
                State.SetState(newState);
            }

            if(saved.level==2) {
                // Creează noul PlayState cu datele încărcate
                PlayStateLvl2 newState = new PlayStateLvl2(refLink);
                newState.loadHeroState(saved.heroX, saved.heroY, saved.hitsTaken);
                newState.setScore(saved.score);
                // Setează noua stare
                State.SetState(newState);
            }

            if(saved.level==3) {
                // Creează noul PlayState cu datele încărcate
                PlayStateLvl3 newState = new PlayStateLvl3(refLink);
                newState.loadHeroState(saved.heroX, saved.heroY, saved.hitsTaken);
                newState.setScore(saved.score);
                // Setează noua stare
                State.SetState(newState);
            }



            // Modificăm UI-ul JFrame să afișeze canvas-ul jocului
            JFrame frame = refLink.GetWindowFrame();
            Canvas canvas = (Canvas) refLink.GetGame().GetCanvas();

            frame.setContentPane(new JPanel(new BorderLayout()));
            frame.getContentPane().add(canvas, BorderLayout.CENTER);
            frame.pack();
            frame.revalidate();
            frame.repaint();

            SwingUtilities.invokeLater(() -> {
                if (canvas.isDisplayable()) {
                    canvas.createBufferStrategy(3);
                } else {
                    System.err.println("Canvas nu este afișabil!");
                }
            });

            frame.requestFocusInWindow();
            canvas.requestFocusInWindow();
        } else {
            JOptionPane.showMessageDialog(null, "Salvarea selectată nu a putut fi încărcată.");
        }
    }

    private String promptSaveName() {
        String name = JOptionPane.showInputDialog(null, "Introdu numele salvarii:", "New Game", JOptionPane.PLAIN_MESSAGE);
        if (name != null) {
            name = name.trim();
            if (!name.isEmpty()) {
                return name;
            }
        }
        JOptionPane.showMessageDialog(null, "Numele salvarii nu poate fi gol!", "Eroare", JOptionPane.ERROR_MESSAGE);
        return null;
    }
}