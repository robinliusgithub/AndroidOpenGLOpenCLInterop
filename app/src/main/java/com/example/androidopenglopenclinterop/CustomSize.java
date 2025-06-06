package com.example.androidopenglopenclinterop;

/**
 * Simplified Size class that replaces OpenCV's Size
 */
public class CustomSize {
    public int width;
    public int height;
    
    public CustomSize(int width, int height) {
        this.width = width;
        this.height = height;
    }
}
