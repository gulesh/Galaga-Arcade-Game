package edu.uchicago.litteken._09final_project.mvc.model.ships;

import edu.uchicago.litteken._09final_project.mvc.controller.*;
import edu.uchicago.litteken._09final_project.mvc.model.Movable;
import edu.uchicago.litteken._09final_project.mvc.model.Sprite;
import lombok.Data;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

@Data
public class HumanShip extends Sprite {

    private static final int FIXED_CENTER_Y = (int) Galaga.DIM.getHeight() - Galaga.BOTTOM_OFFSET;
    private boolean active = false; //the hope is to use to it when playing with more than one ship. Not implemented yet
    public static final int MIN_RADIUS = 28;
    public static final int DEFAULT_SHIP_SPEED = 10;
    public static final int SHIELD_CAPACITY = 12; //can withstand force of 10 bullets
    private int shield = 0;
    private boolean SHIELD_ACTIVE = false;
    private int MOVE_SPEED = DEFAULT_SHIP_SPEED; //the ship move 10 pixels
    private int hitCount = 0;
    private int frozenFrameCount = 0;
    private boolean frozen = false;

    //images states
    public enum ShipImage {
        FALCON_INVISIBLE, //for pre-spawning
        FALCON, //normal ship
        FALCON_THR, //normal ship thrusting
        FALCON_SHIELD, //shielded ship (cyan)
        FALCON_SHIELD_THR, //shielded ship (cyan) thrusting

    }
    // ==============================================================
    // CONSTRUCTOR
    // ==============================================================

    public HumanShip()
    {
        setTeam(Team.FRIEND);
        setRadius(MIN_RADIUS);

        Map<ShipImage, BufferedImage> rasterMap = new HashMap<>();
        rasterMap.put(ShipImage.FALCON_INVISIBLE, null );
        rasterMap.put(ShipImage.FALCON, ImageLoader.getImage("/imgs/fal/falcon125.png")); //normal ship
        rasterMap.put(ShipImage.FALCON_THR, ImageLoader.getImage("/imgs/fal/falcon125_thr.png")); //normal ship thrusting
        rasterMap.put(ShipImage.FALCON_SHIELD, ImageLoader.getImage("/imgs/fal/falcon125_SHIELD.png")); //SHIELD
        rasterMap.put(ShipImage.FALCON_SHIELD_THR, ImageLoader.getImage("/imgs/fal/falcon125_SHIELD_thr.png")); //S+TH

        setRasterMap(rasterMap);

        setOrientation(270);
        setDeltaX(0);
        setDeltaY(0);

    }

    /**
     * Overloaded constructor to fix the ship at the bottom
     * @param center_x - the x-axis for the ship
     */
    public HumanShip(int center_x)
    {
        this();
        setCenter(new Point(center_x, FIXED_CENTER_Y));
    }

    @Override
    public void move()
    {
        if(!frozen)
        {

            int scalarX = 1;
            //the ships only move left snd right so we only care about x-coordinate
            double center_x = getCenter().getX() + getDeltaX();
            int radius = getRadius();
            //right-bounds reached
            if (center_x + radius > (scalarX * Galaga.DIM.width) - Galaga.OFFSET ){
                center_x = (scalarX * Galaga.DIM.width) - Galaga.OFFSET - radius;
                setDeltaX(0); //fixing the movement
                //left-bounds reached
            } else if (center_x - radius < Galaga.OFFSET  ) {
                center_x = Galaga.OFFSET + radius;
                setDeltaX(0); //fixing the movement
            }
            setCenter(new Point((int) center_x, (int) getCenter().getY()));
        } else {
            //decrease the frozen frame count to allow the ship to move again
            frozenFrameCount--;
            if(frozenFrameCount <= 0)
            {
                setFrozen(false); //unfreeze it
            }
        }
    }

    @Override
    public void draw(Graphics g)
    {
        //down-cast (widen the aperture of) the graphics object to gain access to methods of Graphics2D
        //and render the raster image according to the image-state
        ShipImage shipImage;
        //if shield is active pick the shield ship
        if(SHIELD_ACTIVE)
        {
            //draw the halo
            shipImage = ShipImage.FALCON_SHIELD;
            drawShieldHalo(g);
        } else if (frozen) {
            //if frozen then select this ship
            shipImage = ShipImage.FALCON_SHIELD;
        } else {
            shipImage = ShipImage.FALCON;
        }
        renderRaster((Graphics2D) g, getRasterMap().get(shipImage));
    }


    @Override
    public void removeFromGame(LinkedList<Movable> list)
    {
        //if no shield is active then reduce the life
        if(!SHIELD_ACTIVE)
        {
            SoundLoader.playSound("shipspawn.wav");
            CommandCenterGalaga.getInstance().loseShip();
        } else
        {
            //we only care about the hit-count if shield is up
            if(hitCount < SHIELD_CAPACITY && !isFrozen())
            {
                hitCount++;
            } else {
                hitCount = 0; //reset the hit-count
                setSHIELD_ACTIVE(false); //the shield is down now. But no ship was lost
            }

        }
    }

    /**
     * Method to draw the shield
     * @param g
     */
    private void drawShieldHalo(Graphics g){
        g.setColor(Color.CYAN);
        g.drawOval(getCenter().x - getRadius(), getCenter().y - getRadius(), getRadius() *2, getRadius() *2);
    }

    public void moveLeft()
    {
        if(!frozen)
        {
            setDeltaX(-1 * MOVE_SPEED);
        }
    }

    public void moveRight()
    {

        if(!frozen)
        {
            setDeltaX( MOVE_SPEED);
        }
    }

    /**
     * Reset the values. Not used at this method
     */
    public void reset()
    {
        shield = 0;
        frozen = false;
        hitCount = 0;
        frozenFrameCount = 0;
        SHIELD_ACTIVE = false;
    }
}
