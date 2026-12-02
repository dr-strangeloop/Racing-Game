import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;

public class Screen extends JPanel implements KeyListener {
    private static final double BLOCKED_SPEED = 3.5;

    private Car[] players = new Car[2];
    private Traffic traffic;
    private boolean p1Accelerating, p1Braking, p1Left, p1Right;
    private boolean p2Accelerating, p2Braking, p2Left, p2Right;

    // Race data for each player.
    private double[] speed = new double[2];
    private double[] distance = new double[2];
    private int[] charges = new int[2];
    private int[] boostTime = new int[2];
    private int[] cooldown = new int[2];
    private int[] lastHits = new int[2];

    private int raceLength = 1800;
    private double roadOffset;
    private int padY;
    private int padLane;
    private int state; // 0 = start, 1 = race, 2 = results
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

    private void reset() {
        players[0] = new Car(376, 400);
        players[1] = new Car(456, 400);
        players[1].setBodyColors(blue, darkBlue, blue);


        traffic = new Traffic();
        for (int playerNumber = 0; playerNumber < players.length; playerNumber++) {
            speed[playerNumber] = 7;
            distance[playerNumber] = 0;
            charges[playerNumber] = 1;
            boostTime[playerNumber] = 0;
            cooldown[playerNumber] = 0;
            lastHits[playerNumber] = 0;
        }
        roadOffset = 0;
        padY = -150;
        padLane = 1;
        frames = 0;
        winner = -1;
        state = 0;
        p1Accelerating = false;
        p1Braking = false;
        p1Left = false;
        p1Right = false;

        p2Accelerating = false;
        p2Braking = false;
        p2Left = false;
        p2Right = false;
    }

    public Dimension getPreferredSize() {
        return new Dimension(800, 600);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawRoad(g);
        traffic.draw(g);
        drawPad(g);
        drawPlayers(g);
        drawStats(g);

        if (state == 0) {
            drawStart(g);
        } else if (state == 2) {
            drawResults(g);
        }
    }

    private void drawPlayers(Graphics g) {
        for (int playerNumber = 0; playerNumber < players.length; playerNumber++) {
            Car car = players[playerNumber];
            if (boostTime[playerNumber] > 0) {
                g.setColor(yellow);
                g.fillRect(car.getX() + 12, car.getY() + 80, 7, 15);
                g.fillRect(car.getX() + 29, car.getY() + 80, 7, 15);
            }
            car.draw(g);
        }
    }

    private void drawRoad(Graphics g) {
        g.setColor(grass);
        g.fillRect(0, 0, 800, 600);
        g.setColor(gray);
        g.fillRect(200, 0, 400, 600);
        g.setColor(white);
        g.fillRect(200, 0, 5, 600);
        g.fillRect(595, 0, 5, 600);
        for (int y = -60; y < 600; y += 60) {
            for (int lane = 1; lane < 5; lane++) {
                g.fillRect(200 + lane * 80, y + (int)roadOffset % 60, 4, 30);
            }
        }
        g.setColor(trees);
        for (int y = -80; y < 600; y += 100) {
            int treeY = y + (int)roadOffset % 100;
            g.fillOval(85, treeY, 35, 35);
            g.fillOval(680, treeY, 35, 35);
        }
    }



    private void drawPad(Graphics g) {
        int x = 216 + padLane * 80;
        g.setColor(cyan);
        g.fillRect(x, padY, 48, 36);
        g.setColor(black);
        g.drawString("B", x + 19, padY + 24);
    }

