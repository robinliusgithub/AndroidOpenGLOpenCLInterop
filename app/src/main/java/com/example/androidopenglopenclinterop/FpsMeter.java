package com.example.androidopenglopenclinterop;

import java.text.DecimalFormat;

import com.example.androidopenglopenclinterop.Core;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.Log;

public class FpsMeter {
    private static final String TAG = "FpsMeter";
    private static final int STEP = 20;
    private static final DecimalFormat FPS_FORMAT = new DecimalFormat("0.00");

    private int mFramesCouner;
    private double mFrequency;
    private long mPrevFrameTime;
    private String mStrfps;
    Paint mPaint;
    boolean mIsInitialized = false;
    int mWidth = 0;
    int mHeight = 0;

    public void init() {
        mFramesCouner = 0;
        //mFrequency = Core.getTickFrequency();
        //mPrevFrameTime = Core.getTickCount();
        mStrfps = "";

        mPaint = new Paint();
        mPaint.setColor(Color.GREEN);
        mPaint.setTextSize(25);

        mIsInitialized = true;
    }

    public void measure() {
        if (!mIsInitialized) {
            init();
        }
        mFramesCouner++;
        if (mFramesCouner % STEP == 0) {
            long time = 0;//Core.getTickCount();
            double fps = STEP * mFrequency / (time - mPrevFrameTime);
            mPrevFrameTime = time;
            if (mWidth != 0 && mHeight != 0) {
                mStrfps = FPS_FORMAT.format(fps) + " FPS@" + Integer.valueOf(mWidth) + "x" + Integer.valueOf(mHeight);
            } else {
                mStrfps = FPS_FORMAT.format(fps) + " FPS";
            }
            Log.i(TAG, mStrfps);
        }
    }

    public void setResolution(int width, int height) {
        mWidth = width;
        mHeight = height;
    }

    public void draw(Canvas canvas, float offsetx, float offsety) {
        if (!mIsInitialized) {
            init();
        }
        canvas.drawText(mStrfps, offsetx, offsety, mPaint);
    }
}
