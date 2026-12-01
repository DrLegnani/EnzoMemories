package com.legnani.enzomemories

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private data class MilestoneEntry(
    val fileName: String,
    val isVideo: Boolean
)

private val INTRO_MILESTONES = listOf(
    MilestoneEntry("clip_01_Ultrassom (2012).mov", true),
    MilestoneEntry("intro_02.jpg", false),
    MilestoneEntry("intro_03.jpg", false),
    MilestoneEntry("intro_04.jpg", false),
    MilestoneEntry("intro_05.jpg", false),
    MilestoneEntry("intro_06.jpg", false),
    MilestoneEntry("intro_07.jpg", false),
    MilestoneEntry("intro_08.jpg", false),
    MilestoneEntry("intro_09.jpg", false),
    MilestoneEntry("intro_10.jpg", false),
    MilestoneEntry("intro_11.jpg", false),
    MilestoneEntry("intro_12.jpg", false),
    MilestoneEntry("intro_13.jpg", false),
    MilestoneEntry("intro_14.jpg", false),
    MilestoneEntry("intro_15.jpg", false),
    MilestoneEntry("intro_16.jpg", false),
    MilestoneEntry("intro_17.jpg", false),
    MilestoneEntry("intro_18.jpg", false),
    MilestoneEntry("intro_19.jpg", false),
    MilestoneEntry("intro_20.jpg", false)
)

