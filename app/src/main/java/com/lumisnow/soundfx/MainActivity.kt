package com.lumisnow.soundfx

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        FxStore.init(this)
        if (FxStore.state.value.on) ContextCompat.startForegroundService(this, Intent(this, FxService::class.java))
        if (savedInstanceState == null) Toast.makeText(this, "From LumiSnow with love ❄️🌸", Toast.LENGTH_SHORT).show()
        setContent { FxTheme { SoundFxScreen() } }
    }
}

/** Theo chế độ sáng/tối của hệ thống; Android 12+ dùng Material You, máy cũ dùng bảng màu xanh bên dưới. */
@Composable
fun FxTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val scheme = when {
        Build.VERSION.SDK_INT >= 31 -> if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        dark -> darkColorScheme(
            primary = Color(0xFF8CCBFF), onPrimary = Color(0xFF003350),
            secondaryContainer = Color(0xFF2C3F58), onSecondaryContainer = Color(0xFFD3E4FF),
            tertiary = Color(0xFFFFB4AB),
            background = Color(0xFF0E1521), surface = Color(0xFF0E1521),
            surfaceContainer = Color(0xFF1A2434), surfaceContainerHighest = Color(0xFF2B3649),
        )
        else -> lightColorScheme(
            primary = Color(0xFF30587C), onPrimary = Color.White,
            secondaryContainer = Color(0xFFC9D8E8), onSecondaryContainer = Color(0xFF0F2438),
            tertiary = Color(0xFFB3261E),
            background = Color(0xFFF7F9FC), surface = Color(0xFFF7F9FC),
            surfaceContainer = Color(0xFFE5EFF6), surfaceContainerHighest = Color(0xFFCFDDEA),
        )
    }
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
fun SoundFxScreen() {
    val ctx = LocalContext.current
    val s by FxStore.state.collectAsState()
    val cs = MaterialTheme.colorScheme
    val notif = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    fun power(on: Boolean) {
        FxStore.set { it.copy(on = on) }
        val i = Intent(ctx, FxService::class.java)
        if (on) {
            if (Build.VERSION.SDK_INT >= 33) notif.launch(Manifest.permission.POST_NOTIFICATIONS)
            ContextCompat.startForegroundService(ctx, i)
        } else ctx.stopService(i)
    }

    Scaffold(containerColor = cs.background) { pad ->
        Column(
            Modifier
                .padding(pad)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "SoundFX",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )

            Panel { Hero(s.on) { power(it) } }

            // Thẻ tăng âm lượng (Volume Boost)
            Panel {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).background(cs.secondaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Bolt, null, Modifier.size(22.dp), tint = cs.onSecondaryContainer)
                    }
                    Text(
                        "Tăng âm lượng",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 12.dp).weight(1f),
                    )
                    Surface(shape = CircleShape, color = cs.secondaryContainer) {
                        Text(
                            "+${(s.boost * 20).roundToInt()} dB",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
                BoostSlider(s.boost) { v -> FxStore.set { it.copy(boost = v) } }
            }

            // Thẻ tăng âm trầm (Bass Boost)
            Panel {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(40.dp).background(cs.secondaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Tune, null, Modifier.size(22.dp), tint = cs.onSecondaryContainer)
                    }
                    Text(
                        "Tăng âm trầm (Bass Boost)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 12.dp).weight(1f),
                    )
                    Surface(shape = CircleShape, color = cs.secondaryContainer) {
                        Text(
                            "${(s.bassBoost * 100).roundToInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }
                BassSlider(s.bassBoost) { v -> FxStore.set { it.copy(bassBoost = v) } }
            }

            // Thẻ chế độ âm nhạc Preset (Equalizer)
            Panel {
                PresetSection(s.preset) { p ->
                    FxStore.set { it.copy(preset = p, bassBoost = p.defaultBass) }
                }
            }

            Text(
                "Chưa nghe thay đổi? Bật hiệu ứng âm thanh/Equalizer trong app nhạc, một số máy chặn hiệu ứng toàn hệ thống. " +
                    "Tăng quá cao có thể rè và hại loa.",
                style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }
    }
}

