import java.awt.Graphics;

public class Traffic {

    //all the traffic cars
    private Car[] cars;

    //makes the traffic for a round
    public Traffic(int round) {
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

        //picture names, the first two are the bigger trucks
        String[] names = new String[7];
        names[0] = "pickup-truck-graphite.png";
        names[1] = "box-truck-white.png";
        names[2] = "sedan-black.png";
        names[3] = "wagon-white.png";
        names[4] = "hatchback-white.png";
        names[5] = "minivan-black.png";
        names[6] = "suv-black.png";

        //spreads the cars out in different lanes, each one higher up than the last
        cars = new Car[count];
        for (int i = 0; i < cars.length; i++) {
            cars[i] = new Car(0, 0, names[i % 7]);
            cars[i].moveToLane((i * 2) % 5, -100 - i * gap);
        }
    }

    //sends a car back above the screen in a random lane
    private void sendToTop(Car car) {
        int lane = (int) (Math.random() * 5);
        int y = -150 - (int) (Math.random() * 300);
        car.moveToLane(lane, y);

        //start above every other car already in that lane so they don't overlap
        for (int i = 0; i < cars.length; i++) {
            if (cars[i] != car && cars[i].sharesLane(car.getX(), car.getWidth()) && cars[i].getY() - car.getHeight() < car.getY()) {
                car.setY(cars[i].getY() - car.getHeight());
            }
        }
    }

    //if the other car is below this car in the same lane, stop right behind it
    private int stopBehind(Car car, Car other, int nextY) {
        if (other.sharesLane(car.getX(), car.getWidth()) && other.getY() >= car.getY() + car.getHeight() && nextY + car.getHeight() > other.getY()) {
            nextY = other.getY() - car.getHeight();
        }
        return nextY;
    }

    //draws every traffic car
    public void draw(Graphics g, Screen screen) {
        for (int i = 0; i < cars.length; i++) {
            cars[i].draw(g, screen);
        }
    }

    //checks if any traffic car is right in front of a player
    public boolean isBlocked(Car player) {
        boolean blocked = false;
        for (int i = 0; i < cars.length; i++) {
            if (cars[i].isBlocking(player.getX(), player.getY(), player.getWidth())) {
                blocked = true;
            }
        }
        return blocked;
    }

    //moves every traffic car down, and back to the top after it leaves the screen
    public void moveCars(int amount, Car p1Car, Car p2Car) {
        for (int i = 0; i < cars.length; i++) {
            int nextY = cars[i].getY() + amount;

            //stop behind the players and other traffic so nothing goes through each other
            nextY = stopBehind(cars[i], p1Car, nextY);
            nextY = stopBehind(cars[i], p2Car, nextY);
            for (int j = 0; j < cars.length; j++) {
                nextY = stopBehind(cars[i], cars[j], nextY);
            }
            cars[i].setY(nextY);

            if (cars[i].getY() > 600) {
                sendToTop(cars[i]);
            }
        }
    }

    //checks if the player is touching any traffic car
    public boolean touchesPlayer(Car player) {
        boolean touching = false;
        for (int i = 0; i < cars.length; i++) {
            if (cars[i].touches(player.getX(), player.getY(), player.getWidth(), player.getHeight())) {
                touching = true;
            }
        }
        return touching;
    }

    //checks if a traffic car is about to crash into the front of a player
    //(it is in the player's lane and will reach the bumper when it moves down)
    public boolean hitPlayer(Car player, int amount) {
        boolean hit = false;
        for (int i = 0; i < cars.length; i++) {
            int bottom = cars[i].getY() + cars[i].getHeight();
            if (cars[i].sharesLane(player.getX(), player.getWidth()) && bottom < player.getY() && bottom + amount >= player.getY()) {
                hit = true;
            }
        }
        return hit;
    }
}
