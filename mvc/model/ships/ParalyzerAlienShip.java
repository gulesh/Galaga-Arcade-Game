package edu.uchicago.litteken._09final_project.mvc.model.ships;
import edu.uchicago.litteken._09final_project.mvc.controller.*;
import edu.uchicago.litteken._09final_project.mvc.model.Movable;
import edu.uchicago.litteken._09final_project.mvc.model.WhiteCloudDebris;
import lombok.Data;

import java.awt.*;
import java.util.LinkedList;

@Data
public class ParalyzerAlienShip extends AlienShip {

    private boolean isVisible = true;
    private int frameBetweenDisappearance = 100;
    private long timeSpentAsGhost = 0;

    public ParalyzerAlienShip()
    {
        super();
        setImg(ImageLoader.getImage("/imgs/enemies/alien-six.png"));
        setMaxHealth(5);
        setOrientation(180);
        setDeltaX(Galaga.R.nextInt(10) + 1);
        setDeltaY(Galaga.R.nextInt(10) + 1);
    }

    @Override
    public void move()
    {
        timeSpentAsGhost++;
        //visible for 40 frames
        setVisible(timeSpentAsGhost >= 60 && timeSpentAsGhost < frameBetweenDisappearance);
        setTimeSpentAsGhost(getTimeSpentAsGhost() % frameBetweenDisappearance);

        //the alien ship can move in any direction
        int scalarX = 1;

        double center_x = getCenter().getX() + getDeltaX();;
        double center_y = getCenter().getY() + getDeltaY();
        int radius = getRadius();
        double lower_limit_y = (double) (scalarX * Galaga.DIM.height) / 6; //don't go above this y
        double upper_lower_limit_y = (double) (scalarX * Galaga.DIM.height) / 2; //don't go below half y

        //right-bounds reached
        if (center_x  + radius > (scalarX * Galaga.DIM.width) - Galaga.OFFSET ){
            center_x = (scalarX * Galaga.DIM.width) - Galaga.OFFSET - radius;
            setDeltaX(-Math.abs(getDeltaX()));  //bounce right
            //left-bounds reached
        } else if (center_x - radius< Galaga.OFFSET  ) {
            center_x = Galaga.OFFSET + radius;
            setDeltaX(Math.abs(getDeltaX()));  //bounce left
        }  else if (center_y + radius > upper_lower_limit_y) {
            center_y = upper_lower_limit_y - radius;
            setDeltaY(-Math.abs(getDeltaY())); //bounce up
            //top-bounds reached
        } else if (center_y - radius < lower_limit_y) {
            center_y = lower_limit_y + radius;
            setDeltaY(Math.abs(getDeltaY()));  //bounce down
        }
        setCenter(new Point((int) Math.round(center_x),(int) Math.round(center_y)));
    }

    @Override
    public void draw(Graphics g)
    {
        if(isVisible)
        {
            renderRaster((Graphics2D) g, getImg());
        }
    }

    @Override
    public void removeFromGame(LinkedList<Movable> list)
    {
        //if the ship is visible, update the hit count
        if(isVisible){
            super.removeFromGame(list);
        }
    }

    /**
     * this method adds the point to the score and plays the sound. Overridden by child classes
     */
    @Override
    protected void onDestroyed() {
        CommandCenterGalaga.getInstance()
                .setScore(CommandCenterGalaga.getInstance().getScore() + 50L);
        SoundLoader.playSound("explosion.wav");
        CommandCenterGalaga.getInstance().getOpsQueue()
                .enqueue(new WhiteCloudDebris(this), GameOp.Action.ADD);
    }

}
