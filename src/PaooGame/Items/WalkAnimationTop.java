package PaooGame.Items;

import java.awt.image.BufferedImage;

/*! \class public class WalkAnimationTop
    \brief Defineste animatia deplasarii caracterului principal in nivelul intermediar.

    Tine cont de numarul de milisecunde intre frame-uri.
 */
public class WalkAnimationTop {
    private int speed, index;
    private long lastTime, timer;
    private BufferedImage[] frames;

    public WalkAnimationTop(int speed, BufferedImage[] frames){
        this.speed = speed;
        this.frames = frames;
        index = 0;
        timer = 0;
        lastTime = System.currentTimeMillis();
    }

    public void Update(){
        timer += System.currentTimeMillis() - lastTime;
        lastTime = System.currentTimeMillis();

        if(timer > speed){
            index++;
            timer = 0;
            if(index >= frames.length)
                index = 0;
        }
    }

    public BufferedImage getCurrentFrame(){
        return frames[index];
    }
}
