#include <jni.h>
#include <android/bitmap.h>
#include <avif/avif.h>
#include <string>

static jbyteArray fail(JNIEnv *env, const std::string &message) {
    env->ThrowNew(env->FindClass("java/lang/IllegalStateException"), message.c_str());
    return nullptr;
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_xldroid_app_AvifEncoder_encode(JNIEnv *env, jobject, jobject bitmap,
                                        jint quality, jint speed, jint threads, jboolean p3) {
    AndroidBitmapInfo info;
    void *pixels = nullptr;
    if (AndroidBitmap_getInfo(env, bitmap, &info) != ANDROID_BITMAP_RESULT_SUCCESS ||
        info.format != ANDROID_BITMAP_FORMAT_RGBA_8888)
        return fail(env, "AVIF: görsel biçimi desteklenmiyor");

    avifImage *image = avifImageCreate(info.width, info.height, 8, AVIF_PIXEL_FORMAT_YUV420);
    avifEncoder *encoder = avifEncoderCreate();
    avifRWData output = AVIF_DATA_EMPTY;
    avifResult result = AVIF_RESULT_OUT_OF_MEMORY;

    if (image && encoder) {
        image->colorPrimaries = p3 ? AVIF_COLOR_PRIMARIES_SMPTE432 : AVIF_COLOR_PRIMARIES_BT709;
        image->transferCharacteristics = AVIF_TRANSFER_CHARACTERISTICS_SRGB;
        image->matrixCoefficients = AVIF_MATRIX_COEFFICIENTS_BT601;
        image->yuvRange = AVIF_RANGE_FULL;

        encoder->quality = quality;
        encoder->qualityAlpha = quality;
        encoder->speed = speed;
        encoder->maxThreads = threads;
        encoder->autoTiling = AVIF_TRUE;

        if (AndroidBitmap_lockPixels(env, bitmap, &pixels) == ANDROID_BITMAP_RESULT_SUCCESS) {
            avifRGBImage rgb;
            avifRGBImageSetDefaults(&rgb, image);
            rgb.format = AVIF_RGB_FORMAT_RGBA;
            rgb.depth = 8;
            rgb.pixels = static_cast<uint8_t *>(pixels);
            rgb.rowBytes = info.stride;
            bool opaque = (info.flags & ANDROID_BITMAP_FLAGS_ALPHA_MASK) == ANDROID_BITMAP_FLAGS_ALPHA_OPAQUE;
            rgb.ignoreAlpha = opaque ? AVIF_TRUE : AVIF_FALSE;
            // Android pikselleri saydamlıkla çarpılmış tutar
            rgb.alphaPremultiplied = opaque ? AVIF_FALSE : AVIF_TRUE;
            result = avifImageRGBToYUV(image, &rgb);
            AndroidBitmap_unlockPixels(env, bitmap);
            if (result == AVIF_RESULT_OK) result = avifEncoderWrite(encoder, image, &output);
        }
    }

    jbyteArray bytes = nullptr;
    if (result == AVIF_RESULT_OK) {
        bytes = env->NewByteArray(static_cast<jsize>(output.size));
        if (bytes) env->SetByteArrayRegion(bytes, 0, static_cast<jsize>(output.size),
                                           reinterpret_cast<const jbyte *>(output.data));
    }
    avifRWDataFree(&output);
    if (encoder) avifEncoderDestroy(encoder);
    if (image) avifImageDestroy(image);
    if (result != AVIF_RESULT_OK)
        return fail(env, std::string("AVIF: ") + avifResultToString(result));
    return bytes;
}
