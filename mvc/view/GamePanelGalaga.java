package edu.uchicago.litteken._09final_project.mvc.view;

import edu.uchicago.litteken._09final_project.mvc.controller.*;
import edu.uchicago.litteken._09final_project.mvc.model.ships.AlienShip;
import edu.uchicago.litteken._09final_project.mvc.model.ships.HumanShip;
import edu.uchicago.litteken._09final_project.mvc.model.Movable;
import edu.uchicago.litteken._09final_project.mvc.model.prime.PolarPoint;
import edu.uchicago.litteken._09final_project.mvc.model.ships.ParalyzerAlienShip;

import java.awt.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;


public class GamePanelGalaga extends Panel {

    // ==============================================================
    // FIELDS
    // ==============================================================
    private final Font fontNormal = new Font("SansSerif", Font.BOLD, 12);
    private final Font fontBig = new Font("SansSerif", Font.BOLD + Font.ITALIC, 36);
    private final DecimalFormat decimalFormat = new DecimalFormat("#,###");
    private FontMetrics fontMetrics;
    private int fontWidth;
    private int fontHeight;

    //used to draw number of ships remaining
    private final Point[] pntShipsRemaining;

    private final Point[] pntShieldsRemaining; //the points array for shield

    //used for double-buffering
    private Image imgOff;
    private Graphics grpOff;



    // ==============================================================
    // CONSTRUCTOR
    // ==============================================================

    public GamePanelGalaga(Dimension dim) {

        GameFrame gameFrame = new GameFrame();

        gameFrame.getContentPane().add(this);

        // Robert Alef's awesome falcon design
        List<Point> listShip = new ArrayList<>();
        listShip.add(new Point(0,9));
        listShip.add(new Point(-1, 6));
        listShip.add(new Point(-1,3));
        listShip.add(new Point(-4, 1));
        listShip.add(new Point(4,1));
        listShip.add(new Point(-4,1));
        listShip.add(new Point(-4, -2));
        listShip.add(new Point(-1, -2));
        listShip.add(new Point(-1, -9));
        listShip.add(new Point(-1, -2));
        listShip.add(new Point(-4, -2));
        listShip.add(new Point(-10, -8));
        listShip.add(new Point(-5, -9));
        listShip.add(new Point(-7, -11));
        listShip.add(new Point(-4, -11));
        listShip.add(new Point(-2, -9));
        listShip.add(new Point(-2, -10));
        listShip.add(new Point(-1, -10));
        listShip.add(new Point(-1, -9));
        listShip.add(new Point(1, -9));
        listShip.add(new Point(1, -10));
        listShip.add(new Point(2, -10));
        listShip.add(new Point(2, -9));
        listShip.add(new Point(4, -11));
        listShip.add(new Point(7, -11));
        listShip.add(new Point(5, -9));
        listShip.add(new Point(10, -8));
        listShip.add(new Point(4, -2));
        listShip.add(new Point(1, -2));
        listShip.add(new Point(1, -9));
        listShip.add(new Point(1, -2));
        listShip.add(new Point(4,-2));
        listShip.add(new Point(4, 1));
        listShip.add(new Point(1, 3));
        listShip.add(new Point(1,6));
        listShip.add(new Point(0,9));


        pntShipsRemaining = listShip.toArray(new Point[0]);

        pntShieldsRemaining = new Point[] {
                new Point(-25, -40),  // top-left
                new Point( 25, -40),  // top-right
                new Point( 25,  10),  // mid-right
                new Point(  0,  40),  // bottom tip (triangle)
                new Point(-25,  10)   // mid-left
        };

        gameFrame.pack();
        initFontInfo();
        gameFrame.setSize(dim);
        //change the name of the game-frame to your game name
        gameFrame.setTitle("Galaga");
        gameFrame.setResizable(false);
        gameFrame.setVisible(true);
        setFocusable(true);
    }


    // ==============================================================
    // METHODS
    // ==============================================================

    private void drawGameStatus(final Graphics graphics){

        graphics.setColor(Color.BLACK);
        graphics.setFont(fontNormal);
        final int OFFSET_LEFT = 220;


        //draw the level upper-right corner
        String levelText = "Level : [" + CommandCenterGalaga.getInstance().getLevel() + "]  " +
                CommandCenterGalaga.getInstance().getUniverse().toString().replace('_', ' ');
        graphics.drawString(levelText, Galaga.DIM.width - OFFSET_LEFT, fontHeight); //upper-right corner
        graphics.drawString("Score : " + decimalFormat.format(CommandCenterGalaga.getInstance().getScore()),
                Galaga.DIM.width - OFFSET_LEFT,
                fontHeight * 2);

        //build the status string array with possible messages in middle of screen
        List<String> statusArray = new ArrayList<>();
        statusArray.add(levelText);

        //draw the statusArray strings to middle of screen
        displayTextOnScreen(graphics, statusArray.toArray(new String[0]));



    }

