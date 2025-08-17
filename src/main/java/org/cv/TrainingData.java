package org.cv;

import org.bytedeco.opencv.opencv_core.Mat;

public class TrainingData {
    public final Mat face;
    public final int label;

    public TrainingData(Mat face, int label) {
        this.face = face;
        this.label = label;
    }
}