/** Section chọn Preset nhạc + bộ đếm Equalizer 5 dải. */
@Composable
fun PresetSection(selected: FxPreset, onSelect: (FxPreset) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).background(cs.secondaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.GraphicEq, null, Modifier.size(22.dp), tint = cs.onSecondaryContainer)
            }
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Text("Chế độ âm nhạc (Equalizer)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(selected.subtitle, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }
        }

        // Cuộn ngang danh sách Preset
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
        ) {
            items(FxPreset.entries.toTypedArray()) { p ->
                val isSelected = p == selected
                val bgColor = if (isSelected) cs.primaryContainer else cs.surfaceContainerHighest
                val textColor = if (isSelected) cs.onPrimaryContainer else cs.onSurface
                val borderColor = if (isSelected) cs.primary else Color.Transparent

                Surface(
                    onClick = { onSelect(p) },
                    shape = RoundedCornerShape(16.dp),
                    color = bgColor,
                    border = BorderStroke(1.5.dp, borderColor),
                    shadowElevation = if (isSelected) 4.dp else 0.dp,
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(p.emoji, fontSize = 16.sp)
                        Text(p.title, style = MaterialTheme.typography.labelLarge, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = textColor)
                    }
                }
            }
        }

        // Biểu đồ Equalizer 5 dải tần
        EqualizerVisualizer(selected)
    }
}

/** Biểu đồ hình cột hiển thị dải tần EQ của Preset đang chọn. */
@Composable
fun EqualizerVisualizer(preset: FxPreset) {
    val cs = MaterialTheme.colorScheme
    val bandLabels = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")
    val gains = preset.gains

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(cs.surfaceContainerHighest.copy(alpha = 0.5f))
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        bandLabels.forEachIndexed { idx, label ->
            val gain = gains.getOrElse(idx) { 0f }
            val targetHeightRatio = ((gain + 1f) / 2f).coerceIn(0.15f, 1f)
            val animatedHeight by animateFloatAsState(
                targetValue = targetHeightRatio,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                label = "bar_$idx",
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val dbText = when {
                    gain > 0f -> "+${(gain * 12).roundToInt()}"
                    gain < 0f -> "${(gain * 12).roundToInt()}"
                    else -> "0"
                }
                Text(
                    dbText,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (gain != 0f) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.6f),
                )

                Box(
                    Modifier
                        .width(20.dp)
                        .height(64.dp)
                        .clip(CircleShape)
                        .background(cs.surfaceContainerHighest),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(animatedHeight)
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        if (gain > 0.4f) cs.tertiary else cs.primary,
                                        cs.primary.copy(alpha = 0.7f),
                                    ),
                                ),
                            ),
                    )
                }

                Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp, color = cs.onSurfaceVariant)
            }
        }
    }
}

