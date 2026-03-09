//around 10 hours work completed

package projectilemotion;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Separator;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.Button;
import javafx.scene.control.Slider;
import javafx.scene.control.Label;

import java.util.ArrayList;
import java.util.Scanner;

public class Main extends Application {
    Scanner scan = new Scanner(System.in);
    double iVelo = 50, lAngle = 45, iHeight = 1000, mass = 10, windSpeed = 0, diameter = 10;
    double crossSectionalArea = Math.PI * Math.pow((diameter/100)/2,2);
    static int globalMax = 1500;
    int maxY = 0, maxX = 0, currentX = globalMax, currentY = globalMax;
    boolean zoomOn = false, windOn = true;
    ArrayList<GraphPoints> points;
    XYChart.Series<Number, Number> series = new XYChart.Series<>();
    ArrayList<GraphPoints> windPoints = new ArrayList<>();
    XYChart.Series<Number, Number> windSeries = new XYChart.Series<>();

    Timeline timeline = new Timeline();

    double tick = 0;
    NumberAxis xAxis = new NumberAxis(0,tick*25, tick);
    NumberAxis yAxis = new NumberAxis(0,tick*25, tick);
    LineChart<Number,Number> chart = new LineChart<>(xAxis,yAxis);

    @Override
    public void start(Stage stage) {

        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        chart.setLegendVisible(false);
        chart.setAxisSortingPolicy(LineChart.SortingPolicy.NONE);

        //stats labels
        Label maxHeightLabel = new Label("Max Height: ");
        Label maxHeightValue = new Label (calcMaxHeight()+"m            ");

        Label distanceLabel = new Label("Total Distance(no wind): ");
        Label distanceValue = new Label(calcDistance() + "m            ");

        Label timeLabel = new Label("Time In Air: ");
        Label timeValue = new Label (calcTime() +"s            ");

        Label windDistanceLabel = new Label("Total Distance(wind): ");
        Label windDistanceValue = new Label(calcWindDistance() + "m");

        //velo slider
        Label veloLabel = new Label("Velocity: 50 m/s");
        Slider veloSlider = new Slider(0,100,50);
        veloSlider.valueProperty().addListener((obs,oldVal,newVal) ->{
            veloLabel.setText("Velocity: " + newVal.intValue() + " m/s");
            iVelo = newVal.intValue();
            projectMotion();
            maxHeightValue.setText(calcMaxHeight() + "m            ");
            distanceValue.setText(calcDistance() + "m            ");
            timeValue.setText(calcTime() + "s            ");
            windDistanceValue.setText(calcWindDistance() + "m");
        });
        //angle slider
        Label angleLabel = new Label("Angle: 45 degrees");
        Slider angleSlider = new Slider(0,90,45);
        angleSlider.valueProperty().addListener((obs,oldVal,newVal) ->{
                angleLabel.setText("Angle: " + newVal.intValue() + " degrees");
                lAngle = newVal.intValue();
                projectMotion();
            maxHeightValue.setText(calcMaxHeight() + "m            ");
            distanceValue.setText(calcDistance() + "m            ");
            timeValue.setText(calcTime() + "s            ");
            windDistanceValue.setText(calcWindDistance() + "m");
        });
        //launch height slider
        Label heightLabel = new Label("Launch height: 1000m");
        Slider heightSlider = new Slider(0,2000,1000);
        heightSlider.valueProperty().addListener((obs,oldVal,newVal) ->{
            heightLabel.setText("Launch height: " + newVal.intValue() + "m");
            iHeight = newVal.intValue();
            projectMotion();
            maxHeightValue.setText(calcMaxHeight() + "m            ");
            distanceValue.setText(calcDistance() + "m            ");
            timeValue.setText(calcTime() + "s            ");
            windDistanceValue.setText(calcWindDistance() + "m");
        });

        Label windSpeedLabel = new Label("Wind speed: 0 m/s");
        Slider windSpeedSlider = new Slider(-30,30,0);
        windSpeedSlider.valueProperty().addListener((obs,oldVal,newVal) ->{
            windSpeedLabel.setText("Wind speed: " + newVal.intValue() + "m/s");
            windSpeed = newVal.intValue();
            windDistanceValue.setText(calcWindDistance() + "m");
            projectMotion();
        });
        Label massLabel = new Label("Object Mass: 10kg");
        Slider massSlider = new Slider(1,20,10);
        massSlider.valueProperty().addListener((obs,oldVal,newVal) ->{
            massLabel.setText("Object Mass: " + newVal.intValue() + "kg");
            mass = newVal.intValue();
            windDistanceValue.setText(calcWindDistance() + "m");
            projectMotion();
        });
        Label diameterLabel = new Label("Diameter: 10cm");
        Slider diameterSlider = new Slider(1,20,10);
        diameterSlider.valueProperty().addListener((obs,oldVal,newVal) ->{
            diameterLabel.setText("Diameter: " + newVal.intValue() + "cm");
            diameter = newVal.intValue();
            crossSectionalArea = Math.PI * Math.pow((diameter/100)/2,2);
            windDistanceValue.setText(calcWindDistance() + "m");
            projectMotion();
        });

        //button
        Button speedButton = new Button("Speed: 1x");
        speedButton.setOnAction(event -> {
            double current = timeline.getRate();
            if (current < 1.5) {
                timeline.setRate(2);
                speedButton.setText("Speed: 2x");
            } else if (current < 4) {
                timeline.setRate(5);
                speedButton.setText("Speed: 5x");
            } else if (current < 9) {
                timeline.setRate(10);
                speedButton.setText("Speed: 10x");
            } else if (current == 10){
                timeline.setRate(20);
                speedButton.setText("Speed: 20x");
            } else if (current == 20){
                timeline.setRate(50);
                speedButton.setText("Speed: 50x");
            }
            else {
                timeline.setRate(1);
                speedButton.setText("Speed: 1x");
            }
        });
        Button launchButton = new Button("Launch Simulation");
        launchButton.setOnAction(event -> {
            veloSlider.setDisable(true);
            angleSlider.setDisable(true);
            heightSlider.setDisable(true);
            simMotion();

        });
        Button zoomButton = new Button("Zoom: OFF");
        zoomButton.setOnAction(event -> {

            if(zoomOn){
                zoomButton.setText("Zoom: OFF");
                currentX = globalMax;
                currentY = globalMax;
                zoomOn = false;
            } else{
                zoomButton.setText("Zoom: ON");
                currentX = maxX;
                currentY = maxY;
                zoomOn = true;
            }
        });
        Button windButton = new Button("Wind Physics: ON");
        windButton.setOnAction(event ->{
            if(windButton.getText().equals("Wind Physics: OFF")){
                windButton.setText("Wind Physics: ON");
                windOn = true;
                chart.getData().add(windSeries);
                projectMotion();
                windSpeedLabel.setVisible(true);
                windSpeedLabel.setManaged(true);
                windSpeedSlider.setVisible(true);
                windSpeedSlider.setManaged(true);
                massLabel.setVisible(true);
                massLabel.setManaged(true);
                massSlider.setVisible(true);
                massSlider.setManaged(true);
                diameterLabel.setVisible(true);
                diameterLabel.setManaged(true);
                diameterSlider.setVisible(true);
                diameterSlider.setManaged(true);
                windDistanceLabel.setVisible(true);
                windDistanceLabel.setManaged(true);
                windDistanceValue.setVisible(true);
                windDistanceValue.setManaged(true);

            } else{
                windButton.setText("Wind Physics: OFF");
                windOn = false;
                windSeries.getData().clear();
                chart.getData().remove(windSeries);
                projectMotion();
                windSpeedLabel.setVisible(false);
                windSpeedLabel.setManaged(false);
                windSpeedSlider.setVisible(false);
                windSpeedSlider.setManaged(false);
                massLabel.setVisible(false);
                massLabel.setManaged(false);
                massSlider.setVisible(false);
                massSlider.setManaged(false);
                diameterLabel.setVisible(false);
                diameterLabel.setManaged(false);
                diameterSlider.setVisible(false);
                diameterSlider.setManaged(false);
                windDistanceLabel.setVisible(false);
                windDistanceLabel.setManaged(false);
                windDistanceValue.setVisible(false);
                windDistanceValue.setManaged(false);
            }
        });
        //re enable sliders
        timeline.setOnFinished(event ->{
            veloSlider.setDisable(false);
            angleSlider.setDisable(false);
            heightSlider.setDisable(false);
        });
        //visualization
        chart.getData().add(series);
        chart.getData().add(windSeries);
        HBox buttons =  new HBox();
        buttons.setSpacing(10);
        buttons.getChildren().addAll(speedButton, launchButton, zoomButton, windButton);
        VBox controlsPanel = new VBox(10);
        controlsPanel.getChildren().addAll(
                veloLabel,
                veloSlider,
                angleLabel,
                angleSlider,
                heightLabel,
                heightSlider,
                buttons,
                windSpeedLabel,
                windSpeedSlider,
                massLabel,
                massSlider,
                diameterLabel,
                diameterSlider,
                new Separator()
        );
        //build stats area
        GridPane statsPanel = new GridPane();
        statsPanel.setHgap(5);

        statsPanel.add(maxHeightLabel,0,0);
        statsPanel.add(maxHeightValue,1,0);

        statsPanel.add(timeLabel,2,0);
        statsPanel.add(timeValue,3,0);

        statsPanel.add(distanceLabel,4,0);
        statsPanel.add(distanceValue,5,0);

        statsPanel.add(windDistanceLabel,6,0);
        statsPanel.add(windDistanceValue,7,0);


        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setTop(controlsPanel);
        root.setCenter(chart);
        root.setBottom(statsPanel);
        statsPanel.setAlignment(Pos.CENTER);
        Scene scene = new Scene(root, 700, 700);
        stage.setScene(scene);
        stage.show();

        projectMotion();

    }

