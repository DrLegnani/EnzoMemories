package com.legnani.enzomemories

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object VideoThumbCache {
    private val cache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun get(key: String): Bitmap? = cache.get(key)
    fun put(key: String, bmp: Bitmap) {
        cache.put(key, bmp)
    }
}

fun assetUri(fileName: String): Uri = Uri.parse("file:///android_asset/${Uri.encode(fileName)}")

@Composable
fun rememberGifImageLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }
}

@Composable
fun AssetPhotoImage(
    fileName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    sizePx: Int? = null
) {
    val context = LocalContext.current
    val request = remember(fileName, sizePx) {
        ImageRequest.Builder(context)
            .data(assetUri(fileName))
            .crossfade(false)
            .apply {
                if (sizePx != null) size(sizePx)
            }
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun AnimatedGifAsset(
    fileName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val loader = rememberGifImageLoader()
    val request = remember(fileName) {
        ImageRequest.Builder(context)
            .data(assetUri(fileName))
            .build()
    }
    AsyncImage(
        model = request,
        imageLoader = loader,
        contentDescription = fileName,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
fun CutsceneThumbnail(
    fileName: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isGif = fileName.endsWith(".gif", ignoreCase = true)

    if (isGif) {
        Box(
            modifier = modifier.background(Color(0xFF0F0D1A)),
            contentAlignment = Alignment.Center
        ) {
            AssetPhotoImage(
                fileName = fileName,
                contentDescription = fileName,
                contentScale = ContentScale.Fit,
                sizePx = 480,
                modifier = Modifier.fillMaxSize().padding(4.dp)
            )
        }
        return
    }

    var bmp by remember(fileName) { mutableStateOf(VideoThumbCache.get(fileName)) }

    LaunchedEffect(fileName) {
        if (bmp == null) {
            val loaded = withContext(Dispatchers.IO) {
                extractVideoThumbnail(context, fileName)
            }
            if (loaded != null) {
                VideoThumbCache.put(fileName, loaded)
                bmp = loaded
            }
        }
    }

    Box(
        modifier = modifier.background(Color(0xFF0F0D1A)),
        contentAlignment = Alignment.Center
    ) {
        bmp?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = fileName,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(4.dp)
            )
        }
    }
}

private fun extractVideoThumbnail(context: Context, fileName: String): Bitmap? {
    val retriever = MediaMetadataRetriever()
    return try {
        val afd = context.assets.openFd(fileName)
        retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        afd.close()
        val raw = retriever.getFrameAtTime(500_000, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: retriever.getFrameAtTime(0)
        raw?.let {
            val maxDim = 540f
            val scale = minOf(maxDim / it.width, maxDim / it.height, 1f)
            if (scale < 1f) {
                val scaled = Bitmap.createScaledBitmap(
                    it,
                    (it.width * scale).toInt().coerceAtLeast(1),
                    (it.height * scale).toInt().coerceAtLeast(1),
                    true
                )
                if (scaled != it) it.recycle()
                scaled
            } else {
                it
            }
        }
    } catch (_: Exception) {
        null
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
fun InlineAssetVideoView(
    fileName: String,
    muted: Boolean,
    loop: Boolean,
    zoomCrop: Boolean = false,
    showControls: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exoPlayer = remember(fileName) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse("asset:///${Uri.encode(fileName)}")))
            repeatMode = if (loop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
            volume = if (muted) 0f else 1f
            playWhenReady = true
            prepare()
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.stop()
            exoPlayer.release()
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = exoPlayer
                useController = showControls
                resizeMode = if (zoomCrop) {
                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                } else {
                    AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        },
        update = { view ->
            if (view.player !== exoPlayer) {
                view.player = exoPlayer
            }
        },
        modifier = modifier
    )
}

@Composable
fun FullScreenVideoDialog(
    fileName: String,
    title: String,
    isGif: Boolean,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            if (isGif) {
                AnimatedGifAsset(
                    fileName = fileName,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                InlineAssetVideoView(
                    fileName = fileName,
                    muted = false,
                    loop = false,
                    zoomCrop = false,
                    showControls = true,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = Color.Black.copy(alpha = 0.62f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = title.uppercase(),
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Fechar", tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    Text("FECHAR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}
