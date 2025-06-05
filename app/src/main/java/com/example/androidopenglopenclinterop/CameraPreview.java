package com.example.androidopenglopenclinterop;

import android.content.Context;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CameraMetadata;
import android.hardware.camera2.CaptureRequest;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import android.util.Size;
import android.view.Surface;
import android.view.TextureView;
import android.view.ViewGroup;

import androidx.annotation.NonNull;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;

public class CameraPreview {
    private static final String TAG = "CameraPreview";
    
    private Context context;
    private TextureView textureView;
    private CameraDevice cameraDevice;
    private CameraCaptureSession cameraCaptureSession;
    private CaptureRequest.Builder captureRequestBuilder;
    private Size previewSize;
    private String cameraId;
    private HandlerThread backgroundThread;
    private Handler backgroundHandler;
    private int sensorOrientation;
    
    public CameraPreview(Context context, TextureView textureView) {
        this.context = context;
        this.textureView = textureView;
    }
    
    public void startCamera() {
        startBackgroundThread();
        
        if (textureView.isAvailable()) {
            openCamera(textureView.getWidth(), textureView.getHeight());
        } else {
            textureView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
                @Override
                public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
                    openCamera(width, height);
                }
                
                @Override
                public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
                    configureTransform(width, height);
                }
                
                @Override
                public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
                    return false;
                }
                
                @Override
                public void onSurfaceTextureUpdated(SurfaceTexture surface) {
                }
            });
        }
    }
    
    private void openCamera(int width, int height) {
        CameraManager manager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        try {
            for (String cameraId : manager.getCameraIdList()) {
                CameraCharacteristics characteristics = manager.getCameraCharacteristics(cameraId);
                
                // 使用后置摄像头
                Integer facing = characteristics.get(CameraCharacteristics.LENS_FACING);
                if (facing != null && facing == CameraCharacteristics.LENS_FACING_FRONT) {
                    continue;
                }
                
                StreamConfigurationMap map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);
                if (map == null) {
                    continue;
                }
                
                // 获取传感器方向
                sensorOrientation = characteristics.get(CameraCharacteristics.SENSOR_ORIENTATION);
                
                // 查找合适的预览尺寸
                previewSize = chooseOptimalSize(map.getOutputSizes(SurfaceTexture.class), width, height);
                
                // 配置TextureView的变换以适应预览尺寸和设备方向
                configureTransform(width, height);
                
                this.cameraId = cameraId;
                break;
            }
            
            manager.openCamera(cameraId, new CameraDevice.StateCallback() {
                @Override
                public void onOpened(@NonNull CameraDevice camera) {
                    cameraDevice = camera;
                    createCameraPreviewSession();
                }
                
                @Override
                public void onDisconnected(@NonNull CameraDevice camera) {
                    camera.close();
                    cameraDevice = null;
                }
                
                @Override
                public void onError(@NonNull CameraDevice camera, int error) {
                    camera.close();
                    cameraDevice = null;
                    Log.e(TAG, "Camera open error: " + error);
                }
            }, backgroundHandler);
            
        } catch (CameraAccessException e) {
            Log.e(TAG, "Camera access error", e);
        } catch (SecurityException e) {
            Log.e(TAG, "Camera permission not granted", e);
        }
    }
    
    private void createCameraPreviewSession() {
        try {
            SurfaceTexture texture = textureView.getSurfaceTexture();
            texture.setDefaultBufferSize(previewSize.getWidth(), previewSize.getHeight());
            
            Surface surface = new Surface(texture);
            
            captureRequestBuilder = cameraDevice.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW);
            captureRequestBuilder.addTarget(surface);
            
            // 创建相机预览会话
            cameraDevice.createCaptureSession(
                    Collections.singletonList(surface),
                    new CameraCaptureSession.StateCallback() {
                        @Override
                        public void onConfigured(@NonNull CameraCaptureSession session) {
                            if (cameraDevice == null) {
                                return;
                            }
                            
                            cameraCaptureSession = session;
                            try {
                                // 设置自动对焦模式
                                captureRequestBuilder.set(CaptureRequest.CONTROL_AF_MODE,
                                        CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE);
                                
                                // 开始预览
                                cameraCaptureSession.setRepeatingRequest(
                                        captureRequestBuilder.build(), null, backgroundHandler);
                                
                            } catch (CameraAccessException e) {
                                Log.e(TAG, "Failed to set preview session", e);
                            }
                        }
                        
                        @Override
                        public void onConfigureFailed(@NonNull CameraCaptureSession session) {
                            Log.e(TAG, "Failed to configure camera session");
                        }
                    }, null);
        } catch (CameraAccessException e) {
            Log.e(TAG, "Failed to create camera preview session", e);
        }
    }
    
    // 更新选择最佳预览尺寸的方法，以保持宽高比
    private Size chooseOptimalSize(Size[] choices, int viewWidth, int viewHeight) {
        // 确保视图宽度小于高度（竖屏模式）
        if (viewWidth > viewHeight) {
            int temp = viewWidth;
            viewWidth = viewHeight;
            viewHeight = temp;
        }
        
        // 目标宽高比
        double targetRatio = (double) viewWidth / viewHeight;
        double minDiff = Double.MAX_VALUE;
        Size optimalSize = null;
        
        // 尝试找到最接近目标宽高比的尺寸
        for (Size size : choices) {
            // 确保我们选择的预览尺寸的宽度小于高度（竖屏模式）
            double ratio;
            if (size.getWidth() > size.getHeight()) {
                // 如果相机返回的尺寸是横向的，交换计算宽高比
                ratio = (double) size.getHeight() / size.getWidth();
            } else {
                ratio = (double) size.getWidth() / size.getHeight();
            }
            
            if (Math.abs(ratio - targetRatio) < minDiff) {
                optimalSize = size;
                minDiff = Math.abs(ratio - targetRatio);
            }
        }
        
        // 如果没有找到合适的，就选择最大的
        if (optimalSize == null) {
            return choices[0]; // 最大尺寸
        }
        
        return optimalSize;
    }
    
    private static class CompareSizesByArea implements Comparator<Size> {
        @Override
        public int compare(Size lhs, Size rhs) {
            // 按降序排列
            return Long.signum((long) rhs.getWidth() * rhs.getHeight() -
                    (long) lhs.getWidth() * lhs.getHeight());
        }
    }
    
    private void startBackgroundThread() {
        backgroundThread = new HandlerThread("CameraBackground");
        backgroundThread.start();
        backgroundHandler = new Handler(backgroundThread.getLooper());
    }
    
    public void stopBackgroundThread() {
        if (backgroundThread != null) {
            backgroundThread.quitSafely();
            try {
                backgroundThread.join();
                backgroundThread = null;
                backgroundHandler = null;
            } catch (InterruptedException e) {
                Log.e(TAG, "Background thread interrupted", e);
            }
        }
    }
    
    public void closeCamera() {
        if (cameraCaptureSession != null) {
            cameraCaptureSession.close();
            cameraCaptureSession = null;
        }
        
        if (cameraDevice != null) {
            cameraDevice.close();
            cameraDevice = null;
        }
        
        stopBackgroundThread();
    }
    
    private void configureTransform(int viewWidth, int viewHeight) {
        if (null == textureView || null == previewSize) {
            return;
        }
        
        Matrix matrix = new Matrix();
        int rotation = 0; // 竖屏模式下通常是0度
        
        RectF viewRect = new RectF(0, 0, viewWidth, viewHeight);
        // 竖屏模式下不需要交换宽高
        RectF bufferRect = new RectF(0, 0, previewSize.getWidth(), previewSize.getHeight());
        float centerX = viewRect.centerX();
        float centerY = viewRect.centerY();
        
        // 调整预览矩形的位置，使其居中
        bufferRect.offset(centerX - bufferRect.centerX(), centerY - bufferRect.centerY());
        
        // 计算预览和视图的比例
        float previewRatio = (float) previewSize.getWidth() / previewSize.getHeight();
        float screenRatio = (float) viewWidth / viewHeight;
        
        // 计算缩放比例，保证画面完整且保持原始纵横比
        float scale;
        if (previewRatio > screenRatio) {
            // 如果预览比例更宽，按宽度缩放
            scale = (float) viewWidth / previewSize.getHeight();
        } else {
            // 如果预览比例更窄，按高度缩放
            scale = (float) viewHeight / previewSize.getWidth();
        }
        
        // 应用缩放，确保画面完整显示
        matrix.postScale(scale, scale, centerX, centerY);
        
        // 适应旋转
        matrix.postRotate(rotation, centerX, centerY);
        
        textureView.setTransform(matrix);
    }
}
