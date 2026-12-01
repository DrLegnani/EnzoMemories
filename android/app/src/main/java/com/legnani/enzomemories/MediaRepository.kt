package com.legnani.enzomemories

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONArray

data class RecadoItem(
    val de: String,
    val relacao: String?,
    val texto: String,
    val videoFile: String?
)

data class MemoryPhotoItem(
    val id: String,
    val resourceName: String,
    val date: String,
    val year: Int,
    val eraId: String,
    val eraTitle: String,
    val eraSubtitle: String,
    val eraYears: String,
    val videoResourceName: String?,
    val videoExt: String?
)

data class MemoryEraGroup(
    val eraId: String,
    val eraTitle: String,
    val eraSubtitle: String,
    val eraYears: String,
    val items: List<MemoryPhotoItem>,
    val startIndex: Int
)

class AppMediaController(private val context: Context) {
    val titulo = "Enzo • IX"
    val subtitulo = "Missão: 9º Ano Concluído • Colégio Alfa • 2026"
    val videoPaisFile = "video_pais.mp4"

    val cartaPais: String = """
Para o nosso querido Enzo, 💙✨

Se você está lendo estas palavras agora, é porque chegou a hora de abrir esta cápsula do tempo que preparamos com tanto carinho para você. ⏳💌 Antes de qualquer coisa: Mission Passed! Respect +. 🏆🔥 Parabéns por concluir o 9º ano e encerrar o Ensino Fundamental! 🎓🎉

Olhar para todas essas fotos e vídeos faz um filme inteiro passar na nossa cabeça. 🎬🥹 Você chegou ao mundo no dia 31 de outubro de 2012, em pleno Halloween 🎃, e desde o começo já mostrou que não veio para ficar parado. Com apenas 3 meses, já encarou a primeira grande viagem da sua vida — passando por San Francisco, Las Vegas e Miami. ✈️🌴 E, no mesmo ano, com cerca de 6 meses, atravessou o oceano com a gente para rodar mais de 1.800 km de carro pela Europa, passando por Alemanha, França, Itália, Alpes e Alemanha de novo. 🚗🏔️ Não é à toa que até hoje você ama viajar e descobrir lugares novos! 🌍✨

De repente, piscamos os olhos e aquele bebê aventureiro virou esse jovem incrível de 14 anos. Claro que você está em plena adolescência, com todas as suas teimosias (que às vezes tiram a gente do sério 😅), mas o que realmente enche o nosso peito de orgulho é quem você é por dentro: a sua palavra vale muito. 🤝❤️ Quando você se compromete com algo, você honra — e isso é uma das qualidades mais raras e bonitas que alguém pode levar para a vida.

A gente sabe que, neste exato capítulo da sua história, a sua mente está a mil com PCs, games e, claro, absolutamente tudo o que envolve GTA VI. 🖥️🎮🌴 Quando você abrir esta carta de novo daqui a alguns anos, provavelmente vai dar risada lembrando do quanto falava disso todos os dias! 😄 Mas queremos que você saiba que nós amamos ver esse brilho no seu olho. ✨ Essa sua paixão por tecnologia, a curiosidade de entender como as coisas funcionam e a vontade de explorar o mundo dizem muito sobre a pessoa inteligente, criativa e autêntica que você é. 🧠💡⚡

Agora, a tela de loading terminou e um mapa muito maior está se abrindo diante de você: o Ensino Médio. 🗺️🌟 As missões vão exigir um pouco mais de estratégia, o nível de dificuldade vai subir e as suas escolhas vão começar a desenhar o seu futuro. 🎯🧭 Mas pode ir sem medo, filho. Você já tem o melhor setup possível aí dentro: caráter firme, uma cabeça brilhante, um coração gigante ❤️ e uma família que acredita em você mais do que tudo. 🙌

Onde quer que o mundo te leve — seja em uma viagem nova ou em qualquer desafio da próxima fase —, nunca se esqueça de uma coisa: nós seremos sempre o seu ponto de save. 💾🏠 Sempre que precisar dar um pause ⏸️, recarregar as energias 🔋 ou simplesmente comemorar uma vitória 🏆, o nosso abraço estará aqui, esperando por você. 🤗 Nós somos a sua Crew fixa, jogando no modo co-op ao seu lado para o resto da vida. 🎮👨‍👩‍👦‍👦💜

Curta muito essa conquista, celebre cada memória guardada aqui e siga em frente com coragem. 🥂✨ Temos um orgulho imenso de sermos seus pais e de acompanhar de perto o homem maravilhoso que você está se tornando. 🌟👏

Nós te amamos infinitamente. ❤️🚀

Com todo o nosso amor, Mãe e Pai... 🫶✨
""".trimIndent()

