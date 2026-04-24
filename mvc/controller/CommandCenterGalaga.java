package edu.uchicago.litteken._09final_project.mvc.controller;

import edu.uchicago.litteken._09final_project.mvc.model.*;
import edu.uchicago.litteken._09final_project.mvc.model.ships.HumanShip;
import lombok.Data;

import java.awt.*;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

@Data
public class CommandCenterGalaga {

    private static final int SHIP_COUNT = 3; //this is the number of lives the player ships gets

    public enum Universe {
        FREE_FLY,
        CENTER,
        BIG,
        HORIZONTAL,
        VERTICAL,
        DARK
    }

    private CommandCenterGalaga.Universe universe = Universe.FREE_FLY;
    private  int numShips;
    private  int level;
    private  long score;
    private  boolean paused;
    private  boolean themeMusic;
    private boolean radar; //to toggle on/off the mini-map
    //this value is used to count the number of frames (full animation cycles) in the game
    private long frame;

    //the falcon is located in the movFriends list, but since we use this reference a lot, we keep track of it in a
    //separate reference. Use final to ensure that the falcon ref always points to the single falcon object on heap.
    //Lombok will not provide setter methods on final members
    private static final int SHIP_CENTER_X = (int) Galaga.DIM.getWidth()/2; //fix the falcon in the center horizontally at the start of the game
    //miniDimHash associates dimension with the Universe.
    private final Map<CommandCenterGalaga.Universe, Dimension> miniDimHash = new HashMap<>(); //not using at this moment


    private final LinkedList<Movable> movFriends = new LinkedList<>();
    private final LinkedList<Movable> movFoes = new LinkedList<>();
    private final LinkedList<Movable> movShips = new LinkedList<>();
    private final LinkedList<Movable> movFloaters = new LinkedList<>();

    private final GameOpsQueue opsQueue = new GameOpsQueue();

    private boolean gameOver = true; //game state variable

    private static CommandCenterGalaga instance = null;

    // Constructor made private
    private CommandCenterGalaga() {}

    //this class maintains game state - make this a singleton.
    public static CommandCenterGalaga getInstance(){
        if (instance == null){
            instance = new CommandCenterGalaga();
        }
        return instance;
    }

    private void setLevelFromEnv(){
        String strLevel = System.getenv("LEVEL");
        String envLevel = (strLevel != null) ? strLevel : "1";
        try {
            setLevel(Integer.parseInt(envLevel) - 1);
        } catch (NumberFormatException e) {
            setLevel(0);
        }
    }


    public void initGalaga(){
        numShips = SHIP_COUNT;
        clearAll();
        setDimHash();
        setLevelFromEnv();
        setScore(0);
        setPaused(false);
        createShips();
        setGameOver(false);
    }

    /**
     * This method initializes the ship the player will use. The goal is to expend it so we have many ships and user can control them as one ship.
     */
    private void createShips()
    {
        int center_x = SHIP_CENTER_X;
        for(int i = 0; i < 1; i++) //currently there is only one ship in the list
        {
            HumanShip ship = new HumanShip(center_x);
            ship.setActive(true);
            center_x += 2 * ship.getRadius();
            movShips.add(ship);
            opsQueue.enqueue(ship, GameOp.Action.ADD);
        }

    }

    private void setDimHash(){
        //initialize with values that define the aspect ratio of the Universe. See checkNewLevel() of Game class.
        miniDimHash.put(CommandCenterGalaga.Universe.FREE_FLY, new Dimension(1,1));
        miniDimHash.put(CommandCenterGalaga.Universe.CENTER, new Dimension(1,1));
        miniDimHash.put(CommandCenterGalaga.Universe.BIG, new Dimension(2,2));
        miniDimHash.put(CommandCenterGalaga.Universe.HORIZONTAL, new Dimension(3,1));
        miniDimHash.put(CommandCenterGalaga.Universe.VERTICAL, new Dimension(1,3));
        miniDimHash.put(CommandCenterGalaga.Universe.DARK, new Dimension(4,4));
    }


    public void incrementFrame(){
        frame = frame < Long.MAX_VALUE ? frame + 1 : 0;
    }

    private void clearAll(){
        movFriends.clear();
        movFoes.clear();
        movShips.clear();
    }

    /**
     * This method will be used to set gameOver variable and will be responsible for exiting the game play
     */
    public void loseShip() {
        numShips--;
        if (numShips < 1) {
            setGameOver(true);
        }
    }

    public Dimension getUniDim(){
        return miniDimHash.get(universe);
    }

}
