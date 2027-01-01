package com.starnet6000.launcher.data

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.starnet6000.launcher.model.RadioStation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RadioPlaybackState(
    val activeStation: RadioStation? = null,
    val isBuffering: Boolean = false,
    val isPlaying: Boolean = false,
    val errorMessage: String? = null
)

class StbRadioPlayer {

    companion object {
        val DEFAULT_STATIONS = listOf(
            RadioStation(
                id = "quran_cairo",
                nameAr = "إذاعة القرآن الكريم — القاهرة",
                nameEn = "Holy Quran Radio — Cairo",
                categoryAr = "قرآن كريم",
                streamUrl = "https://stream.radiojar.com/8s5u5tpdtwzuv"
            ),
            RadioStation(
                id = "quran_makkah",
                nameAr = "إذاعة القرآن الكريم — مكة المكرمة",
                nameEn = "Holy Quran Radio — Makkah",
                categoryAr = "قرآن كريم",
                streamUrl = "https://qurango.net/radio/tarateel"
            ),
            RadioStation(
                id = "nogoum_fm",
                nameAr = "نجوم FM 100.6",
                nameEn = "Nogoum FM 100.6",
                categoryAr = "منوعات",
                streamUrl = "https://audio.nrpstream.com/listen/nogoumfm/radio.mp3"
            ),
            RadioStation(
                id = "radio_masr",
                nameAr = "راديو مصر 88.7",
                nameEn = "Radio Masr 88.7",
                categoryAr = "أخبار ومنوعات",
                streamUrl = "https://live.radiomasr.net/RADIOMASR"
            ),
            RadioStation(
                id = "mega_fm",
                nameAr = "ميجا FM 92.7",
                nameEn = "Mega FM 92.7",
                categoryAr = "موسيقى",
                streamUrl = "https://nebula.shoutca.st/tunein/megafm.pls"
            ),
            RadioStation(
                id = "youth_sports",
                nameAr = "إذاعة الشباب والرياضة",
                nameEn = "Youth & Sports Radio",
                categoryAr = "رياضة",
                streamUrl = "https://stream.radiojar.com/0tpy1h0kxtzuv"
            ),
            RadioStation(
                id = "monte_carlo",
                nameAr = "مونت كارلو الدولية",
                nameEn = "Monte Carlo Doualiya",
                categoryAr = "أخبار",
                streamUrl = "https://montecarlodoualiya128k.ice.infomaniak.ch/mc-doualiya.mp3"
            ),
            RadioStation(
                id = "skynews_arabia",
                nameAr = "سكاي نيوز عربية راديو",
                nameEn = "Sky News Arabia Radio",
                categoryAr = "أخبار",
                streamUrl = "https://radio.skynewsarabia.com/stream/radio/skynewsarabia"
            )
        )
    }

    private var mediaPlayer: MediaPlayer? = null
    private val _state = MutableStateFlow(RadioPlaybackState())
    val state: StateFlow<RadioPlaybackState> = _state.asStateFlow()

    fun playStation(station: RadioStation) {
        if (_state.value.activeStation?.id == station.id && _state.value.isPlaying) {
            stop()
            return
        }
        releaseInternal()
        _state.value = RadioPlaybackState(
            activeStation = station,
            isBuffering = true,
            isPlaying = false,
            errorMessage = null
        )

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(station.streamUrl)
                setOnPreparedListener { player ->
                    player.start()
                    _state.value = RadioPlaybackState(
                        activeStation = station,
                        isBuffering = false,
                        isPlaying = true,
                        errorMessage = null
                    )
                }
                setOnErrorListener { _, _, _ ->
                    _state.value = RadioPlaybackState(
                        activeStation = station,
                        isBuffering = false,
                        isPlaying = false,
                        errorMessage = "Stream unavailable"
                    )
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            _state.value = RadioPlaybackState(
                activeStation = station,
                isBuffering = false,
                isPlaying = false,
                errorMessage = it.localizedMessage
            )
        }
    }

    fun stop() {
        releaseInternal()
        _state.value = RadioPlaybackState()
    }

    fun release() {
        releaseInternal()
    }

    private fun releaseInternal() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
