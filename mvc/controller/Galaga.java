package edu.uchicago.litteken._09final_project.mvc.controller;

import edu.uchicago.litteken._09final_project.mvc.model.*;
import edu.uchicago.litteken._09final_project.mvc.model.armory.FreeFallEnemyMissile;
import edu.uchicago.litteken._09final_project.mvc.model.armory.DirectedEnemyMissile;
import edu.uchicago.litteken._09final_project.mvc.model.armory.FreezeShipEnemyMissile;
import edu.uchicago.litteken._09final_project.mvc.model.armory.SmallMissileHumanShip;
import edu.uchicago.litteken._09final_project.mvc.model.ships.HumanShip;
import edu.uchicago.litteken._09final_project.mvc.model.ships.AlienShip;
import edu.uchicago.litteken._09final_project.mvc.model.ships.ParalyzerAlienShip;
import edu.uchicago.litteken._09final_project.mvc.model.ships.SniperAlienShip;
import edu.uchicago.litteken._09final_project.mvc.view.GamePanelGalaga;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.LinkedList;
import java.util.Random;

public class Galaga implements Runnable, KeyListener {

    public static final Dimension DIM = new Dimension(1200, 800);

    public static final int OFFSET = (int) DIM.getWidth()/5; //the vertical offset.
    public static final int BOTTOM_OFFSET = (int) DIM.getHeight()/8; //the bottom offset to be used throughout.
    private final GamePanelGalaga gamePanel;
    //this is used throughout many classes.
    public static final Random R = new Random();
    public final static int ANIMATION_DELAY = 40; // milliseconds between frames
    public final static int FRAMES_PER_SECOND = 40;
    private final Thread animationThread;

    //key-codes
    private static final int
            LEFT = 37, // rotate left; left arrow
            RIGHT = 39, // rotate right; right arrow
            PAUSE = 80, // p key
            QUIT = 81, // q key
            UP = 38, // thrust; up arrow
            START = 83, // s key
            FIRE = 32, // space key
            MUTE = 77, // m-key mute
            NUKE = 70, // f-key
            THRUST = 74, // j key
            SHIELD_UP = 76, // l key
            RADAR = 65; // a-key

    // ===============================================
    // ==CONSTRUCTOR
    // ===============================================

    public Galaga()
    {
        gamePanel = new GamePanelGalaga(DIM);
        gamePanel.addKeyListener(this); //Game object implements KeyListener

        animationThread = new Thread(this); // pass the animation thread a runnable object, the Game object
        //set as daemon so as not to block the main thread from exiting
        animationThread.setDaemon(true);
        animationThread.start();

    }

    // ===============================================
    // ==METHODS
    // ===============================================

    public static void main(String[] args) {


        //typical Swing application start; we pass EventQueue a Runnable object.
        EventQueue.invokeLater(Galaga::new);
    }

    @Override
    public void run() {

        // lower animation thread's priority, thereby yielding to the 'Event Dispatch Thread' or EDT
        // thread which listens to keystrokes
        animationThread.setPriority(Thread.MIN_PRIORITY);

        // and get the current time
        long startTime = System.currentTimeMillis();

        // this thread animates the scene
        while (Thread.currentThread() == animationThread) {


            //this call will cause all movables to move() and draw() themselves every ~40ms
            // see GamePanel class for details
            gamePanel.update(gamePanel.getGraphics());

            checkCollisions();
            checkNewLevel();
            //the following check will ensure that the enemy ships fires at regular intervals and not consecutively
            long frameNumber = CommandCenterGalaga.getInstance().getFrame();
            if( !CommandCenterGalaga.getInstance().isGameOver())
            {
                int FIRE_DELAY_ENEMY = 40;
                if(frameNumber % FIRE_DELAY_ENEMY == 0 )
                {
                    fireBasicMissiles();
                } else if(frameNumber % FIRE_DELAY_ENEMY == 15)
                {
                    fireAdvanceMissiles();
                }
            }
            //this method will execute addToGame() and removeFromGame() callbacks on Movable objects
            processGameOpsQueue();
            //keep track of the frame for development purposes
            CommandCenterGalaga.getInstance().incrementFrame();

            // surround the sleep() in a try/catch block
            // this simply controls delay time between
            // the frames of the animation
            try {
                // The total amount of time is guaranteed to be at least ANIMATION_DELAY long.  If processing (update)
                // between frames takes longer than ANIMATION_DELAY, then the difference between startTime -
                // System.currentTimeMillis() will be negative, then zero will be the sleep time
                startTime += ANIMATION_DELAY;

                Thread.sleep(Math.max(0,
                        startTime - System.currentTimeMillis()));
            } catch (InterruptedException e) {
                // do nothing (bury the exception), and just continue, e.g. skip this frame -- no big deal
            }
        } // end while
    } // end run

