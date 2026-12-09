package com.terrain.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// =================================================================================================
// ACTIVITY ENTRY POINT
// =================================================================================================

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            TerrainTheme {
                TerrainApp()
            }
        }
    }
}

// =================================================================================================
// DESIGN SYSTEM: MINIMALIST DARK TACTICAL (TERRAIN THEME)
// =================================================================================================

object TerrainColors {
    val Obsidian = Color(0xFF090B0A)          // AMOLED Obsidian background
    val SlateSurface = Color(0xFF131715)      // Elevated Dark Slate surfaces
    val SlateElevated = Color(0xFF1A201D)     // Tactile control tracks / nested chips
    val HairlineBorder = Color(0xFF242B28)    // Subtle 1px hairline border
    val OffWhite = Color(0xFFF2F5F3)          // Crisp Off-White primary text
    val MutedSage = Color(0xFF8A9690)         // Muted Sage secondary text
    val SafetyOrange = Color(0xFFFF5500)      // High-contrast Safety Orange for active trails
    val ElectricPine = Color(0xFF00E676)      // Electric Pine Green for peaks & BLE/offline active
    val AmberHold = Color(0xFFFFB300)         // Paused / moderate badge accent
    val ContourMinor = Color(0xFF19201D)      // Subtle elevation contour lines
    val ContourMajor = Color(0xFF28342E)      // Index elevation contour lines
    val GlassSheen = Color(0x16F2F5F3)        // Top glass specular edge highlight
}

object TerrainType {
    val TelemetryHero = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    )
    val TelemetryLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 22.sp,
        fontFeatureSettings = "tnum"
    )
    val TelemetryMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum"
    )
    val TelemetrySmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum"
    )
    val TacticalMicro = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        lineHeight = 12.sp,
        letterSpacing = 1.4.sp
    )
    val SectionTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.3).sp
    )
    val CardTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    )
}

private val TerrainDarkColorScheme = darkColorScheme(
    primary = TerrainColors.SafetyOrange,
    onPrimary = TerrainColors.Obsidian,
    secondary = TerrainColors.ElectricPine,
    onSecondary = TerrainColors.Obsidian,
    background = TerrainColors.Obsidian,
    onBackground = TerrainColors.OffWhite,
    surface = TerrainColors.SlateSurface,
    onSurface = TerrainColors.OffWhite,
    surfaceVariant = TerrainColors.SlateElevated,
    onSurfaceVariant = TerrainColors.MutedSage,
    outline = TerrainColors.HairlineBorder
)

private val TerrainMaterialTypography = Typography(
    headlineMedium = TerrainType.SectionTitle,
    titleMedium = TerrainType.CardTitle,
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TerrainType.TacticalMicro
)

@Composable
fun TerrainTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TerrainDarkColorScheme,
        typography = TerrainMaterialTypography
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = TerrainColors.Obsidian,
            contentColor = TerrainColors.OffWhite,
            content = content
        )
    }
}

private fun Modifier.tacticalGlass(
    cornerRadius: Dp = 20.dp,
    borderColor: Color = TerrainColors.HairlineBorder,
    alpha: Float = 0.86f
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    TerrainColors.SlateSurface.copy(alpha = (alpha + 0.06f).coerceAtMost(0.96f)),
                    TerrainColors.SlateSurface.copy(alpha = alpha)
                )
            ),
            shape = shape
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    borderColor.copy(alpha = 0.95f),
                    borderColor.copy(alpha = 0.55f)
                )
            ),
            shape = shape
        )
}

// =================================================================================================
// DOMAIN MODELS & SIMULATED MOUNTAIN DATA
// =================================================================================================

enum class TerrainTab(val label: String) {
    EXPLORE("MAPS"),
    HUD("HUD"),
    RADAR("RADAR")
}

enum class TrailDifficulty(val label: String, val accent: Color) {
    EASY("EASY", TerrainColors.ElectricPine),
    MODERATE("MODERATE", TerrainColors.AmberHold),
    HARD("HARD", TerrainColors.SafetyOrange),
    EXTREME("EXTREME", TerrainColors.SafetyOrange)
}

enum class TrailCategory(val label: String) {
    ALL("ALL TRAILS"),
    VOLCANO("VOLCANO"),
    ALPINE("ALPINE RIDGE"),
    OFFLINE("OFFLINE READY")
}

sealed interface DownloadState {
    data object NotDownloaded : DownloadState
    data class Downloading(val progress: Float) : DownloadState
    data object Downloaded : DownloadState
}

enum class HikeStatus {
    TRACKING,
    PAUSED,
    FINISHED
}

@Immutable
data class ElevationSample(
    val distanceKm: Float,
    val altitudeMdpl: Int,
    val slopePercent: Int
)

@Immutable
data class TrailWaypoint(
    val label: String,
    val progress: Float,
    val altitudeMdpl: Int
)

@Immutable
data class MountainTrail(
    val id: String,
    val name: String,
    val routeSubtitle: String,
    val region: String,
    val category: TrailCategory,
    val peakMdpl: Int,
    val distanceKm: Float,
    val elevationGainM: Int,
    val estimatedHours: String,
    val difficulty: TrailDifficulty,
    val packageSizeMb: Float,
    val demResolution: String,
    val startLat: Double,
    val startLon: Double,
    val endLat: Double,
    val endLon: Double,
    val initialProgress: Float,
    val waypoints: List<TrailWaypoint>,
    val elevationProfile: List<ElevationSample>
)

@Immutable
data class RadarPeer(
    val id: String,
    val name: String,
    val callsign: String,
    val role: String,
    val distanceMeters: Int,
    val bearingDegrees: Float,
    val altitudeMdpl: Int,
    val batteryPercent: Int,
    val signalDbm: Int,
    val protocol: String,
    val lastPingSeconds: Int,
    val statusNote: String
)

private fun buildElevationProfile(
    totalDistanceKm: Float,
    altitudes: List<Int>
): List<ElevationSample> {
    val count = altitudes.size
    return altitudes.mapIndexed { index, alt ->
        val dist = if (count <= 1) 0f else (index.toFloat() / (count - 1)) * totalDistanceKm
        val slope = if (index == 0) {
            4
        } else {
            val deltaAlt = alt - altitudes[index - 1]
            val deltaDistM = (totalDistanceKm / (count - 1)) * 1000f
            ((deltaAlt / deltaDistM) * 100f).roundToInt().coerceIn(-35, 42)
        }
        ElevationSample(distanceKm = dist, altitudeMdpl = alt, slopePercent = slope)
    }
}

private val SampleTrails = listOf(
    MountainTrail(
        id = "rinjani_sembalun",
        name = "Mt. Rinjani – Sembalun Route",
        routeSubtitle = "Savana Ridge · Pelawangan Crater Rim · Summit",
        region = "LOMBOK, NTB",
        category = TrailCategory.VOLCANO,
        peakMdpl = 3726,
        distanceKm = 26.4f,
        elevationGainM = 2610,
        estimatedHours = "14h 30m",
        difficulty = TrailDifficulty.EXTREME,
        packageSizeMb = 48.2f,
        demResolution = "25m DEM + GPX",
        startLat = -8.3684,
        startLon = 116.5295,
        endLat = -8.4112,
        endLon = 116.4573,
        initialProgress = 0.56f,
        waypoints = listOf(
            TrailWaypoint("POS 1", 0.18f, 1300),
            TrailWaypoint("POS 3", 0.44f, 1820),
            TrailWaypoint("RIM", 0.72f, 2639),
            TrailWaypoint("SUMMIT", 1.0f, 3726)
        ),
        elevationProfile = buildElevationProfile(
            totalDistanceKm = 26.4f,
            altitudes = listOf(
                1156, 1210, 1275, 1320, 1390, 1460, 1525, 1610,
                1685, 1770, 1840, 1980, 2140, 2295, 2410, 2450,
                2530, 2639, 2610, 2740, 2910, 3095, 3260, 3440,
                3590, 3726, 3520, 3290
            )
        )
    ),
    MountainTrail(
        id = "gede_putri",
        name = "Mt. Gede – Putri Trail",
        routeSubtitle = "Rainforest Canopy · Surya Kencana Meadow",
        region = "CIANJUR, WEST JAVA",
        category = TrailCategory.ALPINE,
        peakMdpl = 2958,
        distanceKm = 13.8f,
        elevationGainM = 1520,
        estimatedHours = "7h 15m",
        difficulty = TrailDifficulty.MODERATE,
        packageSizeMb = 24.6f,
        demResolution = "15m DEM + GPX",
        startLat = -6.7421,
        startLon = 107.0398,
        endLat = -6.7892,
        endLon = 106.9821,
        initialProgress = 0.58f,
        waypoints = listOf(
            TrailWaypoint("POS 2", 0.22f, 1780),
            TrailWaypoint("POS 4", 0.50f, 2290),
            TrailWaypoint("SURKEN", 0.78f, 2750),
            TrailWaypoint("PEAK", 1.0f, 2958)
        ),
        elevationProfile = buildElevationProfile(
            totalDistanceKm = 13.8f,
            altitudes = listOf(
                1450, 1520, 1615, 1710, 1795, 1890, 1975, 2060,
                2150, 2245, 2320, 2410, 2490, 2580, 2670, 2745,
                2750, 2755, 2780, 2845, 2910, 2958, 2890, 2765
            )
        )
    ),
    MountainTrail(
        id = "semeru_kumbolo",
        name = "Mt. Semeru – Ranu Kumbolo",
        routeSubtitle = "Ranu Pani · Alpine Lake · Kalimati Base",
        region = "LUMAJANG, EAST JAVA",
        category = TrailCategory.VOLCANO,
        peakMdpl = 3676,
        distanceKm = 31.2f,
        elevationGainM = 2480,
        estimatedHours = "16h 00m",
        difficulty = TrailDifficulty.HARD,
        packageSizeMb = 61.4f,
        demResolution = "25m DEM + GPX",
        startLat = -8.0124,
        startLon = 112.9501,
        endLat = -8.1077,
        endLon = 112.9224,
        initialProgress = 0.45f,
        waypoints = listOf(
            TrailWaypoint("WATU", 0.20f, 2290),
            TrailWaypoint("LAKE", 0.48f, 2389),
            TrailWaypoint("KALIMATI", 0.74f, 2700),
            TrailWaypoint("MAHAMERU", 1.0f, 3676)
        ),
        elevationProfile = buildElevationProfile(
            totalDistanceKm = 31.2f,
            altitudes = listOf(
                2114, 2170, 2220, 2285, 2330, 2360, 2420, 2450,
                2389, 2395, 2490, 2560, 2520, 2580, 2645, 2700,
                2810, 2960, 3140, 3310, 3490, 3676, 3460, 3210
            )
        )
    ),
    MountainTrail(
        id = "prau_patak_banteng",
        name = "Mt. Prau – Patak Banteng",
        routeSubtitle = "Dieng Plateau · Sunrise Ridge Loop",
        region = "WONOSOBO, CENTRAL JAVA",
        category = TrailCategory.ALPINE,
        peakMdpl = 2565,
        distanceKm = 7.4f,
        elevationGainM = 780,
        estimatedHours = "3h 40m",
        difficulty = TrailDifficulty.EASY,
        packageSizeMb = 14.8f,
        demResolution = "10m DEM + GPX",
        startLat = -7.2165,
        startLon = 109.9212,
        endLat = -7.1874,
        endLon = 109.9231,
        initialProgress = 0.62f,
        waypoints = listOf(
            TrailWaypoint("POS 1", 0.25f, 2060),
            TrailWaypoint("POS 2", 0.55f, 2290),
            TrailWaypoint("CAMP", 0.85f, 2530),
            TrailWaypoint("SUMMIT", 1.0f, 2565)
        ),
        elevationProfile = buildElevationProfile(
            totalDistanceKm = 7.4f,
            altitudes = listOf(
                1870, 1930, 1995, 2060, 2135, 2210, 2285, 2350,
                2420, 2480, 2520, 2545, 2565, 2555, 2520, 2460
            )
        )
    ),
    MountainTrail(
        id = "kerinci_kersik_tuo",
        name = "Mt. Kerinci – Kersik Tuo",
        routeSubtitle = "Cloud Forest · Shelter 3 · Volcanic Scree",
        region = "JAMBI, SUMATRA",
        category = TrailCategory.VOLCANO,
        peakMdpl = 3805,
        distanceKm = 21.6f,
        elevationGainM = 2210,
        estimatedHours = "13h 10m",
        difficulty = TrailDifficulty.EXTREME,
        packageSizeMb = 52.0f,
        demResolution = "25m DEM + GPX",
        startLat = -1.7512,
        startLon = 101.2640,
        endLat = -1.6970,
        endLon = 101.2644,
        initialProgress = 0.52f,
        waypoints = listOf(
            TrailWaypoint("SHLT 1", 0.28f, 2225),
            TrailWaypoint("SHLT 2", 0.56f, 3056),
            TrailWaypoint("SHLT 3", 0.78f, 3310),
            TrailWaypoint("SUMMIT", 1.0f, 3805)
        ),
        elevationProfile = buildElevationProfile(
            totalDistanceKm = 21.6f,
            altitudes = listOf(
                1600, 1710, 1840, 1970, 2110, 2225, 2390, 2560,
                2740, 2910, 3056, 3130, 3210, 3310, 3440, 3590,
                3710, 3805, 3690, 3510
            )
        )
    )
)

