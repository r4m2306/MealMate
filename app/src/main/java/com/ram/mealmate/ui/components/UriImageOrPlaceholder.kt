package com.ram.mealmate.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Shows the photo at [uri], or the grey placeholder while it loads, when it's null or unreadable. */
@Composable
fun UriImageOrPlaceholder(uri: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val image by produceState<ImageBitmap?>(null, uri) {
        value = null
        value = uri?.let { loadImage(context, it) }
    }
    val loaded = image
    if (loaded == null) {
        ImageOrPlaceholder(imageRes = null, modifier = modifier)
    } else {
        Image(
            bitmap = loaded,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(12.dp)),
        )
    }
}

private const val MAX_SIZE_PX = 1080

/** Downsampled, because camera photos at full size could exhaust memory. Null when unreadable. */
private suspend fun loadImage(context: Context, uri: String): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val parsed = Uri.parse(uri)
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            decodeWithImageDecoder(context, parsed)
        } else {
            decodeWithBitmapFactory(context, parsed)
        }
        bitmap?.asImageBitmap()
    }.getOrNull()
}

@androidx.annotation.RequiresApi(Build.VERSION_CODES.P)
private fun decodeWithImageDecoder(context: Context, uri: Uri): Bitmap =
    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
        decoder.setTargetSampleSize(sampleSize(info.size.width, info.size.height))
    }

private fun decodeWithBitmapFactory(context: Context, uri: Uri): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight) }
    return resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}

/** Smallest power of two that brings the longer side to at most twice [MAX_SIZE_PX]. */
private fun sampleSize(width: Int, height: Int): Int {
    var sample = 1
    while (maxOf(width, height) / sample > MAX_SIZE_PX * 2) sample *= 2
    return sample
}