    /**
     * This void method is called in the main function and trigger fire for basic ships
     */
    private void fireBasicMissiles()
    {
        int numberOfBullets = 2;
        int level = CommandCenterGalaga.getInstance().getLevel();
        LinkedList<Movable> aShips = CommandCenterGalaga.getInstance().getMovFoes();
        for(Movable movable : aShips)
        {
            if(movable instanceof AlienShip&& !(movable instanceof SniperAlienShip) && !(movable instanceof ParalyzerAlienShip))
            {
                //Normal ships
                for(int i = 1; i <= numberOfBullets; i++)
                {
                    CommandCenterGalaga.getInstance().getOpsQueue().enqueue(new FreeFallEnemyMissile(movable, level),
                            GameOp.Action.ADD);
                }
            }
        }
    }

    /**
     * The void  method trigger firing for advance ships. Called inside main function
     */
    private void fireAdvanceMissiles(){
        //available after level 2
        int level = CommandCenterGalaga.getInstance().getLevel();
        if(level < 2) return;

        LinkedList<HumanShip> activeShip = getActiveShips();
        int randomShip = Galaga.R.nextInt(activeShip.size()); //pick a human ship to direct the bullet
        HumanShip humanShip = activeShip.get(randomShip);

        for (Movable foe : CommandCenterGalaga.getInstance().getMovFoes()) {
            if (foe instanceof SniperAlienShip) {
                CommandCenterGalaga.getInstance().getOpsQueue().enqueue(new DirectedEnemyMissile(foe, humanShip),
                        GameOp.Action.ADD);
            }
            else if (foe instanceof ParalyzerAlienShip) {
                if(level > 2 && ((ParalyzerAlienShip) foe).isVisible())
                {
                    CommandCenterGalaga.getInstance().getOpsQueue().enqueue(new FreezeShipEnemyMissile(foe, humanShip),
                            GameOp.Action.ADD);
                }
            }
        }
    }

    private void checkCollisions() {

        //This has order-of-growth of O(FOES * FRIENDS)
        Point pntFriendCenter, pntFoeCenter;
        int radFriend, radFoe;
        for (Movable movFriend : CommandCenterGalaga.getInstance().getMovFriends()) {
            for (Movable movFoe : CommandCenterGalaga.getInstance().getMovFoes()) {

                pntFriendCenter = movFriend.getCenter();
                pntFoeCenter = movFoe.getCenter();
                radFriend = movFriend.getRadius();
                radFoe = movFoe.getRadius();

                //detect collision
                if (pntFriendCenter.distance(pntFoeCenter) < (radFriend + radFoe)) {
                    if(movFoe instanceof FreezeShipEnemyMissile missile && movFriend instanceof HumanShip)
                    {
                        //in this case, neither is added for deletion as the missile is displayed on top of the ship
                        //this ship is frozen, but it does not lose a life when colliding with this missile type
                        //after this step a timer start that sets expiry for foe so we remove it automatically
                        missile.fixMissilePosition(movFriend);

                    } else {
                        //enqueue the friend
                        CommandCenterGalaga.getInstance().getOpsQueue().enqueue(movFriend, GameOp.Action.REMOVE);
                        //enqueue the foe
                        CommandCenterGalaga.getInstance().getOpsQueue().enqueue(movFoe, GameOp.Action.REMOVE);
                    }
                }
            }//end inner for
        }//end outer for

        //check for collisions between falcon and floaters. Order of growth of O(FLOATERS)
        //we only have one ship in the game currently so we can get the first from the list
        Movable humanShip = null;
        if(!CommandCenterGalaga.getInstance().getMovShips().isEmpty()){
            humanShip = CommandCenterGalaga.getInstance().getMovShips().getFirst();
        }

        if(humanShip != null)
        {
            Point pntFalCenter = humanShip.getCenter();
            int radFalcon = humanShip.getRadius();

            Point pntFloaterCenter;
            int radFloater;
            for (Movable movFloater : CommandCenterGalaga.getInstance().getMovFloaters()) {
                pntFloaterCenter = movFloater.getCenter();
                radFloater = movFloater.getRadius();
                //detect collision
                if (pntFalCenter.distance(pntFloaterCenter) < (radFalcon + radFloater)) {
                    //enqueue the floater
                    CommandCenterGalaga.getInstance().getOpsQueue().enqueue(movFloater, GameOp.Action.REMOVE);
                }//end if
            }//end for
        }//end if
    }//end meth

