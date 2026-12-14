import java.awt.Graphics;
import java.awt.image.BufferedImage;

public class Traffic {

    //all the traffic cars
    private Car[] cars;

    //hits for each player
    private int p1Hits;
    private int p2Hits;

    //true while a player is still touching a car they hit
    private boolean p1Bumped;
    private boolean p2Bumped;

    //makes the traffic for a round
    public Traffic(int round, BufferedImage[] images) {
        //more cars and smaller gaps each round
        int count = 4;
        int gap = 230;
        if (round == 2) {
            count = 7;
            gap = 155;
        } else if (round == 3) {
            count = 12;
            gap = 95;
        }
        //iteration for loop through lanes and y, where it changes based on how many cars are present.
        cars = new Car[count];
        for (int i = 0; i < cars.length; i++) {
            int lane = (i * 2) % 5;
            int y = -100 - i * gap;
            int speed = 5 + i % 6;
            cars[i] = new Car(lane, y, speed, images);
        }
    }

    //returns the hits for player 1 or player 2
    public int getHits(int player) {
        if (player == 1) {
            return p1Hits;
        }
        return p2Hits;
    }

    //adds a hit only once per bump
    private void addHit(int player) {
        if (player == 1 && !p1Bumped) {
            p1Hits++;
            p1Bumped = true;
        }
        if (player == 2 && !p2Bumped) {
            p2Hits++;
            p2Bumped = true;
        }
    }

    //checks if any traffic car is right in front of the player
    public boolean isBlocked(Car player) {
        for (int i = 0; i < cars.length; i++) {
            if (cars[i].isBlocking(player)) {
                return true;
            }
        }
        return false;
    }

    //added hitbox + doesn't count hit more than once.
    private boolean isNear(Car player) {
        //box 8 pixels bigger on every side of the player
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

    //checks if the player can move to a spot without hitting traffic
    public boolean canMove(Car player, int x, int y) {
        for (int i = 0; i < cars.length; i++) {
            if (cars[i].touches(x, y, player.getWidth(), player.getHeight())) {
                return false;
            }
        }
        return true;
    }

    //draws every traffic car
    public void draw(Graphics g, Screen screen) {
        for (int i = 0; i < cars.length; i++) {
            cars[i].draw(g, screen);
        }
    }

    //moves all the traffic and counts hits
    public void moveCars(double roadSpeed, Car p1Car, Car p2Car) {
        for (int i = 0; i < cars.length; i++) {
            cars[i].move(roadSpeed, p1Car, p2Car, cars);
        }

        //a car stopped right in front of a player counts as a hit
        if (isBlocked(p1Car)) {
            addHit(1);
        }
        if (isBlocked(p2Car)) {
            addHit(2);
        }

        //once the player moves away the next bump can count
        if (!isNear(p1Car)) {
            p1Bumped = false;
        }
        if (!isNear(p2Car)) {
            p2Bumped = false;
        }
    }

}
