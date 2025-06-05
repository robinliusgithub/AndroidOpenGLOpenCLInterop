package com.example.androidopenglopenclinterop

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.TextureView
import android.view.View
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private lateinit var textureView: TextureView
    private lateinit var cameraPreview: CameraPreview
    
    // 使用新的ActivityResult API处理权限
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            setupCamera()
        } else {
            Toast.makeText(this, "相机权限被拒绝", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        textureView = findViewById(R.id.texture_view)
        
        // 检查相机权限
        if (hasCameraPermission()) {
            setupCamera()
        } else {
            requestCameraPermission()
        }
    }
    
    private fun setupCamera() {
        cameraPreview = CameraPreview(this, textureView)
    }
    
    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun requestCameraPermission() {
        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
    }
    
    override fun onResume() {
        super.onResume()
        if (::cameraPreview.isInitialized && hasCameraPermission()) {
            cameraPreview.startCamera()
        }
    }
    
    override fun onPause() {
        super.onPause()
        if (::cameraPreview.isInitialized) {
            cameraPreview.closeCamera()
        }
    }
}