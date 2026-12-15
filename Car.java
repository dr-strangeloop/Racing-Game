import java.awt.Graphics;
// The following imports allow use of imported images
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class Car {
    //position and size of the car
    private int x;
    private int y;
    private int width;
    private int height;
    private BufferedImage image;

    //constructor
    public Car(int startX, int startY, String fileName) {
        x = startX;
        y = startY;

        //instantiate the image object
        try {
            image = ImageIO.read(new File("Images/" + fileName));
        } catch (IOException e) {
            e.printStackTrace();
        }

        //the car is the same size as its picture
        width = image.getWidth();
        height = image.getHeight();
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

    //draws the car
    public void draw(Graphics g, Screen screen) {
        g.drawImage(image, x, y, screen);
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

    //moves the car to a new height
    public void setY(int newY) {
        y = newY;
    }

    //puts the car in the middle of a lane (0 to 4)
    public void moveToLane(int lane, int newY) {
        x = 240 + lane * 80 - width / 2;
        y = newY;
    }

    //checks if this car is touching a box
    public boolean touches(int x2, int y2, int width2, int height2) {
        return x < x2 + width2 && x + width > x2 && y < y2 + height2 && y + height > y2;
    }

    //checks if this car is in the same lane as another car (they line up left to right)
    public boolean sharesLane(int x2, int width2) {
        return x < x2 + width2 && x + width > x2;
    }

    //checks if this car is sitting right on the front bumper of a player
    public boolean isBlocking(int x2, int y2, int width2) {
        return y + height == y2 && sharesLane(x2, width2);
    }
}