@Composable
fun GTAVISplashScreen(
    controller: AppMediaController,
    onFinished: () -> Unit
) {
    var hasStarted by remember { mutableStateOf(false) }
    var elapsed by remember { mutableDoubleStateOf(0.0) }
    var flashAlpha by remember { mutableFloatStateOf(0f) }
    var lastPhase by remember { mutableIntStateOf(1) }
    val totalDuration = 36.5

    val animatedFlash by animateFloatAsState(
        targetValue = flashAlpha,
        animationSpec = tween(durationMillis = 250),
        label = "flash"
    )

    // Coreografia sincronizada com Money For Nothing (01:14)
    LaunchedEffect(hasStarted) {
        if (!hasStarted) return@LaunchedEffect
        val startNanos = System.nanoTime()
        elapsed = 0.0
        lastPhase = 1
        controller.startIntroMusic(forceRestart = true)

        while (true) {
            val fallback = (System.nanoTime() - startNanos) / 1_000_000_000.0
            val t = controller.currentIntroElapsedSeconds() ?: fallback
            elapsed = t

            if (t >= 22.5 && t < 26.5 && lastPhase < 2) {
                lastPhase = 2
                flashAlpha = 0.9f
            } else if (t >= 26.5 && t < totalDuration && lastPhase < 3) {
                lastPhase = 3
                flashAlpha = 0.55f
            } else if (t >= totalDuration) {
                onFinished()
                break
            }

            if (flashAlpha > 0f && ((lastPhase == 2 && t > 22.62) || (lastPhase == 3 && t > 26.62))) {
                flashAlpha = 0f
            }
            delay(33L)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val screenW = maxWidth
        val screenH = maxHeight

        if (!hasStarted) {
            // Tela inicial Kiosk calibrada para Samsung Galaxy S24 Ultra (19.5:9 paisagem)
            Box(modifier = Modifier.fillMaxSize()) {
                AssetPhotoImage(
                    fileName = "gta_bg_1.jpg",
                    contentDescription = "Fundo Enzo Vice City",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.50f),
                                    Color(0xFF140724).copy(alpha = 0.78f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // 6 estrelas prateadas
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        repeat(6) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.9f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Logo IX • ENZO
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "IX",
                            style = TextStyle(
                                fontSize = 68.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFFF3399),
                                        Color(0xFFFF8033),
                                        Color(0xFFFAE059)
                                    )
                                )
                            )
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "ENZO",
                                color = Color.White,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 6.sp
                            )
                            Text(
                                text = "CÁPSULA DO TEMPO • 2026",
                                color = Color(0xFF00F2FF),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 2.5.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "VAMOS INICIAR A EXPERIÊNCIA?",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    // Aviso de volume no máximo
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.09f))
                            .border(1.dp, Color(0xFFFFD940).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = null,
                            tint = Color(0xFFFFD940),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "COLOQUE O VOLUME NO MÁXIMO!",
                            color = Color(0xFFFFD940),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Botão INICIAR EXPERIÊNCIA
                    Button(
                        onClick = { hasStarted = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFFFF3399))
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFFF3399), Color(0xFFFF8033))
                                )
                            )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "INICIAR EXPERIÊNCIA",
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.8.sp
                            )
                        }
                    }
                }
            }
        } else {
            // FASE 1 (0 .. 22.5s): Ultrassom + 19 Polaroids (máx. 5 visíveis, proporção S24 Ultra)
            if (elapsed < 22.5) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Color(0xFF1A0D28), Color(0xFF050408))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val targetCount = if (elapsed < 2.5) {
                        1
                    } else {
                        minOf(
                            INTRO_MILESTONES.size,
                            1 + (((elapsed - 2.5) / 20.0) * (INTRO_MILESTONES.size - 1)).toInt() + 1
                        )
                    }
                    val startIdx = maxOf(0, targetCount - 5)

                    for (idx in startIdx until targetCount) {
                        val item = INTRO_MILESTONES[idx]
                        val isFirst = idx == 0
                        val spawnTime = if (isFirst) 0.0 else 2.5 + ((idx - 1) * 20.0 / 19.0)
                        val age = (elapsed - spawnTime).coerceAtLeast(0.0)
                        val progress = (age / 0.35).coerceIn(0.0, 1.0).toFloat()
                        val scale = 0.72f + 0.28f * progress
                        val alpha = (age / 0.16).coerceIn(0.0, 1.0).toFloat()

                        val angle = idx * 2.39996
                        val tx = if (isFirst) 0f else (cos(angle) * (screenW.value * 0.25f)).toFloat()
                        val ty = if (isFirst) 0f else (sin(angle) * (screenH.value * 0.15f)).toFloat()
                        val rot = if (isFirst) 0f else ((if (idx % 2 == 0) 1f else -1f) * (4f + (idx % 4) * 2.8f))

                        val cardW = if (isFirst) (screenH * 0.88f) else (screenH * 0.62f)
                        val cardH = if (isFirst) (screenH * 0.60f) else (screenH * 0.62f)

                        Box(
                            modifier = Modifier
                                .offset(x = tx.dp, y = ty.dp)
                                .scale(scale)
                                .rotate(rot * progress)
                                .alpha(alpha)
                                .shadow(12.dp, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF8F8F8))
                                .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 22.dp)
                                .size(width = cardW, height = cardH),
                            contentAlignment = Alignment.Center
                        ) {
                            if (item.isVideo) {
                                InlineAssetVideoView(
                                    fileName = item.fileName,
                                    muted = true,
                                    loop = false,
                                    zoomCrop = false,
                                    showControls = false,
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(4.dp))
                                )
                            } else {
                                AssetPhotoImage(
                                    fileName = item.fileName,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    sizePx = 720,
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }

            // FASE 2 (22.5 .. 26.5s): Explosão de 12 Polaroids + Logo IX • ENZO maior sobre gta_bg_1
            if (elapsed >= 22.5 && elapsed < 26.5) {
                val dt = (elapsed - 22.5).toFloat()
                val heroScale = 0.94f + 0.14f * (dt / 4.0f).coerceIn(0f, 1f)

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    AssetPhotoImage(
                        fileName = "gta_bg_1.jpg",
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().scale(1.0f + 0.05f * (dt / 4f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color.Black.copy(alpha = 0.54f), Color.Black.copy(alpha = 0.76f))
                                )
                            )
                    )

                    // 12 Polaroids explodindo radialmente (0..1.35s)
                    if (dt < 1.35f) {
                        val bp = (dt / 1.35f).coerceIn(0f, 1f)
                        val ease = 1f - (1f - bp) * (1f - bp) * (1f - bp)
                        for (bIdx in 0 until 12) {
                            val ang = (bIdx / 12.0) * 2.0 * Math.PI + 0.25
                            val dist = (screenW.value * 0.48f) + (bIdx % 3) * 45f
                            val bx = (cos(ang) * dist * ease).toFloat()
                            val by = (sin(ang) * dist * 0.52f * ease).toFloat()
                            val bRot = (if (bIdx % 2 == 0) 1f else -1f) * (18f + (bIdx % 4) * 12f) * ease
                            Box(
                                modifier = Modifier
                                    .offset(x = bx.dp, y = by.dp)
                                    .scale(0.25f + 1.05f * ease)
                                    .rotate(bRot)
                                    .alpha((1f - bp).coerceIn(0f, 1f))
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFF6F6F6))
                                    .padding(4.dp)
                                    .size(96.dp)
                            ) {
                                AssetPhotoImage(
                                    fileName = INTRO_MILESTONES[bIdx + 1].fileName,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    sizePx = 300,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    // Logo IX • ENZO centralizado
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.scale(heroScale)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            repeat(6) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFEAF0F8),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Text(
                                text = "IX",
                                style = TextStyle(
                                    fontSize = 128.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFFFF3399),
                                            Color(0xFFFF8033),
                                            Color(0xFFFAE059)
                                        )
                                    )
                                )
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "ENZO",
                                    color = Color.White,
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 8.sp
                                )
                                Text(
                                    text = "COLÉGIO ALFA • 2026",
                                    color = Color(0xFF00F2FF),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 4.sp
                                )
                            }
                        }
                    }
                }
            }

            // FASE 3 (26.5 .. 36.5s): Vídeo do Veo (sem áudio para não interferir na música)
            if (elapsed >= 26.5) {
                val veoScale = if (elapsed >= 35.8) {
                    1.0f + 0.14f * ((elapsed - 35.8) / 0.7).toFloat().coerceIn(0f, 1f)
                } else 1.0f

                InlineAssetVideoView(
                    fileName = "veo_intro.mp4",
                    muted = true,
                    loop = false,
                    zoomCrop = true,
                    showControls = false,
                    modifier = Modifier.fillMaxSize().scale(veoScale)
                )
            }

            // Flash Rockstar
            if (animatedFlash > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = animatedFlash))
                )
            }

            // Barra de carregamento Vice City na parte inferior
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Color.White.copy(alpha = 0.15f))
            ) {
                val frac = (elapsed / totalDuration).toFloat().coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(frac)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF00F2FF),
                                    Color(0xFFFF3399),
                                    Color(0xFFFF8026)
                                )
                            )
                        )
                )
            }
        }
    }
}
