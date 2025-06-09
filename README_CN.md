# Android OpenGL与OpenCL交互示例

这个项目是一个Android应用程序，演示了OpenGL ES和OpenCL在Android设备上的交互使用。通过结合这两种技术，可以利用GPU的并行计算能力来处理相机图像，并在屏幕上实时显示处理结果。

## 项目概述

该应用程序使用Android相机捕获视频流，通过OpenGL ES渲染到屏幕上，同时可以使用OpenCL对图像进行实时处理。这展示了如何在移动设备上高效地结合图形渲染和通用计算。

### 主要功能

- 实时相机预览并通过OpenGL ES渲染
- 使用OpenCL对相机图像进行实时处理
- OpenGL与OpenCL之间的纹理共享
- 支持不同的图像处理模式：
  - 无处理模式
  - OpenCL直接处理模式（拉普拉斯滤波边缘检测）
- 性能监测（FPS显示）

## 技术架构

### 使用的技术栈

- **前端**: Android (Java/Kotlin)
- **图形渲染**: OpenGL ES 2.0
- **并行计算**: OpenCL 1.2
- **本地代码**: C/C++ (通过JNI)
- **构建系统**: Gradle, CMake

### 主要组件

1. **Java/Kotlin层**
   - `MainActivity`: 主界面和用户交互
   - `MyGLSurfaceView`: 自定义的OpenGL渲染视图
   - `CameraGLSurfaceView`: 相机预览和渲染
   - `NativePart`: JNI接口类

2. **C++层**
   - `JNIpart`: JNI接口实现
   - `CLProcessor`: OpenCL处理器
   - `opencl_wrapper`: OpenCL动态加载和初始化

## 如何使用

### 系统要求

- Android 设备（建议 Android 8.0 或更高版本）
- 支持OpenGL ES 2.0
- 支持OpenCL的GPU（可选，项目会检测设备能力）

### 构建与安装

1. 克隆仓库：
   ```
   git clone <仓库URL>
   cd AndroidOpenGLOpenCLInterop
   ```

2. 使用Android Studio打开项目

3. 构建并运行：
   - 通过Android Studio构建并部署到设备
   - 或使用命令行：`./gradlew assembleDebug`

### 使用说明

1. 启动应用后，授予相机权限
2. 应用默认处于"无处理"模式
3. 点击菜单选择不同的处理模式：
   - 无处理：直接显示相机预览
   - OpenCL直接处理：使用拉普拉斯算子进行边缘检测（如果设备支持OpenCL）
4. 屏幕将显示当前处理模式和帧率

## 项目结构

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/androidopenglopenclinterop/
│   │   │   ├── MainActivity.kt              # 主活动
│   │   │   ├── MyGLSurfaceView.java         # OpenGL渲染视图
│   │   │   ├── CameraGLSurfaceView.java     # 相机GL预览
│   │   │   ├── CameraGLRendererBase.java    # 相机渲染基类
│   │   │   ├── CameraRenderer.java          # 相机渲染器
│   │   │   └── NativePart.java              # JNI接口
│   │   ├── cpp/
│   │   │   ├── CMakeLists.txt               # CMake构建配置
│   │   │   ├── jni.cpp                      # JNI实现
│   │   │   ├── CLProcessor.cpp              # OpenCL处理实现
│   │   │   ├── CLProcessor.hpp              # OpenCL处理头文件
│   │   │   └── opencl_wrapper.cpp           # OpenCL动态加载
│   │   ├── res/                             # 资源文件
│   │   └── AndroidManifest.xml              # 应用清单
│   └── androidTest/                          # Android测试
└── build.gradle                              # Gradle构建配置
```

## 技术细节

### OpenCL集成

项目使用动态加载方式集成OpenCL，这样即使在不支持OpenCL的设备上也能运行。主要流程：

1. 运行时检测设备是否支持OpenCL
2. 动态加载OpenCL函数
3. 利用OpenCL和OpenGL的互操作性在它们之间共享数据
4. 使用OpenCL内核处理图像（例如拉普拉斯边缘检测）

### OpenGL与OpenCL交互

应用通过以下步骤实现OpenGL和OpenCL的交互：

1. 使用OpenGL渲染相机预览到纹理
2. 创建OpenCL从OpenGL纹理的共享对象
3. 使用OpenCL内核处理图像数据
4. 将处理结果写回OpenGL纹理
5. 用OpenGL显示处理后的图像

