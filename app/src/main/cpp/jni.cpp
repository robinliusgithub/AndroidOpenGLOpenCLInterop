#include <jni.h>
#include "CLProcessor.hpp"

extern "C" {
JNIEXPORT jboolean JNICALL Java_com_example_androidopenglopenclinterop_NativePart_builtWithOpenCL(JNIEnv * env, jclass cls);

JNIEXPORT jint JNICALL Java_com_example_androidopenglopenclinterop_NativePart_initCL(JNIEnv * env, jclass cls);

JNIEXPORT void JNICALL Java_com_example_androidopenglopenclinterop_NativePart_closeCL(JNIEnv * env, jclass cls);

JNIEXPORT void JNICALL Java_com_example_androidopenglopenclinterop_NativePart_processFrame(JNIEnv * env, jclass cls, jint tex1, jint tex2, jint w, jint h, jint mode);

JNIEXPORT jboolean JNICALL Java_com_example_androidopenglopenclinterop_NativePart_builtWithOpenCL(JNIEnv * env, jclass cls)
{
    return bindOpenCLLibrary() ? JNI_TRUE : JNI_FALSE;
}

JNIEXPORT jint JNICALL Java_com_example_androidopenglopenclinterop_NativePart_initCL(JNIEnv * env, jclass cls)
{
    return initCL();
}

JNIEXPORT void JNICALL Java_com_example_androidopenglopenclinterop_NativePart_closeCL(JNIEnv * env, jclass cls)
{
    closeCL();
}

JNIEXPORT void JNICALL Java_com_example_androidopenglopenclinterop_NativePart_processFrame(JNIEnv * env, jclass cls, jint tex1, jint tex2, jint w, jint h, jint mode)
{
    processFrame(tex1, tex2, w, h, mode);
}
} // extern "C"
