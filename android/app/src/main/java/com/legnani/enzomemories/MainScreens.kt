package com.legnani.enzomemories

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

private data class VideoPresentation(
    val fileName: String,
    val title: String,
    val isFamilyVideo: Boolean
)

@Composable
fun MainAppScreen(
    controller: AppMediaController,
    onReplayIntro: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showLetter by remember { mutableStateOf(false) }
    var slideshowStartIndex by remember { mutableStateOf<Int?>(null) }
    var timelineStartIndex by remember { mutableStateOf<Int?>(null) }
    var activeVideo by remember { mutableStateOf<VideoPresentation?>(null) }

    val tabs: List<Pair<String, ImageVector>> = listOf(
        "Missão Principal" to Icons.Default.EmojiEvents,
        "Snapmatic" to Icons.Default.PhotoCamera,
        "Cutscenes" to Icons.Default.Movie,
        "Crew" to Icons.Default.Groups
    )

    // Modais full-screen
    if (showLetter) {
        LetterDialog(
            carta = controller.cartaPais,
            controller = controller,
            onDismiss = { showLetter = false }
        )
    }

    slideshowStartIndex?.let { startIdx ->
        SlideshowDialog(
            fotos = controller.fotos,
            initialIndex = startIdx,
            onDismiss = { slideshowStartIndex = null }
        )
    }

    timelineStartIndex?.let { startIdx ->
        MemoryTimelineDialog(
            memories = controller.memories,
            initialIndex = startIdx,
            onDismiss = { timelineStartIndex = null }
        )
    }

    activeVideo?.let { vid ->
        LaunchedEffect(vid.fileName) {
            if (vid.isFamilyVideo) {
                controller.playTrackMatching("In The Air Tonight", targetVolume = 0.28f, loop = true)
            }
        }
        FullScreenVideoDialog(
            fileName = vid.fileName,
            title = vid.title,
            isGif = vid.fileName.endsWith(".gif", ignoreCase = true),
            onDismiss = {
                if (vid.isFamilyVideo) {
                    controller.restoreMusicVolume()
                }
                activeVideo = null
            }
        )
    }

    // Layout principal otimizado para Samsung Galaxy S24 Ultra (19.5:9 paisagem, edge-to-edge)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0A10), Color(0xFF160E1F), Color(0xFF07080E))
                )
            )
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // HUD Superior compacto
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Logo IX • ENZO
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "IX",
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            brush = Brush.verticalGradient(
                                listOf(Color(0xFFFF3399), Color(0xFFFF8033))
                            )
                        )
                    )
                    Column {
                        Text(
                            text = "ENZO • MEMORIES",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "MISSION: 9º ANO",
                                color = Color(0xFF00F2FF),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "[COMPLETED]",
                                color = Color(0xFF33F099),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                // Controles do lado direito: RESPECT +, Rádio IX, Replay Intro
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Badge RESPECT +
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFD933).copy(alpha = 0.14f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            Icons.Default.ThumbUp,
                            contentDescription = null,
                            tint = Color(0xFFFFD933),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "RESPECT +",
                            color = Color(0xFFFFD933),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Rádio IX (Play/Pause + Próxima)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clickable { controller.toggleMusic() }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                Icons.Default.Radio,
                                contentDescription = "Rádio",
                                tint = if (controller.isMusicPlaying) Color(0xFFFF3399) else Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (controller.isMusicPlaying) controller.currentTrackName.uppercase() else "RÁDIO: OFF",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 150.dp)
                            )
                        }
                        IconButton(
                            onClick = { controller.nextTrack() },
                            modifier = Modifier.size(26.dp)
                        ) {
                            Icon(
                                Icons.Default.SkipNext,
                                contentDescription = "Próxima música",
                                tint = Color(0xFF00F2FF),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Botão Replay Intro
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFF3399).copy(alpha = 0.2f))
                            .border(1.dp, Color(0xFFFF3399).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable { onReplayIntro() }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            Icons.Default.Replay,
                            contentDescription = "Ver Intro",
                            tint = Color(0xFFFF66B2),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "INTRO",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            // Barra de Abas compacta
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, (label, icon) ->
                    val isSelected = selectedTab == idx
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) {
                                    Brush.horizontalGradient(listOf(Color(0xFFFF3399), Color(0xFFFF8033)))
                                } else {
                                    Brush.horizontalGradient(listOf(Color(0xFF171324), Color(0xFF171324)))
                                }
                            )
                            .border(
                                1.dp,
                                if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedTab = idx }
                            .padding(vertical = 7.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = label.uppercase(),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 1
                        )
                    }
                }
            }

            // Conteúdo da aba selecionada
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    0 -> MainMissionTab(
                        controller = controller,
                        onOpenLetter = { showLetter = true },
                        onOpenParentsVideo = {
                            activeVideo = VideoPresentation(
                                fileName = controller.videoPaisFile,
                                title = "Mensagem dos Pais",
                                isFamilyVideo = true
                            )
                        },
                        onOpenEra = { startIdx -> timelineStartIndex = startIdx }
                    )
                    1 -> SnapmaticPhotosTab(
                        controller = controller,
                        onOpenSlideshow = { idx -> slideshowStartIndex = idx }
                    )
                    2 -> CutscenesVideosTab(
                        controller = controller,
                        onOpenVideo = { fn, title ->
                            activeVideo = VideoPresentation(fn, title, isFamilyVideo = false)
                        }
                    )
                    3 -> CrewTab(
                        controller = controller,
                        onOpenFamilyVideo = { fn, title ->
                            activeVideo = VideoPresentation(fn, title, isFamilyVideo = true)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MainMissionTab(
    controller: AppMediaController,
    onOpenLetter: () -> Unit,
    onOpenParentsVideo: () -> Unit,
    onOpenEra: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Banner compacto para paisagem 19.5:9 (S24 Ultra)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, Color(0xFFFF3399).copy(alpha = 0.35f), RoundedCornerShape(18.dp))
        ) {
            AssetPhotoImage(
                fileName = "gta_bg_1.jpg",
                contentDescription = "Enzo Vice City",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF0A0614).copy(alpha = 0.90f),
                                Color(0xFF0A0614).copy(alpha = 0.52f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "CÁPSULA DO TEMPO • 9º ANO • 2026",
                        color = Color(0xFF00F2FF),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "PARABÉNS, ENZO!",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Ensino Fundamental concluído com maestria. Um mapa maior te espera!",
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 12.sp
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenLetter,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3399)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Mail, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("LER CARTA DOS PAIS", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }

                    Button(
                        onClick = onOpenParentsVideo,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C2D1)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Black)
                        Spacer(Modifier.width(6.dp))
                        Text("VÍDEO DOS PAIS", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color.Black)
                    }
                }
            }
        }

        // Conquistas / 5 Eras (Mission Passed)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = Color(0xFF33F099), modifier = Modifier.size(16.dp))
                Text(
                    text = "MEMÓRIAS • MISSION PASSED (${controller.memories.size} ITENS)",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(controller.memoryEras) { era ->
                    Column(
                        modifier = Modifier
                            .width(230.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF1A1429))
                            .border(1.dp, Color(0xFF33F099).copy(alpha = 0.30f), RoundedCornerShape(16.dp))
                            .clickable { onOpenEra(era.startIndex) }
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            val firstImg = era.items.firstOrNull()?.let { "${it.resourceName}.jpg" }
                            if (firstImg != null) {
                                AssetPhotoImage(
                                    fileName = firstImg,
                                    contentDescription = era.eraTitle,
                                    contentScale = ContentScale.Crop,
                                    sizePx = 420,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Surface(
                                color = Color(0xFF33F099),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
                            ) {
                                Text(
                                    text = "MISSION PASSED • ${era.eraYears}",
                                    color = Color.Black,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = era.eraTitle,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = era.eraSubtitle,
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 10.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 13.sp
                        )
                        Text(
                            text = "${era.items.count()} memórias desbloqueadas",
                            color = Color(0xFFFF66B2),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapmaticPhotosTab(
    controller: AppMediaController,
    onOpenSlideshow: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "GALERIA SNAPMATIC (${controller.fotos.size})",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace
            )
            Button(
                onClick = { onOpenSlideshow(0) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3399)),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(30.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("APRESENTAÇÃO", fontSize = 10.sp, fontWeight = FontWeight.Black)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 135.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(controller.fotos, key = { _, fn -> fn }) { idx, fileName ->
                AssetPhotoImage(
                    fileName = fileName,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    sizePx = 420,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(115.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .clickable { onOpenSlideshow(idx) }
                )
            }
        }
    }
}

@Composable
private fun CutscenesVideosTab(
    controller: AppMediaController,
    onOpenVideo: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "CUTSCENES DA SUA HISTÓRIA (${controller.videos.size})",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 195.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(controller.videos, key = { it }) { fileName ->
                val cleanTitle = fileName.substringBeforeLast(".")
                    .replace(Regex("^clip_(?:\\d+|album_\\d{4}-\\d{2}-\\d{2})_"), "")
                val isGif = fileName.endsWith(".gif", ignoreCase = true)

                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF161221))
                        .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(14.dp))
                        .clickable { onOpenVideo(fileName, cleanTitle) }
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        CutsceneThumbnail(
                            fileName = fileName,
                            modifier = Modifier.fillMaxSize()
                        )
                        Icon(
                            imageVector = if (isGif) Icons.Default.AutoAwesome else Icons.Default.PlayCircle,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(34.dp).align(Alignment.Center)
                        )
                        Surface(
                            color = if (isGif) Color(0xFFFF66B2) else Color(0xFF00F2FF),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                        ) {
                            Text(
                                text = if (isGif) "GIF" else "VÍDEO",
                                color = Color.Black,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = cleanTitle.uppercase(),
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CrewTab(
    controller: AppMediaController,
    onOpenFamilyVideo: (String, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "CREW • PAIS, FAMÍLIA & AMIGOS (${controller.recados.size})",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.Monospace
        )

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 240.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(controller.recados, key = { it.de }) { item ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF181326))
                        .border(1.dp, Color(0xFFFFD933).copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.de.uppercase(),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        item.relacao?.let { rel ->
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                color = Color(0xFFFFD933).copy(alpha = 0.16f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = rel.uppercase(),
                                    color = Color(0xFFFFD933),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = item.texto,
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )

                    item.videoFile?.let { vf ->
                        Button(
                            onClick = { onOpenFamilyVideo(vf, item.de) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3399)),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.fillMaxWidth().height(34.dp)
                        ) {
                            Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("ASSISTIR RECADO", fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LetterDialog(
    carta: String,
    controller: AppMediaController,
    onDismiss: () -> Unit
) {
    LaunchedEffect(Unit) {
        controller.playTrackMatching("In The Air Tonight", targetVolume = 0.75f, loop = true)
    }
    DisposableEffect(Unit) {
        onDispose { controller.restoreMusicVolume() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF100A1C), Color(0xFF050509))))
                .windowInsetsPadding(WindowInsets.displayCutout)
                .padding(horizontal = 28.dp, vertical = 14.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "CARTA DOS PAIS • CÁPSULA DO TEMPO 2026",
                        color = Color(0xFF00F2FF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3399)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Fechar", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("FECHAR", fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }

                Surface(
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = carta,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SlideshowDialog(
    fotos: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    if (fotos.isEmpty()) {
        onDismiss()
        return
    }
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, fotos.lastIndex)) { fotos.size }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                AssetPhotoImage(
                    fileName = fotos[page],
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(10.dp)) {
                    Text(
                        text = "SNAPMATIC • ${pagerState.currentPage + 1} / ${fotos.size}",
                        color = Color(0xFF00F2FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Fechar", tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MemoryTimelineDialog(
    memories: List<MemoryPhotoItem>,
    initialIndex: Int,
    onDismiss: () -> Unit
) {
    if (memories.isEmpty()) {
        onDismiss()
        return
    }
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, memories.lastIndex)) { memories.size }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                val item = memories[page]
                val isCurrent = pagerState.currentPage == page
                val vidName = item.videoResourceName
                val vidExt = item.videoExt

                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (vidName != null && vidExt != null) {
                        val fullVid = "$vidName.$vidExt"
                        if (vidExt.equals("gif", ignoreCase = true)) {
                            AnimatedGifAsset(fileName = fullVid, modifier = Modifier.fillMaxSize())
                        } else if (isCurrent) {
                            InlineAssetVideoView(
                                fileName = fullVid,
                                muted = false,
                                loop = true,
                                zoomCrop = false,
                                showControls = false,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AssetPhotoImage(
                                fileName = "${item.resourceName}.jpg",
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        AssetPhotoImage(
                            fileName = "${item.resourceName}.jpg",
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // HUD Superior com Era, Data e Contador
            val current = memories[pagerState.currentPage]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = Color.Black.copy(alpha = 0.68f), shape = RoundedCornerShape(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = current.eraTitle,
                            color = Color(0xFF33F099),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "• ${current.date} • ${pagerState.currentPage + 1}/${memories.size}",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.clip(CircleShape).background(Color.Black.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Fechar", tint = Color.White)
                }
            }
        }
    }
}
