package com.crimsonredlavender.videoscramble;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.videoio.*;
import org.opencv.core.CvType;

import java.io.ByteArrayInputStream;

public class VideoGrabDemo extends Application {

    static {
        try {
            System.load("C:\\Users\\julie\\Downloads\\opencv\\build\\java\\x64\\opencv_java4120.dll");
            System.out.println("OpenCV loaded successfully.");
        } catch (UnsatisfiedLinkError e) {
            System.out.println("Error loading OpenCV: " + e.getMessage());
            ;
        }
    }

    // Mélanger les lignes d'une image
    public static Mat scrambleImage(Mat image, int r, int s) {
        System.out.println("Mélange des lignes : démarrage");
        int height = image.rows();
        int width = image.cols();
        Mat scrambled = image.clone();
        for (int idLigne = 0; idLigne < height; idLigne++) {
            int newLine = (r + (2 * s + 1) * idLigne) % height;
            image.row(idLigne).copyTo(scrambled.row(newLine));
        }
        System.out.println("Mélange des lignes terminé.");
        return scrambled;
    }

    // Fonction pour traiter la vidéo et appliquer le chiffrement sur chaque frame
    public static void scrambleVideo(String inputPath, String outputPath, int r, int s, VideoCapture capture, VideoWriter writer) {
        System.out.println("Traitement de la vidéo en cours : " + inputPath);
        Mat frame = new Mat();
        int frameCount = 0;
        while (capture.read(frame)) {
            frameCount++;
            // Appliquer le chiffrement sur chaque frame
            Mat scrambledFrame = scrambleImage(frame, r, s);
            writer.write(scrambledFrame);  // Enregistrer la frame dans la vidéo de sortie
            if (frameCount % 30 == 0) {  // Log tous les 30 frames pour éviter trop de logs
                System.out.println("Frame traitée : " + frameCount);
            }
        }
        System.out.println("Traitement terminé. Total de frames traitées : " + frameCount);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Lecture de la vidéo
        String inputPath = "video.mp4";
        String outputPath = "output_video.mp4";
        VideoCapture capture = new VideoCapture(inputPath);

        if (!capture.isOpened()) {
            System.out.println("Erreur d'ouverture de la vidéo : " + inputPath);
            return;
        }

        System.out.println("Vidéo ouverte avec succès!");

        int frameWidth = (int) capture.get(Videoio.CAP_PROP_FRAME_WIDTH);
        int frameHeight = (int) capture.get(Videoio.CAP_PROP_FRAME_HEIGHT);
        Size frameSize = new Size(frameWidth, frameHeight);
        System.out.println("Dimensions vidéo : " + frameWidth + "x" + frameHeight);

        // Créer un VideoWriter pour enregistrer la vidéo
        VideoWriter writer = new VideoWriter(outputPath, VideoWriter.fourcc('X', 'V', 'I', 'D'), 30, frameSize);
        System.out.println("VideoWriter créé pour : " + outputPath);

        // Création d'un ImageView pour afficher les images dans JavaFX
        ImageView originalImageView = new ImageView();
        ImageView scrambledImageView = new ImageView();

        // Lancer le chiffrement/déchiffrement en parallèle
        int r = 123, s = 45;
        scrambleVideo(inputPath, outputPath, r, s, capture, writer);

        // Lecture et affichage des images en temps réel
        new Thread(() -> {
            System.out.println("Démarrage de l'affichage en temps réel...");
            Mat frame = new Mat();
            while (capture.read(frame)) {
                // Mélanger l'image
                Mat scrambledFrame = scrambleImage(frame, r, s);

                // Utiliser Platform.runLater pour mettre à jour l'UI de manière thread-safe
                Platform.runLater(() -> {
                    Image originalImage = MatToImage(frame);
                    Image scrambledImage = MatToImage(scrambledFrame);
                    originalImageView.setImage(originalImage);
                    scrambledImageView.setImage(scrambledImage);
                });
            }
            System.out.println("Affichage terminé.");
        }).start();

        // Affichage dans JavaFX
        HBox root = new HBox();
        root.getChildren().addAll(originalImageView, scrambledImageView);

        Scene scene = new Scene(root, frameWidth * 2, frameHeight);
        primaryStage.setTitle("Video Scramble");
        primaryStage.setScene(scene);
        primaryStage.show();

        // Libérer les ressources
        capture.release();
        writer.release();
        System.out.println("Capture et writer libérés.");
    }

    // Convertir une Mat en Image pour JavaFX
    public static Image MatToImage(Mat mat) {
        MatOfByte matOfByte = new MatOfByte();
        Imgcodecs.imencode(".png", mat, matOfByte);
        byte[] byteArray = matOfByte.toArray();
        return new Image(new ByteArrayInputStream(byteArray));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
