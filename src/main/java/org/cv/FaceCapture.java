package org.cv;

import org.bytedeco.javacpp.BytePointer;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;
import javax.imageio.ImageIO;
import static org.bytedeco.opencv.global.opencv_imgcodecs.imwrite;
import static org.bytedeco.opencv.global.opencv_imgproc.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

public class FaceCapture extends Thread {

    private final CascadeClassifier faceDetector;
    private final String folderPath;
    private final ImagePanel imagePanel;
    private final VideoCapture camera;
    private final RectVector faces = new RectVector();
    private final AtomicBoolean captureRequested = new AtomicBoolean(false);
    private int count = 0;


    public FaceCapture(VideoCapture camera, ImagePanel panel, String personName) {
        this.camera = camera;
        this.imagePanel = panel;
        this.folderPath = "training/" + personName;
        new File(folderPath).mkdirs();

        faceDetector = new CascadeClassifier("data/haarcascades/haarcascade_frontalface_default.xml");
        if (faceDetector.empty()) {
            System.err.println("Failed to load Haar Cascade.");
        }
    }

    public void captureRequest()
    {
        captureRequested.set(true);
    }

    @Override
    public void run() {
        Mat frame = new Mat();
        while (camera.read(frame)) {
            Mat gray = new Mat();
            cvtColor(frame, gray, COLOR_BGR2GRAY);
            faceDetector.detectMultiScale(gray, faces);

            for (int i = 0; i < faces.size(); i++) {
                Rect face = faces.get(i);
                rectangle(frame, face, Scalar.GREEN);
            }

            try {
                BytePointer buf = new BytePointer();
                opencv_imgcodecs.imencode(".jpg", frame, buf);
                byte[] byteArray = new byte[(int) buf.limit()];
                buf.get(byteArray);
                BufferedImage bufImage = ImageIO.read(new ByteArrayInputStream(byteArray));
                imagePanel.updateImage(bufImage);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            if (captureRequested.get() && faces.size() > 0) {
                Rect face = faces.get(0);
                Mat faceMat = new Mat(gray, face).clone();
                resize(faceMat, faceMat, new Size(200, 200));
                String filename = folderPath + "/" + (count++) + ".png";
                imwrite(filename, faceMat);
                System.out.println("Captured: " + filename);
                FaceMainFrame.setStatus("Captured: " + filename);
                captureRequested.set(false);
            }

            try {
                Thread.sleep(30); // ~30 FPS
            } catch (InterruptedException e) {
                break;
            }
        }

        camera.release();
        FaceMainFrame.setStatus("Done. Captured " + count + " face(s).");
    }

}
