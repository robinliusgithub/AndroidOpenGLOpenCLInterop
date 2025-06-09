# Android OpenGL and OpenCL Interoperability Demo

This project is an Android application that demonstrates the interoperation between OpenGL ES and OpenCL on Android devices. By combining these two technologies, it leverages the parallel computing power of GPUs to process camera images and display the results in real-time on screen.

## Project Overview

The application captures video streams using the Android camera, renders them on screen via OpenGL ES, and can simultaneously process the images in real-time using OpenCL. This demonstrates how to efficiently combine graphics rendering and general-purpose computing on mobile devices.

### Key Features

- Real-time camera preview rendered with OpenGL ES
- Real-time image processing using OpenCL
- Texture sharing between OpenGL and OpenCL
- Support for different processing modes:
  - No processing mode
  - OpenCL direct processing mode (Laplacian filter edge detection)
- Performance monitoring (FPS display)

## Technical Architecture

### Technology Stack

- **Frontend**: Android (Java/Kotlin)
- **Graphics Rendering**: OpenGL ES 2.0
- **Parallel Computing**: OpenCL 1.2
- **Native Code**: C/C++ (via JNI)
- **Build System**: Gradle, CMake

### Main Components

1. **Java/Kotlin Layer**
   - `MainActivity`: Main interface and user interaction
   - `MyGLSurfaceView`: Custom OpenGL rendering view
   - `CameraGLSurfaceView`: Camera preview and rendering
   - `NativePart`: JNI interface class

2. **C++ Layer**
   - `JNIpart`: JNI interface implementation
   - `CLProcessor`: OpenCL processor
   - `opencl_wrapper`: OpenCL dynamic loading and initialization

## How to Use

### System Requirements

- Android device (Android 8.0 or higher recommended)
- Support for OpenGL ES 2.0
- GPU with OpenCL support (optional, the project will detect device capabilities)

### Building and Installation

1. Clone the repository:
   ```
   git clone <repository-URL>
   cd AndroidOpenGLOpenCLInterop
   ```

2. Open the project with Android Studio

3. Build and run:
   - Build and deploy to a device via Android Studio
   - Or use the command line: `./gradlew assembleDebug`

### Usage Instructions

1. After launching the app, grant camera permissions
2. The app starts in "No Processing" mode by default
3. Tap the menu to select different processing modes:
   - No Processing: Shows the camera preview directly
   - OpenCL Direct Processing: Uses Laplacian operator for edge detection (if the device supports OpenCL)
4. The screen displays the current processing mode and frame rate

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/androidopenglopenclinterop/
│   │   │   ├── MainActivity.kt              # Main activity
│   │   │   ├── MyGLSurfaceView.java         # OpenGL rendering view
│   │   │   ├── CameraGLSurfaceView.java     # Camera GL preview
│   │   │   ├── CameraGLRendererBase.java    # Camera renderer base class
│   │   │   ├── CameraRenderer.java          # Camera renderer
│   │   │   └── NativePart.java              # JNI interface
│   │   ├── cpp/
│   │   │   ├── CMakeLists.txt               # CMake build configuration
│   │   │   ├── jni.cpp                      # JNI implementation
│   │   │   ├── CLProcessor.cpp              # OpenCL processing implementation
│   │   │   ├── CLProcessor.hpp              # OpenCL processing header file
│   │   │   └── opencl_wrapper.cpp           # OpenCL dynamic loading
│   │   ├── res/                             # Resource files
│   │   └── AndroidManifest.xml              # Application manifest
│   └── androidTest/                          # Android tests
└── build.gradle                              # Gradle build configuration
```

## Technical Details

### OpenCL Integration

The project uses dynamic loading to integrate OpenCL, allowing it to run even on devices without OpenCL support. Main process:

1. Detect if the device supports OpenCL at runtime
2. Dynamically load OpenCL functions
3. Leverage OpenCL and OpenGL interoperability to share data between them
4. Process images using OpenCL kernels (e.g., Laplacian edge detection)

### OpenGL and OpenCL Interaction

The application implements OpenGL and OpenCL interaction through the following steps:

1. Render camera preview to texture using OpenGL
2. Create OpenCL shared objects from OpenGL textures
3. Process image data using OpenCL kernels
4. Write the processing results back to OpenGL textures
5. Display the processed image using OpenGL


