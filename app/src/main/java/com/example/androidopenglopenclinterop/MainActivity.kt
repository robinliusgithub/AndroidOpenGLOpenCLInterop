package com.example.androidopenglopenclinterop

import android.Manifest
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.opengl.GLSurfaceView
import android.os.Bundle
import android.view.*
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private lateinit var glSurfaceView: MyGLSurfaceView
    private lateinit var previewContainer: FrameLayout
    private lateinit var processingModeText: TextView
    private lateinit var openclStatusText: TextView
    
    private var builtWithOpenCL = false
    
    // 使用新的ActivityResult API处理权限
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            setupGLView()
        } else {
            Toast.makeText(this, "相机权限被拒绝", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 设置全屏和屏幕常亮
        window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        
        setContentView(R.layout.activity_main)
        
        previewContainer = findViewById(R.id.preview_container)
        processingModeText = findViewById(R.id.processing_mode)
        openclStatusText = findViewById(R.id.opencl_status)
        
        // 检查OpenCL是否可用
        builtWithOpenCL = NativePart.builtWithOpenCL()
        
        // 更新OpenCL状态显示
        openclStatusText.text = if (builtWithOpenCL) "OpenCL: 可用" else "OpenCL: 不可用"
        
        // 检查相机权限
        if (hasCameraPermission()) {
            setupGLView()
        } else {
            requestCameraPermission()
        }
        
        // 设置处理模式文本
        runOnUiThread {
            processingModeText.text = "处理模式：无处理"
        }
    }
    
    private fun setupGLView() {
        // 创建GLSurfaceView
        glSurfaceView = MyGLSurfaceView(this, null)
        glSurfaceView.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        
        // 设置Camera纹理监听器
        glSurfaceView.setCameraTextureListener(glSurfaceView)
        
        // 设置初始处理模式
        glSurfaceView.setProcessingMode(NativePart.PROCESSING_MODE_NO_PROCESSING)
        
        // 清除容器中之前的视图
        previewContainer.removeAllViews()
        // 添加GLSurfaceView
        previewContainer.addView(glSurfaceView)
        
        // 查找FPS文本视图并将其设置到GLSurfaceView
        val fpsText = findViewById<TextView>(R.id.fps_text)
        glSurfaceView.mFpsText = fpsText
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
        if (::glSurfaceView.isInitialized && hasCameraPermission()) {
            glSurfaceView.onResume()
        }
    }
    
    override fun onPause() {
        super.onPause()
        if (::glSurfaceView.isInitialized) {
            glSurfaceView.onPause()
        }
    }
    
    // 创建菜单
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.add("无处理")
        if (builtWithOpenCL) {
            menu.add("OpenCL直接处理")
        } else {
            // 如果没有OpenCL支持，添加提示菜单项
            val item = menu.add("OpenCL不可用")
            item.isEnabled = false
        }
        return true
    }
    
    // 处理菜单选项
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        val procName: String
        val procMode: Int
        
        when (item.title) {
            "无处理" -> {
                procMode = NativePart.PROCESSING_MODE_NO_PROCESSING
                procName = "处理模式：无处理"
            }
            "OpenCL直接处理" -> {
                if (builtWithOpenCL) {
                    procMode = NativePart.PROCESSING_MODE_OCL_DIRECT
                    procName = "处理模式：OpenCL直接"
                    Toast.makeText(this, "已切换到OpenCL直接处理模式", Toast.LENGTH_SHORT).show()
                } else {
                    procMode = NativePart.PROCESSING_MODE_NO_PROCESSING
                    procName = "处理模式：OpenCL不可用"
                    Toast.makeText(this, "设备不支持OpenCL", Toast.LENGTH_LONG).show()
                }
            }
            "OpenCL不可用" -> {
                // 不可用项，不做任何操作
                return true
            }
            else -> {
                procMode = NativePart.PROCESSING_MODE_NO_PROCESSING
                procName = "处理模式：未知"
            }
        }
        
        if (::glSurfaceView.isInitialized) {
            glSurfaceView.setProcessingMode(procMode)
            processingModeText.text = procName
        }
        
        return true
    }
}