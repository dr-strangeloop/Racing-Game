import java.awt.Graphics;

import java.awt.image.BufferedImage;
//one car that drives down the road
public class OpponentCar {


    private BufferedImage[] trafficImages;

    private Car car;

    private int y;
    private int lane;

    private int carSpeed;

    private int laneChangeType; //mode 0 stays in its lane, 1 tries to switch lanes


    private boolean triedLaneChange;


    //start in the assigned lane


    public OpponentCar(int lane, int y, int carSpeed, int laneChangeType,
            BufferedImage[] trafficImages) {

        this.lane = lane;

        this.y = y;
        this.carSpeed = carSpeed;
        this.laneChangeType = laneChangeType;
        this.trafficImages = trafficImages;
        car = new Car(0, y, null);
        pickTrafficImage();

        car.setPosition(laneX(lane), y);

    }

    private void pickTrafficImage() {
        int imageIndex = (int)(Math.random() * trafficImages.length);

        car.setImage(trafficImages[imageIndex]);
        if (imageIndex < 2) {

            car.setSize(64, 126);
        } else {
            car.setSize(48, 84);

        }
    }


    private int laneX(int lane) {

        return 240 + lane * 80 - car.getWidth() / 2;
    }

    public void move(double roadSpeed, Car[] players, OpponentCar[] trafficCars) {

        //faster cars scroll down more slowly

        int moveDownBy = (int)(roadSpeed * 0.5) + 3 - carSpeed / 4;

        if (moveDownBy < 1) moveDownBy = 1;
        int nextY = y + moveDownBy;


        //try one lane change

        if (laneChangeType == 1 && !triedLaneChange && nextY > 150) {

            int newLane = lane + 1;
            if (newLane == 5) {

                newLane = lane - 1;

            }


            if (canChangeLane(newLane, nextY, trafficCars)) {
                lane = newLane;
            }


            triedLaneChange = true;
        }
        if (nextY > 650) {
            returnToTop(trafficCars);
            return;
        }


        //find this lane on screen
        int x = laneX(lane);

        for (Car player : players) {
            int stopY = player.getY() - car.getHeight();
            if (x < player.getX() + player.getWidth() && x + car.getWidth() > player.getX() &&

                    y <= stopY && nextY > stopY) {

                nextY = stopY;

            }
        }

        //stop behind the next traffic car


        for (OpponentCar other : trafficCars) {
            int stopY = other.y - car.getHeight();

            if (other.lane == lane && y <= stopY && nextY > stopY) {

                nextY = stopY;

            }

        }


        y = nextY;
        car.setPosition(x, y);


    }
    //check the space in the next lane


    private boolean canChangeLane(int newLane, int nextY, OpponentCar[] trafficCars) {

        int x = laneX(newLane);
        for (OpponentCar other : trafficCars) {


            if (other.overlaps(x, y, car.getWidth(), nextY - y + car.getHeight())) {

                return false;

            }

        }

        return true;


    }

    //send the car back above the screen

    private void returnToTop(OpponentCar[] trafficCars) {
        int newLane = (int)(Math.random() * 5);

        int newY = -200 - (int)(Math.random() * 300);

        pickTrafficImage();


        for (OpponentCar other : trafficCars) {


            if (other != this && other.lane == newLane) {
                newY = Math.min(newY, other.y - car.getHeight());
            }
        }

        lane = newLane;

        y = newY;
        triedLaneChange = false;

        car.setPosition(laneX(lane), y);


    }


    public int getY() {


        return y;


    }

    //check for bumper contact


    public boolean isRightInFrontOf(Car player) {

        return y + car.getHeight() == player.getY() && overlaps(player.getX(), player.getY() - 1, player.getWidth(), 1);
    }
    public void draw(Graphics graphics) {

        car.draw(graphics);

    }

    public boolean overlaps(int x, int y, int width, int height) {

        return x < car.getX() + car.getWidth() && x + width > car.getX() && y < car.getY() + car.getHeight() && y + height > car.getY();
    }

}