private val InitialRadarPeers = listOf(
    RadarPeer(
        id = "peer_budi",
        name = "Budi",
        callsign = "ALPHA-1",
        role = "Lead Scout",
        distanceMeters = 120,
        bearingDegrees = 45f,
        altitudeMdpl = 2485,
        batteryPercent = 78,
        signalDbm = -62,
        protocol = "BLE 5.3 MESH",
        lastPingSeconds = 2,
        statusNote = "Holding at ridge cairn, trail markers clear."
    ),
    RadarPeer(
        id = "peer_sari",
        name = "Sari",
        callsign = "BRAVO-2",
        role = "Medic · Sweep",
        distanceMeters = 340,
        bearingDegrees = 272f,
        altitudeMdpl = 2390,
        batteryPercent = 64,
        signalDbm = -79,
        protocol = "WI-FI DIRECT",
        lastPingSeconds = 4,
        statusNote = "Steady cadence below scree switchback."
    ),
    RadarPeer(
        id = "peer_raka",
        name = "Raka",
        callsign = "CHARLIE-3",
        role = "Relay · Gear",
        distanceMeters = 215,
        bearingDegrees = 142f,
        altitudeMdpl = 2420,
        batteryPercent = 91,
        signalDbm = -68,
        protocol = "BLE 5.3 MESH",
        lastPingSeconds = 1,
        statusNote = "Mesh relay locked, pack weight nominal."
    )
)

private fun cardinalFromDegrees(degrees: Float): String {
    val norm = ((degrees % 360f) + 360f) % 360f
    return when {
        norm < 22.5f || norm >= 337.5f -> "N"
        norm < 67.5f -> "NE"
        norm < 112.5f -> "E"
        norm < 157.5f -> "SE"
        norm < 202.5f -> "S"
        norm < 247.5f -> "SW"
        norm < 292.5f -> "W"
        else -> "NW"
    }
}

private fun interpolateAltitude(samples: List<ElevationSample>, progress: Float): Int {
    if (samples.isEmpty()) return 2450
    val clamped = progress.coerceIn(0f, 1f)
    val scaled = clamped * (samples.lastIndex)
    val low = scaled.toInt().coerceIn(0, samples.lastIndex)
    val high = (low + 1).coerceAtMost(samples.lastIndex)
    val frac = scaled - low
    return (samples[low].altitudeMdpl + (samples[high].altitudeMdpl - samples[low].altitudeMdpl) * frac).roundToInt()
}

private fun formatMdpl(altitude: Int): String =
    String.format(Locale.US, "%,d", altitude)

private fun formatDuration(totalSeconds: Int): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

private fun formatPace(secondsPerKm: Int): String {
    val m = secondsPerKm / 60
    val s = secondsPerKm % 60
    return String.format(Locale.US, "%02d'%02d\"", m, s)
}

private fun formatCoordinate(value: Double, posDir: Char, negDir: Char): String {
    val dir = if (value >= 0) posDir else negDir
    return String.format(Locale.US, "%.4f°%c", abs(value), dir)
}

// =================================================================================================
// ROOT APPLICATION ORCHESTRATOR & LIVE SIMULATION ENGINE
// =================================================================================================

@Composable
fun TerrainApp() {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var activeTab by remember { mutableStateOf(TerrainTab.HUD) }
    var activeTrail by remember { mutableStateOf(SampleTrails.first()) }
    var isLiveHikeMode by remember { mutableStateOf(true) }
    var hikeStatus by remember { mutableStateOf(HikeStatus.TRACKING) }

    // Active Trail Telemetry State
    var hikeProgress by remember { mutableFloatStateOf(activeTrail.initialProgress) }
    var currentAltitude by remember { mutableIntStateOf(2450) }
    var distanceCoveredKm by remember { mutableFloatStateOf(activeTrail.distanceKm * activeTrail.initialProgress) }
    var elevationGainM by remember { mutableIntStateOf(1294) }
    var elapsedSeconds by remember { mutableIntStateOf(5892) } // 01:38:12
    var paceSecPerKm by remember { mutableIntStateOf(860) } // 14'20"/km
    var gpsAccuracyM by remember { mutableFloatStateOf(3.2f) }
    var headingDeg by remember { mutableFloatStateOf(42f) }
    var tickCount by remember { mutableIntStateOf(0) }

    // Offline Map Download States (keyed by trail ID)
    val downloadStates = remember {
        mutableStateMapOf<String, DownloadState>().apply {
            SampleTrails.forEach { trail ->
                put(
                    trail.id,
                    if (trail.id == "gede_putri" || trail.id == "prau_patak_banteng") {
                        DownloadState.Downloaded
                    } else {
                        DownloadState.NotDownloaded
                    }
                )
            }
        }
    }

    // P2P Offline Radar State
    var radarPeers by remember { mutableStateOf(InitialRadarPeers) }
    var selectedPeerId by remember { mutableStateOf<String?>(InitialRadarPeers.first().id) }
    var pingEventNonce by remember { mutableIntStateOf(0) }

    // Switch active trail helper
    fun selectTrail(trail: MountainTrail) {
        activeTrail = trail
        hikeProgress = trail.initialProgress
        currentAltitude = interpolateAltitude(trail.elevationProfile, trail.initialProgress)
        distanceCoveredKm = trail.distanceKm * trail.initialProgress
        elevationGainM = (trail.elevationGainM * trail.initialProgress).roundToInt()
        elapsedSeconds = (3400 + (trail.distanceKm * 110)).roundToInt()
        hikeStatus = HikeStatus.TRACKING
    }

    // Simulated offline map package download
    fun triggerOfflineDownload(trailId: String) {
        val current = downloadStates[trailId] ?: DownloadState.NotDownloaded
        if (current is DownloadState.Downloading) return
        if (current is DownloadState.Downloaded) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            return
        }
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch {
            var p = 0.04f
            downloadStates[trailId] = DownloadState.Downloading(p)
            while (p < 1f) {
                delay(95L)
                val step = when {
                    p < 0.65f -> 0.065f
                    p < 0.90f -> 0.04f
                    else -> 0.025f
                }
                p = (p + step).coerceAtMost(1f)
                downloadStates[trailId] = DownloadState.Downloading(p)
            }
            delay(180L)
            downloadStates[trailId] = DownloadState.Downloaded
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    // Live Hike Mode 1-second simulation engine
    LaunchedEffect(isLiveHikeMode, hikeStatus, activeTrail.id) {
        while (isLiveHikeMode) {
            delay(1000L)
            tickCount++

            if (hikeStatus == HikeStatus.TRACKING) {
                val nextProgress = if (hikeProgress >= 0.96f) 0.14f else hikeProgress + 0.0085f
                val targetAlt = interpolateAltitude(activeTrail.elevationProfile, nextProgress)
                val jitterAlt = if (tickCount % 2 == 0) 2 else -1
                val newAlt = (targetAlt + jitterAlt).coerceIn(1000, activeTrail.peakMdpl)
                val deltaAlt = (newAlt - currentAltitude).coerceAtLeast(0)

                hikeProgress = nextProgress
                currentAltitude = newAlt
                distanceCoveredKm = (activeTrail.distanceKm * nextProgress)
                elevationGainM += deltaAlt
                elapsedSeconds += 1
                paceSecPerKm = (845 + (sin(tickCount * 0.45) * 28).roundToInt()).coerceIn(720, 1080)
                gpsAccuracyM = (3.1f + (sin(tickCount * 0.7) * 0.65).toFloat()).coerceIn(2.2f, 4.4f)
                headingDeg = ((headingDeg + (sin(tickCount * 0.5) * 4.5f).toFloat()) + 360f) % 360f
            }

            // Dynamic P2P radar peer drift on every tick
            radarPeers = radarPeers.mapIndexed { idx, peer ->
                val phase = tickCount * 0.55 + idx * 2.1
                val deltaDist = (sin(phase) * 4.5).roundToInt()
                val newDist = (peer.distanceMeters + deltaDist).coerceIn(65, 460)
                val newBearing = ((peer.bearingDegrees + (cos(phase * 0.7) * 2.2).toFloat()) + 360f) % 360f
                val newSignal = (-54 - (newDist / 13) + (sin(phase) * 2).roundToInt()).coerceIn(-94, -52)
                val newAlt = peer.altitudeMdpl + (if (tickCount % 3 == idx) 1 else 0)
                val nextPing = if (peer.lastPingSeconds >= 5) 1 else peer.lastPingSeconds + 1
                peer.copy(
                    distanceMeters = newDist,
                    bearingDegrees = newBearing,
                    altitudeMdpl = newAlt,
                    signalDbm = newSignal,
                    lastPingSeconds = nextPing
                )
            }
        }
    }

    val currentLat = activeTrail.startLat + (activeTrail.endLat - activeTrail.startLat) * hikeProgress
    val currentLon = activeTrail.startLon + (activeTrail.endLon - activeTrail.startLon) * hikeProgress

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TerrainColors.Obsidian)
    ) {
        // Cross-faded 3-screen tactical router
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                (fadeIn(tween(240)) + scaleIn(initialScale = 0.985f, animationSpec = tween(240))) togetherWith
                    (fadeOut(tween(180)) + scaleOut(targetScale = 0.985f, animationSpec = tween(180)))
            },
            label = "TerrainTabTransition"
        ) { tab ->
            when (tab) {
                TerrainTab.EXPLORE -> {
                    ExploreOfflineMapsScreen(
                        trails = SampleTrails,
                        activeTrailId = activeTrail.id,
                        downloadStates = downloadStates,
                        isLiveHikeMode = isLiveHikeMode,
                        onToggleLiveHike = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isLiveHikeMode = !isLiveHikeMode
                        },
                        onSelectTrail = { trail ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectTrail(trail)
                        },
                        onOpenActiveHud = { trail ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (activeTrail.id != trail.id) selectTrail(trail)
                            activeTab = TerrainTab.HUD
                        },
                        onDownloadClick = ::triggerOfflineDownload
                    )
                }

                TerrainTab.HUD -> {
                    ActiveTrailHudScreen(
                        trail = activeTrail,
                        progress = hikeProgress,
                        altitudeMdpl = currentAltitude,
                        distanceKm = distanceCoveredKm,
                        elevationGainM = elevationGainM,
                        elapsedSeconds = elapsedSeconds,
                        paceSecPerKm = paceSecPerKm,
                        gpsAccuracyM = gpsAccuracyM,
                        latitude = currentLat,
                        longitude = currentLon,
                        headingDegrees = headingDeg,
                        hikeStatus = hikeStatus,
                        isLiveHikeMode = isLiveHikeMode,
                        onToggleLiveHike = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isLiveHikeMode = !isLiveHikeMode
                        },
                        onTogglePause = {
                            hikeStatus = if (hikeStatus == HikeStatus.PAUSED) {
                                HikeStatus.TRACKING
                            } else {
                                HikeStatus.PAUSED
                            }
                        },
                        onStopHike = {
                            hikeStatus = HikeStatus.FINISHED
                        },
                        onRestartHike = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            selectTrail(activeTrail)
                        }
                    )
                }

                TerrainTab.RADAR -> {
                    OfflineRadarScreen(
                        peers = radarPeers,
                        selectedPeerId = selectedPeerId,
                        userAltitudeMdpl = currentAltitude,
                        isLiveHikeMode = isLiveHikeMode,
                        pingEventNonce = pingEventNonce,
                        onToggleLiveHike = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isLiveHikeMode = !isLiveHikeMode
                        },
                        onSelectPeer = { peerId ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedPeerId = peerId
                        },
                        onPingPeer = { peerId ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            pingEventNonce++
                            radarPeers = radarPeers.map { peer ->
                                if (peer.id == peerId) peer.copy(lastPingSeconds = 0) else peer
                            }
                        }
                    )
                }
            }
        }

        // Persistent Floating Bottom Navigation Pill
        FloatingBottomNavPill(
            selectedTab = activeTab,
            onTabSelected = { newTab ->
                if (newTab != activeTab) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    activeTab = newTab
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        )
    }
}