    val recados: List<RecadoItem> = listOf(
        RecadoItem("Pai e Mãe", "Família", "Enzo, você zerou o fundamental com maestria! Que venha o Ensino Médio. Amamos você além das estrelas!", "video_pais.mp4"),
        RecadoItem("Vovô Décio e Vovó Zilda", "Avós", "Enzo querido, o vovô Décio e a vovó Zilda gravaram essa mensagem com todo carinho para celebrar a sua formatura do 9º ano!", "recado_vovo_decio_zilda.mp4"),
        RecadoItem("Batchan", "Avó", "Enzo querido, a Batchan deixou um recado cheio de carinho e orgulho para você nessa conquista!", "recado_batcham.mp4"),
        RecadoItem("Ditchan Osamu", "Avô", "Enzo, o Ditchan Osamu deixou uma mensagem especial para celebrar essa nova fase com você!", "recado_ditcham_osamu.mp4"),
        RecadoItem("Tia Kassia Ayumi", "Tia", "Enzo, a tia Kassia gravou um recado cheio de carinho para comemorar a conclusão do 9º ano!", "recado_tia_kassia.mp4"),
        RecadoItem("Primo Luiz Felipe Kenji", "Primo", "Fala, Enzo! O Luiz Felipe mandou esse vídeo especial para você nessa conquista!", "recado_primo_luiz_felipe.mp4"),
        RecadoItem("Primo Arthur Kenzo", "Primo", "O Arthur Kenzo gravou essa mensagem especial para comemorar o seu 9º ano!", "recado_primo_arthur.mp4"),
        RecadoItem("Tia Anna Karla", "Madrinha", "Enzo, sua tia e madrinha Anna Karla gravou essa mensagem cheia de carinho e orgulho para você!", "recado_tia_anna_karla.mp4"),
        RecadoItem("Primo Heitor", "Primo", "Fala, Enzo! O primo Heitor mandou esse recado especial para comemorar a sua formatura!", "recado_primo_heitor.mp4"),
        RecadoItem("Tio Massa", "Padrinho", "Enzo, seu tio e padrinho Massa gravou essa mensagem especial cheia de carinho e orgulho para celebrar a sua conquista do 9º ano!", "recado_tio_massa.mp4"),
        RecadoItem("Tio Arnaldo", "Tio", "Enzo, o tio Arnaldo deixou esse recado cheio de carinho e orgulho para você nessa nova fase!", "recado_tio_arnaldo.mp4"),
        RecadoItem("Tio Augusto, Tia Nathalia e Primo Arthur", "Tios e Primo", "Enzo, o tio Augusto, a tia Nathalia e o primo Arthur gravaram essa mensagem especial cheia de carinho para celebrar o seu 9º ano!", "recado_tio_augusto_tia_nathalia_arthur.mp4")
    )

    val memories: List<MemoryPhotoItem>
    val memoryEras: List<MemoryEraGroup>
    val fotos: List<String> // asset file names
    val videos: List<String> // asset file names (clip_*)
    val playlist: List<String> // asset file names (trilha.mp3 + ost_*)

    var currentTrackIndex by mutableIntStateOf(0)
        private set
    var isMusicPlaying by mutableStateOf(false)
        private set

    private var mediaPlayer: MediaPlayer? = null
    private var hasStartedIntroMusic = false
    private val introStartOffsetMs = 74_000 // 01:14 em Money For Nothing

    val currentTrackName: String
        get() {
            if (playlist.isEmpty() || currentTrackIndex !in playlist.indices) return "Sem música"
            val name = playlist[currentTrackIndex].substringBeforeLast(".")
            if (name == "trilha") return "Money For Nothing"
            return name.replace(Regex("^ost_\\d+_"), "")
        }

    init {
        val assetList = (context.assets.list("") ?: emptyArray()).toSet()

        // 1. Parse memories_manifest.json
        val parsedMemories = mutableListOf<MemoryPhotoItem>()
        if ("memories_manifest.json" in assetList) {
            val rawJson = context.assets.open("memories_manifest.json").bufferedReader().use { it.readText() }
            val arr = JSONArray(rawJson)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val vRes = if (obj.isNull("videoResourceName")) null else obj.optString("videoResourceName", null)
                val vExt = if (obj.isNull("videoExt")) null else obj.optString("videoExt", null)
                parsedMemories.add(
                    MemoryPhotoItem(
                        id = obj.getString("id"),
                        resourceName = obj.getString("resourceName"),
                        date = obj.getString("date"),
                        year = obj.getInt("year"),
                        eraId = obj.getString("eraId"),
                        eraTitle = obj.getString("eraTitle"),
                        eraSubtitle = obj.getString("eraSubtitle"),
                        eraYears = obj.getString("eraYears"),
                        videoResourceName = vRes,
                        videoExt = vExt
                    )
                )
            }
        }
        memories = parsedMemories

