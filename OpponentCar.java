import java.awt.Color;
import java.awt.Graphics;

// One car that drives down the road.
public class OpponentCar {
    private Car car;
    private double y;
    private int lane;
    private int speed;
    private Color color;
    private int behavior;
    private boolean changedLane;

    public OpponentCar(int lane, int y, int speed, Color color, int behavior) {
        this.lane = lane;
        this.y = y;
        this.speed = speed;
        this.color = color;
        this.behavior = behavior;
        car = new Car(216 + lane * 80, y, color);
    }



    public void move(double roadSpeed) {
        // Faster opponents take longer to pass.
        int amount = (int)(roadSpeed * 0.5) + 3 - speed / 4;
        if (amount < 1) amount = 1;
        y += amount;

        // Some cars change lanes once as they approach the players.
        if (behavior == 1 && !changedLane && y > 150) {
            lane = (lane + 1) % 5;
            changedLane = true;
        }


        if (y > 650) {
            y = -200 - (int)(Math.random() * 300);
            lane = (int)(Math.random() * 5);
            changedLane = false;
        }
        car.setPosition(216 + lane * 80, (int)y);
    }

    public void draw(Graphics g) {
        car.draw(g);
    }

    public boolean overlaps(int x, int y, int width, int height) {
        return x < car.getX() + car.getWidth() &&
               x + width > car.getX() &&
               y < car.getY() + car.getHeight() &&
               y + height > car.getY();
    }
}
