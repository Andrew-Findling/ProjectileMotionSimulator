package projectilemotion;

public class GraphPoints{
    public double x,y,time;
    public GraphPoints(double x, double y, double time){
        this.x = x;
        this.y = y;
        //time since last point
        this.time = time;
    }
}
