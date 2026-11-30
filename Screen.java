import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyListener;
import java.awt.event.KeyEvent;

public class Screen extends JPanel implements KeyListener {
    private Car[] players = new Car[2];
    private Traffic traffic;
    private boolean up, down, left, right, w, s, a, d;
    private double[] speed = new double[2];
    private double[] distance = new double[2];
    private int[] charges = new int[2];
    private int[] boostTime = new int[2];
    private int[] cooldown = new int[2];
    private int[] lastHits = new int[2];
    private double roadOffset;
    private int padY;
    private int padLane;
    private int state; // 0 = start, 1 = race, 2 = results
    private int winner;
    private int frames;

    public Screen() {
        setFocusable(true);
        addKeyListener(this);
        reset();
    }

    private void reset() {
        players[0] = new Car(376, 400);
        players[1] = Car.player(456, 400, Color.BLUE);
        traffic = new Traffic();
        for (int p = 0; p < 2; p++) {
            speed[p] = 7;
            distance[p] = 0;
            charges[p] = 1;
            boostTime[p] = 0;
            cooldown[p] = 0;
            lastHits[p] = 0;
        }
        roadOffset = 0;
        padY = -150;
        padLane = 1;
        frames = 0;
        winner = -1;
        state = 0;
        up = down = left = right = w = s = a = d = false;
    }

    public Dimension getPreferredSize() {
        return new Dimension(800, 600);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawRoad(g);
        traffic.draw(g);
        drawPad(g);
        for (int p = 0; p < 2; p++) {
            if (boostTime[p] > 0) {
                g.setColor(Color.YELLOW);
                g.fillRect(players[p].getX() + 12, players[p].getY() + 80, 7, 15);
                g.fillRect(players[p].getX() + 29, players[p].getY() + 80, 7, 15);
            }
            players[p].draw(g);
        }
        drawStats(g);
        if (state == 0) drawStart(g);
        if (state == 2) drawResults(g);
    }

    private void drawRoad(Graphics g) {
        g.setColor(new Color(55, 145, 55));
        g.fillRect(0, 0, 800, 600);
        g.setColor(Color.GRAY);
        g.fillRect(200, 0, 400, 600);
        g.setColor(Color.WHITE);
        g.fillRect(200, 0, 5, 600);
        g.fillRect(595, 0, 5, 600);
        for (int y = -60; y < 600; y += 60) {
            for (int lane = 1; lane < 5; lane++) {
                g.fillRect(200 + lane * 80, y + (int)roadOffset % 60, 4, 30);
            }
        }
        for (int y = -80; y < 600; y += 100) {
            int treeY = y + (int)roadOffset % 100;
            g.setColor(new Color(25, 100, 40));
            g.fillOval(85, treeY, 35, 35);
            g.fillOval(680, treeY, 35, 35);
        }
    }

    private void drawPad(Graphics g) {
        int x = 216 + padLane * 80;
        g.setColor(Color.CYAN);
        g.fillRect(x, padY, 48, 36);
        g.setColor(Color.BLACK);
        g.drawString("B", x + 19, padY + 24);
    }

    private void drawStats(Graphics g) {
        for (int p = 0; p < 2; p++) {
            int x = 10;
            if (p == 1) x = 610;
            g.setColor(Color.BLACK);
            g.fillRect(x, 10, 180, 118);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("PLAYER " + (p + 1), x + 10, 30);
            g.drawString("Speed: " + (int)(speed[p] * 20), x + 10, 50);
            g.drawString("Distance: " + (int)distance[p] + "/1800", x + 10, 70);
            g.drawString("Hits: " + traffic.getPlayerCollisions(p), x + 10, 90);
            if (boostTime[p] > 0) g.drawString("BOOSTING", x + 10, 110);
            else if (cooldown[p] > 0) g.drawString("Cooling: " + cooldown[p], x + 10, 110);
            else g.drawString("Boosts: " + charges[p], x + 10, 110);
        }
    }

    private void drawStart(Graphics g) {
        g.setColor(Color.DARK_GRAY);
        g.fillRect(130, 160, 540, 300);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        g.drawString("APEX RACER", 260, 220);
        g.setFont(new Font("Arial", Font.PLAIN, 19));
        g.drawString("First player to 1800 meters wins!", 260, 270);
        g.drawString("P1: Arrow keys, M to boost", 260, 310);
        g.drawString("P2: W A S D, Space to boost", 260, 340);
        g.drawString("Collect cyan B pads for more boosts.", 245, 380);
        g.drawString("Press ENTER to start", 310, 425);
    }

