package com.example.androidopenglopenclinterop;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Surface;

/**
 * 简化版的相机视图，不依赖于 OpenCV
 * 这个类只包含了基本的相机操作，用于与 CameraGLSurfaceView 一起工作
 */
public class CustomCamera2View {
    private static final String TAG = "CustomCamera2View";
    private CameraDevice mCameraDevice;
    private Surface mSurface;
    private SurfaceTexture mSurfaceTexture;
    private Context mContext;
    
    public CustomCamera2View(Context context) {
        mContext = context;
    }
    
    public CustomCamera2View(Context context, AttributeSet attrs) {
        mContext = context;
    }

    public void setSurfaceTexture(SurfaceTexture surfaceTexture) {
        mSurfaceTexture = surfaceTexture;
        if (mSurfaceTexture != null) {
            mSurface = new Surface(mSurfaceTexture);
        }
    }
    
    public void openCamera(int cameraId) {
        // 打开摄像头
        Log.d(TAG, "Opening camera: " + cameraId);
        // 这里实际开启相机的代码已经被移到 CameraGLRendererBase 类中
    }
    
    public void closeCamera() {
        // 关闭摄像头
        Log.d(TAG, "Closing camera");
        if (mCameraDevice != null) {
            mCameraDevice.close();
            mCameraDevice = null;
        }
        if (mSurface != null) {
            mSurface.release();
            mSurface = null;
        }
    }
}
