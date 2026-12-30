package com.rpuretigh.doctorwhoguide.ui

import android.content.res.AssetManager
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import com.rpuretigh.doctorwhoguide.model.Story
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** A story poster. Lists use [isThumbnail] to load a quarter-size image and keep scrolling smooth. */
@Composable
fun Poster(story: Story, isThumbnail: Boolean, modifier: Modifier = Modifier) {
    val assets = LocalContext.current.assets
    val scale = if (isThumbnail) 4 else 1
    val image by produceState(PosterCache.cached(story.poster, scale), story.poster, scale) {
        if (value == null) {
            value = withContext(Dispatchers.IO) { PosterCache.load(assets, story.poster, scale) }
        }
    }
    Box(
        modifier
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(10.dp))
            .background(GuideColors.Raised)
    ) {
        image?.let {
            // The title is always shown next to the poster, so screen readers can skip it.
            Image(it, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
    }
}

private object PosterCache {
    private val cache = object : LruCache<String, ImageBitmap>(48 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4 / 1024
    }

    fun cached(path: String, scale: Int): ImageBitmap? = cache.get("$scale-$path")

    fun load(assets: AssetManager, path: String, scale: Int): ImageBitmap? {
        val options = BitmapFactory.Options().apply { inSampleSize = scale }
        val image = assets.open(path).use { BitmapFactory.decodeStream(it, null, options) }?.asImageBitmap()
        image?.let { cache.put("$scale-$path", it) }
        return image
    }
}