    //This method adds and removes movables to/from their respective linked-lists.
    private void processGameOpsQueue() {

        //deferred mutation: these operations are done AFTER we have completed our collision detection to avoid
        // mutating the movable linkedlists while iterating them above.
        while (!CommandCenterGalaga.getInstance().getOpsQueue().isEmpty()) {

            GameOp gameOp = CommandCenterGalaga.getInstance().getOpsQueue().dequeue();

            //given team, determine which linked-list this object will be added-to or removed-from
            LinkedList<Movable> list;
            Movable mov = gameOp.getMovable();
            switch (mov.getTeam()) {
                case FOE:
                    list = CommandCenterGalaga.getInstance().getMovFoes();
                    break;
                case FRIEND:
                    list = CommandCenterGalaga.getInstance().getMovFriends();
                    break;
                case FLOATER:
                default:
                    list = CommandCenterGalaga.getInstance().getMovFloaters();
            }

            //pass the appropriate linked-list from above
            //this block will execute the addToGame() or removeFromGame() callbacks in the Movable models.
            GameOp.Action action = gameOp.getAction();
            if (action == GameOp.Action.ADD)
                mov.addToGame(list);
            else //REMOVE
                mov.removeFromGame(list);

        }//end while
    }

    private boolean isLevelClear() {
        //if there are no more Asteroids on the screen
        boolean aliensFree = true;
        for (Movable movFoe : CommandCenterGalaga.getInstance().getMovFoes()) {
            if (movFoe instanceof AlienShip ) {
                aliensFree = false;
                break;
            }
        }
        return aliensFree;
    }

    private void checkNewLevel() {

        //short-circuit if level not yet cleared
        if (!isLevelClear())
        {
            return;
        }

        //currentLevel will be zero at beginning of game
        int level = CommandCenterGalaga.getInstance().getLevel();
        //award some points for having cleared the previous level
        CommandCenterGalaga.getInstance().setScore(CommandCenterGalaga.getInstance().getScore() + (10_000L * level));

        //Set universe according to mod of level - cycle through universes
        int ordinal = level % CommandCenterGalaga.Universe.values().length;
        CommandCenterGalaga.getInstance().setUniverse(CommandCenterGalaga.Universe.FREE_FLY);
        //players will need radar in the big universes, but they can still toggle it off
        CommandCenterGalaga.getInstance().setRadar(ordinal > 1);

        //bump the level up
        level = level + 1;
        spawnEnemies(level);
        CommandCenterGalaga.getInstance().setLevel(level);

        //update the shield count after every cleared level
        increaseTheShieldCount();

    }

    /**
     * this void  methods increase the number of shield every time the player reaches the next level
     */
    private void increaseTheShieldCount(){
        LinkedList<HumanShip> activeShips = getActiveShips();
        for(HumanShip movShip : activeShips)
        {
            movShip.setShield(movShip.getShield() + 1);
        }
    }

