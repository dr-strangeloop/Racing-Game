import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class Traffic {

    private Car[] cars;
    private int p1Hits;
    private int p2Hits;
    private boolean p1Bumped;
    private boolean p2Bumped;

    public Traffic(int round, BufferedImage[] images) {
        int count = 4;
        int gap = 230;
        if (round == 2) {
            count = 7;
            gap = 155;
        } else if (round == 3) {
            count = 12;
            gap = 95;
        }
        // iteration for loop through lanes and y, where it changes based on how many cars are present. 
        cars = new Car[count];
        for (int i = 0; i < cars.length; i++) {
            int lane = (i * 2) % 5;
            int y = -100 - i * gap;
            int speed = 5 + i % 6;
            cars[i] = new Car(lane, y, speed, images);
        }
    }
    public int getHits(int player) {
        if (player == 0) {
            return p1Hits;
        }
        return p2Hits;
    }

    public void addHit(int player) {
        if (player == 0 && !p1Bumped) {
            p1Hits++;
            p1Bumped = true;
        }
        if (player == 1 && !p2Bumped) {
            p2Hits++;
            p2Bumped = true;
        }
    }

    public boolean isBlocked(Car player) {
        for (int i = 0; i < cars.length; i++) {
            if (cars[i].isBlocking(player)) {
                return true;
            }
        }
        return false;
    }
    // added hitbox + doesn't count hit more than once.
    private boolean isNear(Car player) {
        int x = player.getX() - 8;
        int y = player.getY() - 8;
        int width = player.getWidth() + 16;
        int height = player.getHeight() + 16;
        for (int i = 0; i < cars.length; i++) {
            if (cars[i].touches(x, y, width, height)) {
                return true;
            }
        }
        return false;
    }

    public boolean canMove(Car player, int x, int y) {
        for (int i = 0; i < cars.length; i++) {
            if (cars[i].touches(x, y, player.getWidth(), player.getHeight())) {
                return false;
            }
        }
        return true;
    }

    public void draw(Graphics g, Screen screen) {
        for (int i = 0; i < cars.length; i++) {
            cars[i].draw(g, screen);
        }
    }

    public void moveCars(double roadSpeed, Car[] players) {
        for (int i = 0; i < cars.length; i++) {
            cars[i].move(roadSpeed, players, cars);
        }

        if (isBlocked(players[0])) {
            addHit(0);
        }
        if (isBlocked(players[1])) {
            addHit(1);
        }

        if (!isNear(players[0])) {
            p1Bumped = false;
        }
        if (!isNear(players[1])) {
            p2Bumped = false;
        }
    }

}
