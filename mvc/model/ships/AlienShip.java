package edu.uchicago.litteken._09final_project.mvc.model.ships;

import edu.uchicago.litteken._09final_project.mvc.controller.*;
import edu.uchicago.litteken._09final_project.mvc.model.Movable;
import edu.uchicago.litteken._09final_project.mvc.model.Sprite;
import edu.uchicago.litteken._09final_project.mvc.model.WhiteCloudDebris;
import lombok.Data;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.LinkedList;

@Data
public class AlienShip extends Sprite {
    //This is the base class of the Enemy Ship types
    private BufferedImage img;
    public static final int MIN_RADIUS = 28;
    //setting the boundaries for the ship
    private static final int lowerLimitX = Galaga.OFFSET + MIN_RADIUS;
    private static final int lowerLimitY = 50 + MIN_RADIUS;
    private static final int upperLimitX = Galaga.DIM.width - Galaga.OFFSET - MIN_RADIUS;
    private static final int upperLimitY = Galaga.DIM.height/2 - MIN_RADIUS;


    private int maxHealth = 1;
    private int hitCount = 0;

    public AlienShip()
    {
        //these ships are static
        setTeam(Team.FOE);
        img = ImageLoader.getImage("/imgs/enemies/alien-eight.png");
        setRadius(MIN_RADIUS);
        setDeltaX(0);
        setDeltaY(0);

        int x = Galaga.R.nextInt(upperLimitX - lowerLimitX + 1) + lowerLimitX; // [minX, maxX]
        int y = Galaga.R.nextInt(upperLimitY - lowerLimitY + 1) + lowerLimitY;
        setCenter(new Point(x, y));
    }

    @Override
    public void move()
    {}

    @Override
    public void draw(Graphics g)
    {
        renderRaster((Graphics2D) g, img);
    }

    @Override
    public void removeFromGame(LinkedList<Movable> list)
    {
        //update the hit count
        hitCount++;
        if(hitCount >= maxHealth)
        {
            super.removeFromGame(list);
            onDestroyed();
        }
    }

    /**
     * this method adds the point to the score and plays the sound. Overridden by child classes
     */
    protected void onDestroyed() {
        CommandCenterGalaga.getInstance()
                .setScore(CommandCenterGalaga.getInstance().getScore() + 10L);
        SoundLoader.playSound("explosion.wav");
        CommandCenterGalaga.getInstance().getOpsQueue()
                .enqueue(new WhiteCloudDebris(this), GameOp.Action.ADD);
    }

    @Override
    public void addToGame(LinkedList<Movable> list) {
        super.addToGame(list);
        SoundLoader.playSound("thump.wav");
    }

    /**
     * This method set the orientation of the ship
     * @param degree - the degree value
     */
    public void changeOrientation(int degree){
        //override in extended classes
    }
}
