package PaooGame.Items;

import PaooGame.Graphics.Camera;
import PaooGame.RefLinks;

import java.awt.*;
import java.awt.image.BufferedImage;

public class FinalEnemyDeath {
    private float x, y;
    private int frame = 0;
    private int frameCounter = 0;
    private final int frameSpeed = 2; // numărul de update-uri între schimbarea cadrelor
    private Camera camera;
    private BufferedImage[] frames; // fiecare explozie are propriile cadre
    int width;
    int height;

    public FinalEnemyDeath(float x, float y, Camera camera, BufferedImage[] frames, int width, int height) {
        this.x = x;
        this.y = y;
        this.width=width;
        this.height=height;
        this.camera = camera;
        this.frames = frames;
    }


    public void Update() {
        frameCounter++;
        if (frameCounter >= frameSpeed) {
            frame++;
            frameCounter = 0;
        }
    }

    public void Draw(Graphics g) {
        if (frame < frames.length) {
            g.drawImage(frames[frame],
                    (int)(x - camera.getX()),
                    (int)(y - camera.getY()),
                    width, height,
                    null);
        }
    }

    public boolean isDead() {
        return frame >= 64;
    }

    public float getX() {
        return x;
    }


    public float getY() {
        return y;
    }
}