    //this is used for development, you can remove it from your final game
    private void drawNumFrame(Graphics g) {
        g.setColor(Color.white);
        g.setFont(fontNormal);
        g.drawString("FRAME[JAVA]:" + CommandCenterGalaga.getInstance().getFrame(), fontWidth,
                Galaga.DIM.height  - (fontHeight + 22));

    }

    /**
     * This method is responsible for drawing the health meter displayed at the top of every ships in the game
     * @param g
     */
    private void drawHealthMeterShips(Graphics g){
        LinkedList<Movable> ships = CommandCenterGalaga.getInstance().getMovFoes();
        for(Movable ship : ships){
            if(ship instanceof AlienShip shp)
            {
                if(!(shp instanceof ParalyzerAlienShip pship) || pship.isVisible())
                {
                    double fraction = 1.0 - ((double) shp.getHitCount() / shp.getMaxHealth());
                    fraction = Math.max(0.0, Math.min(1.0, fraction));  // clamp
                    drawMeter(g, ship.getCenter(), ship.getRadius(), fraction);
                }
            }
        }
        //Right now we only have one ship so we can use getFirst
        Movable humanShip = CommandCenterGalaga.getInstance().getMovShips().getFirst();
        if(humanShip instanceof HumanShip shp)
        {
            if(shp.isSHIELD_ACTIVE() && !shp.isFrozen())
            {
                double fraction = 1.0 - ((double) shp.getHitCount() / HumanShip.SHIELD_CAPACITY);
                fraction = Math.max(0.0, Math.min(1.0, fraction));  // clamp
                drawMeter(g, humanShip.getCenter(), humanShip.getRadius(), fraction);
            }

        }
    }

    private void drawMeter(Graphics g, Point p, int r, double fraction)
    {
        int width = 2 * r;
        int xVal = p.x - r;
        int yVal = p.y - r - 10;

        int filledWidth = (int) Math.round(width * fraction);
        g.setColor(Color.LIGHT_GRAY);
        g.fillRect(xVal, yVal, filledWidth, 10);
        g.setColor(Color.DARK_GRAY);
        g.drawRect(xVal, yVal, width, 10);
    }

    @Override
    public void update(Graphics g) {

        // The following "off" vars are used for the off-screen double-buffered image.
        imgOff = createImage(Galaga.DIM.width, Galaga.DIM.height);
        //get its graphics context
        grpOff = imgOff.getGraphics();

        //fill the entire off-screen image with black background
        grpOff.setColor(Color.BLACK);
        grpOff.fillRect(Galaga.OFFSET, 0, Galaga.DIM.width - 2 * Galaga.OFFSET, Galaga.DIM.height);

        //this is used for development, you may remove drawNumFrame() in your final game.
        drawNumFrame(grpOff);

        if (CommandCenterGalaga.getInstance().isGameOver()) {
            displayTextOnScreen(grpOff,
                    "GAME OVER",
                    "use left or right arrow key to move",
                    "use the space bar to fire",
                    "'S' to Start",
                    "'P' to Pause",
                    "'Q' to Quit",
                    "'M' to toggle music",
                    "'L' to shield up"

            );
        } else if (CommandCenterGalaga.getInstance().isPaused()) {

            displayTextOnScreen(grpOff, "Game Paused");

        }
        //playing and not paused!
        else {

            moveDrawMovables(grpOff,
                    CommandCenterGalaga.getInstance().getMovFloaters(),
                    CommandCenterGalaga.getInstance().getMovFoes(),
                    CommandCenterGalaga.getInstance().getMovFriends());

            drawNumberShipsAndShieldsRemaining(grpOff);
            drawHealthMeterShips(grpOff);
            drawGameStatus(grpOff);

        }

        //after drawing all the movables or text on the offscreen-image, copy it in one fell-swoop to graphics context
        // of the game panel, and show it for ~40ms. If you attempt to draw sprites directly on the gamePanel, e.g.
        // without the use of a double-buffered off-screen image, you will see flickering.
        g.drawImage(imgOff, 0, 0, this);
    }


    //this method causes all sprites to move and draw themselves. This method takes a variable number of teams.
    @SafeVarargs
    private final void moveDrawMovables(final Graphics g, List<Movable>... teams) {

        for (List<Movable> team : teams) {
            for (Movable mov : team) {
                mov.move();
                mov.draw(g);
            }
        }

    }


