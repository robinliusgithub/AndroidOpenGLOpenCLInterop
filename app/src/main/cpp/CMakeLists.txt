cmake_minimum_required(VERSION 3.18.1)

set(target JNIpart)
project(${target} CXX)

message(STATUS "ANDROID_ABI=${ANDROID_ABI}")

# 不再依赖OpenCV，仅查找OpenCL
#find_package(OpenCL QUIET)

file(GLOB srcs *.cpp *.c)
file(GLOB hdrs *.hpp *.h)

# For 16k pages support with NDK prior 27
# Details: https://developer.android.com/guide/practices/page-sizes?hl=en
if(ANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES)
  if(ANDROID_ABI STREQUAL arm64-v8a OR ANDROID_ABI STREQUAL x86_64)
    set(CMAKE_SHARED_LINKER_FLAGS "${CMAKE_SHARED_LINKER_FLAGS} -Wl,-z,max-page-size=16384")
  endif()
endif()

include_directories("${CMAKE_CURRENT_LIST_DIR}")
add_library(${target} SHARED ${srcs} ${hdrs})

target_link_libraries(${target} -lGLESv2 -lEGL -llog -ldl)

# Define compile definitions for dynamic loading
target_compile_definitions(${target} PRIVATE 
    CL_USE_FUNCTION_POINTERS=1
    OPENCL_FOUND
    CL_HPP_MINIMUM_OPENCL_VERSION=120
    CL_HPP_TARGET_OPENCL_VERSION=120
    CL_HPP_ENABLE_PROGRAM_CONSTRUCTION_FROM_ARRAY_COMPATIBILITY
    __CL_ENABLE_EXCEPTIONS
    CL_USE_DEPRECATED_OPENCL_1_1_APIS
)

include_directories(${OpenCL_INCLUDE_DIRS})
target_link_libraries(${target} ${OpenCL_LIBRARIES})