    private void drawResults(Graphics g) {
        g.setColor(Color.DARK_GRAY);
        g.fillRect(130, 160, 540, 300);
        g.setColor(Color.WHITE);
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
            if (state == 1) update();
            repaint();
        }
    }

    private void update() {
        frames++;
        updateSpeed(0, up, down);
        updateSpeed(1, w, s);
        movePlayer(0, left, right);
        movePlayer(1, a, d);

        int lead = (int)((distance[0] - distance[1]) * 0.3);
        if (lead > 70) lead = 70;
        if (lead < -70) lead = -70;
        players[0].setPosition(players[0].getX(), 400 - lead);
        players[1].setPosition(players[1].getX(), 400 + lead);

        double roadSpeed = (speed[0] + speed[1]) / 2;
        roadOffset += roadSpeed * 0.4;
        traffic.update(roadSpeed, players);
        for (int p = 0; p < 2; p++) {
            if (traffic.getPlayerCollisions(p) > lastHits[p]) {
                speed[p] *= 0.5;
                lastHits[p] = traffic.getPlayerCollisions(p);
            }
        }

        padY += 3; // Slower than the traffic cars.
        int padX = 216 + padLane * 80;
        for (int p = 0; p < 2; p++) {
            Car car = players[p];
            if (car.getX() < padX + 48 && car.getX() + car.getWidth() > padX &&
                car.getY() < padY + 36 && car.getY() + car.getHeight() > padY) {
                if (charges[p] < 2) charges[p]++;
                padY = -200;
                padLane = (int)(Math.random() * 5);
                break;
            }
        }
        if (padY > 600) {
            padY = -200;
            padLane = (int)(Math.random() * 5);
        }

        for (int p = 0; p < 2; p++) {
            distance[p] += speed[p] * 0.09;
        }
        if (distance[0] >= 1800 || distance[1] >= 1800) {
            if (distance[0] >= distance[1]) winner = 0;
            else winner = 1;
            state = 2;
        }
    }

    private void updateSpeed(int p, boolean accelerate, boolean brake) {
        if (accelerate) speed[p] += 0.15;
        else if (brake) speed[p] -= 0.3;
        else speed[p] -= 0.03;

        if (boostTime[p] > 0) {
            boostTime[p]--;
            if (boostTime[p] == 0) cooldown[p] = 100;
        }
        else if (cooldown[p] > 0) cooldown[p]--;

        int maxSpeed = 15;
        if (boostTime[p] > 0) maxSpeed = 21;
        if (speed[p] > maxSpeed) speed[p] = maxSpeed;
        if (speed[p] < 0) speed[p] = 0;
    }

    private void movePlayer(int p, boolean goLeft, boolean goRight) {
        Car car = players[p];
        Car other = players[1 - p];
        if (goLeft) {
            int x = car.getX() - car.getSpeed();
            if (!overlapPlayers(car, other, x) && traffic.canMoveTo(car, players, x)) {
                car.moveLeft();
            }
        }
        if (goRight) {
            int x = car.getX() + car.getSpeed();
            if (!overlapPlayers(car, other, x) && traffic.canMoveTo(car, players, x)) {
                car.moveRight();
            }
        }
    }

    private boolean overlapPlayers(Car car, Car other, int x) {
        return x < other.getX() + other.getWidth() &&
               x + car.getWidth() > other.getX() &&
               car.getY() < other.getY() + other.getHeight() &&
               car.getY() + car.getHeight() > other.getY();
    }

    private void useBoost(int p) {
        if (charges[p] > 0 && boostTime[p] == 0 && cooldown[p] == 0) {
            charges[p]--;
            boostTime[p] = 120;
            speed[p] += 5;
        }
    }

    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_ENTER && state != 1) {
            reset();
            state = 1;
        }
        if (state != 1) return;
        if (key == KeyEvent.VK_UP) up = true;
        if (key == KeyEvent.VK_DOWN) down = true;
        if (key == KeyEvent.VK_LEFT) left = true;
        if (key == KeyEvent.VK_RIGHT) right = true;
        if (key == KeyEvent.VK_W) w = true;
        if (key == KeyEvent.VK_S) s = true;
        if (key == KeyEvent.VK_A) a = true;
        if (key == KeyEvent.VK_D) d = true;
        if (key == KeyEvent.VK_M) useBoost(0);
        if (key == KeyEvent.VK_SPACE) useBoost(1);
    }

    public void keyReleased(KeyEvent e) {
        int key = e.getKeyCode();
        if (key == KeyEvent.VK_UP) up = false;
        if (key == KeyEvent.VK_DOWN) down = false;
        if (key == KeyEvent.VK_LEFT) left = false;
        if (key == KeyEvent.VK_RIGHT) right = false;
        if (key == KeyEvent.VK_W) w = false;
        if (key == KeyEvent.VK_S) s = false;
        if (key == KeyEvent.VK_A) a = false;
        if (key == KeyEvent.VK_D) d = false;
    }

    public void keyTyped(KeyEvent e) {}
}
