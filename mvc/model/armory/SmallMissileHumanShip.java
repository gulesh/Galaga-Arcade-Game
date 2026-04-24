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

public class SmallMissileHumanShip extends Sprite {
    /**
     * Constructor method
     * @param movable - the player ship
     */
    public SmallMissileHumanShip(Movable movable) {

        setTeam(Team.FRIEND);
        setColor(Color.WHITE);

        setExpiry(23);
        setRadius(15);

        //everything is relative to the falcon ship that fired the bullet
        setCenter(new Point(movable.getCenter().x, movable.getCenter().y - movable.getRadius()));

        //set the bullet orientation to the falcon (ship) orientation
        setOrientation(270);

        final double FIRE_POWER = 40;
        double vectorY =
                Math.sin(Math.toRadians(getOrientation())) * FIRE_POWER;

        //fire force: falcon inertia + fire-vector
        setDeltaY(vectorY);

        //define the points on a cartesian grid
        List<Point> listPoints = new ArrayList<>();
        listPoints.add(new Point(0, 160));      // nose
        listPoints.add(new Point(20, 80));      // upper-right shoulder
        listPoints.add(new Point(20, -120));    // long right side
        listPoints.add(new Point(10, -160));    // tail-right
        listPoints.add(new Point(-10, -160));   // tail-left
        listPoints.add(new Point(-20, -120));   // long left side
        listPoints.add(new Point(-20, 80));     // upper-left shoulder   // upper-left shoulder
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
                || y < 0 || y > Galaga.DIM.getHeight() - Galaga.BOTTOM_OFFSET) {
            CommandCenterGalaga.getInstance().getOpsQueue().enqueue(this, GameOp.Action.REMOVE);
        }
    }

    @Override
    public void draw(Graphics g) {
           renderVector(g, false);
    }

    @Override
    public void addToGame(LinkedList<Movable> list) {
        super.addToGame(list);
        SoundLoader.playSound("fire.wav");

    }
}