    /**
     * This method is called everytime the player reaches next level. It is responsible for spawning of enemies
     * @param level the level number
     */
    private void spawnEnemies(int level) {

        int basicEnemyShip = 4; //only four basic ships
        int sniperShips = 2; // two sniper ships
        while (basicEnemyShip-- > 0) {
            CommandCenterGalaga.getInstance().getOpsQueue().enqueue(new AlienShip(), GameOp.Action.ADD);
        }
        //Sniper joins the game after level 1
        if(level > 1)
        {
            while ( sniperShips-- > 0) {
                CommandCenterGalaga.getInstance().getOpsQueue().enqueue(new SniperAlienShip(), GameOp.Action.ADD);

            }
        }
        //there is only one Paralyzer ship in the game. joins the game at level threee
        if (level > 2) {
            CommandCenterGalaga.getInstance().getOpsQueue().enqueue(new ParalyzerAlienShip(), GameOp.Action.ADD);
        }
    }

    /**
     * This method returns the number of ships HumanShips that we currently in the game. The Idea was to have more than
     * one humanShip that player can control but currently there is only one HumanShip which is marked as active
     * @return list of active HumanShips
     */
    private LinkedList<HumanShip> getActiveShips()
    {
        LinkedList<HumanShip> activeShips = new LinkedList<>();
        for(Movable movShip : CommandCenterGalaga.getInstance().getMovShips())
        {
            HumanShip activeShip = (HumanShip) movShip;
            if(activeShip.isActive())
            {
                activeShips.add(activeShip);
            }
        }
        return activeShips;
    }
    // ===============================================
    // KEYLISTENER METHODS
    // ===============================================

    @Override
    public void keyPressed(KeyEvent e) {
        LinkedList<HumanShip> activeShips = getActiveShips();
        int keyCode = e.getKeyCode();
        switch (keyCode) {
            case FIRE:
            {
                for(HumanShip movShip : activeShips)
                {
                    //only fire is the player ship is not frozen
                    if(!movShip.isFrozen())
                    {
                        CommandCenterGalaga.getInstance().getOpsQueue().enqueue(new SmallMissileHumanShip(movShip), GameOp.Action.ADD);
                    }
                }
            }
                break;
            case THRUST:
                SoundLoader.playSound("whitenoise_loop.wav");
                break;
            case RIGHT:
            {
                for(HumanShip movShip : activeShips)
                {
                    movShip.moveRight();
                }
            }
                break;
            case LEFT:
            {
                for(HumanShip movShip : activeShips)
                {
                    movShip.moveLeft();
                }
            }
                break;
            case SHIELD_UP:
            {
                for(HumanShip movShip : activeShips)
                {

                    if(!movShip.isFrozen())
                    {
                        //check if already shield up do nothing
                        if(!movShip.isSHIELD_ACTIVE())
                        {
                            movShip.setSHIELD_ACTIVE(true);
                            movShip.setShield(movShip.getShield() - 1); //reduce the shield number since it has been consumed
                            SoundLoader.playSound("shieldup.wav");
                        }
                    }
                }
            }
            break;
            default:
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();
        //show the key-code in the console
        if (keyCode == START && CommandCenterGalaga.getInstance().isGameOver()) {
            SoundLoader.playSound("start.wav");
            CommandCenterGalaga.getInstance().initGalaga();
            return;
        }

        switch (keyCode) {
            case UP:
                SoundLoader.stopSound("whitenoise_loop.wav");
                break;
            case PAUSE:
                CommandCenterGalaga.getInstance().setPaused(!CommandCenterGalaga.getInstance().isPaused());
                break;
            case QUIT:
                System.exit(0);
                break;
            case RADAR:
                //toggle the boolean switch
                CommandCenterGalaga.getInstance().setRadar(!CommandCenterGalaga.getInstance().isRadar());
                break;
            case MUTE:
                //if music is currently playing, then stop
                if (CommandCenterGalaga.getInstance().isThemeMusic()) {
                    SoundLoader.stopSound("dr_loop.wav");
                } else { //else not playing, then play
                    SoundLoader.playSound("dr_loop.wav");
                }
                //toggle the boolean switch
                CommandCenterGalaga.getInstance().setThemeMusic(!CommandCenterGalaga.getInstance().isThemeMusic());
                break;
            default:
                break;

        }

    }

    @Override
    // does nothing, but we need it b/c of KeyListener contract
    public void keyTyped(KeyEvent e) {
    }

}
