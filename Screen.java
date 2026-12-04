import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;

public class Screen extends JPanel implements KeyListener {
    private static final double stuckSpeed = 3.5;

    private Car[] cars = new Car[2];
    private Traffic traffic;
    //arrow keys for player one
    private boolean upHeld, downHeld, leftArrow, rightArrow;
    //wasd for player two
    private boolean wHeld, sHeld, aHeld, dHeld;

    private double[] speed = new double[2];
    private double[] distance = new double[2];
    private int[] boostsLeft = new int[2];
    private int[] boostTime = new int[2];
    private int[] cooldown = new int[2];
    private int[] lastHits = new int[2];

    private int raceLength = 1800;
    private double roadOffset;
    private double treeOffset;
    private int padY;
    private int padLane;
    private int raceState; //mode 0 = start, 1 = race, 2 = results
    private int winner;
    private int frames;

    private Color blue = new Color(0, 0, 255);
    private Color darkBlue = new Color(0, 0, 178);
    private Color yellow = new Color(255, 255, 0);
    private Color gray = new Color(128, 128, 128);
    private Color white = new Color(255, 255, 255);
    private Color cyan = new Color(0, 255, 255);
    private Color black = new Color(0, 0, 0);
    private Color darkGray = new Color(64, 64, 64);
    private Color grass = new Color(55, 145, 55);
    private Color trees = new Color(25, 100, 40);

    public Screen() {
        setFocusable(true);
        addKeyListener(this);
        reset();
    }

    //set up both cars again
    private void reset() {
        cars[0] = new Car(376, 400);
        cars[1] = new Car(456, 400);
        cars[1].setBodyColors(blue, darkBlue);


        traffic = new Traffic();
        for (int p = 0; p < cars.length; p++) {
            speed[p] = 7;
            distance[p] = 0;
            boostsLeft[p] = 1;
            boostTime[p] = 0;
            cooldown[p] = 0;
            lastHits[p] = 0;
        }
        roadOffset = 0;
        treeOffset = 0;
        padY = -150;
        padLane = 1;
        frames = 0;
        winner = -1;
        raceState = 0;
        upHeld = false;
        downHeld = false;
        leftArrow = false;
        rightArrow = false;

        wHeld = false;
        sHeld = false;
        aHeld = false;
        dHeld = false;
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(800, 600);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawRoad(g);
        traffic.draw(g);
        drawPad(g);
        drawCars(g);
        drawStats(g);

        if (raceState == 0) {
            drawStart(g);
        } else if (raceState == 2) {
            drawResults(g);
        }
    }

    private void drawCars(Graphics g) {
        for (int p = 0; p < cars.length; p++) {
            Car car = cars[p];
            if (boostTime[p] > 0) {
                g.setColor(yellow);
                g.fillRect(car.getX() + 12, car.getY() + 80, 7, 15);
                g.fillRect(car.getX() + 29, car.getY() + 80, 7, 15);
            }
            car.draw(g);
        }
    }

    //grass, road and lane lines
    private void drawRoad(Graphics g) {
        g.setColor(grass);
        g.fillRect(0, 0, 800, 600);
        g.setColor(gray);
        g.fillRect(200, 0, 400, 600);
        g.setColor(white);
        g.fillRect(200, 0, 5, 600);
        g.fillRect(595, 0, 5, 600);
        for (int y = -60 + (int)roadOffset; y < 600; y += 60) {
            for (int lane = 1; lane < 5; lane++) {
                g.fillRect(200 + lane * 80, y, 4, 30);
            }
        }
        g.setColor(trees);
        for (int y = -80 + (int)treeOffset; y < 600; y += 100) {
            g.fillOval(85, y, 35, 35);
            g.fillOval(680, y, 35, 35);
        }
    }



    private void drawPad(Graphics g) {
        int x = 216 + padLane * 80;
        g.setColor(cyan);
        g.fillRect(x, padY, 48, 36);
        g.setColor(black);
        g.drawString("B", x + 19, padY + 24);
    }