// =================================================================================================
// SHARED MOTION & TACTICAL UI COMPONENTS
// =================================================================================================

/**
 * Spring-animated floating bottom navigation pill switching between 3 tabs.
 */
@Composable
fun FloatingBottomNavPill(
    selectedTab: TerrainTab,
    onTabSelected: (TerrainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = TerrainTab.entries
    val selectedIndex = tabs.indexOf(selectedTab).coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(62.dp)
            .tacticalGlass(
                cornerRadius = 31.dp,
                borderColor = TerrainColors.HairlineBorder,
                alpha = 0.92f
            )
            .padding(5.dp)
    ) {
        val tabWidth = maxWidth / tabs.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * selectedIndex,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "BottomNavPillIndicator"
        )

        // Sliding active pill indicator
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            TerrainColors.SafetyOrange.copy(alpha = 0.24f),
                            TerrainColors.SafetyOrange.copy(alpha = 0.12f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = TerrainColors.SafetyOrange.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(26.dp)
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            tabs.forEach { tab ->
                val isSelected = tab == selectedTab
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) TerrainColors.OffWhite else TerrainColors.MutedSage,
                    animationSpec = tween(220),
                    label = "NavTabTint"
                )
                val iconAccent by animateColorAsState(
                    targetValue = if (isSelected) TerrainColors.SafetyOrange else TerrainColors.MutedSage,
                    animationSpec = tween(220),
                    label = "NavIconTint"
                )
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.04f else 0.96f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "NavTabScale"
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(26.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onTabSelected(tab) }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TacticalTabIcon(
                        tab = tab,
                        color = iconAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = tab.label,
                        style = TerrainType.TacticalMicro,
                        color = contentColor
                    )
                }
            }
        }
    }
}

/**
 * Tabular-numerals rolling number display using AnimatedContent per digit so telemetry never jitters.
 */
@Composable
fun RollingTelemetryNumber(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        text.forEachIndexed { index, char ->
            AnimatedContent(
                targetState = char,
                transitionSpec = {
                    val enter = slideInVertically(animationSpec = tween(210)) { height -> height / 2 } +
                        fadeIn(animationSpec = tween(180))
                    val exit = slideOutVertically(animationSpec = tween(180)) { height -> -height / 2 } +
                        fadeOut(animationSpec = tween(140))
                    (enter togetherWith exit).using(SizeTransform(clip = false))
                },
                label = "RollingChar_$index"
            ) { targetChar ->
                Text(
                    text = targetChar.toString(),
                    style = style,
                    color = color,
                    softWrap = false,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Simulated 'Live Hike Mode' tactical pill switch usable across all screens.
 */
@Composable
fun LiveHikeModePill(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "LiveHikePulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LiveDotAlpha"
    )
    val borderColor by animateColorAsState(
        targetValue = if (enabled) TerrainColors.SafetyOrange.copy(alpha = 0.7f) else TerrainColors.HairlineBorder,
        animationSpec = tween(240),
        label = "LivePillBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (enabled) TerrainColors.SafetyOrange.copy(alpha = 0.16f) else TerrainColors.SlateElevated,
        animationSpec = tween(240),
        label = "LivePillBg"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(50))
            .clickable(onClick = onToggle)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(
                    if (enabled) TerrainColors.SafetyOrange.copy(alpha = pulseAlpha)
                    else TerrainColors.MutedSage.copy(alpha = 0.45f)
                )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (enabled) "LIVE SIM" else "SIM OFF",
            style = TerrainType.TelemetrySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = if (enabled) TerrainColors.OffWhite else TerrainColors.MutedSage
        )
    }
}

/**
 * Pure Jetpack Compose custom vector icons for tactical tabs (no third-party icon packs required).
 */
@Composable
fun TacticalTabIcon(
    tab: TerrainTab,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = 1.8.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        when (tab) {
            TerrainTab.EXPLORE -> {
                // Minimalist twin-peak mountain silhouette
                val peakPath = Path().apply {
                    moveTo(w * 0.08f, h * 0.84f)
                    lineTo(w * 0.40f, h * 0.22f)
                    lineTo(w * 0.62f, h * 0.62f)
                    lineTo(w * 0.74f, h * 0.42f)
                    lineTo(w * 0.94f, h * 0.84f)
                    close()
                }
                drawPath(peakPath, color = color, style = stroke)
            }

            TerrainTab.HUD -> {
                // Tactical GPS reticle / navigation crosshair
                val r = w * 0.30f
                drawCircle(color = color, radius = r, style = stroke)
                drawLine(color, Offset(w * 0.5f, h * 0.06f), Offset(w * 0.5f, h * 0.22f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.5f, h * 0.78f), Offset(w * 0.5f, h * 0.94f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.06f, h * 0.5f), Offset(w * 0.22f, h * 0.5f), stroke.width, StrokeCap.Round)
                drawLine(color, Offset(w * 0.78f, h * 0.5f), Offset(w * 0.94f, h * 0.5f), stroke.width, StrokeCap.Round)
                drawCircle(color = color, radius = 2.dp.toPx())
            }

            TerrainTab.RADAR -> {
                // Concentric sonar radar sweep icon
                drawCircle(color = color.copy(alpha = 0.55f), radius = w * 0.42f, style = stroke)
                drawCircle(color = color.copy(alpha = 0.85f), radius = w * 0.20f, style = stroke)
                drawLine(
                    color = color,
                    start = center,
                    end = Offset(w * 0.80f, h * 0.22f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round
                )
                drawCircle(color = color, radius = 2.dp.toPx(), center = Offset(w * 0.76f, h * 0.26f))
            }
        }
    }
}

// =================================================================================================
// TAB 1: EXPLORE / OFFLINE MAPS
// =================================================================================================

@Composable
fun ExploreOfflineMapsScreen(
    trails: List<MountainTrail>,
    activeTrailId: String,
    downloadStates: Map<String, DownloadState>,
    isLiveHikeMode: Boolean,
    onToggleLiveHike: () -> Unit,
    onSelectTrail: (MountainTrail) -> Unit,
    onOpenActiveHud: (MountainTrail) -> Unit,
    onDownloadClick: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(TrailCategory.ALL) }

    val downloadedCount = trails.count { downloadStates[it.id] is DownloadState.Downloaded }
    val cachedMb = trails
        .filter { downloadStates[it.id] is DownloadState.Downloaded }
        .sumOf { it.packageSizeMb.toDouble() }

    val filteredTrails = remember(selectedCategory, trails, downloadStates.toMap()) {
        when (selectedCategory) {
            TrailCategory.ALL -> trails
            TrailCategory.OFFLINE -> trails.filter { downloadStates[it.id] is DownloadState.Downloaded }
            else -> trails.filter { it.category == selectedCategory }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tactical Brand Header
        item(key = "explore_header") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(TerrainColors.SafetyOrange)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "TERRAIN",
                                style = TerrainType.SectionTitle.copy(letterSpacing = 2.8.sp),
                                color = TerrainColors.OffWhite
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "OFFLINE TOPOGRAPHIC PACKAGES",
                            style = TerrainType.TacticalMicro,
                            color = TerrainColors.MutedSage
                        )
                    }

                    LiveHikeModePill(
                        enabled = isLiveHikeMode,
                        onToggle = onToggleLiveHike
                    )
                }

                // Offline Storage Telemetry Summary Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tacticalGlass(cornerRadius = 18.dp, alpha = 0.92f)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(TerrainColors.ElectricPine)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "OFFLINE VAULT READY",
                                style = TerrainType.TacticalMicro,
                                color = TerrainColors.ElectricPine
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "DEM Elevation + Vector GPX Tiles",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                color = TerrainColors.MutedSage
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "$downloadedCount/${trails.size} PACKS",
                            style = TerrainType.TelemetryMedium,
                            color = TerrainColors.OffWhite
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f MB", cachedMb),
                            style = TerrainType.TelemetrySmall,
                            color = TerrainColors.MutedSage
                        )
                    }
                }

                // Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TrailCategory.entries) { category ->
                        val active = category == selectedCategory
                        val chipBorder by animateColorAsState(
                            targetValue = if (active) TerrainColors.SafetyOrange else TerrainColors.HairlineBorder,
                            animationSpec = tween(200),
                            label = "FilterBorder"
                        )
                        val chipBg by animateColorAsState(
                            targetValue = if (active) TerrainColors.SafetyOrange.copy(alpha = 0.16f) else TerrainColors.SlateSurface,
                            animationSpec = tween(200),
                            label = "FilterBg"
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(chipBg)
                                .border(1.dp, chipBorder, RoundedCornerShape(14.dp))
                                .clickable { selectedCategory = category }
                                .padding(horizontal = 13.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = category.label,
                                style = TerrainType.TacticalMicro,
                                color = if (active) TerrainColors.OffWhite else TerrainColors.MutedSage
                            )
                        }
                    }
                }
            }
        }

        // Mountain Trail Cards
        items(filteredTrails, key = { it.id }) { trail ->
            val downloadState = downloadStates[trail.id] ?: DownloadState.NotDownloaded
            val isActive = trail.id == activeTrailId

            TrailOfflineCard(
                trail = trail,
                isActive = isActive,
                downloadState = downloadState,
                onSelect = { onSelectTrail(trail) },
                onLaunchHud = { onOpenActiveHud(trail) },
                onDownloadClick = { onDownloadClick(trail.id) }
            )
        }
    }
}

@Composable
private fun TrailOfflineCard(
    trail: MountainTrail,
    isActive: Boolean,
    downloadState: DownloadState,
    onSelect: () -> Unit,
    onLaunchHud: () -> Unit,
    onDownloadClick: () -> Unit
) {
    val cardBorder by animateColorAsState(
        targetValue = if (isActive) TerrainColors.SafetyOrange.copy(alpha = 0.72f) else TerrainColors.HairlineBorder,
        animationSpec = tween(260),
        label = "TrailCardBorder"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .tacticalGlass(cornerRadius = 22.dp, borderColor = cardBorder, alpha = 0.94f)
            .clickable(onClick = onSelect)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Row: Region + Badges + Morphing Offline Download Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DifficultyBadge(trail.difficulty)
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(TerrainColors.SafetyOrange.copy(alpha = 0.2f))
                                .border(1.dp, TerrainColors.SafetyOrange.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "ACTIVE HUD",
                                style = TerrainType.TacticalMicro.copy(fontSize = 9.sp),
                                color = TerrainColors.SafetyOrange
                            )
                        }
                    }
                    Text(
                        text = trail.region,
                        style = TerrainType.TacticalMicro.copy(fontSize = 9.sp),
                        color = TerrainColors.MutedSage,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = trail.name,
                    style = TerrainType.CardTitle.copy(fontSize = 16.sp),
                    color = TerrainColors.OffWhite
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = trail.routeSubtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = TerrainColors.MutedSage,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OfflineMapDownloadButton(
                state = downloadState,
                onClick = onDownloadClick
            )
        }

        // Mini Elevation Ridge Sparkline Preview
        MiniElevationPreview(
            samples = trail.elevationProfile,
            accentColor = if (isActive) TerrainColors.SafetyOrange else TerrainColors.ElectricPine,
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        )

        // Monospace Tabular Telemetry Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TerrainColors.Obsidian.copy(alpha = 0.55f))
                .border(1.dp, TerrainColors.HairlineBorder.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrailStatColumn(
                label = "PEAK",
                value = "${formatMdpl(trail.peakMdpl)}m",
                valueColor = TerrainColors.ElectricPine
            )
            TrailStatColumn(
                label = "DISTANCE",
                value = String.format(Locale.US, "%.1f KM", trail.distanceKm)
            )
            TrailStatColumn(
                label = "GAIN",
                value = "+${formatMdpl(trail.elevationGainM)}m"
            )
            TrailStatColumn(
                label = "OFFLINE PACK",
                value = String.format(Locale.US, "%.1f MB", trail.packageSizeMb),
                valueColor = if (downloadState is DownloadState.Downloaded) TerrainColors.ElectricPine else TerrainColors.MutedSage
            )
        }

        // Bottom Micro Metadata & Quick Launch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${trail.demResolution} · EST ${trail.estimatedHours}",
                style = TerrainType.TelemetrySmall,
                color = TerrainColors.MutedSage
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isActive) TerrainColors.SafetyOrange else TerrainColors.SlateElevated
                    )
                    .border(
                        width = 1.dp,
                        color = if (isActive) TerrainColors.SafetyOrange else TerrainColors.HairlineBorder,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable(onClick = onLaunchHud)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isActive) "OPEN HUD →" else "LOAD ROUTE",
                    style = TerrainType.TacticalMicro.copy(fontSize = 10.sp),
                    color = if (isActive) TerrainColors.Obsidian else TerrainColors.OffWhite
                )
            }
        }
    }
}

