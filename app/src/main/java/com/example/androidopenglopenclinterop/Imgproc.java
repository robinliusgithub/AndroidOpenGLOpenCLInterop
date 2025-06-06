package com.example.androidopenglopenclinterop;

/**
 * 替代 org.opencv.imgproc.Imgproc
 */
public class Imgproc {
    public static void cvtColor(CustomMat src, CustomMat dst, int code) {
        // 在我们的实现中不会真正使用这个方法，所以这里不做任何操作
    }
    
    // 颜色转换代码
    public static final int COLOR_YUV420sp2RGBA = 99;
    public static final int COLOR_YUV2RGBA_NV21 = 98;
    public static final int COLOR_YUV2GRAY_420 = 97;
    // 可以根据需要添加更多常量
}
