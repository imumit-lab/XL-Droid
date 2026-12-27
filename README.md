# XL Droid

An unofficial Android image converter inspired by [XL Converter](https://github.com/JacobDev1/xl-converter). Everything is processed on your device.

*[Türkçe açıklama aşağıda](#türkçe)*

## Features

- Output to **JPEG XL, AVIF, WebP, JPEG, PNG**
- **Lossless JPEG ↔ JPEG XL** transcoding
- Quality, effort and resize options; lossless JXL and WebP
- Keeps **EXIF metadata** (including location) and file dates
- Save next to the source file or to a chosen folder
- Originals are deleted only if you ask, and kept when HDR or metadata would be lost
- Background conversion with progress notification
- Black, gray and light themes, accent colors, English and Turkish

## Requirements

Android 8.0 or newer, 64-bit ARM (arm64-v8a). HEIC input needs Android 9+, AVIF input needs Android 12+.

## Known limitations

- **HDR gain maps are not preserved** when pixels are re-encoded.
- **Animated images are not converted yet**; they are skipped.
- AVIF output is 8-bit 4:2:0 and lossy only.(4:2:0 balances compatibility and file size; 10-bit support will be added).
## Permissions

"All files access" is used to keep file dates and save next to the source. Media location access is used so GPS metadata is not stripped.

## Building

Install the Android NDK and CMake 3.22.1 from SDK Manager. Git is required, and Perl on Windows (for libaom). The first build downloads libavif and libaom.

HEIC is decoded by Android's own decoder; the app bundles no HEVC codec.

## Roadmap

- Image previews
- Add images via Share or drag and drop
- Multiple default folders
- Remember settings, and a simple mode with ready-made presets
- Animation support
- Comic, manga and webtoon archives (`.zip`, `.cbz`, `.cbr`): convert pages to AVIF or JXL and repack them in chapter order, optionally merged into one archive (`.cbr` is read only; output is `.cbz`)
- One-tap conversion of chapters downloaded by readers such as Mihon or Dropsauce
- Settings split into category pages

## Credits

- [XL Converter](https://github.com/JacobDev1/xl-converter): inspiration (this project is not affiliated with it)
- [libavif](https://github.com/AOMediaCodec/libavif) and [libaom](https://aomedia.googlesource.com/aom/) (BSD-2-Clause; libaom also under the AOM Patent License 1.0)
- [jxl-coder](https://github.com/awxkee/jxl-coder) and [libjxl](https://github.com/libjxl/libjxl)
- AndroidX and Jetpack Compose (Apache-2.0)
- Bottom dock and settings cards adapted from [OpenStream](https://github.com/Ivorisnoob/OpenStream), MIT License, Copyright (c) 2026 Ivor

<details>
<summary>OpenStream MIT License</summary>

    MIT License
    
    Copyright (c) 2026 Ivor
    
    Permission is hereby granted, free of charge, to any person obtaining a copy
    of this software and associated documentation files (the "Software"), to deal
    in the Software without restriction, including without limitation the rights
    to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
    copies of the Software, and to permit persons to whom the Software is
    furnished to do so, subject to the following conditions:
    
    The above copyright notice and this permission notice shall be included in all
    copies or substantial portions of the Software.
    
    THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
    IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
    FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
    AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
    LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
    OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
    SOFTWARE.

</details>

## License

[GPL-3.0](LICENSE)

---

## Türkçe

XL Droid, [XL Converter](https://github.com/JacobDev1/xl-converter)'dan esinlenen, resmî olmayan bir Android görsel dönüştürücüdür. Tüm işlemler cihazında yapılır.

### Özellikler

- **JPEG XL, AVIF, WebP, JPEG, PNG** çıktısı
- **Kayıpsız JPEG ↔ JPEG XL** çevirme
- Kalite, efor ve boyutlandırma seçenekleri; kayıpsız JXL ve WebP
- **EXIF bilgisini** (konum dahil) ve dosya tarihlerini korur
- Kaynağın yanına ya da seçilen klasöre kaydetme
- Orijinaller yalnız istersen silinir; HDR ya da metadata kaybolacaksa korunur
- Arka planda dönüştürme ve ilerleme bildirimi
- Siyah, gri ve açık temalar, renk seçenekleri, Türkçe ve İngilizce

### Gereksinimler

Android 8.0 ve üzeri, 64 bit ARM (arm64-v8a). HEIC girdisi için Android 9+, AVIF girdisi için Android 12+ gerekir.

### Bilinen sınırlar

- Görüntü yeniden kodlanırken **HDR (gain map) korunmaz**.
- **Hareketli görseller henüz dönüştürülmez**, atlanır.
- AVIF çıktısı 8 bit 4:2:0 ve yalnız kayıplıdır.(4:2:0 uyumluluk ile boyut dengesi için kullanılır; 10 bit desteği eklenecek).

### İzinler

"Tüm dosyalara erişim" dosya tarihlerini korumak ve kaynağın yanına kaydetmek için kullanılır. Medya konumu izni, GPS bilgisi silinmesin diye istenir.

### Derleme

SDK Manager'dan Android NDK ve CMake 3.22.1 kurun. Git, Windows'ta ayrıca Perl (libaom için) gerekir. İlk derlemede libavif ve libaom indirilir.

HEIC, Android'in kendi çözücüsüyle açılır; uygulamada HEVC codec'i bulunmaz.

### Yol haritası

- Resim önizlemesi
- Paylaş ya da sürükle-bırak ile resim ekleme
- Birden fazla varsayılan klasör
- Ayarları hatırlama ve hazır presetli basit mod
- Animasyon desteği
- Çizgi roman, manga ve webtoon arşivleri (`.zip`, `.cbz`, `.cbr`): sayfaları AVIF ya da JXL'e çevirip bölüm sırasıyla yeniden paketleme, istenirse tek arşivde birleştirme (`.cbr` yalnız okunur, çıktı `.cbz` olur)
- Mihon ya da Dropsauce gibi okuyucuların indirdiği bölümleri tek dokunuşla dönüştürme
- Ayarları kategori sayfalarına ayırma

Kullanılan kütüphaneler ve lisansları yukarıdaki **Credits** bölümündedir.
