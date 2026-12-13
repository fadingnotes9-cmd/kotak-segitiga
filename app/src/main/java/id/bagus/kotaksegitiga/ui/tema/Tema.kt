package id.bagus.kotaksegitiga.ui.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Warna khas channel: neon cyan-magenta di atas latar gelap.
val CyanNeon = Color(0xFF22D3EE)
val MagentaNeon = Color(0xFFF0ABFC)
val LatarGelap = Color(0xFF0B0F1A)
val PermukaanGelap = Color(0xFF141B2D)
val PermukaanRedupGelap = Color(0xFF1C2740)

private val SkemaGelap = darkColorScheme(
    primary = CyanNeon,
    secondary = MagentaNeon,
    background = LatarGelap,
    surface = PermukaanGelap,
    surfaceVariant = PermukaanRedupGelap,
    onPrimary = Color(0xFF06222B),
    onBackground = Color(0xFFE6ECF5),
    onSurface = Color(0xFFE6ECF5),
    onSurfaceVariant = Color(0xFF9FB0C9)
)

private val SkemaTerang = lightColorScheme(
    primary = Color(0xFF0891B2),
    secondary = Color(0xFFC026D3),
    background = Color(0xFFF4F7FC),
    surface = Color.White,
    surfaceVariant = Color(0xFFE4EBF5),
    onBackground = Color(0xFF101827),
    onSurface = Color(0xFF101827),
    onSurfaceVariant = Color(0xFF54657E)
)

// Sistem ukuran profesional: spasi kelipatan 4, tepi layar 16,
// jarak grup 8-12, jarak bagian 24. Teks 12/13/15/17/22.
object Spasi {
    val tepiLayar = 16.dp
    val grupKecil = 8.dp
    val grup = 12.dp
    val bagian = 24.dp
    val dalamKartu = 16.dp
}

private val Tipografi = Typography(
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp),
    bodyMedium = TextStyle(fontSize = 13.sp),
    labelSmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
)

private val Bentuk = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun TemaKotakSegitiga(
    gelap: Boolean = isSystemInDarkTheme(),
    isi: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (gelap) SkemaGelap else SkemaTerang,
        typography = Tipografi,
        shapes = Bentuk,
        content = isi
    )
}
