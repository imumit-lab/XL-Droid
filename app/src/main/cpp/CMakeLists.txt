cmake_minimum_required(VERSION 3.22.1)
project(xlavif C CXX ASM)

# libavif + libaom: yalnız AV1 kodlayıcı. HEVC yok.
set(BUILD_SHARED_LIBS OFF CACHE BOOL "" FORCE)
set(AVIF_CODEC_AOM "LOCAL" CACHE STRING "" FORCE)
set(AVIF_CODEC_AOM_DECODE OFF CACHE BOOL "" FORCE)
set(AVIF_LIBYUV "OFF" CACHE STRING "" FORCE)
set(AVIF_LIBSHARPYUV "OFF" CACHE STRING "" FORCE)
set(AVIF_LIBXML2 "OFF" CACHE STRING "" FORCE)

include(FetchContent)
FetchContent_Declare(libavif
    GIT_REPOSITORY https://github.com/AOMediaCodec/libavif.git
    GIT_TAG v1.4.2
    GIT_SHALLOW ON)
FetchContent_MakeAvailable(libavif)

add_library(xlavif SHARED avif_jni.cpp)
target_link_libraries(xlavif PRIVATE avif jnigraphics)
target_link_options(xlavif PRIVATE "-Wl,-z,max-page-size=16384")
