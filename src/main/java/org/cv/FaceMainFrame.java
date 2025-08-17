package org.cv;

import org.bytedeco.opencv.global.opencv_core;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.global.opencv_imgproc;
import org.bytedeco.opencv.opencv_core.*;
import org.bytedeco.opencv.opencv_core.Point;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;
import org.bytedeco.opencv.opencv_videoio.VideoCapture;
import org.bytedeco.opencv.opencv_face.LBPHFaceRecognizer;
import org.bytedeco.javacpp.BytePointer;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.IntBuffer;
import java.util.*;
import java.util.Arrays;
import java.util.List;

public class FaceMainFrame extends JFrame {
	private final JButton capture, captureImage, start, stop, train;
	private final JLabel label1, label2;
	private static JLabel label3;
	private final JTextField tf;
	private final ImagePanel image;
	private final Mat frame = new Mat();
	private final Mat frameAux = new Mat();
	private VideoCapture video;
	private boolean begin = false;
	private BufferedImage bufImage;
	private RecognizeThread thread;
	private FaceCapture faceCapture;
	private final ArrayList<String> database = new ArrayList<>();

	public FaceMainFrame() {
		super("Face Recognition");

		setLayout(new FlowLayout());

		image = new ImagePanel(new ImageIcon("images/640x480.gif").getImage());
		capture = new JButton("Start Capture Camera");
		captureImage = new JButton("Capture");
		train = new JButton("Train");
		start = new JButton("Start Recognizer Camera");
		stop = new JButton("Stop Camera");
		stop.setEnabled(false);
		captureImage.setEnabled(false);

		label1 = new JLabel("Source : ");
		label2 = new JLabel("(zero for local webcamera)");
		label3 = new JLabel("Welcome to Face Recognition App");
		tf = new JTextField("0", 10);

		Listener l = new Listener();

		image.setSize(640, 480);
		image.setBackground(Color.BLACK);

		add(label1);
		add(tf);
		add(label2);

		add(image);
		add(capture);
		add(captureImage);
		add(train);
		add(start);
		add(stop);
		add(label3);

		capture.addActionListener(l);
		captureImage.addActionListener(l);
		start.addActionListener(l);
		stop.addActionListener(l);
		train.addActionListener(l);

		setSize(650, 605);
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setVisible(true);
	}