        // Group eras preserving chronological order
        val groups = mutableListOf<MemoryEraGroup>()
        parsedMemories.forEachIndexed { idx, item ->
            val last = groups.lastOrNull()
            if (last != null && last.eraId == item.eraId) {
                groups[groups.lastIndex] = last.copy(items = last.items + item)
            } else {
                groups.add(
                    MemoryEraGroup(
                        eraId = item.eraId,
                        eraTitle = item.eraTitle,
                        eraSubtitle = item.eraSubtitle,
                        eraYears = item.eraYears,
                        items = listOf(item),
                        startIndex = idx
                    )
                )
            }
        }
        memoryEras = groups

        // 2. Snapmatic pure photos (non-video memories + grupo_*.jpg)
        val photoList = mutableListOf<String>()
        parsedMemories.filter { it.videoResourceName == null }.forEach { item ->
            val fn = "${item.resourceName}.jpg"
            if (fn in assetList) photoList.add(fn)
        }
        assetList.filter { it.startsWith("grupo_") && it.endsWith(".jpg", ignoreCase = true) }
            .sorted()
            .forEach { photoList.add(it) }
        fotos = photoList

        // 3. Cutscenes (clip_*)
        videos = assetList.filter { name ->
            name.startsWith("clip_") && (
                name.endsWith(".mp4", ignoreCase = true) ||
                name.endsWith(".mov", ignoreCase = true) ||
                name.endsWith(".m4v", ignoreCase = true) ||
                name.endsWith(".gif", ignoreCase = true)
            )
        }.sorted()

        // 4. Playlist (trilha.mp3 first, then ost_*)
        val tracks = mutableListOf<String>()
        if ("trilha.mp3" in assetList) tracks.add("trilha.mp3")
        assetList.filter { it.startsWith("ost_") && it.endsWith(".mp3", ignoreCase = true) }
            .sorted()
            .forEach { tracks.add(it) }
        playlist = tracks
    }

    fun startIntroMusic(forceRestart: Boolean = false) {
        if (playlist.isEmpty()) return
        if (hasStartedIntroMusic && !forceRestart) return
        hasStartedIntroMusic = true
        currentTrackIndex = 0
        playCurrentTrack(startAtMs = introStartOffsetMs, volume = 0.88f, loop = false)
    }

    fun currentIntroElapsedSeconds(): Double? {
        val mp = mediaPlayer ?: return null
        if (!mp.isPlaying || currentTrackIndex != 0) return null
        val elapsed = (mp.currentPosition - introStartOffsetMs) / 1000.0
        return if (elapsed >= 0.0) elapsed else 0.0
    }

    fun toggleMusic() {
        val mp = mediaPlayer
        if (mp != null) {
            if (mp.isPlaying) {
                mp.pause()
                isMusicPlaying = false
            } else {
                mp.start()
                isMusicPlaying = true
            }
        } else if (playlist.isNotEmpty()) {
            playCurrentTrack(startAtMs = 0, volume = 0.88f, loop = false)
        }
    }

    fun nextTrack() {
        if (playlist.isEmpty()) return
        currentTrackIndex = (currentTrackIndex + 1) % playlist.size
        playCurrentTrack(startAtMs = 0, volume = 0.88f, loop = false)
    }

    fun playTrackMatching(substring: String, targetVolume: Float = 0.88f, loop: Boolean = false) {
        val idx = playlist.indexOfFirst { it.contains(substring, ignoreCase = true) }
        if (idx < 0) return
        val mp = mediaPlayer
        if (currentTrackIndex == idx && mp != null && mp.isPlaying) {
            mp.isLooping = loop
            mp.setVolume(targetVolume, targetVolume)
            return
        }
        currentTrackIndex = idx
        playCurrentTrack(startAtMs = 0, volume = targetVolume, loop = loop)
    }

    fun restoreMusicVolume() {
        mediaPlayer?.let { mp ->
            mp.isLooping = false
            mp.setVolume(0.88f, 0.88f)
        }
    }

    fun pauseForBackground() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                isMusicPlaying = false
            }
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        isMusicPlaying = false
    }

    private fun playCurrentTrack(startAtMs: Int, volume: Float, loop: Boolean) {
        if (currentTrackIndex !in playlist.indices) return
        val fileName = playlist[currentTrackIndex]
        try {
            mediaPlayer?.release()
            val afd = context.assets.openFd(fileName)
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                prepare()
                if (startAtMs > 0 && startAtMs < duration) {
                    seekTo(startAtMs)
                }
                setVolume(volume, volume)
                isLooping = loop
                setOnCompletionListener {
                    if (!isLooping) {
                        nextTrack()
                    }
                }
                start()
            }
            mediaPlayer = mp
            isMusicPlaying = true
        } catch (_: Exception) {
            isMusicPlaying = false
        }
    }
}
