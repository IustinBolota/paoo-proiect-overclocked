package PaooGame.Graphics;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
public class Camera {
    private Rectangle bounds; // limitele vizibile ale camerei
    private double x; //coordonata x a camerei
    private double y; //coordonata y a camerei
    private double scale; // factorul de scalare al camerei
    // starea camerei; poziție și dimensiune
    public Camera(double x, double y, double width, double height, double scale) {
        this.bounds = new Rectangle((int) x, (int) y, (int) width, (int) height);
        this.x = x;
        this.y = y;
        this.scale = scale;
        System.out.println("Width:"+width+"\nHeight"+height);
    }

    // metoda prin care se setează poziția camerei
    public void setPosition(double x, double y, int mapWidth, int mapHeight) {
        double maxX = mapWidth - bounds.width;
        double maxY = mapHeight - bounds.height;

        this.x = Math.max(0, Math.min(x, maxX));
        this.y = Math.max(0, Math.min(y, maxY));
    }

    // metoda prin care se setează factorul de scalare, daca este nevoie de el
    public void setScale(double scale) {
        this.scale = scale;
    }
    // metoda de aplicare a matricei de vizualizare a camerei
    public void apply(Graphics2D g2d) {
        AffineTransform transform = new AffineTransform();
        transform.translate(-x, -y); // translarea poziției camerei
        transform.scale(scale, scale); // aplicarea factorului de scală
        g2d.setTransform(transform);
    }

    public void updateBounds(double newWidth, double newHeight) {
        this.bounds.width = (int)(newWidth / scale);
        this.bounds.height = (int)(newHeight / scale);
    }


    // metoda returnează limitele vizibile ale camerei
    public Rectangle getBounds() {
        return new Rectangle((int)x, (int)y, bounds.width, bounds.height);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}