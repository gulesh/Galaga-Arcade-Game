package edu.uchicago.litteken._09final_project.mvc.model.armory;

import edu.uchicago.litteken._09final_project.mvc.controller.CommandCenterGalaga;
import edu.uchicago.litteken._09final_project.mvc.controller.Galaga;
import edu.uchicago.litteken._09final_project.mvc.controller.GameOp;
import edu.uchicago.litteken._09final_project.mvc.controller.SoundLoader;
import edu.uchicago.litteken._09final_project.mvc.model.Movable;
import edu.uchicago.litteken._09final_project.mvc.model.Sprite;

import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

public class FreeFallEnemyMissile extends Sprite {
    private static int BULLET_NUM = 1;
    private static int RADIUS = 10;

    /**
     * Overloaded constructor
     * @param movable
     * @param deltaBaseFirePower
     */
    public FreeFallEnemyMissile(Movable movable, int deltaBaseFirePower)
    {
        this(movable);
        //deltaBaseFirePower is responsible for increasing the firepower after every level
        final double FIRE_POWER = 10 + deltaBaseFirePower;
        double vectorX =
                Math.cos(Math.toRadians(getOrientation())) * FIRE_POWER;
        double vectorY =
                Math.sin(Math.toRadians(getOrientation())) * FIRE_POWER;

        //fire force: falcon inertia + fire-vector
        setDeltaX(vectorX);
        setDeltaY(vectorY);

    }

    /**
     * Constructor with one parameter
     * @param movable
     */
    public FreeFallEnemyMissile(Movable movable ) {

        setTeam(Team.FOE);
        setColor(Color.RED);

        setRadius(RADIUS);

        int y = movable.getCenter().y;
        if(BULLET_NUM > 1)
        {
            y += 2 * getRadius();
            BULLET_NUM = 0; //reset
        }
        BULLET_NUM++;
        //everything is relative to the user ship  that fired the bullet
        setCenter(new Point(movable.getCenter().x, y));

        //set the bullet orientation to the falcon (ship) orientation
        setOrientation(90);

        //we have a reference to the falcon passed into the constructor. Let's create some kick-back.
        //fire kick-back on the falcon: inertia - fire-vector / some arbitrary divisor
//        final double KICK_BACK_DIVISOR = 36.0; //(WE DO NOT WANT THE FALCON TO MOVE UPON FIRING)
//        falcon.setDeltaX(falcon.getDeltaX() - vectorX / KICK_BACK_DIVISOR);
//        falcon.setDeltaY(falcon.getDeltaY() - vectorY / KICK_BACK_DIVISOR);


        //define the points on a cartesian grid (diamond shape bullets)
        List<Point> listPoints = new ArrayList<>();
        listPoints.add(new Point(0,  10));  // top
        listPoints.add(new Point(6,   0));  // right
        listPoints.add(new Point(0, -10));  // bottom
        listPoints.add(new Point(-6,  0));  // left
        setCartesians(listPoints.toArray(new Point[0]));

    }

    @Override
    public void move() {

        Point c = getCenter();
        double x = c.getX() + getDeltaX();
        double y = c.getY() + getDeltaY();

        setCenter(new Point((int) Math.round(x), (int) Math.round(y)));
        //remove from the game if it goes out of bound
        if (x < Galaga.OFFSET || x > Galaga.DIM.getWidth() - Galaga.OFFSET
                || y < 0 || y > Galaga.DIM.getHeight()) {
            CommandCenterGalaga.getInstance().getOpsQueue().enqueue(this, GameOp.Action.REMOVE);
        }
    }


    @Override
    public void draw(Graphics g) {
           renderVector(g, true); //filled bullets
    }

    @Override
    public void addToGame(LinkedList<Movable> list) {
        super.addToGame(list);
        SoundLoader.playSound("thump.wav");

    }
}
