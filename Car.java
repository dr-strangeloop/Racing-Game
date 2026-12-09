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

    private Color brakeRed = new Color(255, 0, 0);

    private Color signalYellow = new Color(255, 255, 0);
    private Color dimYellow = new Color(120, 75, 0);
    public Car(int x, int y, BufferedImage carImage) {

        this.x = x;


        this.y = y;


        width = 48;

        height = 84;


        steerSpeed = 4;

        this.carImage = carImage;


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

    public void setImage(BufferedImage carImage) {


        this.carImage = carImage;


    }

    public void setSize(int width, int height) {

        this.width = width;
        this.height = height;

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