    private void drawStats(Graphics g) {
        for (int playerNumber = 0; playerNumber < players.length; playerNumber++) {
            int x = 10;
            if (playerNumber == 1) {
                x = 610;
            }
            g.setColor(black);
            g.fillRect(x, 10, 180, 118);
            g.setColor(white);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("PLAYER " + (playerNumber + 1), x + 10, 30);
            g.drawString("Speed: " + (int)(speed[playerNumber] * 20), x + 10, 50);
            g.drawString("Distance: " + (int)distance[playerNumber] + "/" + raceLength, x + 10, 70);
            g.drawString("Hits: " + traffic.getPlayerCollisions(playerNumber), x + 10, 90);
            if (boostTime[playerNumber] > 0) {
                g.drawString("BOOSTING", x + 10, 110);
            } else if (cooldown[playerNumber] > 0) {
                g.drawString("Cooling: " + cooldown[playerNumber], x + 10, 110);
            } else {
                g.drawString("Boosts: " + charges[playerNumber], x + 10, 110);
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
        g.drawString("First player to " + raceLength + " meters wins!", 260, 270);
        g.drawString("P1: Arrow keys, M to boost", 260, 310);
        g.drawString("P2: W A S D, Space to boost", 260, 340);
        g.drawString("Collect cyan B pads for more boosts.", 245, 380);
        g.drawString("Press ENTER to start", 310, 425);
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
                traffic.getPlayerCollisions(0) + " hits", 270, 325);
        g.drawString("P2: " + (int)distance[1] + " m, " +
                traffic.getPlayerCollisions(1) + " hits", 270, 355);
        g.drawString("Press ENTER to race again", 285, 415);
    }

    public void animate() {
        while (true) {
            try {
                Thread.sleep(16);
            } catch (InterruptedException e) {
                return;
            }
            if (state == 1) {
                update();
            }
            repaint();
        }
    }

    private void update() {
        frames++;
        updateSpeed(0, p1Accelerating, p1Braking);
        updateSpeed(1, p2Accelerating, p2Braking);
        movePlayer(0, p1Left, p1Right);
        movePlayer(1, p2Left, p2Right);

        showRaceLead();
        moveTraffic();
        updateBoostPad();
        updateDistance();
    }


    // Move the leading car higher on the screen.
    private void showRaceLead() {
        int lead = (int)((distance[0] - distance[1]) * 0.3);
        if (lead > 70) {
            lead = 70;
        }
        if (lead < -70) {
            lead = -70;
        }
        movePlayerToLead(0, 400 - lead);
        movePlayerToLead(1, 400 + lead);
    }

    private void movePlayerToLead(int playerNumber, int targetY) {
        Car car = players[playerNumber];
        int x = car.getX();
        int y = car.getY();
        int step = Integer.compare(targetY, y);
        while (y != targetY && canMovePlayerTo(playerNumber, x, y + step)) {
            y += step;
        }
        car.setPosition(x, y);
    }

    private void moveTraffic() {
        double roadSpeed = (speed[0] + speed[1]) / 2;
        roadOffset += roadSpeed * 0.4;
        traffic.update(roadSpeed, players);
        for (int playerNumber = 0; playerNumber < players.length; playerNumber++) {
            int hits = traffic.getPlayerCollisions(playerNumber);
            if (hits > lastHits[playerNumber]) {
                speed[playerNumber] *= 0.5;
                lastHits[playerNumber] = hits;
            }
            Car car = players[playerNumber];
            Car other = players[1 - playerNumber];
            boolean behindOtherPlayer = car.getY() == other.getY() + other.getHeight() &&
                    overlapPlayers(car, other, car.getX(), car.getY() - 1);
            if (traffic.blocksForward(car) || behindOtherPlayer) {
                speed[playerNumber] = Math.min(speed[playerNumber], BLOCKED_SPEED);
            }
        }
    }

    private void updateBoostPad() {
        padY += 3; // Slower than the traffic cars.
        int padX = 216 + padLane * 80;
        for (int playerNumber = 0; playerNumber < players.length; playerNumber++) {
            Car car = players[playerNumber];
            if (car.getX() < padX + 48 && car.getX() + car.getWidth() > padX &&
                car.getY() < padY + 36 && car.getY() + car.getHeight() > padY) {
                if (charges[playerNumber] < 2) {
                    charges[playerNumber]++;
                }
                resetBoostPad();
                break;
            }
        }
        if (padY > 600) {
            resetBoostPad();
        }
    }

    private void resetBoostPad() {
        padY = -200;
        padLane = (int)(Math.random() * 5);
    }


    private void updateDistance() {
        for (int playerNumber = 0; playerNumber < players.length; playerNumber++) {
            distance[playerNumber] += speed[playerNumber] * 0.09;
        }
        if (distance[0] >= raceLength || distance[1] >= raceLength) {
            if (distance[0] >= distance[1]) {
                winner = 0;
            } else {
                winner = 1;
            }
            state = 2;
        }
    }


    private void updateSpeed(int playerNumber, boolean accelerate, boolean brake) {
        if (accelerate) {
            speed[playerNumber] += 0.15;
        } else if (brake) {
            speed[playerNumber] -= 0.3;
        } else {
            speed[playerNumber] -= 0.03;
        }

        if (boostTime[playerNumber] > 0) {
            boostTime[playerNumber]--;
            if (boostTime[playerNumber] == 0) {
                cooldown[playerNumber] = 100;
            }
        } else if (cooldown[playerNumber] > 0) {
            cooldown[playerNumber]--;
        }

        int maxSpeed = 15;
        if (boostTime[playerNumber] > 0) {
            maxSpeed = 21;
        }
        if (speed[playerNumber] > maxSpeed) {
            speed[playerNumber] = maxSpeed;
        }
        if (speed[playerNumber] < 0) {
            speed[playerNumber] = 0;
        }
    }

    private void movePlayer(int playerNumber, boolean goLeft, boolean goRight) {
        Car car = players[playerNumber];
        if (goLeft) {
            int x = car.getX() - car.getSpeed();
            if (canMovePlayerTo(playerNumber, x, car.getY())) {
                car.moveLeft();
            }
        }
        if (goRight) {
            int x = car.getX() + car.getSpeed();
            if (canMovePlayerTo(playerNumber, x, car.getY())) {
                car.moveRight();
            }
        }
    }

    private boolean canMovePlayerTo(int playerNumber, int x, int y) {
        return !overlapPlayers(players[playerNumber], players[1 - playerNumber], x, y) &&
               traffic.canMoveTo(players, playerNumber, x, y);
    }

    private boolean overlapPlayers(Car car, Car other, int x, int y) {
        return x < other.getX() + other.getWidth() &&
               x + car.getWidth() > other.getX() &&
               y < other.getY() + other.getHeight() &&
               y + car.getHeight() > other.getY();
    }

    private void useBoost(int playerNumber) {
        if (charges[playerNumber] > 0 && boostTime[playerNumber] == 0 && cooldown[playerNumber] == 0) {
            charges[playerNumber]--;
            boostTime[playerNumber] = 120;
            speed[playerNumber] += 5;
        }
    }

    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_ENTER && state != 1) {
            reset();
            state = 1;
        }
        if (state != 1) {
            return;
        }
        setDrivingKey(key, true);
        if (key == 'M') {
            useBoost(0);
        }
        if (key == KeyEvent.VK_SPACE) {
            useBoost(1);
        }
    }

    public void keyReleased(KeyEvent e) {
        setDrivingKey(e.getKeyCode(), false);
    }



    // A key is active while it is held down.
    private void setDrivingKey(int key, boolean pressed) {
        if (key == KeyEvent.VK_UP) {
            p1Accelerating = pressed;
        } else if (key == KeyEvent.VK_DOWN) {
            p1Braking = pressed;
        } else if (key == KeyEvent.VK_LEFT) {
            p1Left = pressed;
        } else if (key == KeyEvent.VK_RIGHT) {
            p1Right = pressed;
        } else if (key == KeyEvent.VK_W) {
            p2Accelerating = pressed;
        } else if (key == KeyEvent.VK_S) {
            p2Braking = pressed;
        } else if (key == KeyEvent.VK_A) {
            p2Left = pressed;
        } else if (key == KeyEvent.VK_D) {
            p2Right = pressed;
        }
    }

    public void keyTyped(KeyEvent e) {}
}