    /**
     * This methods draw the ships and shields remaining on the right and left, at the bottom of the screen
     * @param g
     */
    private void drawNumberShipsAndShieldsRemaining(Graphics g) {
        int numShips = CommandCenterGalaga.getInstance().getNumShips();
        while (numShips > 1) {
            drawOneShip(g, numShips--, pntShipsRemaining);
        }
        Movable first = CommandCenterGalaga.getInstance().getMovShips().peekFirst();
        if (first instanceof HumanShip ship) {
            int shields = ship.getShield();
            while (shields > 0) {
                drawOneShield(g, shields--, pntShieldsRemaining);
            }

        }
    }

    /**
     * This method draws a single shield on the screen
     * @param g
     * @param offSet
     * @param points
     */
    private void drawOneShield(Graphics g, int offSet, Point[] points) {
        //draw on the left bottom side but inside the play screen
        g.setColor(Color.getHSBColor(0.5f, 1.0f, 1.0f));   // bright cyan  // bright cyan

        final int SHIELD_RADIUS = 14;
        final int X_POS = Galaga.OFFSET + (27 * offSet);
        final int Y_POS = Galaga.DIM.height - Galaga.BOTTOM_OFFSET/2;

        rendorVector(g, X_POS, Y_POS, SHIELD_RADIUS, points, true, 270);
    }

    /**
     * This method draw a ship on the screen
     * @param g
     * @param offSet
     * @param points
     */
    private void drawOneShip(Graphics g, int offSet, Point[] points) {

        g.setColor(Color.GREEN);

        final int SHIP_RADIUS = 15;
        final int X_POS = Galaga.DIM.width - Galaga.OFFSET - (27 * offSet);
        final int Y_POS = Galaga.DIM.height - Galaga.BOTTOM_OFFSET/2;

        rendorVector(g, X_POS, Y_POS, SHIP_RADIUS, points, false, 90);
    }

    private void rendorVector(Graphics g, int x, int y, int r, Point[] points, boolean isFill, int orientation){
        //the reason we convert to polar-points is that it's much easier to rotate polar-points.
        List<PolarPoint> polars = Utils.cartesiansToPolars(points);

        Function<PolarPoint, PolarPoint> rotatePolarBy90 =
                pp -> new PolarPoint(
                        pp.getR(),
                        pp.getTheta() + Math.toRadians(orientation) //rotated Theta
                );

        Function<PolarPoint, Point> polarToCartesian =
                pp -> new Point(
                        (int)  (pp.getR() * r * Math.sin(pp.getTheta())),
                        (int)  (pp.getR() * r * Math.cos(pp.getTheta())));

        Function<Point, Point> adjustForLocation =
                pnt -> new Point(
                        pnt.x + x,
                        pnt.y + y);

        int[] xs = polars.stream()
                .map(rotatePolarBy90)
                .map(polarToCartesian)
                .map(adjustForLocation)
                .map(pnt -> pnt.x)
                .mapToInt(Integer::intValue)
                .toArray();

        int[] ys = polars.stream()
                .map(rotatePolarBy90)
                .map(polarToCartesian)
                .map(adjustForLocation)
                .map(pnt -> pnt.y)
                .mapToInt(Integer::intValue)
                .toArray();

        if(isFill)
        {
            g.fillPolygon(xs, ys, xs.length);
        }
        g.drawPolygon(xs, ys, xs.length);
        /*
        g.drawPolygon(

                polars.stream()
                        .map(rotatePolarBy90)
                        .map(polarToCartesian)
                        .map(adjustForLocation)
                        .map(pnt -> pnt.x)
                        .mapToInt(Integer::intValue)
                        .toArray(),

                polars.stream()
                        .map(rotatePolarBy90)
                        .map(polarToCartesian)
                        .map(adjustForLocation)
                        .map(pnt -> pnt.y)
                        .mapToInt(Integer::intValue)
                        .toArray(),

                polars.size());

         */

    }

    private void initFontInfo() {
        Graphics g = getGraphics();            // get the graphics context for the panel
        g.setFont(fontNormal);                        // take care of some simple font stuff
        fontMetrics = g.getFontMetrics();
        fontWidth = fontMetrics.getMaxAdvance();
        fontHeight = fontMetrics.getHeight();
        g.setFont(fontBig);                    // set font info
    }


    // This method draws some text to the middle of the screen
    private void displayTextOnScreen(final Graphics graphics, String... lines) {

        //AtomicInteger is safe to pass into a stream
        final AtomicInteger spacer = new AtomicInteger(0);
        Arrays.stream(lines)
                .forEach(str ->
                            graphics.drawString(str, (Galaga.DIM.width - fontMetrics.stringWidth(str)) / 2,
                                    Galaga.DIM.height / 4 + fontHeight + spacer.getAndAdd(40))

                );


    }


}
