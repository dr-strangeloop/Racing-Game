//all required imports
import java.awt.Graphics;

//holds the array of traffic cars and does everything that needs all of them at once
public class Traffic{

    //all the traffic cars
    private Car[] cars;

    //makes the traffic for a round
    public Traffic(int round){
        //more cars that start closer together makes each round harder than the last
        int count = 4;
        int gap = 230;
        if (round == 2){
            count = 7;
            gap = 155;
        } else if (round == 3){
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

        //(i * 2) % 5 puts cars next to each other in the array in different lanes (0, 2, 4, 1, 3...)
        //so they never start on top of each other, and each car starts gap pixels higher than the last
        //i % 7 cycles through the 7 pictures so there is a mix of cars and trucks
        cars = new Car[count];
        for (int i = 0; i < cars.length; i++){
            cars[i] = new Car(0, 0, names[i % 7]);
            cars[i].moveToLane((i * 2) % 5, -100 - i * gap);
        }
    }

    //reuses a car that left the screen instead of making a new one
    //the random lane and height keep the traffic from looking the same every time
    private void sendToTop(Car car){
        int lane = (int) (Math.random() * 5);
        int y = -150 - (int) (Math.random() * 300);
        car.moveToLane(lane, y);

        //move it above every car already in that lane, otherwise it could appear on top of one
        for (int i = 0; i < cars.length; i++){
            if (cars[i] != car && cars[i].sharesLane(car.getX(), car.getWidth()) && cars[i].getY() - car.getHeight() < car.getY()){
                car.setY(cars[i].getY() - car.getHeight());
            }
        }
    }

    //returns where the car can move to without driving through the other car
    //only cars below it in the same lane matter, because traffic only moves down
    private int stopBehind(Car car, Car other, int nextY){
        if (other.sharesLane(car.getX(), car.getWidth()) && other.getY() >= car.getY() + car.getHeight() && nextY + car.getHeight() > other.getY()){
            nextY = other.getY() - car.getHeight();
        }
        return nextY;
    }

    //draws every traffic car
    public void draw(Graphics g, Screen screen){
        for (int i = 0; i < cars.length; i++){
            cars[i].draw(g, screen);
        }
    }

    //the game uses this to slow a player down while a car is stuck on their bumper
    public boolean isBlocked(Car player){
        boolean blocked = false;
        for (int i = 0; i < cars.length; i++){
            if (cars[i].isBlocking(player.getX(), player.getY(), player.getWidth())){
                blocked = true;
            }
        }
        return blocked;
    }

    //traffic moves down the screen because the players are driving past it
    public void moveCars(int amount, Car p1Car, Car p2Car){
        for (int i = 0; i < cars.length; i++){
            int nextY = cars[i].getY() + amount;

            //check the players and every other car so nothing drives through anything
            nextY = stopBehind(cars[i], p1Car, nextY);
            nextY = stopBehind(cars[i], p2Car, nextY);
            for (int j = 0; j < cars.length; j++){
                nextY = stopBehind(cars[i], cars[j], nextY);
            }
            cars[i].setY(nextY);

            //the screen is 600 tall, so past 600 the car can't be seen anymore
            if (cars[i].getY() > 600){
                sendToTop(cars[i]);
            }
        }
    }

    //the game uses this to stop a player from steering into the side of a car
    public boolean touchesPlayer(Car player){
        boolean touching = false;
        for (int i = 0; i < cars.length; i++){
            if (cars[i].touches(player.getX(), player.getY(), player.getWidth(), player.getHeight())){
                touching = true;
            }
        }
        return touching;
    }

    //checks BEFORE traffic moves if a car will reach a player's front bumper this frame
    //it has to be checked before, because after moving the car is stopped and never overlaps
    //bottom < player.getY() means there is still a gap, so a car already stuck there is not counted again
    public boolean hitPlayer(Car player, int amount){
        boolean hit = false;
        for (int i = 0; i < cars.length; i++){
            int bottom = cars[i].getY() + cars[i].getHeight();
            if (cars[i].sharesLane(player.getX(), player.getWidth()) && bottom < player.getY() && bottom + amount >= player.getY()){
                hit = true;
            }
        }
        return hit;
    }
}