	private class Listener implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			if (e.getSource().equals(start)) {
				startRecognize();
			} else if (e.getSource().equals(stop)) {
				stopRecognize();
			} else if (e.getSource().equals(train)) {
				trainModel();
			} else if (e.getSource().equals(capture)) {
				startCaptureCamera();
			} else if (e.getSource().equals(captureImage)) {
				startCaptureImage();
			}
		}
	}


	public static void setStatus(String status)
	{
		label3.setText(status);
	}

	private void startRecognize() {
		if (!begin) {
			int source = Integer.parseInt(tf.getText());
			video = new VideoCapture(source);
			start.setEnabled(false);
			stop.setEnabled(true);
			capture.setEnabled(false);

			if (video.isOpened()) {
				thread = new RecognizeThread();
				thread.start();
				begin = true;
				train.setEnabled(false);
			}
		}
	}

	private void startCaptureCamera() {
		if (!begin) {
			int source = Integer.parseInt(tf.getText());
			video = new VideoCapture(source);
			start.setEnabled(false);
			stop.setEnabled(true);



			if (video.isOpened()) {
				String personId = JOptionPane.showInputDialog("Enter person ID:");
				if (personId == null || personId.trim().isEmpty()) {
					System.out.println("Person ID is required.");
					return;
				}
				capture.setEnabled(false);
				faceCapture = new FaceCapture(video, image, personId);
				faceCapture.start();
				begin = true;
				captureImage.setEnabled(true);
				train.setEnabled(false);
			}
		}
	}

	private void startCaptureImage() {
		if (video.isOpened()) {
			faceCapture.captureRequest();
		}
	}


	private void stopRecognize() {
		if (begin) {
			start.setEnabled(true);
			stop.setEnabled(false);
			capture.setEnabled(true);
			captureImage.setEnabled(false);
			train.setEnabled(true);
			video.release();
			begin = false;
		}
	}

	private void trainModel() {
		start.setEnabled(false);
		stop.setEnabled(false);
		thread = new RecognizeThread("training");

		try {
			Thread.sleep(500);
		} catch (Exception ignored) {
		}

		start.setEnabled(true);
		stop.setEnabled(true);
	}

	class RecognizeThread extends Thread {
		private final LBPHFaceRecognizer model;
		private boolean trainingMode = false;

		RecognizeThread() {
			model = LBPHFaceRecognizer.create();
			model.read("data/lbph_trained_classifier.xml");
		}

		RecognizeThread(String mode) {
			trainingMode = true;
			model = LBPHFaceRecognizer.create();

			List<String> labelNames = new ArrayList<>();
			List<TrainingData> data = prepareTrainingData(labelNames);

			MatVector faces = new MatVector(data.size());
			Mat labelsMat = new Mat(data.size(), 1, opencv_core.CV_32SC1);
			IntBuffer labelsBuf = labelsMat.createBuffer();

			for (int i = 0; i < data.size(); i++) {
				faces.put(i, data.get(i).face);
				labelsBuf.put(i, data.get(i).label);
			}

			model.train(faces, labelsMat);

			for (int i = 0; i < labelNames.size(); i++) {
				model.setLabelInfo(i + 1, labelNames.get(i)); // if labels start from 1
			}

			model.save("data/lbph_trained_classifier.xml");
			JOptionPane.showMessageDialog(getParent(), "Training Done");
		}


		@Override
		public void run() {
			if (trainingMode) return;

			while (video.isOpened() && begin) {
				video.read(frameAux);
				if (frameAux.empty()) continue;

				opencv_imgproc.resize(frameAux, frame, new Size(640, 480));
				Mat result = predictImage(frame.clone());

				BytePointer buf = new BytePointer();
				opencv_imgcodecs.imencode(".jpg", result, buf);
				byte[] byteArray = new byte[(int) buf.limit()];
				buf.get(byteArray);

				try (InputStream in = new ByteArrayInputStream(byteArray)) {
					bufImage = ImageIO.read(in);
					image.updateImage(bufImage);
				} catch (IOException ex) {
					ex.printStackTrace();
				}

				try {
					Thread.sleep(30);
				} catch (InterruptedException ignored) {
				}
			}
		}

		private List<TrainingData> prepareTrainingData(List<String> labelNames) {
			File rootDir = new File("training");
			File[] folders = rootDir.listFiles(File::isDirectory);
			Arrays.sort(Objects.requireNonNull(folders));

			List<TrainingData> trainingDataList = new ArrayList<>();

			for (File folder : folders) {
				String labelStr = folder.getName();
				int label;

				try {
					label = Integer.parseInt(labelStr);
				} catch (NumberFormatException e) {
					System.err.println("Invalid folder name for label: " + labelStr);
					continue;
				}

				File[] files = folder.listFiles();
				Arrays.sort(Objects.requireNonNull(files));

				for (File file : files) {
					Mat img = opencv_imgcodecs.imread(file.getAbsolutePath());
					List<Object> result = faceDetection(img);
					if (result.get(0) != null) {
						trainingDataList.add(new TrainingData((Mat) result.get(0), label));
					}
				}

				// Ask name for the label (optional)
				String name = JOptionPane.showInputDialog(null, "Enter name for ID " + label + ":");
				labelNames.add(name);
			}

			return trainingDataList;
		}

		private List<Object> faceDetection(Mat image) {
			Mat gray = new Mat();
			opencv_imgproc.cvtColor(image, gray, opencv_imgproc.COLOR_BGR2GRAY);

			CascadeClassifier detector = new CascadeClassifier("data/haarcascades/haarcascade_frontalface_default.xml");
			RectVector faces = new RectVector();
			detector.detectMultiScale(gray, faces);

			if (faces.size() > 0) {
				Rect face = faces.get(0);
				Mat faceImg = new Mat(gray, face);
				return Arrays.asList(faceImg, face);
			}

			return Arrays.asList(null, null);
		}

		private Mat predictImage(Mat testImg) {
			List<Object> result = faceDetection(testImg);
			Mat face = (Mat) result.get(0);
			Rect rect = (Rect) result.get(1);

			if (face != null && rect != null) {
				int[] label = new int[1];
				double[] confidence = new double[1];
				model.predict(face, label, confidence);

				String name = confidence[0] < 70 ? model.getLabelInfo(label[0]).getString() : "Unknown";

				opencv_imgproc.rectangle(testImg,
						new Point(rect.x(), rect.y()),
						new Point(rect.x() + rect.width(), rect.y() + rect.height()),
						new Scalar(0, 255, 0, 1));

				opencv_imgproc.putText(testImg, name,
						new Point(rect.x(), rect.y() - 10),
						opencv_imgproc.FONT_HERSHEY_SIMPLEX,
						0.8, new Scalar(255, 0, 0, 1));
			}

			return testImg;
		}
	}

	public static void main(String[] args) {
		new FaceMainFrame();
	}
}
