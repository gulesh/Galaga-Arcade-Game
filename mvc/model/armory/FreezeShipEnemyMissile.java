package edu.uchicago.litteken._09final_project.mvc.model.armory;

import edu.uchicago.litteken._09final_project.mvc.controller.CommandCenterGalaga;
import edu.uchicago.litteken._09final_project.mvc.controller.Galaga;
import edu.uchicago.litteken._09final_project.mvc.controller.GameOp;
import edu.uchicago.litteken._09final_project.mvc.controller.SoundLoader;
import edu.uchicago.litteken._09final_project.mvc.model.Movable;
import edu.uchicago.litteken._09final_project.mvc.model.Sprite;
import edu.uchicago.litteken._09final_project.mvc.model.ships.HumanShip;
import edu.uchicago.litteken._09final_project.mvc.model.ships.ParalyzerAlienShip;
import lombok.Data;

import java.awt.*;
import java.util.LinkedList;
import java.util.ArrayList;
import java.util.List;

@Data
public class FreezeShipEnemyMissile extends Sprite {
    private boolean hitTarget = false;
    private boolean timerOn = false;

    /**
     * Constructor method
     * @param source - the ship that is firing the missile
     * @param target - the player ship toward which the missile is being fired
     */
    public FreezeShipEnemyMissile(Movable source, Movable target)
    {
        //this missile is less accurate than the Direct Missile
        setTeam(Team.FOE);
        setRadius(30);
        setColor(Color.CYAN);

        int spread = 30;
        double dx = (target.getCenter().getX() + Galaga.R.nextInt(2 * spread + 1) - spread) - source.getCenter().getX();
        double dy = (target.getCenter().getY() + Galaga.R.nextInt(2 * spread + 1) - spread) - source.getCenter().getY();

        // atan2: 0° along +X, increasing CCW
        double angleRad = Math.atan2(dy, dx);
        double angleDeg = Math.toDegrees(angleRad);

        double orientation = angleDeg - 90;
        // Normalize to [0,360)
        if (orientation < 0)    orientation += 360;
        if (orientation >= 360) orientation -= 360;

        //Only ParalyzerAlienShip can fire this missile hence we can do this
        ParalyzerAlienShip ship = (ParalyzerAlienShip) source;
        ship.changeOrientation((int) Math.round(orientation));

        //set the bullet orientation to the enemy ship orientation
        setOrientation(270);

        double len = Math.sqrt(dx*dx + dy*dy);
        final double FIRE_POWER = 20;

        double deltaX = FIRE_POWER * dx / len;
        double deltaY = FIRE_POWER * dy / len;

        //fire force
        setDeltaX(deltaX);
        setDeltaY(deltaY);

        setCenter(new Point(source.getCenter().x, source.getCenter().y + source.getRadius()));

        List<Point> listPoints = new ArrayList<>();
        listPoints.add(new Point(-12, 20));
        listPoints.add(new Point(12, 20));
        listPoints.add(new Point(12, 0));
        listPoints.add(new Point(6, 0));
        listPoints.add(new Point(6, 14));
        listPoints.add(new Point(-6, 14));
        listPoints.add(new Point(-6, 0));
        listPoints.add(new Point(-12, 0));
        setCartesians(listPoints.toArray(new Point[0]));

    }

    @Override
    public void move() {
        if (!hitTarget) {
            Point c = getCenter();
            double x = c.getX() + getDeltaX();
            double y = c.getY() + getDeltaY();

            setCenter(new Point((int) Math.round(x), (int) Math.round(y)));
            //remove from the game if it goes out of bound
            if (x < Galaga.OFFSET || x > Galaga.DIM.getWidth() - Galaga.OFFSET
                    || y < 0 || y > Galaga.DIM.getHeight()) {
                CommandCenterGalaga.getInstance().getOpsQueue().enqueue(this, GameOp.Action.REMOVE);
            }
        } else
        {
            //the missile  is frozen along with the player ship so we should continue to call expire on it
            super.expire();
        }

    }

    @Override
    public void draw(Graphics g) {
        renderVector(g, false);
    }

    @Override
    public void addToGame(LinkedList<Movable> list) {
        super.addToGame(list);
        SoundLoader.playSound("thump.wav");

    }

    /**
     * This method is called inside checkCollision to ensure that when this missile collides with playership, The Ship is
     * marked as frozen and the necessary steps are taken to ensure it loses all the functionalities as well as the missile's
     * position is fixed
     * @param movable - the player ship
     */
    public void fixMissilePosition(Movable movable)
    {
        if(!timerOn)
        {
            setTimerOn(true); //trigger started to ensure we call this method upon first hit only
            setHitTarget(true);
            setCenter(new Point(movable.getCenter().x, movable.getCenter().y - movable.getRadius()));
            setExpiry(60);
            //movable is HumanShip
            HumanShip ship = (HumanShip) movable;
            ship.setFrozenFrameCount(60);
            ship.setFrozen(true);
            ship.setDeltaX(0);
            ship.setSHIELD_ACTIVE(false); //the current shield should be lost if active
        }
    }
}