/** Thanh trượt âm lượng (Volume Boost) với dải màu chuyển động & hiệu ứng phát sáng. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoostSlider(value: Float, onChange: (Float) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val safeColor = cs.primary
    val warnColor = cs.tertiary
    val maxDangerColor = Color(0xFFFF3D00)

    val currentThumbColor by animateColorAsState(
        targetValue = when {
            value <= 0.4f -> lerp(safeColor, cs.secondaryContainer, value / 0.4f)
            value <= 0.75f -> lerp(safeColor, warnColor, (value - 0.4f) / 0.35f)
            else -> lerp(warnColor, maxDangerColor, (value - 0.75f) / 0.25f)
        },
        animationSpec = tween(150),
        label = "thumbColor",
    )

    Slider(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        thumb = {
            val glowAlpha = (0.2f + value * 0.45f).coerceIn(0.2f, 0.65f)
            Box(
                Modifier.size(34.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Vòng sáng hào quang bên ngoài
                Box(
                    Modifier
                        .size(34.dp)
                        .background(currentThumbColor.copy(alpha = glowAlpha), CircleShape),
                )
                // Vòng tròn chính của thumb
                Box(
                    Modifier
                        .size(20.dp)
                        .background(currentThumbColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    // Chấm sáng trung tâm
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(Color.White.copy(alpha = 0.9f), CircleShape),
                    )
                }
            }
        },
        track = { st ->
            val fillRatio = st.value.coerceIn(0f, 1f)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(cs.surfaceContainerHighest),
            ) {
                if (fillRatio > 0f) {
                    val gradientColors = listOf(
                        safeColor,
                        lerp(safeColor, warnColor, (fillRatio * 1.3f).coerceAtMost(1f)),
                        lerp(warnColor, maxDangerColor, ((fillRatio - 0.3f) / 0.7f).coerceIn(0f, 1f)),
                    )
                    Box(
                        Modifier
                            .fillMaxWidth(fillRatio)
                            .fillMaxHeight()
                            .background(Brush.horizontalGradient(gradientColors)),
                    ) {
                        // Vạch sáng thủy tinh/neon mỏng phía trên rãnh
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.35f),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                        )
                    }
                }
            }
        },
    )
}

/** Thanh trượt Bass Boost: hiệu ứng tím/xanh âm trầm rực rỡ. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BassSlider(value: Float, onChange: (Float) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val bassColor = Color(0xFFAB47BC)

    val currentThumbColor by animateColorAsState(
        targetValue = lerp(cs.primary, bassColor, value),
        animationSpec = tween(150),
        label = "bassThumbColor",
    )

    Slider(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        thumb = {
            val glowAlpha = (0.2f + value * 0.45f).coerceIn(0.2f, 0.65f)
            Box(
                Modifier.size(34.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(34.dp)
                        .background(currentThumbColor.copy(alpha = glowAlpha), CircleShape),
                )
                Box(
                    Modifier
                        .size(20.dp)
                        .background(currentThumbColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(Color.White.copy(alpha = 0.9f), CircleShape),
                    )
                }
            }
        },
        track = { st ->
            val fillRatio = st.value.coerceIn(0f, 1f)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(CircleShape)
                    .background(cs.surfaceContainerHighest),
            ) {
                if (fillRatio > 0f) {
                    Box(
                        Modifier
                            .fillMaxWidth(fillRatio)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(cs.primary, bassColor, Color(0xFFE91E63)),
                                ),
                            ),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.35f),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                        )
                    }
                }
            }
        },
    )
}

/** Nút nguồn Hero chuẩn Material 3 với hiệu ứng nhịp thở êm dịu, đơn giản & tinh tế. */
@Composable
fun Hero(on: Boolean, onToggle: (Boolean) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val glow by animateFloatAsState(if (on) 1f else 0f, tween(700), label = "glow")

    // Nhịp thở êm dịu chuẩn Material
    val pulse1 by rememberInfiniteTransition(label = "pulse1").animateFloat(
        0.88f, 1.05f, infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "p1",
    )
    val pulse2 by rememberInfiniteTransition(label = "pulse2").animateFloat(
        0.94f, 1.15f, infiniteRepeatable(tween(3000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "p2",
    )

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(112.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                if (glow > 0.01f) {
                    val r1 = (size.minDimension / 2) * pulse1
                    val r2 = (size.minDimension / 2) * pulse2

                    // Hào quang tỏa nhẹ chuẩn màu Material 3 Primary & Tertiary
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                cs.tertiary.copy(alpha = 0.20f * glow),
                                cs.primary.copy(alpha = 0.08f * glow),
                                Color.Transparent,
                            ),
                        ),
                        radius = r2,
                    )

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                cs.primary.copy(alpha = 0.45f * glow),
                                cs.tertiary.copy(alpha = 0.18f * glow),
                                Color.Transparent,
                            ),
                        ),
                        radius = r1,
                    )
                }
            }

            // Nút bấm nguồn Material 3 Tonal Surface
            Surface(
                onClick = { onToggle(!on) },
                shape = CircleShape,
                shadowElevation = if (on) 6.dp else 2.dp,
                color = if (on) cs.primary else cs.surfaceContainerHighest,
                modifier = Modifier.size(72.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.PowerSettingsNew,
                        contentDescription = "Bật/tắt",
                        modifier = Modifier.size(34.dp),
                        tint = if (on) cs.onPrimary else cs.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.width(14.dp))

        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = CircleShape,
                    color = if (on) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier.size(8.dp),
                ) {}
                Text(
                    if (on) "ĐANG BẬT" else "ĐÃ TẮT",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    color = if (on) cs.primary else cs.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                if (on) "Hiệu ứng âm thanh đang hoạt động" else "Nhấn vào nút để kích hoạt SoundFX",
                style = MaterialTheme.typography.bodySmall,
                color = cs.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun Panel(content: @Composable ColumnScope.() -> Unit) = Card(
    Modifier.fillMaxWidth(), RoundedCornerShape(28.dp),
    CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
) { Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), content = content) }