@Composable
private fun DifficultyBadge(difficulty: TrailDifficulty) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(difficulty.accent.copy(alpha = 0.14f))
            .border(1.dp, difficulty.accent.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = difficulty.label,
            style = TerrainType.TacticalMicro.copy(fontSize = 9.sp),
            color = difficulty.accent
        )
    }
}

@Composable
private fun TrailStatColumn(
    label: String,
    value: String,
    valueColor: Color = TerrainColors.OffWhite
) {
    Column {
        Text(
            text = label,
            style = TerrainType.TacticalMicro.copy(fontSize = 8.5.sp),
            color = TerrainColors.MutedSage
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = TerrainType.TelemetryMedium.copy(fontSize = 13.sp),
            color = valueColor
        )
    }
}

@Composable
private fun MiniElevationPreview(
    samples: List<ElevationSample>,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (samples.size < 2) return@Canvas
        val minAlt = samples.minOf { it.altitudeMdpl }.toFloat()
        val maxAlt = samples.maxOf { it.altitudeMdpl }.toFloat().coerceAtLeast(minAlt + 1f)
        val w = size.width
        val h = size.height
        val topPad = 4.dp.toPx()
        val usableH = (h - topPad * 2).coerceAtLeast(4f)

        val linePath = Path()
        val fillPath = Path()

        samples.forEachIndexed { idx, s ->
            val x = (idx.toFloat() / samples.lastIndex) * w
            val normY = (s.altitudeMdpl - minAlt) / (maxAlt - minAlt)
            val y = h - topPad - (normY * usableH)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(w, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(accentColor.copy(alpha = 0.22f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = accentColor.copy(alpha = 0.85f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Interactive Offline Map Download Button morphing from download icon -> animated circular progress
 * ring (animateFloatAsState) -> Electric Pine Green checkmark with spring pop-in.
 */
@Composable
fun OfflineMapDownloadButton(
    state: DownloadState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetProgress = when (state) {
        is DownloadState.NotDownloaded -> 0f
        is DownloadState.Downloading -> state.progress
        is DownloadState.Downloaded -> 1f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "OfflineRingProgress"
    )
    val ringColor by animateColorAsState(
        targetValue = when (state) {
            is DownloadState.NotDownloaded -> TerrainColors.HairlineBorder
            is DownloadState.Downloading -> TerrainColors.SafetyOrange
            is DownloadState.Downloaded -> TerrainColors.ElectricPine
        },
        animationSpec = tween(260),
        label = "OfflineRingColor"
    )
    val checkPopScale by animateFloatAsState(
        targetValue = if (state is DownloadState.Downloaded) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "OfflineCheckScale"
    )

    Box(
        modifier = modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(
                when (state) {
                    is DownloadState.Downloaded -> TerrainColors.ElectricPine.copy(alpha = 0.12f)
                    is DownloadState.Downloading -> TerrainColors.SafetyOrange.copy(alpha = 0.10f)
                    is DownloadState.NotDownloaded -> TerrainColors.SlateElevated
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Base ring + animated sweep ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 2.4.dp.toPx()
            val inset = strokePx / 2f + 1.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)

            drawArc(
                color = TerrainColors.HairlineBorder,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx)
            )

            if (animatedProgress > 0.005f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        // Morphing Inner Content
        AnimatedContent(
            targetState = when (state) {
                is DownloadState.NotDownloaded -> 0
                is DownloadState.Downloading -> 1
                is DownloadState.Downloaded -> 2
            },
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(initialScale = 0.65f, animationSpec = tween(220))) togetherWith
                    (fadeOut(tween(140)) + scaleOut(targetScale = 0.65f, animationSpec = tween(140)))
            },
            label = "OfflineButtonMorph"
        ) { phase ->
            when (phase) {
                0 -> {
                    // Download arrow icon
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val s = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        drawLine(
                            color = TerrainColors.OffWhite,
                            start = Offset(size.width * 0.5f, size.height * 0.14f),
                            end = Offset(size.width * 0.5f, size.height * 0.68f),
                            strokeWidth = s.width,
                            cap = StrokeCap.Round
                        )
                        val arrow = Path().apply {
                            moveTo(size.width * 0.28f, size.height * 0.48f)
                            lineTo(size.width * 0.50f, size.height * 0.72f)
                            lineTo(size.width * 0.72f, size.height * 0.48f)
                        }
                        drawPath(arrow, color = TerrainColors.OffWhite, style = s)
                        drawLine(
                            color = TerrainColors.MutedSage,
                            start = Offset(size.width * 0.22f, size.height * 0.88f),
                            end = Offset(size.width * 0.78f, size.height * 0.88f),
                            strokeWidth = s.width,
                            cap = StrokeCap.Round
                        )
                    }
                }

                1 -> {
                    // Live tabular percentage readout
                    Text(
                        text = "${(animatedProgress * 100f).roundToInt()}%",
                        style = TerrainType.TelemetrySmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = TerrainColors.SafetyOrange
                    )
                }

                else -> {
                    // Spring-popped Electric Pine Green checkmark
                    Canvas(
                        modifier = Modifier
                            .size(19.dp)
                            .graphicsLayer {
                                scaleX = checkPopScale
                                scaleY = checkPopScale
                            }
                    ) {
                        val checkPath = Path().apply {
                            moveTo(size.width * 0.18f, size.height * 0.52f)
                            lineTo(size.width * 0.42f, size.height * 0.76f)
                            lineTo(size.width * 0.84f, size.height * 0.26f)
                        }
                        drawPath(
                            path = checkPath,
                            color = TerrainColors.ElectricPine,
                            style = Stroke(
                                width = 2.4.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }
    }
}

// =================================================================================================
// TAB 2: ACTIVE TRAIL HUD (MAIN SCREEN)
// =================================================================================================

@Composable
fun ActiveTrailHudScreen(
    trail: MountainTrail,
    progress: Float,
    altitudeMdpl: Int,
    distanceKm: Float,
    elevationGainM: Int,
    elapsedSeconds: Int,
    paceSecPerKm: Int,
    gpsAccuracyM: Float,
    latitude: Double,
    longitude: Double,
    headingDegrees: Float,
    hikeStatus: HikeStatus,
    isLiveHikeMode: Boolean,
    onToggleLiveHike: () -> Unit,
    onTogglePause: () -> Unit,
    onStopHike: () -> Unit,
    onRestartHike: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val panX = remember { Animatable(0f) }
    val panY = remember { Animatable(0f) }
    val isPanned = abs(panX.value) > 12f || abs(panY.value) > 12f

    var scrubbedSample by remember(trail.id) { mutableStateOf<ElevationSample?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Full-bleed Simulated Dark Topographic Map Canvas with Glowing GPX Trail
        TopographicMapCanvas(
            trail = trail,
            progress = progress,
            hikeStatus = hikeStatus,
            panOffset = Offset(panX.value, panY.value),
            onPanDelta = { delta ->
                scope.launch {
                    panX.snapTo((panX.value + delta.x).coerceIn(-180f, 180f))
                    panY.snapTo((panY.value + delta.y).coerceIn(-180f, 180f))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Floating Top Telemetry Pill
        FloatingTelemetryPill(
            trailName = trail.name,
            altitudeMdpl = altitudeMdpl,
            gpsAccuracyM = gpsAccuracyM,
            latitude = latitude,
            longitude = longitude,
            headingDegrees = headingDegrees,
            hikeStatus = hikeStatus,
            isLiveHikeMode = isLiveHikeMode,
            onToggleLiveHike = onToggleLiveHike,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        // Optional Map Recenter Pill when user drags topo canvas
        AnimatedVisibility(
            visible = isPanned,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.85f),
            exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.85f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp, bottom = 90.dp)
        ) {
            Box(
                modifier = Modifier
                    .tacticalGlass(cornerRadius = 14.dp, borderColor = TerrainColors.SafetyOrange.copy(alpha = 0.6f))
                    .clickable {
                        scope.launch {
                            launch {
                                panX.animateTo(
                                    0f,
                                    spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)
                                )
                            }
                            launch {
                                panY.animateTo(
                                    0f,
                                    spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)
                                )
                            }
                        }
                    }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "RECENTER",
                    style = TerrainType.TacticalMicro,
                    color = TerrainColors.SafetyOrange
                )
            }
        }

        // 3. Bottom Tactical Telemetry & Interactive Controls Deck
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 86.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Compact Live Stats Strip (Distance, Pace, Gain, Elapsed)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .tacticalGlass(cornerRadius = 18.dp, alpha = 0.84f)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudMetricCell(
                    label = "DIST",
                    value = String.format(Locale.US, "%.2f", distanceKm),
                    unit = "KM",
                    accent = TerrainColors.OffWhite
                )
                HudMetricDivider()
                HudMetricCell(
                    label = "PACE",
                    value = formatPace(paceSecPerKm),
                    unit = "/KM",
                    accent = TerrainColors.OffWhite
                )
                HudMetricDivider()
                HudMetricCell(
                    label = "GAIN",
                    value = "+${formatMdpl(elevationGainM)}",
                    unit = "M",
                    accent = TerrainColors.ElectricPine
                )
                HudMetricDivider()
                HudMetricCell(
                    label = "TIME",
                    value = formatDuration(elapsedSeconds),
                    unit = "",
                    accent = TerrainColors.MutedSage
                )
            }

            // Interactive Elevation Profile Sparkline with Scrubbing & Haptic Feedback
            InteractiveElevationChart(
                samples = trail.elevationProfile,
                liveProgress = progress,
                trailKey = trail.id,
                scrubbedSample = scrubbedSample,
                onScrubChanged = { scrubbedSample = it },
                modifier = Modifier.fillMaxWidth()
            )

            // Tactile Slide-to-Pause + Long-Press-to-Stop Control
            TactileHoldButton(
                hikeStatus = hikeStatus,
                onTogglePause = onTogglePause,
                onStopConfirmed = onStopHike,
                onRestartHike = onRestartHike,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FloatingTelemetryPill(
    trailName: String,
    altitudeMdpl: Int,
    gpsAccuracyM: Float,
    latitude: Double,
    longitude: Double,
    headingDegrees: Float,
    hikeStatus: HikeStatus,
    isLiveHikeMode: Boolean,
    onToggleLiveHike: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "GpsStatusPulse")
    val ledAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "OfflineLedAlpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .tacticalGlass(cornerRadius = 22.dp, alpha = 0.88f)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Live Altitude in MDPL with rolling tabular numerals
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(TerrainColors.ElectricPine.copy(alpha = ledAlpha))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "OFFLINE GPS · ±${String.format(Locale.US, "%.1f", gpsAccuracyM)}M",
                        style = TerrainType.TelemetrySmall.copy(fontSize = 10.sp),
                        color = TerrainColors.ElectricPine
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    RollingTelemetryNumber(
                        text = formatMdpl(altitudeMdpl),
                        style = TerrainType.TelemetryHero,
                        color = TerrainColors.OffWhite
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "MDPL",
                        style = TerrainType.TacticalMicro.copy(fontSize = 10.sp),
                        color = TerrainColors.ElectricPine,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }

            // Right: Status Badge + Live Simulation Toggle
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                LiveHikeModePill(
                    enabled = isLiveHikeMode,
                    onToggle = onToggleLiveHike
                )
                val statusColor = when (hikeStatus) {
                    HikeStatus.TRACKING -> TerrainColors.SafetyOrange
                    HikeStatus.PAUSED -> TerrainColors.AmberHold
                    HikeStatus.FINISHED -> TerrainColors.ElectricPine
                }
                Text(
                    text = when (hikeStatus) {
                        HikeStatus.TRACKING -> "● REC GPX"
                        HikeStatus.PAUSED -> "❚❚ PAUSED"
                        HikeStatus.FINISHED -> "✓ LOGGED"
                    },
                    style = TerrainType.TelemetrySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    color = statusColor
                )
            }
        }

        // Hairline Coordinates & Active Trail Strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(TerrainColors.HairlineBorder.copy(alpha = 0.7f))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = trailName.uppercase(Locale.US),
                style = TerrainType.TacticalMicro.copy(fontSize = 9.5.sp),
                color = TerrainColors.OffWhite.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            )
            Text(
                text = "${formatCoordinate(latitude, 'N', 'S')} · ${formatCoordinate(longitude, 'E', 'W')} · ${headingDegrees.roundToInt()}° ${cardinalFromDegrees(headingDegrees)}",
                style = TerrainType.TelemetrySmall.copy(fontSize = 9.5.sp),
                color = TerrainColors.MutedSage,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HudMetricCell(
    label: String,
    value: String,
    unit: String,
    accent: Color
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = TerrainType.TacticalMicro.copy(fontSize = 8.5.sp),
            color = TerrainColors.MutedSage
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            RollingTelemetryNumber(
                text = value,
                style = TerrainType.TelemetryMedium,
                color = accent
            )
            if (unit.isNotEmpty()) {
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = unit,
                    style = TerrainType.TelemetrySmall.copy(fontSize = 9.sp),
                    color = TerrainColors.MutedSage,
                    modifier = Modifier.padding(bottom = 1.dp)
                )
            }
        }
    }
}

@Composable
private fun HudMetricDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(24.dp)
            .background(TerrainColors.HairlineBorder)
    )
}

/**
 * Simulated Dark Topographic Map Canvas:
 * Draws procedural organic contour rings, UTM grid hairlines, a glowing Safety Orange GPX trail
 * path extracted with PathMeasure, summit & waypoint markers, and a pulsing directional user beacon.
 */
@Composable
fun TopographicMapCanvas(
    trail: MountainTrail,
    progress: Float,
    hikeStatus: HikeStatus,
    panOffset: Offset,
    onPanDelta: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0.02f, 1f),
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
        label = "GpxTrailProgress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "TopoMapAmbient")
    val beaconPulse1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "BeaconPulse1"
    )
    val beaconPulse2 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "BeaconPulse2"
    )
    val contourBreath by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ContourBreath"
    )

    val beaconColor = when (hikeStatus) {
        HikeStatus.TRACKING -> TerrainColors.SafetyOrange
        HikeStatus.PAUSED -> TerrainColors.AmberHold
        HikeStatus.FINISHED -> TerrainColors.ElectricPine
    }

    Canvas(
        modifier = modifier
            .background(TerrainColors.Obsidian)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onPanDelta(dragAmount)
                }
            }
    ) {
        val w = size.width
        val h = size.height
        val ox = panOffset.x
        val oy = panOffset.y

        // 1. Subtle Tactical UTM Grid Hairlines
        val gridSpacing = 54.dp.toPx()
        val startX = (ox % gridSpacing) - gridSpacing
        var gx = startX
        while (gx < w + gridSpacing) {
            drawLine(
                color = TerrainColors.HairlineBorder.copy(alpha = 0.28f),
                start = Offset(gx, 0f),
                end = Offset(gx, h),
                strokeWidth = 1f
            )
            gx += gridSpacing
        }
        val startY = (oy % gridSpacing) - gridSpacing
        var gy = startY
        while (gy < h + gridSpacing) {
            drawLine(
                color = TerrainColors.HairlineBorder.copy(alpha = 0.28f),
                start = Offset(0f, gy),
                end = Offset(w, gy),
                strokeWidth = 1f
            )
            gy += gridSpacing
        }

        // 2. Organic Multi-Peak Topographic Contour Lines
        val primaryPeakCenter = Offset(w * 0.72f + ox * 0.65f, h * 0.30f + oy * 0.65f)
        val secondaryRidgeCenter = Offset(w * 0.24f + ox * 0.65f, h * 0.56f + oy * 0.65f)
        val breathScale = 1f + sin(contourBreath) * 0.012f

        // Primary volcano/summit contour set
        for (ring in 1..14) {
            val isIndex = ring % 3 == 0
            val baseRadius = (ring * 34.dp.toPx()) * breathScale
            val contourPath = buildOrganicContourPath(
                center = primaryPeakCenter,
                baseRadius = baseRadius,
                seed = ring * 0.7f,
                aspectX = 1.18f,
                aspectY = 0.88f,
                wobble = 0.14f
            )
            drawPath(
                path = contourPath,
                color = if (isIndex) TerrainColors.ContourMajor else TerrainColors.ContourMinor,
                style = Stroke(width = if (isIndex) 1.35.dp.toPx() else 0.9.dp.toPx())
            )
        }

        // Secondary alpine saddle contour set
        for (ring in 1..10) {
            val isIndex = ring % 3 == 0
            val baseRadius = (ring * 30.dp.toPx()) * (2f - breathScale)
            val contourPath = buildOrganicContourPath(
                center = secondaryRidgeCenter,
                baseRadius = baseRadius,
                seed = ring * 1.15f + 3.2f,
                aspectX = 1.05f,
                aspectY = 1.22f,
                wobble = 0.17f
            )
            drawPath(
                path = contourPath,
                color = if (isIndex) TerrainColors.ContourMajor.copy(alpha = 0.8f) else TerrainColors.ContourMinor.copy(alpha = 0.75f),
                style = Stroke(width = if (isIndex) 1.2.dp.toPx() else 0.85.dp.toPx())
            )
        }

        // Subtle contour elevation index numbers
        val contourLabelStyle = TerrainType.TelemetrySmall.copy(
            fontSize = 9.sp,
            color = TerrainColors.MutedSage.copy(alpha = 0.42f)
        )
        listOf(
            Triple("${trail.peakMdpl - 200}", Offset(primaryPeakCenter.x - 52.dp.toPx(), primaryPeakCenter.y - 46.dp.toPx()), 0f),
            Triple("${trail.peakMdpl - 600}", Offset(primaryPeakCenter.x - 108.dp.toPx(), primaryPeakCenter.y + 68.dp.toPx()), 0f),
            Triple("${trail.peakMdpl - 1100}", Offset(secondaryRidgeCenter.x + 28.dp.toPx(), secondaryRidgeCenter.y - 54.dp.toPx()), 0f)
        ).forEach { (label, pos, _) ->
            if (pos.x in 16f..(w - 50f) && pos.y in 80f..(h - 140f)) {
                drawText(
                    textMeasurer = textMeasurer,
                    text = label,
                    topLeft = pos,
                    style = contourLabelStyle
                )
            }
        }

        // 3. GPX Route Geometry & PathMeasure Extraction
        val gpxPath = Path().apply {
            val p0 = Offset(w * 0.14f + ox, h * 0.56f + oy)
            val p1 = Offset(w * 0.28f + ox, h * 0.49f + oy)
            val p2 = Offset(w * 0.36f + ox, h * 0.42f + oy)
            val p3 = Offset(w * 0.50f + ox, h * 0.45f + oy)
            val p4 = Offset(w * 0.58f + ox, h * 0.36f + oy)
            val p5 = Offset(w * 0.72f + ox, h * 0.30f + oy)

            moveTo(p0.x, p0.y)
            cubicTo(
                w * 0.18f + ox, h * 0.50f + oy,
                w * 0.22f + ox, h * 0.53f + oy,
                p1.x, p1.y
            )
            cubicTo(
                w * 0.34f + ox, h * 0.46f + oy,
                w * 0.30f + ox, h * 0.43f + oy,
                p2.x, p2.y
            )
            cubicTo(
                w * 0.42f + ox, h * 0.41f + oy,
                w * 0.44f + ox, h * 0.47f + oy,
                p3.x, p3.y
            )
            cubicTo(
                w * 0.56f + ox, h * 0.43f + oy,
                w * 0.53f + ox, h * 0.38f + oy,
                p4.x, p4.y
            )
            cubicTo(
                w * 0.64f + ox, h * 0.33f + oy,
                w * 0.67f + ox, h * 0.34f + oy,
                p5.x, p5.y
            )
        }

        val pathMeasure = PathMeasure()
        pathMeasure.setPath(gpxPath, false)
        val totalLen = pathMeasure.length

        // Remaining unwalked GPX trail (dashed muted orange)
        drawPath(
            path = gpxPath,
            color = TerrainColors.SafetyOrange.copy(alpha = 0.28f),
            style = Stroke(
                width = 2.2.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
            )
        )

        // Completed / Active glowing orange GPX trail segment via PathMeasure
        val activeSegment = Path()
        val activeLen = totalLen * animatedProgress
        pathMeasure.getSegment(0f, activeLen, activeSegment, true)

        // Layered AMOLED neon glow
        drawPath(
            path = activeSegment,
            color = TerrainColors.SafetyOrange.copy(alpha = 0.14f),
            style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = activeSegment,
            color = TerrainColors.SafetyOrange.copy(alpha = 0.34f),
            style = Stroke(width = 7.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = activeSegment,
            color = TerrainColors.SafetyOrange,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Waypoint markers along the GPX track
        val wpStyle = TerrainType.TelemetrySmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
        trail.waypoints.forEach { wp ->
            val wpPos = pathMeasure.getPosition(totalLen * wp.progress)
            val isSummit = wp.progress >= 0.98f
            val reached = animatedProgress >= wp.progress

            if (isSummit) {
                // Electric Pine Green summit peak diamond beacon
                drawCircle(
                    color = TerrainColors.ElectricPine.copy(alpha = 0.22f),
                    radius = 14.dp.toPx(),
                    center = wpPos
                )
                drawCircle(
                    color = TerrainColors.Obsidian,
                    radius = 6.dp.toPx(),
                    center = wpPos
                )
                drawCircle(
                    color = TerrainColors.ElectricPine,
                    radius = 4.dp.toPx(),
                    center = wpPos
                )
            } else {
                drawCircle(
                    color = TerrainColors.Obsidian,
                    radius = 4.2.dp.toPx(),
                    center = wpPos
                )
                drawCircle(
                    color = if (reached) TerrainColors.SafetyOrange else TerrainColors.MutedSage,
                    radius = 2.6.dp.toPx(),
                    center = wpPos
                )
            }

            val labelOffset = Offset(wpPos.x + 8.dp.toPx(), wpPos.y - 16.dp.toPx())
            if (labelOffset.x in 12f..(w - 72f) && labelOffset.y in 70f..(h - 140f)) {
                drawText(
                    textMeasurer = textMeasurer,
                    text = if (isSummit) "${wp.label} ${wp.altitudeMdpl}m" else wp.label,
                    topLeft = labelOffset,
                    style = wpStyle.copy(
                        color = if (isSummit) TerrainColors.ElectricPine else TerrainColors.OffWhite.copy(alpha = 0.72f)
                    )
                )
            }
        }

        // 4. Pulsing User Location Beacon + Directional Heading Cone
        val userPos = pathMeasure.getPosition(activeLen)
        val tangent = pathMeasure.getTangent(activeLen)
        val angleDeg = (atan2(tangent.y, tangent.x) * (180.0 / PI)).toFloat()

        // Directional FOV beam
        rotate(degrees = angleDeg - 90f, pivot = userPos) {
            val coneRadius = 38.dp.toPx()
            drawArc(
                brush = Brush.radialGradient(
                    colors = listOf(
                        beaconColor.copy(alpha = 0.36f),
                        Color.Transparent
                    ),
                    center = userPos,
                    radius = coneRadius
                ),
                startAngle = 55f,
                sweepAngle = 70f,
                useCenter = true,
                topLeft = Offset(userPos.x - coneRadius, userPos.y - coneRadius),
                size = Size(coneRadius * 2, coneRadius * 2)
            )
        }

        // Dual staggered expanding beacon sonar pulses
        listOf(beaconPulse1, beaconPulse2 % 1f).forEach { pulse ->
            val radius = (8.dp + 30.dp * pulse).toPx()
            val alpha = (1f - pulse).coerceIn(0f, 1f) * 0.55f
            drawCircle(
                color = beaconColor.copy(alpha = alpha),
                radius = radius,
                center = userPos,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        // Crisp User Beacon Core
        drawCircle(
            color = TerrainColors.Obsidian,
            radius = 9.5.dp.toPx(),
            center = userPos
        )
        drawCircle(
            color = TerrainColors.OffWhite,
            radius = 7.2.dp.toPx(),
            center = userPos
        )
        drawCircle(
            color = beaconColor,
            radius = 5.0.dp.toPx(),
            center = userPos
        )

        // 5. Top & Bottom AMOLED Depth Vignettes for effortless HUD legibility
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    TerrainColors.Obsidian.copy(alpha = 0.88f),
                    Color.Transparent
                ),
                startY = 0f,
                endY = h * 0.22f
            )
        )
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    TerrainColors.Obsidian.copy(alpha = 0.94f)
                ),
                startY = h * 0.54f,
                endY = h
            )
        )
    }
}