    //one stats box per player
    private void drawStats(Graphics g) {
        for (int p = 0; p < cars.length; p++) {
            int x = 10;
            if (p == 1) {
                x = 610;
            }
            g.setColor(black);
            g.fillRect(x, 10, 180, 118);
            g.setColor(white);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("PLAYER " + (p + 1), x + 10, 30);
            g.drawString("Speed: " + (int)(speed[p] * 20), x + 10, 50);
            g.drawString("Distance: " + (int)distance[p] + "/" + raceLength, x + 10, 70);
            g.drawString("Hits: " + traffic.getHits(p), x + 10, 90);
            if (boostTime[p] > 0) {
                g.drawString("BOOSTING", x + 10, 110);
            } else if (cooldown[p] > 0) {
                g.drawString("Cooling: " + cooldown[p], x + 10, 110);
            } else {
                g.drawString("Boosts: " + boostsLeft[p], x + 10, 110);
            }
        }
    }

    private void drawStart(Graphics g) {
        g.setColor(darkGray);
        g.fillRect(130, 160, 540, 300);
        g.setColor(white);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("APEX RACER", 260, 220);
        g.setFont(new Font("Arial", Font.PLAIN, 19));
        g.drawString("First player to " + raceLength + " wins!", 260, 270);
        g.drawString("Player 1 - arrow keys, m for boosting", 260, 310);
        g.drawString("P2: WASd, space for boost", 260, 340);
        g.drawString("Collect B pads for more.", 245, 380);
        g.drawString("enter to start", 310, 425);
    }

    private void drawResults(Graphics g) {
        g.setColor(darkGray);
        g.fillRect(130, 160, 540, 300);
        g.setColor(white);
        g.setFont(new Font("Arial", Font.BOLD, 35));
        g.drawString("PLAYER " + (winner + 1) + " WINS!", 240, 225);
        g.setFont(new Font("Arial", Font.PLAIN, 20));
        g.drawString("Time: " + frames / 60 + " seconds", 300, 280);
        g.drawString("P1: " + (int)distance[0] + " m, " +
                traffic.getHits(0) + " hits", 270, 325);
        g.drawString("P2: " + (int)distance[1] + " m, " +
                traffic.getHits(1) + " hits", 270, 355);
        g.drawString("Press ENTER to race again", 285, 415);
    }

