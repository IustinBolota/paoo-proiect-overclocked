package PaooGame.States;

import PaooGame.Graphics.Assets;
import PaooGame.Graphics.ImageLoader;
import PaooGame.RefLinks;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;

/*! \class public class MenuState extends State
    \brief Implementeaza notiunea de menu pentru joc.
 */
public class MenuState extends State
{

    private JButton newGameBtn, loadGameBtn, leaderboardBtn;
    private JLayeredPane layeredPane; /// pentru a separa randarile de butoane

    private JPanel buttonPanel; // pentru a tine butoanele
    private JLabel titleLabel1; // pentru titlu 1
    private JLabel titleLabel2; // pentru titlu2

    /*! \fn public MenuState(RefLinks refLink)
        \brief Constructorul de initializare al clasei.

        \param refLink O referinta catre un obiect "shortcut", obiect ce contine o serie de referinte utile in program.
     */
    public MenuState(RefLinks refLink)
    {
            ///Apel al constructorului clasei de baza.
        super(refLink);
    }


    /*! \fn public void Update()
        \brief Actualizeaza starea curenta a meniului.
     */
    @Override
    public void Update() {
        if (layeredPane == null) {
            initializeUI();
        }
    }

    private void initializeUI() {

        JFrame frame = refLink.GetWindowFrame();

        // sterge componente deja existente
        Container contentPane = frame.getContentPane();
        contentPane.removeAll();

        // creeaza un pane sa separe backgroundul de butoane
        layeredPane = new JLayeredPane() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Desenarea fundalului
                g.drawImage(Assets.menuBackground, 0, 0, getWidth(), getHeight(), null);
            }
        };
        layeredPane.setPreferredSize(new Dimension(refLink.GetWidth(), refLink.GetHeight()));

        // creeaza un panel pt butoane
        buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new GridBagLayout());
        Font buttonFont = loadCustomFont("fonts/TitleFont.ttf", 20f);
        buttonPanel.setFont(buttonFont);

        int btnWidth = 280;
        int btnHeight = 80;
        int padding = 3;

        newGameBtn = createButton("New Game", btnWidth, btnHeight);
        loadGameBtn = createButton("Load Game", btnWidth, btnHeight);
        leaderboardBtn = createButton("Leaderboard", btnWidth, btnHeight);

        titleLabel1 = new JLabel("THE FORGOTTEN", JLabel.CENTER);
        titleLabel2 = new JLabel("ORBIT", JLabel.CENTER);
        Font titleFont = loadCustomFont("fonts/TitleFont.ttf", 60f);
        titleLabel1.setFont(titleFont);
        titleLabel1.setForeground(new Color(255, 255, 255));
        titleLabel2.setFont(titleFont);
        titleLabel2.setForeground(new Color(255, 255, 255));

        titleLabel1.setBounds(
                300,
                refLink.GetHeight() / 2 + 50,
                refLink.GetWidth(),
                100
        );
        titleLabel2.setBounds(
                370,
                refLink.GetHeight() / 2 + 100,
                refLink.GetWidth(),
                100
        );

        // adaugare butoane la panel cu constrainturi
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(padding, 0, padding, 0);

        buttonPanel.add(newGameBtn, gbc);
        buttonPanel.add(loadGameBtn, gbc);
        buttonPanel.add(leaderboardBtn, gbc);

        // pozitionare panel butoane- partea dreapta
        int panelWidth = btnWidth + 2 * padding;
        int panelHeight = 3 * btnHeight + 4 * padding;
        buttonPanel.setBounds(
                refLink.GetWidth() - panelWidth - padding - 400,
                (refLink.GetHeight() - panelHeight) / 2 + 230,
                panelWidth,
                panelHeight
        );

        layeredPane.add(titleLabel1, JLayeredPane.PALETTE_LAYER);
        layeredPane.add(titleLabel2, JLayeredPane.PALETTE_LAYER);
        layeredPane.add(buttonPanel, JLayeredPane.PALETTE_LAYER); // Buttons on top

        frame.setContentPane(layeredPane);
        frame.revalidate();
        frame.repaint();
    }

    /*! \fn public void Draw(Graphics g)
        \brief Deseneaza (randeaza) pe ecran starea curenta a meniului.

        \param g Contextul grafic in care trebuie sa deseneze starea jocului pe ecran.
     */
    @Override
    public void Draw(Graphics g) {
        // deseneaza doar bg, butoanele sunt desenate de swing
        System.out.println("MenuState is drawing!");
        //System.out.println("g este " + g + " in apel");
        if (g == null) {
            System.out.println("ERROR: Graphics context is null!");
        }
        assert g != null;
        g.drawImage(Assets.menuBackground, 0, 0, refLink.GetWidth(), refLink.GetHeight(), null);
    }

    private JButton createButton(String text, int width, int height) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(width, height));

        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setContentAreaFilled(false); // Fără fundal
        button.setForeground(new Color(255, 255, 255));
        button.setFont(new Font("Roboto", Font.BOLD, 24));
        button.setHorizontalAlignment(SwingConstants.LEFT);



        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setForeground(new Color(255, 255, 255));
                button.setFont(new Font("Roboto", Font.BOLD, 24));
                button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            }

            public void mouseExited(MouseEvent evt) {
                button.setForeground(new Color(255, 255, 255));
                button.setFont(new Font("Roboto", Font.BOLD, 22));
            }
        });

        // Actiuni buton
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (text.equals("New Game")) {
                    System.out.println("Hei eu sam intrat aici");
                    State.SetNextState(refLink.GetGame().getPlayState());
                    State next = State.GetState().getNextState();
                    if (next != null) {
                        System.out.println("Switching from " + State.GetState() + " to " + next);
                        State.SetState(next);
                        State.GetState().clearNextState(); // previne schimbari repetate
                        System.out.println("The state is now: " + State.GetState());
                    }
                    cleanUpUI();
                    refLink.GetWindowFrame().repaint();
                }
            }
        });



        return button;
    }

    private void cleanUpUI() {
        if (layeredPane != null) {
            JFrame frame = refLink.GetWindowFrame();

            // Elimină componentele din layeredPane
            layeredPane.removeAll();
            layeredPane.revalidate();
            layeredPane.repaint();

            // Opțional: elimină layeredPane din frame
            frame.remove(layeredPane);
            frame.revalidate();
            frame.repaint();

            // Curăță referințele
            buttonPanel = null;
            layeredPane = null;
            titleLabel1 = null;
            titleLabel2 = null;

            frame.setContentPane(new JPanel()); // Replace UI with an empty panel
        }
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