private fun buildOrganicContourPath(
    center: Offset,
    baseRadius: Float,
    seed: Float,
    aspectX: Float,
    aspectY: Float,
    wobble: Float
): Path {
    val segments = 36
    val points = Array(segments) { i ->
        val theta = (i.toFloat() / segments) * (2.0 * PI)
        val modulation = 1.0 +
            wobble * sin(theta * 3.0 + seed) +
            (wobble * 0.55) * cos(theta * 5.0 - seed * 1.4) +
            (wobble * 0.32) * sin(theta * 2.0 + seed * 0.5)
        val r = baseRadius * modulation.toFloat()
        Offset(
            x = center.x + cos(theta).toFloat() * r * aspectX,
            y = center.y + sin(theta).toFloat() * r * aspectY
        )
    }

    return Path().apply {
        val firstMid = Offset(
            (points.last().x + points[0].x) * 0.5f,
            (points.last().y + points[0].y) * 0.5f
        )
        moveTo(firstMid.x, firstMid.y)
        for (i in points.indices) {
            val curr = points[i]
            val next = points[(i + 1) % segments]
            val mid = Offset((curr.x + next.x) * 0.5f, (curr.y + next.y) * 0.5f)
            quadraticTo(curr.x, curr.y, mid.x, mid.y)
        }
        close()
    }
}