    //update and redraw each frame
    public void animate() {
        while (true) {
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                return;
            }
            if (raceState == 1) {
                update();
            }
            repaint();
        }
    }

    private void update() {
        frames++;
        changeSpeed(0, upHeld, downHeld);
        changeSpeed(1, wHeld, sHeld);
        steerCar(0, leftArrow, rightArrow);
        steerCar(1, aHeld, dHeld);

        showLead();
        moveTraffic();
        updateBoostPad();
        updateDistance();
    }


    private void showLead() {
        //limit the lead to 70 pixels
        int leadPixels = (int)((distance[0] - distance[1]) * 0.3);
        if (leadPixels > 70) {
            leadPixels = 70;
        }
        if (leadPixels < -70) {
            leadPixels = -70;
        }
        slideY(0, 400 - leadPixels);
        slideY(1, 400 + leadPixels);
    }

    private void slideY(int player, int targetY) {
        Car car = cars[player];
        int x = car.getX();
        int y = car.getY();
        int direction = 0;
        if (targetY < y) {
            direction = -1;
        } else if (targetY > y) {
            direction = 1;
        }
        //stay behind traffic as the lead changes
        if (direction > 0 && traffic.isPlayerBlocked(car)) {
            return;
        }
        //check one pixel at a time
        for (int pixels = 0; pixels < car.getSpeed() && y != targetY; pixels++) {
            int nextY = y + direction;
            if (!canMoveCar(player, x, nextY, false)) {
                break;
            }
            y = nextY;
        }
        car.setPosition(x, y);
    }

    private void moveTraffic() {
        double roadSpeed = (speed[0] + speed[1]) / 2;
        double scrollStep = roadSpeed * 0.4;
        roadOffset += scrollStep;
        treeOffset += scrollStep;
        //Wrap each offset at its drawing spacing and keep any extra movement.
        if (roadOffset >= 60) {
            roadOffset -= 60;
        }
        if (treeOffset >= 100) {
            treeOffset -= 100;
        }
        traffic.update(roadSpeed, cars);
        for (int p = 0; p < cars.length; p++) {
            int hits = traffic.getHits(p);
            if (hits > lastHits[p]) {
                speed[p] *= 0.5;
                lastHits[p] = hits;
            }
            if (traffic.isPlayerBlocked(cars[p])) {
                speed[p] = Math.min(speed[p], stuckSpeed);
            }
        }
        for (int p = 0; p < cars.length; p++) {
            int otherP = 1 - p;
            Car car = cars[p];
            Car other = cars[otherP];
            if (car.getY() == other.getY() + other.getHeight() &&
                    wouldOverlap(car, other, car.getX(), car.getY() - 1)) {
                speed[p] = Math.min(speed[p], speed[otherP]);
            }
        }
    }

    private void updateBoostPad() {
        padY += 3; //slower than the traffic cars
        int padX = 216 + padLane * 80;
        for (int p = 0; p < cars.length; p++) {
            Car car = cars[p];
            if (car.getX() < padX + 48 && car.getX() + car.getWidth() > padX &&
                car.getY() < padY + 36 && car.getY() + car.getHeight() > padY) {
                if (boostsLeft[p] < 2) {
                    boostsLeft[p]++;
                }
                resetPad();
                break;
            }
        }
        if (padY > 600) {
            resetPad();
        }
    }

    private void resetPad() {
        padY = -200;
        padLane = (int)(Math.random() * 5);
    }


    //check who reached the finish
    private void updateDistance() {
        for (int p = 0; p < cars.length; p++) {
            distance[p] += speed[p] * 0.09;
        }
        if (distance[0] >= raceLength || distance[1] >= raceLength) {
            if (distance[0] >= distance[1]) {
                winner = 0;
            } else {
                winner = 1;
            }
            raceState = 2;
        }
    }


    private void changeSpeed(int player, boolean accelerate, boolean brake) {
        if (accelerate) {
            speed[player] += 0.15;
        } else if (brake) {
            speed[player] -= 0.3;
        } else {
            speed[player] -= 0.03;
        }

        if (boostTime[player] > 0) {
            boostTime[player]--;
            //start cooldown when boost ends
            if (boostTime[player] == 0) {
                cooldown[player] = 100;
            }
        } else if (cooldown[player] > 0) {
            cooldown[player]--;
        }

        int maxSpeed = 15;
        if (boostTime[player] > 0) {
            maxSpeed = 21;
        }
        if (speed[player] > maxSpeed) {
            speed[player] = maxSpeed;
        }
        if (speed[player] < 0) {
            speed[player] = 0;
        }
    }

    private void steerCar(int player, boolean goLeft, boolean goRight) {
        Car car = cars[player];
        if (goLeft) {
            int x = car.getX() - car.getSpeed();
            if (canMoveCar(player, x, car.getY(), true)) {
                car.moveLeft();
            }
        }
        if (goRight) {
            int x = car.getX() + car.getSpeed();
            if (canMoveCar(player, x, car.getY(), true)) {
                car.moveRight();
            }
        }
    }

    private boolean canMoveCar(int player, int x, int y, boolean countHit) {
        Car car = cars[player];
        Car other = cars[1 - player];
        //only traffic adds to the hit count
        if (wouldOverlap(car, other, x, y)) {
            return false;
        }
        return traffic.canMoveTo(cars, player, x, y, countHit);
    }

    private boolean wouldOverlap(Car car, Car other, int x, int y) {
        return x < other.getX() + other.getWidth() &&
               x + car.getWidth() > other.getX() &&
               y < other.getY() + other.getHeight() &&
               y + car.getHeight() > other.getY();
    }

    private void useBoost(int player) {
        if (boostsLeft[player] > 0 && boostTime[player] == 0 && cooldown[player] == 0) {
            boostsLeft[player]--;
            boostTime[player] = 120;
            speed[player] += 5;
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == 10 && raceState != 1) { //enter
            reset();
            raceState = 1;
        }
        if (raceState != 1) {
            return;
        }
        setKeyHeld(code, true);
        if (code == 77) { //m
            useBoost(0);
        }
        if (code == 32) { //space
            useBoost(1);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        setKeyHeld(e.getKeyCode(), false);
    }



    private void setKeyHeld(int code, boolean held) {
        if (code == 38) { //up arrow
            upHeld = held;
        } else if (code == 40) { //down arrow
            downHeld = held;
        } else if (code == 37) { //left arrow
            leftArrow = held;
        } else if (code == 39) { //right arrow
            rightArrow = held;
        } else if (code == 87) { //w
            wHeld = held;
        } else if (code == 83) { //s
            sHeld = held;
        } else if (code == 65) { //a
            aHeld = held;
        } else if (code == 68) { //d
            dHeld = held;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}
}
