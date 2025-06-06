package com.example.androidopenglopenclinterop;

/**
 * Simplified Mat class that replaces OpenCV's Mat
 * For this OpenGL-based application, we don't need the full functionality of OpenCV's Mat
 */
public class CustomMat {
    public void release() {
        // No resources to release in this simplified implementation
    }
}
