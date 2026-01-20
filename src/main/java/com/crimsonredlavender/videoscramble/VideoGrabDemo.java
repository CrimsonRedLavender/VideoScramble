package com.crimsonredlavender.videoscramble;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.application.Application;
import javafx.scene.Scene;


import javafx.stage.WindowEvent;
import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.videoio.VideoCapture;
import org.opencv.core.Core;

public class VideoGrabDemo extends Application {

    static {
        System.load("C:\\Users\\cassm\\Documents\\Cs_and_more\\BUT\\Sem5\\Programmation_multimedia\\VideoScramble\\src\\main\\resources\\opencv\\build\\java\\x64\\opencv_java4100.dll");
    }

    @Override
    public void start(Stage primaryStage) {


        //VideoCapture capture = new VideoCapture(0); // 0 indique la première webcam
        //Mat frame = new Mat();

        try {
            // load the FXML resource
            FXMLLoader loader = new FXMLLoader(getClass().getResource("VideoGrabDemo.fxml"));
            // store the root element so that the controllers can use it
            BorderPane rootElement = (BorderPane) loader.load();

            Scene scene = new Scene(rootElement, 1000, 600);

            primaryStage.setTitle("Capture vidéo de la webcam avec OpenCV");
            primaryStage.setScene(scene);
            primaryStage.show();

            // set the proper behavior on closing the application
            VideoGrabDemoController controller = loader.getController();
            primaryStage.setOnCloseRequest((new EventHandler<WindowEvent>() {
                public void handle(WindowEvent we) {
                    controller.setClosed();
                }
            }));
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public static void main(String[] args) {
        launch(args);
    }

}

