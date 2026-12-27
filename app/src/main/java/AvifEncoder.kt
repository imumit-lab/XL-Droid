package com.xldroid.app

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorSpace

object AvifEncoder {
    init { System.loadLibrary("xlavif") }

    private external fun encode(bitmap: Bitmap, quality: Int, speed: Int, threads: Int, p3: Boolean): ByteArray

    fun encode(source: Bitmap, quality: Int, speed: Int): ByteArray {
        val p3 = ColorSpace.get(ColorSpace.Named.DISPLAY_P3)
        val wide = source.colorSpace == p3
        val space = if (wide) p3 else ColorSpace.get(ColorSpace.Named.SRGB)
        // Kodlayıcı 8 bit sRGB ya da Display P3 bekler; diğerlerini çevir
        val bitmap = if (source.config == Bitmap.Config.ARGB_8888 && source.colorSpace == space) source
        else Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888, source.hasAlpha(), space)
            .also { Canvas(it).drawBitmap(source, 0f, 0f, null) }
        return encode(bitmap, quality, speed, Runtime.getRuntime().availableProcessors(), wide)
    }
}
