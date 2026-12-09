
import java.awt.Color;
import java.awt.Graphics;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class Car {

    //location and size of the car
    private int x, y;
    private int width, height;
    private int steerSpeed;
    private boolean isOpponent;
    private boolean isTruck;
    private boolean redOutline;
    private BufferedImage carImage;

    //car colors
    private Color bodyColor;
    private Color bodyShadow;
    private Color brakeRed;
    private Color signalYellow;
    private Color dimYellow;

    //constructor for the player's car
    public Car(int x, int y) {
        setUp(x, y);
    }

    try {
        carimage = ImageIO.read(new File("car.png"));
    } catch (IOException e) {
        e.printStackTrace();
    }


    //default size and colors
    private void setUp(int x, int y) {
        this.x = x;
        this.y = y;

        width = 48;
        height = 84;
        steerSpeed = 4;

        bodyColor = new Color(214, 16, 16);
        bodyShadow = new Color(139, 10, 10);
        brakeRed = new Color(255, 0, 0);
        signalYellow = new Color(255, 255, 0);
        dimYellow = new Color(120, 75, 0);
    }

    //constructor for opponents with different colors
    public Car(int x, int y, Color color) {
        setUp(x, y);
        setUpOpponent(color, false);
    }


    //recolor the car body
    public void setBodyColors(Color color, Color shadow) {
        bodyColor = color;
        bodyShadow = shadow;
    }

    //trucks are longer but just as wide
    public Car(int x, int y, Color color, boolean isTruck) {
        setUp(x, y);
        setUpOpponent(color, isTruck);
    }


    private void setUpOpponent(Color color, boolean isTruck) {

        isOpponent = true;
        this.isTruck = isTruck;
        redOutline = color.equals(new Color(0, 0, 0));
        if (isTruck) {
            height = 108;
        }

        bodyColor = color;
        bodyShadow = new Color((int)(color.getRed() * 0.7),
                (int)(color.getGreen() * 0.7), (int)(color.getBlue() * 0.7),
                color.getAlpha());
    }

    public void draw(Graphics graphics) {
        if (isOpponent) {
            drawOpponent(graphics);
            return;
        }

        graphics.setColor(bodyColor);
        graphics.fillRect(x, y, width, height);
        graphics.setColor(bodyShadow);
        graphics.drawRect(x, y, width - 1, height - 1);
    }

    //draw the traffic car as a rectangle
    private void drawOpponent(Graphics graphics) {
        graphics.setColor(bodyColor);
        graphics.fillRect(x + 4, y + 2, width - 8, height - 4);

        if (redOutline) {
            graphics.setColor(brakeRed);
        } else {
            graphics.setColor(bodyShadow);
        }
        graphics.drawRect(x + 4, y + 2, width - 8, height - 4);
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

    public boolean hasRedOutline() {
        return redOutline;
    }

    //move player left while staying on the road
    public void moveLeft() {
        if (x - steerSpeed >= 210) {
            x -= steerSpeed;
        }
    }

    //move player right while staying on the road
    public void moveRight() {
        if (x + width + steerSpeed <= 590) {
            x += steerSpeed;
        }
    }

    //move opponent car downward
    public void moveDown(int pixels) {
        y += pixels;
    }

    //check collision between two cars
    public boolean checkCollision(Car other) {

        int otherX = other.getX();
        int otherY = other.getY();
        int otherWidth = other.getWidth();
        int otherHeight = other.getHeight();

        if ((x + width > otherX) &&
            (x < otherX + otherWidth) &&
            (y + height > otherY) &&
            (y < otherY + otherHeight)) {

            return true;
        }

        return false;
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
