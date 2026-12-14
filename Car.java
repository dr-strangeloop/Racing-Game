import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Car {
    //position and size of the car
    private int x;
    private int y;
    private int width;
    private int height;
    private BufferedImage image;

    //only used for traffic cars
    private BufferedImage[] images;
    private int lane;
    private int speed;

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

    public int getLane() {
        return lane;
    }

    //moves the car to a new spot
    public void setPosition(int newX, int newY) {
        x = newX;
        y = newY;
    }

    //loads a picture from the Images folder
    public static BufferedImage loadImage(String name) {
        try {
            return ImageIO.read(new File("Images/" + name));
        } catch (IOException e) {
            //if the picture is missing, use a blank one
            System.out.println("Could not load image: " + name);
            return new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        }
    }

    //picks a random traffic picture
    private void pickImage() {
        int i = (int) (Math.random() * images.length);
        image = images[i];
        //first two pictures are trucks so they are bigger
        if (i < 2) {
            width = 64;
            height = 126;
        } else {
            width = 48;
            height = 84;
        }
    }

    //constructor for player car
    public Car(int startX, int startY, BufferedImage carImage) {
        x = startX;
        y = startY;
        image = carImage;
        width = 48;
        height = 84;
    }

    //constructor for traffic car
    public Car(int startLane, int startY, int startSpeed, BufferedImage[] allImages) {
        lane = startLane;
        y = startY;
        speed = startSpeed;
        images = allImages;
        pickImage();
        //puts the car in the middle of its lane
        x = 240 + lane * 80 - width / 2;
    }

    //draws the car
    public void draw(Graphics g, Screen screen) {
        g.drawImage(image, x, y, width, height, screen);
    }

    //moves left but stays on the road
    public void moveLeft() {
        if (x - 4 >= 210) {
            x = x - 4;
        }
    }

    //moves right but stays on the road
    public void moveRight() {
        if (x + width + 4 <= 590) {
            x = x + 4;
        }
    }

    //checks if touching other car
    public boolean touches(int x2, int y2, int width2, int height2) {
        return x < x2 + width2 && x + width > x2 && y < y2 + height2 && y + height > y2;
    }

    //checks if this car is right in front of the player's bumper
    public boolean isBlocking(Car player) {
        return y + height == player.getY() && x < player.getX() + player.getWidth() && x + width > player.getX();
    }

    //stops the car right behind another car so they don't crash
    private int checkCar(Car other, int nextY) {
        if (other.getY() >= y + height && other.touches(x, nextY, width, height)) {
            return other.getY() - height;
        }
        return nextY;
    }

    //resets the car back at top
    private void reset(Car[] cars) {
        pickImage();
        lane = (int) (Math.random() * 5);
        x = 240 + lane * 80 - width / 2;
        y = -200 - (int) (Math.random() * 300);

        //makes sure it starts above other cars in the same lane
        for (int i = 0; i < cars.length; i++) {
            int aboveY = cars[i].getY() - height;
            if (cars[i].getLane() == lane && aboveY < y) {
                y = aboveY;
            }
        }
    }

    //moves the car down depending on speed
    public void move(double roadSpeed, Car[] players, Car[] cars) {
        //faster traffic cars move down slower
        int down = (int) (roadSpeed * 0.5) + 3 - speed / 4;
        if (down < 1) {
            down = 1;
        }
        int nextY = y + down;

        //goes back to the top after leaving the screen
        if (nextY > 650) {
            reset(cars);
            return;
        }

        //stop behind players and other traffic
        for (int i = 0; i < players.length; i++) {
            nextY = checkCar(players[i], nextY);
        }
        for (int i = 0; i < cars.length; i++) {
            nextY = checkCar(cars[i], nextY);
        }

        y = nextY;
    }

}
