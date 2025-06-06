package com.example.androidopenglopenclinterop;

/**
 * 替代 org.opencv.core.Core
 */
public class Core {
    // 旋转常量
    public static final int ROTATE_90_CLOCKWISE = 0;
    public static final int ROTATE_180 = 1;
    public static final int ROTATE_90_COUNTERCLOCKWISE = 2;

    // 这个方法将在没有OpenCV的情况下被忽略
    public static void rotate(CustomMat src, CustomMat dst, int rotateCode) {
        // 我们在实际使用时将绕过这个方法，所以这里什么都不做
    }
}