/**
 * Interactive Elevation Profile Sparkline:
 * Custom Canvas area chart with Safety Orange gradient fill that draws itself on launch.
 * Users can scrub horizontally or tap across the profile with haptic feedback to inspect exact
 * altitude & distance points, updating rolling tabular numbers via AnimatedContent.
 */
@Composable
fun InteractiveElevationChart(
    samples: List<ElevationSample>,
    liveProgress: Float,
    trailKey: String,
    scrubbedSample: ElevationSample?,
    onScrubChanged: (ElevationSample?) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val drawReveal = remember(trailKey) { Animatable(0f) }

    LaunchedEffect(trailKey) {
        drawReveal.snapTo(0f)
        drawReveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1050, easing = FastOutSlowInEasing)
        )
    }

    var scrubbedIndex by remember(trailKey) { mutableStateOf<Int?>(null) }

    val peakSample = remember(samples) {
        samples.maxByOrNull { it.altitudeMdpl } ?: ElevationSample(0f, 2450, 0)
    }
    val liveSampleIndex = ((samples.lastIndex) * liveProgress.coerceIn(0f, 1f)).roundToInt()
        .coerceIn(0, (samples.lastIndex).coerceAtLeast(0))
    val activeSample = scrubbedSample ?: samples.getOrElse(liveSampleIndex) { peakSample }
    val isScrubbing = scrubbedIndex != null

    fun updateScrubAt(xPx: Float, widthPx: Float) {
        if (samples.isEmpty() || widthPx <= 0f) return
        val frac = (xPx / widthPx).coerceIn(0f, 1f)
        val idx = (frac * samples.lastIndex).roundToInt().coerceIn(0, samples.lastIndex)
        if (idx != scrubbedIndex) {
            scrubbedIndex = idx
            onScrubChanged(samples[idx])
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Column(
        modifier = modifier
            .tacticalGlass(
                cornerRadius = 20.dp,
                borderColor = if (isScrubbing) TerrainColors.SafetyOrange.copy(alpha = 0.65f) else TerrainColors.HairlineBorder,
                alpha = 0.88f
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header Readout with Rolling Numbers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isScrubbing) "SCRUB INSPECT" else "ELEVATION PROFILE",
                        style = TerrainType.TacticalMicro.copy(fontSize = 9.sp),
                        color = if (isScrubbing) TerrainColors.SafetyOrange else TerrainColors.MutedSage
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    val slopeSign = if (activeSample.slopePercent >= 0) "+" else ""
                    Text(
                        text = "$slopeSign${activeSample.slopePercent}%",
                        style = TerrainType.TelemetrySmall.copy(fontSize = 9.5.sp),
                        color = if (activeSample.slopePercent > 14) TerrainColors.SafetyOrange else TerrainColors.ElectricPine
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    RollingTelemetryNumber(
                        text = formatMdpl(activeSample.altitudeMdpl),
                        style = TerrainType.TelemetryLarge,
                        color = TerrainColors.OffWhite
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "MDPL",
                        style = TerrainType.TelemetrySmall.copy(fontSize = 9.5.sp),
                        color = TerrainColors.MutedSage,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "PEAK ${formatMdpl(peakSample.altitudeMdpl)}M",
                    style = TerrainType.TelemetrySmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                    color = TerrainColors.ElectricPine
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    RollingTelemetryNumber(
                        text = String.format(Locale.US, "%.1f", activeSample.distanceKm),
                        style = TerrainType.TelemetryMedium,
                        color = if (isScrubbing) TerrainColors.SafetyOrange else TerrainColors.OffWhite
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "KM",
                        style = TerrainType.TelemetrySmall.copy(fontSize = 9.5.sp),
                        color = TerrainColors.MutedSage,
                        modifier = Modifier.padding(bottom = 1.dp)
                    )
                }
            }
        }

        // Scrubbable Sparkline Canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .pointerInput(samples) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset -> updateScrubAt(offset.x, size.width.toFloat()) },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            updateScrubAt(change.position.x, size.width.toFloat())
                        },
                        onDragEnd = {
                            scrubbedIndex = null
                            onScrubChanged(null)
                        },
                        onDragCancel = {
                            scrubbedIndex = null
                            onScrubChanged(null)
                        }
                    )
                }
                .pointerInput(samples) {
                    detectTapGestures(
                        onPress = { offset ->
                            updateScrubAt(offset.x, size.width.toFloat())
                            tryAwaitRelease()
                            scrubbedIndex = null
                            onScrubChanged(null)
                        }
                    )
                }
        ) {
            if (samples.size < 2) return@Canvas

            val w = size.width
            val h = size.height
            val padTop = 8.dp.toPx()
            val padBottom = 4.dp.toPx()
            val usableH = (h - padTop - padBottom).coerceAtLeast(8f)

            val minAlt = samples.minOf { it.altitudeMdpl }.toFloat()
            val maxAlt = samples.maxOf { it.altitudeMdpl }.toFloat().coerceAtLeast(minAlt + 1f)

            // Subtle horizontal reference grid lines
            for (i in 0..2) {
                val gy = padTop + (usableH * (i / 2f))
                drawLine(
                    color = TerrainColors.HairlineBorder.copy(alpha = 0.5f),
                    start = Offset(0f, gy),
                    end = Offset(w, gy),
                    strokeWidth = 1f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
                )
            }

            // Compute smooth curve points
            val points = samples.mapIndexed { idx, s ->
                val x = (idx.toFloat() / samples.lastIndex) * w
                val normY = (s.altitudeMdpl - minAlt) / (maxAlt - minAlt)
                val y = (h - padBottom) - (normY * usableH)
                Offset(x, y)
            }

            val curvePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 0 until points.lastIndex) {
                    val p0 = points[i]
                    val p1 = points[i + 1]
                    val controlX = (p0.x + p1.x) * 0.5f
                    cubicTo(controlX, p0.y, controlX, p1.y, p1.x, p1.y)
                }
            }

            val areaPath = Path().apply {
                addPath(curvePath)
                lineTo(points.last().x, h)
                lineTo(points.first().x, h)
                close()
            }

            // Self-drawing launch reveal clipped horizontally
            val revealWidth = w * drawReveal.value
            clipRect(left = 0f, top = 0f, right = revealWidth, bottom = h) {
                drawPath(
                    path = areaPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            TerrainColors.SafetyOrange.copy(alpha = 0.34f),
                            TerrainColors.SafetyOrange.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        startY = padTop,
                        endY = h
                    )
                )
                drawPath(
                    path = curvePath,
                    color = TerrainColors.SafetyOrange.copy(alpha = 0.28f),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    path = curvePath,
                    color = TerrainColors.SafetyOrange,
                    style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Summit peak Electric Pine dot
                val peakIdx = samples.indexOf(peakSample).coerceIn(0, points.lastIndex)
                val peakPoint = points[peakIdx]
                drawCircle(
                    color = TerrainColors.ElectricPine.copy(alpha = 0.25f),
                    radius = 7.dp.toPx(),
                    center = peakPoint
                )
                drawCircle(
                    color = TerrainColors.ElectricPine,
                    radius = 3.2.dp.toPx(),
                    center = peakPoint
                )
            }

            // Current Live Position OR Scrubbed Inspection Crosshair
            val focusIdx = scrubbedIndex ?: liveSampleIndex
            val focusPoint = points[focusIdx]
            if (focusPoint.x <= revealWidth) {
                val markerColor = if (isScrubbing) TerrainColors.OffWhite else TerrainColors.SafetyOrange

                if (isScrubbing) {
                    drawLine(
                        color = TerrainColors.OffWhite.copy(alpha = 0.45f),
                        start = Offset(focusPoint.x, 0f),
                        end = Offset(focusPoint.x, h),
                        strokeWidth = 1.2.dp.toPx()
                    )
                }

                drawCircle(
                    color = TerrainColors.SafetyOrange.copy(alpha = if (isScrubbing) 0.38f else 0.24f),
                    radius = if (isScrubbing) 10.dp.toPx() else 7.5.dp.toPx(),
                    center = focusPoint
                )
                drawCircle(
                    color = TerrainColors.Obsidian,
                    radius = 5.dp.toPx(),
                    center = focusPoint
                )
                drawCircle(
                    color = markerColor,
                    radius = 3.4.dp.toPx(),
                    center = focusPoint
                )
            }
        }
    }
}

/**
 * Tactile Slide-to-Pause / Long-Press-to-Stop Control:
 * Combines a physics-based spring slide track (pause/resume) with a pocket-safe hold-to-finish
 * button featuring spring compression and a glowing radial progress ring.
 */
