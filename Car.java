import java.awt.Graphics;
// The following imports allow use of imported images
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

//one car on the road, used for both player cars and traffic cars
public class Car{
    //position and size of the car, x and y are the top left corner
    private int x;
    private int y;
    private int width;
    private int height;
    private BufferedImage image;

    //constructor
    public Car(int startX, int startY, String fileName){
        x = startX;
        y = startY;

        //instantiate the image object, the try/catch is needed because the file might be missing
        try{
            image = ImageIO.read(new File("Images/" + fileName));
        } catch (IOException e){
            e.printStackTrace();
        }

        //size comes from the picture so the hitbox matches exactly what the player sees
        width = image.getWidth();
        height = image.getHeight();
    }

    //getter methods so other classes can read the position without changing it
    public int getX(){
        return x;
    }

    public int getY(){
        return y;
    }

    public int getWidth(){
        return width;
    }

    public int getHeight(){
        return height;
    }

    //the screen is passed in so the picture can finish loading while it is drawn
    public void draw(Graphics g, Screen screen){
        g.drawImage(image, x, y, screen);
    }

    //only moves left if the car stays inside the road (the road goes from x 210 to 590)
    public void moveLeft(){
        if (x - 4 >= 210){
            x = x - 4;
        }
    }
    
    //moves right if the car staus inside the boundaries of the road
    public void moveRight(){
        if (x + width + 4 <= 590){
            x = x + 4;
        }
    }

    //traffic uses this to move down the road or to stop behind another car
    public void setY(int newY){
        y = newY;
    }

    //each lane is 80 pixels wide and starts at x 200, so the middle of lane 0 is 240
    //subtracting half the width centers the car, which makes trucks and cars line up
    public void moveToLane(int lane, int newY){
        x = 240 + lane * 80 - width / 2;
        y = newY;
    }

    //rectangle collision: two boxes touch only if they overlap left to right AND up and down
    public boolean touches(int x2, int y2, int width2, int height2){
        return x < x2 + width2 && x + width > x2 && y < y2 + height2 && y + height > y2;
    }

    //only checks left to right, so it tells if two cars are in the same lane no matter how far apart
    public boolean sharesLane(int x2, int width2){
        return x < x2 + width2 && x + width > x2;
    }

    //the bottom of this car is exactly at the top of the player, so the player is stuck behind it
    public boolean isBlocking(int x2, int y2, int width2){
        return y + height == y2 && sharesLane(x2, width2);
    }
}
