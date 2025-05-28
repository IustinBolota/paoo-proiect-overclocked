package PaooGame.Input;

import PaooGame.States.*;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.io.IOException;

public class MouseManager implements MouseListener, MouseMotionListener {

    private boolean leftPressed;
    private Point mousePosition;

    public MouseManager() {
        leftPressed = false;
        mousePosition = new Point(0, 0);
    }

    public boolean isLeftPressed() {
        return leftPressed;
    }

    public Point getMousePosition() {
        return mousePosition;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1)
            leftPressed = true;
        if (State.GetState() instanceof PlayStateLvl1) {
            try {
                ((PlayStateLvl1)State.GetState()).onMouseClick(mousePosition.x, mousePosition.y);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            } catch (UnsupportedAudioFileException ex) {
                throw new RuntimeException(ex);
            } catch (LineUnavailableException ex) {
                throw new RuntimeException(ex);
            }
        }
        if (State.GetState() instanceof PlayStateLvl2) {
            try {
                ((PlayStateLvl2)State.GetState()).onMouseClick(mousePosition.x, mousePosition.y);
            } catch (IOException | UnsupportedAudioFileException | LineUnavailableException ex) {
                throw new RuntimeException(ex);
            }
        }
        if (State.GetState() instanceof PlayStateLvl3) {
            try {
                ((PlayStateLvl3)State.GetState()).onMouseClick(mousePosition.x, mousePosition.y);
            } catch (IOException | UnsupportedAudioFileException | LineUnavailableException ex) {
                throw new RuntimeException(ex);
            }
        }
        if (State.GetState() instanceof PlayStateLvlInterm) {
            try {
                ((PlayStateLvlInterm)State.GetState()).onMouseClick(mousePosition.x, mousePosition.y);
            } catch (IOException | UnsupportedAudioFileException | LineUnavailableException ex) {
                throw new RuntimeException(ex);
            }
        }

    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1)
            leftPressed = false;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        mousePosition = e.getPoint();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mousePosition = e.getPoint();
    }

    // Neimplementate dar necesare
    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}