@Composable
fun TactileHoldButton(
    hikeStatus: HikeStatus,
    onTogglePause: () -> Unit,
    onStopConfirmed: () -> Unit,
    onRestartHike: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    AnimatedContent(
        targetState = hikeStatus == HikeStatus.FINISHED,
        transitionSpec = {
            (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f)) togetherWith
                (fadeOut(tween(180)) + scaleOut(targetScale = 0.96f))
        },
        label = "TactileControlState",
        modifier = modifier
    ) { finished ->
        if (finished) {
            // Post-finish confirmation deck with instant restart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .tacticalGlass(
                        cornerRadius = 20.dp,
                        borderColor = TerrainColors.ElectricPine.copy(alpha = 0.65f),
                        alpha = 0.92f
                    )
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(TerrainColors.ElectricPine)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "GPX TRACK SAVED OFFLINE",
                            style = TerrainType.TacticalMicro,
                            color = TerrainColors.ElectricPine
                        )
                        Text(
                            text = "Ready for next expedition segment",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                            color = TerrainColors.MutedSage
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(TerrainColors.ElectricPine)
                        .clickable(onClick = onRestartHike)
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = "NEW HIKE",
                        style = TerrainType.TacticalMicro.copy(fontWeight = FontWeight.Bold),
                        color = TerrainColors.Obsidian
                    )
                }
            }
        } else {
            val isPaused = hikeStatus == HikeStatus.PAUSED
            val slideOffsetPx = remember { Animatable(0f) }
            var trackWidthPx by remember { mutableFloatStateOf(0f) }
            val thumbSizeDp = 48.dp
            val thumbPaddingDp = 6.dp
            val thumbSizePx = with(density) { thumbSizeDp.toPx() }
            val thumbPadPx = with(density) { thumbPaddingDp.toPx() }
            val maxDragPx = (trackWidthPx - thumbSizePx - thumbPadPx * 2).coerceAtLeast(1f)
            val slideFraction = (slideOffsetPx.value / maxDragPx).coerceIn(0f, 1f)

            // Hold-to-stop physics states
            val holdProgress = remember { Animatable(0f) }
            val holdScale = remember { Animatable(1f) }
            var isHoldingStop by remember { mutableStateOf(false) }

            val trackAccent by animateColorAsState(
                targetValue = if (isPaused) TerrainColors.ElectricPine else TerrainColors.SafetyOrange,
                animationSpec = tween(250),
                label = "SlideTrackAccent"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT: Physics-based Slide-to-Pause / Slide-to-Resume Track
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .tacticalGlass(
                            cornerRadius = 20.dp,
                            borderColor = if (slideFraction > 0.1f) trackAccent.copy(alpha = 0.65f) else TerrainColors.HairlineBorder,
                            alpha = 0.90f
                        )
                        .onSizeChanged { trackWidthPx = it.width.toFloat() }
                        .pointerInput(isPaused, maxDragPx) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, dragAmount ->
                                    change.consume()
                                    scope.launch {
                                        slideOffsetPx.snapTo(
                                            (slideOffsetPx.value + dragAmount).coerceIn(0f, maxDragPx)
                                        )
                                    }
                                },
                                onDragEnd = {
                                    scope.launch {
                                        if (slideOffsetPx.value >= maxDragPx * 0.68f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onTogglePause()
                                        }
                                        slideOffsetPx.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        slideOffsetPx.animateTo(
                                            0f,
                                            spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)
                                        )
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    // Progressive highlight trail behind sliding thumb
                    if (slideFraction > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((0.24f + slideFraction * 0.76f).coerceIn(0f, 1f))
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            trackAccent.copy(alpha = 0.24f),
                                            trackAccent.copy(alpha = 0.06f)
                                        )
                                    )
                                )
                        )
                    }

                    // Centered Tactical Label fading out as thumb slides over it
                    Text(
                        text = if (isHoldingStop) {
                            "HOLD TO FINISH HIKE..."
                        } else if (isPaused) {
                            "SLIDE TO RESUME  ››"
                        } else {
                            "SLIDE TO PAUSE  ››"
                        },
                        style = TerrainType.TacticalMicro.copy(fontSize = 10.sp),
                        color = (if (isHoldingStop) TerrainColors.SafetyOrange else TerrainColors.MutedSage)
                            .copy(alpha = (1f - slideFraction * 1.4f).coerceIn(0.15f, 1f)),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(start = 34.dp)
                    )

                    // Draggable Spring Thumb
                    Box(
                        modifier = Modifier
                            .padding(start = thumbPaddingDp)
                            .offset { IntOffset(slideOffsetPx.value.roundToInt(), 0) }
                            .size(thumbSizeDp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(trackAccent)
                            .border(1.dp, TerrainColors.OffWhite.copy(alpha = 0.25f), RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(16.dp)) {
                            if (isPaused) {
                                // Play triangle
                                val play = Path().apply {
                                    moveTo(size.width * 0.26f, size.height * 0.16f)
                                    lineTo(size.width * 0.84f, size.height * 0.50f)
                                    lineTo(size.width * 0.26f, size.height * 0.84f)
                                    close()
                                }
                                drawPath(play, color = TerrainColors.Obsidian)
                            } else {
                                // Pause bars
                                val barW = size.width * 0.24f
                                val barH = size.height * 0.68f
                                val topY = size.height * 0.16f
                                drawRoundRect(
                                    color = TerrainColors.Obsidian,
                                    topLeft = Offset(size.width * 0.20f, topY),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(3f, 3f)
                                )
                                drawRoundRect(
                                    color = TerrainColors.Obsidian,
                                    topLeft = Offset(size.width * 0.56f, topY),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(3f, 3f)
                                )
                            }
                        }
                    }
                }

                // RIGHT: Pocket-Safe Hold-to-Stop Button with Spring Compression & Radial Progress Ring
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .graphicsLayer {
                            scaleX = holdScale.value
                            scaleY = holdScale.value
                        }
                        .tacticalGlass(
                            cornerRadius = 20.dp,
                            borderColor = if (isHoldingStop) TerrainColors.SafetyOrange else TerrainColors.HairlineBorder,
                            alpha = 0.94f
                        )
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                isHoldingStop = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                                val scaleJob = scope.launch {
                                    holdScale.animateTo(
                                        0.90f,
                                        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
                                    )
                                }
                                var midpointFired = false
                                val progressJob = scope.launch {
                                    holdProgress.animateTo(
                                        targetValue = 1f,
                                        animationSpec = tween(durationMillis = 1150, easing = LinearEasing)
                                    ) {
                                        if (!midpointFired && value >= 0.5f) {
                                            midpointFired = true
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                    if (holdProgress.value >= 0.99f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onStopConfirmed()
                                    }
                                }

                                waitForUpOrCancellation()
                                isHoldingStop = false
                                scaleJob.cancel()
                                progressJob.cancel()

                                scope.launch {
                                    holdScale.animateTo(
                                        1f,
                                        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
                                    )
                                }
                                if (holdProgress.value < 0.99f) {
                                    scope.launch {
                                        holdProgress.animateTo(
                                            0f,
                                            spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMedium)
                                        )
                                    }
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // Radial progress ring around hold button
                    Canvas(modifier = Modifier.fillMaxSize().padding(5.dp)) {
                        val strokePx = 2.8.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)

                        drawArc(
                            color = TerrainColors.HairlineBorder,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx)
                        )

                        if (holdProgress.value > 0.005f) {
                            drawArc(
                                color = TerrainColors.SafetyOrange.copy(alpha = 0.16f),
                                startAngle = -90f,
                                sweepAngle = holdProgress.value * 360f,
                                useCenter = true,
                                topLeft = Offset(inset, inset),
                                size = arcSize
                            )
                            drawArc(
                                color = TerrainColors.SafetyOrange,
                                startAngle = -90f,
                                sweepAngle = holdProgress.value * 360f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Inner icon morphing to hold percentage
                    if (holdProgress.value > 0.05f) {
                        Text(
                            text = "${(holdProgress.value * 100f).roundToInt()}%",
                            style = TerrainType.TelemetrySmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TerrainColors.SafetyOrange
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(TerrainColors.SafetyOrange)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "HOLD",
                                style = TerrainType.TacticalMicro.copy(fontSize = 7.5.sp, letterSpacing = 0.8.sp),
                                color = TerrainColors.MutedSage
                            )
                        }
                    }
                }
            }
        }
    }
}

// =================================================================================================
// TAB 3: P2P OFFLINE RADAR (NO-SIGNAL GROUP FINDER)
// =================================================================================================

@Composable
fun OfflineRadarScreen(
    peers: List<RadarPeer>,
    selectedPeerId: String?,
    userAltitudeMdpl: Int,
    isLiveHikeMode: Boolean,
    pingEventNonce: Int,
    onToggleLiveHike: () -> Unit,
    onSelectPeer: (String) -> Unit,
    onPingPeer: (String) -> Unit
) {
    val selectedPeer = peers.firstOrNull { it.id == selectedPeerId } ?: peers.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(TerrainColors.ElectricPine)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MESH RADAR",
                        style = TerrainType.SectionTitle.copy(letterSpacing = 2.2.sp),
                        color = TerrainColors.OffWhite
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "NO CELL SIGNAL · BLE 5.3 + WI-FI DIRECT",
                    style = TerrainType.TacticalMicro,
                    color = TerrainColors.ElectricPine
                )
            }

            LiveHikeModePill(
                enabled = isLiveHikeMode,
                onToggle = onToggleLiveHike
            )
        }

        // Radar Status Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .tacticalGlass(cornerRadius = 16.dp, alpha = 0.90f)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${peers.size} SQUAD BEACONS IN RANGE",
                style = TerrainType.TacticalMicro,
                color = TerrainColors.OffWhite
            )
            Text(
                text = "MAX 500M · 2.4GHZ P2P",
                style = TerrainType.TelemetrySmall,
                color = TerrainColors.MutedSage
            )
        }

        // Concentric Sonar Radar Canvas with Interactive Spring-Animated Blips
        OfflineRadarCanvas(
            peers = peers,
            selectedPeerId = selectedPeer?.id,
            pingEventNonce = pingEventNonce,
            onPeerClick = onSelectPeer,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.03f)
        )

        // Quick Peer Roster Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            peers.forEach { peer ->
                val isSelected = peer.id == selectedPeer?.id
                val border by animateColorAsState(
                    targetValue = if (isSelected) TerrainColors.ElectricPine else TerrainColors.HairlineBorder,
                    animationSpec = tween(220),
                    label = "PeerChipBorder"
                )
                val bg by animateColorAsState(
                    targetValue = if (isSelected) TerrainColors.ElectricPine.copy(alpha = 0.14f) else TerrainColors.SlateSurface,
                    animationSpec = tween(220),
                    label = "PeerChipBg"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(bg)
                        .border(1.dp, border, RoundedCornerShape(16.dp))
                        .clickable { onSelectPeer(peer.id) }
                        .padding(horizontal = 10.dp, vertical = 9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) TerrainColors.ElectricPine else TerrainColors.SafetyOrange)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = peer.name,
                            style = TerrainType.CardTitle.copy(fontSize = 13.sp),
                            color = TerrainColors.OffWhite,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${peer.distanceMeters}m ${cardinalFromDegrees(peer.bearingDegrees)}",
                        style = TerrainType.TelemetrySmall,
                        color = if (isSelected) TerrainColors.ElectricPine else TerrainColors.MutedSage
                    )
                }
            }
        }

        // Spring-Expanded Peer Detail Card
        AnimatedVisibility(
            visible = selectedPeer != null,
            enter = fadeIn(tween(240)) + expandVertically(
                animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)
            ),
            exit = fadeOut(tween(180)) + shrinkVertically()
        ) {
            selectedPeer?.let { peer ->
                AnimatedContent(
                    targetState = peer,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically { it / 6 }) togetherWith
                            (fadeOut(tween(150)) + slideOutVertically { -it / 6 })
                    },
                    label = "PeerDetailTransition"
                ) { activePeer ->
                    PeerDetailCard(
                        peer = activePeer,
                        userAltitudeMdpl = userAltitudeMdpl,
                        onPingClick = { onPingPeer(activePeer.id) }
                    )
                }
            }
        }
    }
}

/**
 * Custom Canvas concentric sonar radar animation using rememberInfiniteTransition:
 * Expanding pulse rings + rotating sweep gradient + 3 spring-animated clickable peer blips.
 */
