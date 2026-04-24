package edu.uchicago.litteken._09final_project.mvc.model.armory;

import edu.uchicago.litteken._09final_project.mvc.controller.CommandCenterGalaga;
import edu.uchicago.litteken._09final_project.mvc.controller.Galaga;
import edu.uchicago.litteken._09final_project.mvc.controller.GameOp;
import edu.uchicago.litteken._09final_project.mvc.controller.SoundLoader;
import edu.uchicago.litteken._09final_project.mvc.model.Movable;
import edu.uchicago.litteken._09final_project.mvc.model.Sprite;
import edu.uchicago.litteken._09final_project.mvc.model.ships.SniperAlienShip;
import lombok.Data;

import java.awt.*;
import java.util.LinkedList;
import java.util.ArrayList;
import java.util.List;

@Data
public class DirectedEnemyMissile extends Sprite {
    /**
     * Constructor method
     * @param source - the ship that is firing the missile
     * @param target - the player ship toward which the missile is being fired
     */
    public DirectedEnemyMissile(Movable source, Movable target)
    {
        setTeam(Team.FOE);
        setColor(Color.WHITE);

        setExpiry(120);
        setRadius(24);

        //set the bullet orientation to enemy ship orientation
        setOrientation(90);

        double dx = target.getCenter().getX() - source.getCenter().getX();
        double dy = target.getCenter().getY() - source.getCenter().getY();

        // atan2: 0° along +X, increasing CCW
        double angleRad = Math.atan2(dy, dx);
        double angleDeg = Math.toDegrees(angleRad);

        double orientation = angleDeg - 90;
        // Normalize to [0,360)
        if (orientation < 0)    orientation += 360;
        if (orientation >= 360) orientation -= 360;

        //since only Sniper can fire directed Missiles the following typecast works
        SniperAlienShip ship = (SniperAlienShip) source;
        ship.changeOrientation((int) Math.round(orientation));

        double len = Math.sqrt(dx*dx + dy*dy);
        final double FIRE_POWER = 20;

        double deltaX = FIRE_POWER * dx / len;
        double deltaY = FIRE_POWER * dy / len;

        setCenter(new Point(source.getCenter().x, source.getCenter().y + source.getRadius()));

        setDeltaX(deltaX);
        setDeltaY(deltaY);

        List<Point> listPoints = new ArrayList<>(); // roughly “spiky circle” for a nuke
        listPoints.add(new Point(0, 50));
        listPoints.add(new Point(10, 30));
        listPoints.add(new Point(25, 43));
        listPoints.add(new Point(18, 22));
        listPoints.add(new Point(43, 25));
        listPoints.add(new Point(30, 10));
        listPoints.add(new Point(50, 0));
        listPoints.add(new Point(30, -10));
        listPoints.add(new Point(43, -25));
        listPoints.add(new Point(22, -18));
        listPoints.add(new Point(25, -43));
        listPoints.add(new Point(10, -30));
        listPoints.add(new Point(0, -50));
        listPoints.add(new Point(-10, -30));
        listPoints.add(new Point(-25, -43));
        listPoints.add(new Point(-22, -18));
        listPoints.add(new Point(-43, -25));
        listPoints.add(new Point(-30, -10));
        listPoints.add(new Point(-50, 0));
        listPoints.add(new Point(-30, 10));
        listPoints.add(new Point(-43, 25));
        listPoints.add(new Point(-18, 22));
        listPoints.add(new Point(-25, 43));
        listPoints.add(new Point(-10, 30));

        setCartesians(listPoints.toArray(new Point[0]));
    }

    @Override
    public void draw(Graphics g) {
        renderVector(g, true);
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
    public void addToGame(LinkedList<Movable> list) {
        super.addToGame(list);
        SoundLoader.playSound("nuke.wav");

    }

}