    public static void main(String[] args) {
        launch(args);
    }
    public ArrayList<GraphPoints> calcPoints() {
        maxX = 0;
        maxY = 0;
        //physics calculations
        double iyVelo = iVelo * Math.sin(Math.toRadians(lAngle));
        double ixVelo = iVelo * Math.cos(Math.toRadians(lAngle));

        double peakHeight = iHeight + iyVelo * (iyVelo/9.81) + (-9.81* Math.pow(iyVelo/9.81,2))/2;
        double fullTime = iyVelo/9.81 + (Math.sqrt(peakHeight*2/9.81));

        double increment = fullTime/500;

        ArrayList<GraphPoints> points = new ArrayList<>();
        for(double t = 0; t<=fullTime; t+=increment){

            double xPos = ixVelo * t;
            double yPos = iHeight + iyVelo* t + (-9.81*Math.pow(t,2))/2;

            double windXPos;

            yPos = Math.round(yPos*100)/100.0;
            xPos = Math.round(xPos*100)/100.0;
            if(xPos>maxX) maxX = (int) xPos;
            if(yPos>maxY) maxY = (int) yPos;
            if(zoomOn){
                currentX = maxX;
                currentY = maxY;
            }
            points.add(new GraphPoints(xPos,yPos, t));
        }
        points.add(new GraphPoints(ixVelo*fullTime,0,fullTime));
        return points;
    }
    public ArrayList<GraphPoints> calcWindPoints() {
        maxX = 0;
        maxY = 0;
        //physics calculations
        double iyVelo = iVelo * Math.sin(Math.toRadians(lAngle));
        double ixVelo = iVelo * Math.cos(Math.toRadians(lAngle));

        double peakHeight = iHeight + iyVelo * (iyVelo/9.81) + (-9.81* Math.pow(iyVelo/9.81,2))/2;
        double fullTime = iyVelo/9.81 + (Math.sqrt(peakHeight*2/9.81));

        double increment = fullTime/500;

        ArrayList<GraphPoints> windPoints = new ArrayList<>();
        for(double t = 0; t<=fullTime; t+=increment){

            double xPos = ixVelo * t + (.5 * calcWindAcc() * Math.pow(t,2));
            double yPos = iHeight + iyVelo* t + (-9.81*Math.pow(t,2))/2;

            yPos = Math.round(yPos*100)/100.0;
            xPos = Math.round(xPos*100)/100.0;
            if(xPos>maxX) maxX = (int) xPos;
            if(yPos>maxY) maxY = (int) yPos;
            if(zoomOn){
                currentX = maxX;
                currentY = maxY;
            }
            windPoints.add(new GraphPoints(xPos, yPos, t));
        }
        windPoints.add(new GraphPoints(ixVelo * fullTime + (.5 * calcWindAcc() * Math.pow(fullTime,2)),0,fullTime));
        return windPoints;
    }
    public void simMotion(){
        points = calcPoints();
        if(windOn) windPoints = calcWindPoints();
        double max = Math.max(currentX, currentY);

        //must refind new bounds and ticks due to new points
        double tick;
        if (max <= 5) {
            tick = 0.5;
        } else {
            tick = Math.max(1, Math.round(max / 15.0));
        }
            xAxis.setUpperBound(tick * 16);
            yAxis.setUpperBound(tick * 16);
            xAxis.setTickUnit(tick);
            yAxis.setTickUnit(tick);
        windSeries.getData().clear();
        windSeries.getNode().setStyle("");
        series.getData().clear();
        series.getNode().setStyle("");
        timeline.stop();
        timeline.getKeyFrames().clear();
        for (int i = 0; i < points.size(); i++) {
            GraphPoints gp = points.get(i);
            GraphPoints wind = windOn ? windPoints.get(i) : points.get(i);
            KeyFrame keyFrame = new KeyFrame(Duration.seconds(gp.time), e -> {
                series.getData().add(new XYChart.Data<>(gp.x, gp.y));
                if(windOn) windSeries.getData().add(new XYChart.Data<>(wind.x, wind.y));

            });
            timeline.getKeyFrames().add(keyFrame);
        }
        timeline.playFromStart();
    }
    public void projectMotion(){
        points = calcPoints();
        if(windOn) windPoints = calcWindPoints();
        double max = Math.max(currentX, currentY);

        //must refind new bounds and ticks due to new points
        double tick;
        if (max <= 5) {
            tick = 0.5;
        } else {
            tick = Math.max(1, Math.round(max / 15.0));
        }

        xAxis.setUpperBound(tick * 16);
        yAxis.setUpperBound(tick * 16);
        xAxis.setTickUnit(tick);
        yAxis.setTickUnit(tick);

        windSeries.getData().clear();
        windSeries.getNode().setStyle("-fx-stroke-dash-array: .3 20;");
        series.getData().clear();
        series.getNode().setStyle("-fx-stroke-dash-array: .3 20;");
        timeline.stop();
        timeline.getKeyFrames().clear();
        for (int i = 0; i < points.size(); i++) {
            GraphPoints gp = points.get(i);
            GraphPoints wind = windOn ? windPoints.get(i) : points.get(i);
            series.getData().add(new XYChart.Data<>(gp.x, gp.y));
            if(windOn) windSeries.getData().add(new XYChart.Data<>(wind.x, wind.y));
        }
    }
    public double calcMaxHeight(){
        double iyVelo = iVelo * Math.sin(Math.toRadians(lAngle));
        double maxHeight = iHeight + iyVelo * (iyVelo/9.81) + (-9.81* Math.pow(iyVelo/9.81,2))/2;
        return Math.round(maxHeight*100)/100.0;
    }
    public double calcDistance(){
        double iyVelo = iVelo * Math.sin(Math.toRadians(lAngle));
        double ixVelo = iVelo * Math.cos(Math.toRadians(lAngle));

        double peakHeight = iHeight + iyVelo * (iyVelo/9.81) + (-9.81* Math.pow(iyVelo/9.81,2))/2;
        double fullTime = iyVelo/9.81 + (Math.sqrt(peakHeight*2/9.81));

        double distance = ixVelo*fullTime;
        return Math.round(distance*100)/100.0;
    }
    public double calcTime(){
        double iyVelo = iVelo * Math.sin(Math.toRadians(lAngle));
        double peakHeight = iHeight + iyVelo * (iyVelo/9.81) + (-9.81* Math.pow(iyVelo/9.81,2))/2;
        double fullTime = iyVelo/9.81 + (Math.sqrt(peakHeight*2/9.81));
        return  Math.round(fullTime*100)/100.0;
    }
    public double calcWindAcc(){
        //1.225 is air density and .47 is a sphere's drag coefficient
        double windForce = .5 * 1.225 * windSpeed * Math.abs(windSpeed) * crossSectionalArea * .47;
        return (windForce/mass);
    }
    public double calcWindDistance(){
        double iyVelo = iVelo * Math.sin(Math.toRadians(lAngle));
        double ixVelo = iVelo * Math.cos(Math.toRadians(lAngle));

        double peakHeight = iHeight + iyVelo * (iyVelo/9.81) + (-9.81* Math.pow(iyVelo/9.81,2))/2;
        double fullTime = iyVelo/9.81 + (Math.sqrt(peakHeight*2/9.81));

        double distance = ixVelo*fullTime + .5 * calcWindAcc() *(Math.pow(fullTime,2));
        return Math.round(distance*100)/100.0;
    }
}