@Composable
fun OfflineRadarCanvas(
    peers: List<RadarPeer>,
    selectedPeerId: String?,
    pingEventNonce: Int,
    onPeerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val infiniteTransition = rememberInfiniteTransition(label = "OfflineSonarRadar")

    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RadarSweepAngle"
    )
    val sonarWave by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SonarWave"
    )

    // One-shot outward ping burst when user pings a peer
    val pingBurst = remember { Animatable(1f) }
    LaunchedEffect(pingEventNonce) {
        if (pingEventNonce > 0) {
            pingBurst.snapTo(0f)
            pingBurst.animateTo(1f, tween(durationMillis = 950, easing = FastOutSlowInEasing))
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .tacticalGlass(cornerRadius = 24.dp, alpha = 0.90f)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        val density = LocalDensity.current
        val boxW = with(density) { maxWidth.toPx() }
        val boxH = with(density) { maxHeight.toPx() }
        val radarRadiusPx = (minOf(boxW, boxH) * 0.44f).coerceAtLeast(40f)
        val centerPx = Offset(boxW * 0.5f, boxH * 0.5f)
        val maxRangeMeters = 480f

        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = center
            val r = minOf(size.width, size.height) * 0.44f

            // Deep obsidian radar dish fill
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        TerrainColors.ElectricPine.copy(alpha = 0.08f),
                        TerrainColors.Obsidian.copy(alpha = 0.96f)
                    ),
                    center = c,
                    radius = r
                ),
                radius = r,
                center = c
            )

            // Rotating phosphor radar sweep gradient
            rotate(degrees = sweepAngle - 90f, pivot = c) {
                drawCircle(
                    brush = Brush.sweepGradient(
                        0.00f to Color.Transparent,
                        0.72f to Color.Transparent,
                        0.92f to TerrainColors.ElectricPine.copy(alpha = 0.14f),
                        1.00f to TerrainColors.ElectricPine.copy(alpha = 0.36f),
                        center = c
                    ),
                    radius = r,
                    center = c
                )
                // Leading radar beam line
                drawLine(
                    color = TerrainColors.ElectricPine.copy(alpha = 0.9f),
                    start = c,
                    end = Offset(c.x + r, c.y),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 3 Staggered Expanding Concentric Sonar Pulse Rings
            listOf(sonarWave, (sonarWave + 0.33f) % 1f, (sonarWave + 0.66f) % 1f).forEach { wave ->
                val ringRadius = r * wave
                val alpha = ((1f - wave) * 0.52f).coerceIn(0f, 1f)
                drawCircle(
                    color = TerrainColors.ElectricPine.copy(alpha = alpha),
                    radius = ringRadius,
                    center = c,
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }

            // Active Ping Burst Wave (Safety Orange)
            if (pingBurst.value < 0.99f) {
                val burstR = r * pingBurst.value
                drawCircle(
                    color = TerrainColors.SafetyOrange.copy(alpha = (1f - pingBurst.value) * 0.85f),
                    radius = burstR,
                    center = c,
                    style = Stroke(width = 2.4.dp.toPx())
                )
            }

            // Static Range Rings & Tactical Crosshair Axes
            listOf(0.33f, 0.66f, 1.0f).forEach { frac ->
                drawCircle(
                    color = TerrainColors.HairlineBorder.copy(alpha = if (frac == 1f) 0.95f else 0.65f),
                    radius = r * frac,
                    center = c,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            drawLine(
                color = TerrainColors.HairlineBorder.copy(alpha = 0.5f),
                start = Offset(c.x - r, c.y),
                end = Offset(c.x + r, c.y),
                strokeWidth = 1f
            )
            drawLine(
                color = TerrainColors.HairlineBorder.copy(alpha = 0.5f),
                start = Offset(c.x, c.y - r),
                end = Offset(c.x, c.y + r),
                strokeWidth = 1f
            )

            // Perimeter 36-tick compass bezel
            for (deg in 0 until 360 step 10) {
                val rad = Math.toRadians(deg.toDouble())
                val isCardinal = deg % 90 == 0
                val inner = r - if (isCardinal) 8.dp.toPx() else 4.dp.toPx()
                drawLine(
                    color = if (isCardinal) TerrainColors.ElectricPine.copy(alpha = 0.8f) else TerrainColors.HairlineBorder,
                    start = Offset(c.x + cos(rad).toFloat() * inner, c.y + sin(rad).toFloat() * inner),
                    end = Offset(c.x + cos(rad).toFloat() * r, c.y + sin(rad).toFloat() * r),
                    strokeWidth = if (isCardinal) 1.5.dp.toPx() else 1f
                )
            }

            // Cardinal Compass Labels (N / E / S / W) & Range Scale
            val compassStyle = TerrainType.TelemetrySmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TerrainColors.MutedSage
            )
            drawCompassLabel(textMeasurer, "N", Offset(c.x, c.y - r - 11.dp.toPx()), compassStyle.copy(color = TerrainColors.SafetyOrange))
            drawCompassLabel(textMeasurer, "S", Offset(c.x, c.y + r + 11.dp.toPx()), compassStyle)
            drawCompassLabel(textMeasurer, "E", Offset(c.x + r + 11.dp.toPx(), c.y), compassStyle)
            drawCompassLabel(textMeasurer, "W", Offset(c.x - r - 11.dp.toPx(), c.y), compassStyle)

            drawText(
                textMeasurer = textMeasurer,
                text = "160m",
                topLeft = Offset(c.x + 4.dp.toPx(), c.y - r * 0.33f + 2.dp.toPx()),
                style = TerrainType.TelemetrySmall.copy(fontSize = 8.5.sp, color = TerrainColors.MutedSage.copy(alpha = 0.65f))
            )
            drawText(
                textMeasurer = textMeasurer,
                text = "320m",
                topLeft = Offset(c.x + 4.dp.toPx(), c.y - r * 0.66f + 2.dp.toPx()),
                style = TerrainType.TelemetrySmall.copy(fontSize = 8.5.sp, color = TerrainColors.MutedSage.copy(alpha = 0.65f))
            )

            // Center User Beacon
            drawCircle(color = TerrainColors.ElectricPine.copy(alpha = 0.28f), radius = 10.dp.toPx(), center = c)
            drawCircle(color = TerrainColors.OffWhite, radius = 4.5.dp.toPx(), center = c)
            drawCircle(color = TerrainColors.ElectricPine, radius = 2.6.dp.toPx(), center = c)
        }

        // Interactive Spring-Animated Group Member Blips positioned via polar geometry
        peers.forEach { peer ->
            val isSelected = peer.id == selectedPeerId
            val normDist = (peer.distanceMeters / maxRangeMeters).coerceIn(0.22f, 0.78f)
            val animDist by animateFloatAsState(
                targetValue = normDist,
                animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow),
                label = "PeerDist_${peer.id}"
            )
            val animBearing by animateFloatAsState(
                targetValue = peer.bearingDegrees,
                animationSpec = spring(Spring.DampingRatioNoBouncy, Spring.StiffnessLow),
                label = "PeerBearing_${peer.id}"
            )

            // Radar sweep angular proximity flare
            val angularDiff = ((sweepAngle - animBearing + 360f) % 360f)
            val sweepHighlight = if (angularDiff < 48f) 1f - (angularDiff / 48f) else 0f

            val rad = Math.toRadians((animBearing - 90f).toDouble())
            val px = centerPx.x + cos(rad).toFloat() * (radarRadiusPx * animDist)
            val py = centerPx.y + sin(rad).toFloat() * (radarRadiusPx * animDist)

            val blipScale by animateFloatAsState(
                targetValue = if (isSelected) 1.18f else 1f + sweepHighlight * 0.14f,
                animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                label = "BlipScale_${peer.id}"
            )

            val blipColor = if (isSelected) TerrainColors.SafetyOrange else TerrainColors.ElectricPine

            // Position beacon dot center directly on (px, py)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            x = (px - with(density) { 46.dp.toPx() }).roundToInt(),
                            y = (py - with(density) { 15.dp.toPx() }).roundToInt()
                        )
                    }
                    .width(92.dp)
                    .graphicsLayer {
                        scaleX = blipScale
                        scaleY = blipScale
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onPeerClick(peer.id) },
                contentAlignment = Alignment.TopCenter
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Glowing Beacon Dot
                    Box(
                        modifier = Modifier.size(30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size((22 + sweepHighlight * 8).dp)
                                .clip(CircleShape)
                                .background(blipColor.copy(alpha = 0.22f + sweepHighlight * 0.28f))
                        )
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(TerrainColors.Obsidian)
                                .border(2.dp, blipColor, CircleShape)
                        )
                    }

                    // Compact Tactical Blip Label
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(TerrainColors.SlateSurface.copy(alpha = 0.92f))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) TerrainColors.SafetyOrange else TerrainColors.HairlineBorder,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${peer.name} · ${peer.distanceMeters}m ${cardinalFromDegrees(peer.bearingDegrees)}",
                            style = TerrainType.TelemetrySmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold),
                            color = TerrainColors.OffWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawCompassLabel(
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    centerPoint: Offset,
    style: TextStyle
) {
    val result = textMeasurer.measure(text = text, style = style)
    drawText(
        textLayoutResult = result,
        topLeft = Offset(
            x = centerPoint.x - result.size.width * 0.5f,
            y = centerPoint.y - result.size.height * 0.5f
        )
    )
}

@Composable
private fun PeerDetailCard(
    peer: RadarPeer,
    userAltitudeMdpl: Int,
    onPingClick: () -> Unit
) {
    val elevDelta = peer.altitudeMdpl - userAltitudeMdpl
    val deltaPrefix = if (elevDelta >= 0) "+" else ""
    val signalBars = when {
        peer.signalDbm >= -65 -> 4
        peer.signalDbm >= -74 -> 3
        peer.signalDbm >= -84 -> 2
        else -> 1
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .tacticalGlass(
                cornerRadius = 22.dp,
                borderColor = TerrainColors.ElectricPine.copy(alpha = 0.45f),
                alpha = 0.94f
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = peer.name,
                        style = TerrainType.SectionTitle.copy(fontSize = 18.sp),
                        color = TerrainColors.OffWhite
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(TerrainColors.ElectricPine.copy(alpha = 0.14f))
                            .border(1.dp, TerrainColors.ElectricPine.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = peer.callsign,
                            style = TerrainType.TelemetrySmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                            color = TerrainColors.ElectricPine
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${peer.role} · ${peer.protocol}",
                    style = TerrainType.TacticalMicro.copy(fontSize = 9.5.sp),
                    color = TerrainColors.MutedSage
                )
            }

            // Interactive Ping Beacon Button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(TerrainColors.SafetyOrange.copy(alpha = 0.16f))
                    .border(1.dp, TerrainColors.SafetyOrange.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    .clickable(onClick = onPingClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "PING BEACON",
                    style = TerrainType.TacticalMicro.copy(fontSize = 9.5.sp),
                    color = TerrainColors.SafetyOrange
                )
            }
        }

        // Telemetry Stats Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(TerrainColors.Obsidian.copy(alpha = 0.55f))
                .border(1.dp, TerrainColors.HairlineBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("RANGE", style = TerrainType.TacticalMicro.copy(fontSize = 8.5.sp), color = TerrainColors.MutedSage)
                Spacer(modifier = Modifier.height(2.dp))
                RollingTelemetryNumber(
                    text = "${peer.distanceMeters}m ${cardinalFromDegrees(peer.bearingDegrees)}",
                    style = TerrainType.TelemetryMedium,
                    color = TerrainColors.SafetyOrange
                )
            }
            Column {
                Text("ALTITUDE", style = TerrainType.TacticalMicro.copy(fontSize = 8.5.sp), color = TerrainColors.MutedSage)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${formatMdpl(peer.altitudeMdpl)}m ($deltaPrefix${elevDelta}m)",
                    style = TerrainType.TelemetryMedium.copy(fontSize = 12.5.sp),
                    color = TerrainColors.ElectricPine
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("LINK · BAT", style = TerrainType.TacticalMicro.copy(fontSize = 8.5.sp), color = TerrainColors.MutedSage)
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    for (bar in 1..4) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height((5 + bar * 3).dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(
                                    if (bar <= signalBars) TerrainColors.ElectricPine
                                    else TerrainColors.HairlineBorder
                                )
                        )
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "${peer.batteryPercent}%",
                        style = TerrainType.TelemetrySmall,
                        color = TerrainColors.OffWhite
                    )
                }
            }
        }

        // Field Status Note & Ping Timer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "\"${peer.statusNote}\"",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = TerrainColors.OffWhite.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f).padding(end = 10.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (peer.lastPingSeconds == 0) "PINGED NOW" else "${peer.lastPingSeconds}s AGO · ${peer.signalDbm}dBm",
                style = TerrainType.TelemetrySmall.copy(fontSize = 9.5.sp),
                color = if (peer.lastPingSeconds == 0) TerrainColors.SafetyOrange else TerrainColors.MutedSage
            )
        }
    }
}

// =================================================================================================
// ANDROID STUDIO PREVIEWS
// =================================================================================================

@Preview(showBackground = true, backgroundColor = 0xFF090B0A, widthDp = 412, heightDp = 915)
@Composable
private fun TerrainAppPreview() {
    TerrainTheme {
        TerrainApp()
    }
}
