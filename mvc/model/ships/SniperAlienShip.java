package edu.uchicago.litteken._09final_project.mvc.model.ships;

import edu.uchicago.litteken._09final_project.mvc.controller.*;
import edu.uchicago.litteken._09final_project.mvc.model.Movable;
import edu.uchicago.litteken._09final_project.mvc.model.WhiteCloudDebris;
import lombok.Data;

import java.awt.*;
import java.util.LinkedList;

@Data
public class SniperAlienShip extends AlienShip {

    //this ship is fixed but changes orientation
    public SniperAlienShip()
    {
        super();
        setImg(ImageLoader.getImage("/imgs/enemies/alien-nine.png"));
        setDeltaX(0);
        setDeltaY(0);
        setOrientation(180);
        setMaxHealth(3);

        //sniper will be closer to the y == 0 line
        int y = Galaga.R.nextInt(100) + 50;
        setCenter(new Point(getCenter().x, y));
    }

    /**
     * this method adds the point to the score and plays the sound. Overridden by child classes
     */
    @Override
    protected void onDestroyed() {
        CommandCenterGalaga.getInstance()
                .setScore(CommandCenterGalaga.getInstance().getScore() + 30L);
        SoundLoader.playSound("explosion.wav");
        CommandCenterGalaga.getInstance().getOpsQueue()
                .enqueue(new WhiteCloudDebris(this), GameOp.Action.ADD);
    }

    @Override
    public void addToGame(LinkedList<Movable> list) {
        super.addToGame(list);
        SoundLoader.playSound("ship_spawn_enemy.wav");
    }

    @Override
    public void changeOrientation(int degree){
        setOrientation(degree);
    }

}
