import java.awt.Color;
import java.awt.Graphics;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class Car {

    //location and size of the car

    private int x, y;
    private int width, height;
    private int steerSpeed;
    private BufferedImage carImage;

    //true for traffic cars, false for player cars
    private boolean isOpponent;

    //opponent car fields
    private BufferedImage[] trafficImages;

    private int lane;

    private int carSpeed;
    private int laneChangeType; //0 stays in its lane, 1 tries to switch lanes
    private boolean triedLaneChange;

    private Color brakeRed = new Color(255, 0, 0);

    private Color signalYellow = new Color(255, 255, 0);

    private Color dimYellow = new Color(120, 75, 0);

    //constructor for a player car

    public Car(int x, int y, BufferedImage carImage) {

        this.x = x;
        this.y = y;


        width = 48;

        height = 84;


        steerSpeed = 4;
        this.carImage = carImage;
        this.isOpponent = false;


    }

    //constructor for an opponent traffic car
    public Car(int lane, int y, int carSpeed, int laneChangeType, BufferedImage[] trafficImages) {


        this.isOpponent = true;
        this.lane = lane;

        this.y = y;
        this.carSpeed = carSpeed;


        this.laneChangeType = laneChangeType;
        this.trafficImages = trafficImages;
        width = 48;

        height = 84;

        steerSpeed = 4;


        pickTrafficImage();

        this.x = laneX(lane);


    }

    public static BufferedImage loadImage(String fileName) {

        String imagePath = "Images/" + fileName;

        URL imageUrl = Car.class.getResource("/" + imagePath);
        try {

            if (imageUrl != null) {
                return ImageIO.read(imageUrl);
            }


            return ImageIO.read(new File(imagePath));


        } catch (IOException e) {
            e.printStackTrace();
            return null;


        }

    }


    public boolean isOpponentCar() {
        return isOpponent;

    }
    public void setImage(BufferedImage carImage) {
        this.carImage = carImage;
    }


    public void setSize(int width, int height) {
        this.width = width;
        this.height = height;

    }
    private void pickTrafficImage() {

        if (!isOpponent || trafficImages == null || trafficImages.length == 0) {


            return;


        }

        int imageIndex = (int) (Math.random() * trafficImages.length);


        carImage = trafficImages[imageIndex];
        if (imageIndex < 2) {

            setSize(64, 126);
        } else {

            setSize(48, 84);
        }


    }


    private int laneX(int targetLane) {
        return 240 + targetLane * 80 - width / 2;
    }
    //move opponent car down the road and handle lane changes and stopping


    public void move(double roadSpeed, Car[] players, Car[] trafficCars) {


        if (!isOpponent) {


            return;


        }
        //faster cars scroll down more slowly
        int moveDownBy = (int) (roadSpeed * 0.5) + 3 - carSpeed / 4;

        if (moveDownBy < 1) {
            moveDownBy = 1;


        }
        int nextY = y + moveDownBy;
        boolean wantsLaneChange = (laneChangeType == 1) && !triedLaneChange && (nextY > 150);

        if (wantsLaneChange) {


            int newLane = lane + 1;
            if (newLane == 5) {
                newLane = lane - 1;


            }
            boolean laneClear = canChangeLane(newLane, nextY, trafficCars);

            if (laneClear) {
                lane = newLane;

            }

            triedLaneChange = true;

        }


        boolean offBottom = nextY > 650;

        if (offBottom) {

            returnToTop(trafficCars);
            return;
        }
        int nextX = laneX(lane);


        for (Car player : players) {

            if (player != null && !player.isOpponent) {
                int stopY = player.getY() - height;


                boolean horizontalMatch = nextX < player.getX() + player.getWidth()
                        && nextX + width > player.getX();
                boolean crossingStopLine = y <= stopY && nextY > stopY;

                if (horizontalMatch && crossingStopLine) {
                    nextY = stopY;


                }


            }

        }


        //stop behind the next traffic car
        for (Car other : trafficCars) {


            if (other != null && other != this && other.isOpponent) {

                int stopY = other.y - height;
                boolean sameLane = other.lane == lane;
                boolean crossingStopLine = y <= stopY && nextY > stopY;

                if (sameLane && crossingStopLine) {
                    nextY = stopY;
                }

            }


        }


        y = nextY;


        x = nextX;


    }


    //check if there is space in the target lane

    private boolean canChangeLane(int newLane, int nextY, Car[] trafficCars) {

        int targetX = laneX(newLane);

        int checkHeight = nextY - y + height;


        for (Car other : trafficCars) {


            if (other != null && other != this && other.isOpponent) {

                boolean spaceBlocked = other.overlaps(targetX, y, width, checkHeight);


                if (spaceBlocked) {
                    return false;
                }

            }
        }


        return true;

    }


    //send the opponent car back above the screen


    private void returnToTop(Car[] trafficCars) {


        int newLane = (int) (Math.random() * 5);

        int newY = -200 - (int) (Math.random() * 300);


        pickTrafficImage();


        for (Car other : trafficCars) {

            if (other != null && other != this && other.isOpponent && other.lane == newLane) {

                newY = Math.min(newY, other.y - height);
            }
        }

        lane = newLane;


        y = newY;

        triedLaneChange = false;


        x = laneX(lane);


    }

    public void draw(Graphics graphics) {
        graphics.drawImage(carImage, x, y, width, height, null);


    }
    //draw the front and back signals on the turning side

    public void drawSignal(Graphics graphics, boolean left, boolean signalOn) {

        int signalX = x + width - 10;


        if (left) {

            signalX = x + 3;

        }
        if (signalOn) {


            graphics.setColor(signalYellow);


        } else {

            graphics.setColor(dimYellow);
        }
        graphics.fillRect(signalX, y + 4, 7, 7);

        graphics.fillRect(signalX, y + height - 11, 7, 7);


    }
    //rear brake lights


    public void drawBrakeLights(Graphics graphics) {

        graphics.setColor(brakeRed);
        graphics.fillRect(x + 9, y + height - 10, 8, 6);


        graphics.fillRect(x + 31, y + height - 10, 8, 6);

    }
    //move player left while staying on the road
    public void moveLeft() {

        if (!isOpponent && x - steerSpeed >= 210) {

            x -= steerSpeed;


        }


    }
    //move player right while staying on the road

    public void moveRight() {

        if (!isOpponent && x + width + steerSpeed <= 590) {

            x += steerSpeed;


        }

    }


    //move opponent car downward
    public void moveDown(int pixels) {
        y += pixels;


    }

    //check collision between two cars
    public boolean checkCollision(Car other) {

        if (other == null) {


            return false;

        }

        return overlaps(other.getX(), other.getY(), other.getWidth(), other.getHeight());


    }

    public boolean overlaps(int boxX, int boxY, int boxWidth, int boxHeight) {
        boolean xOverlap = (x + width > boxX) && (x < boxX + boxWidth);

        boolean yOverlap = (y + height > boxY) && (y < boxY + boxHeight);
        return xOverlap && yOverlap;

    }


    //check for bumper contact right in front of a player car

    public boolean isRightInFrontOf(Car player) {

        if (!isOpponent || player == null) {

            return false;


        }
        boolean touchingBumper = (y + height == player.getY());

        boolean alignedWithPlayer = overlaps(player.getX(), player.getY() - 1, player.getWidth(), 1);

        return touchingBumper && alignedWithPlayer;

    }
    //set the car position

    public void setPosition(int x, int y) {
        this.x = x;


        this.y = y;
    }


    //set the car speed
    public void setSpeed(int steerSpeed) {
        this.steerSpeed = steerSpeed;


    }
    //getter methods

    public int getX() {
        return x;


    }


    public int getY() {

        return y;
    }


    public int getWidth() {
        return width;
    }


    public int getHeight() {


        return height;


    }

    public int getSpeed() {


        return steerSpeed;
    }

}
