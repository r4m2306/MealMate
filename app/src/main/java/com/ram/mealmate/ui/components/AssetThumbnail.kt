package com.ram.mealmate.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Asset paths for the sample recipe photos, keyed by the recipe's stable id. */
fun recipeThumbnailAsset(recipeId: String): String? = when (recipeId) {
    "chicken-creamy-pasta" -> "thumbnails/thumbnail_chicken_creamy_pasta.png"
    "chicken-creamy-pasta-burger" -> "thumbnails/thumbnail_chicken_pasta_burger.png"
    "classic-pizza" -> "thumbnails/thumbnail_classic_pizza.png"
    "chicken-adobo" -> "thumbnails/thumbnail_chicken_adobo.png"
    "sinigang-na-baboy" -> "thumbnails/thumbnail_sinigang_na_baboy.png"
    "tapsilog" -> "thumbnails/thumbnail_tapsilog.png"
    "pancit-canton" -> "thumbnails/thumbnail_pancit_canton.png"
    "ginisang-monggo" -> "thumbnails/thumbnail_ginisang_monggo.png"
    "champorado" -> "thumbnails/thumbnail_champorado.png"
    "kare-kare" -> "thumbnails/thumbnail_kare_kare.png"
    else -> null
}

/** Loads a bundled thumbnail from assets and keeps the placeholder for missing/unreadable files. */
@Composable
fun AssetThumbnail(
    assetPath: String?,
    placeholderIcon: ImageVector,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current.applicationContext
    val bitmap by produceState<ImageBitmap?>(null, assetPath) {
        value = assetPath?.let {
            withContext(Dispatchers.IO) {
                runCatching { decodeAsset(context.assets.open(it)) }.getOrNull()
            }
        }
    }

    val image = bitmap
    if (image == null) {
        ImageOrPlaceholder(
            imageRes = null,
            placeholderIcon = placeholderIcon,
            modifier = modifier,
        )
    } else {
        Image(
            bitmap = image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(12.dp)),
        )
    }
}

private fun decodeAsset(input: java.io.InputStream): ImageBitmap? {
    val bytes = input.use { it.readBytes() }
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)

    var sampleSize = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > 1200) {
        sampleSize *= 2
    }
    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)?.asImageBitmap()
}
