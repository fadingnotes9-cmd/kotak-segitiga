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

// Identitas Kotak Segitiga: neon cyan-magenta channel, di atas latar
// terang elegan (siang) / navy pekat (malam), pola ringan referensi.
val CyanNeon = Color(0xFF22D3EE)
val MagentaNeon = Color(0xFFF0ABFC)

enum class ModeTema(val label: String) {
    SISTEM("Sistem"), TERANG("Terang"), GELAP("Gelap")
}

private val SkemaTerang = lightColorScheme(
    primary = Color(0xFF0E7490),
    secondary = Color(0xFFC026D3),
    background = Color(0xFFF7F6F3),
    surface = Color.White,
    surfaceVariant = Color(0xFFECEAE4),
    onPrimary = Color.White,
    onBackground = Color(0xFF17191F),
    onSurface = Color(0xFF17191F),
    onSurfaceVariant = Color(0xFF6B7280),
    outline = Color(0xFFDDD9D0)
)

private val SkemaGelap = darkColorScheme(
    primary = CyanNeon,
    secondary = MagentaNeon,
    background = Color(0xFF0C1017),
    surface = Color(0xFF161C28),
    surfaceVariant = Color(0xFF202939),
    onPrimary = Color(0xFF06222B),
    onBackground = Color(0xFFE8EDF5),
    onSurface = Color(0xFFE8EDF5),
    onSurfaceVariant = Color(0xFF97A3B8),
    outline = Color(0xFF2A3448)
)

// Sistem ukuran profesional: spasi kelipatan 4, tepi layar 20,
// jarak grup 8-12, jarak bagian 24. Teks 12/13/15/17/22/28.
object Spasi {
    val tepiLayar = 20.dp
    val grupKecil = 8.dp
    val grup = 12.dp
    val bagian = 24.dp
    val dalamKartu = 16.dp
    val sentuhMin = 44.dp
}

private val Tipografi = Typography(
    headlineMedium = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp),
    bodyMedium = TextStyle(fontSize = 13.sp),
    labelSmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium)
)

private val Bentuk = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun TemaKotakSegitiga(
    mode: ModeTema = ModeTema.SISTEM,
    isi: @Composable () -> Unit
) {
    val gelap = when (mode) {
        ModeTema.SISTEM -> isSystemInDarkTheme()
        ModeTema.TERANG -> false
        ModeTema.GELAP -> true
    }
    MaterialTheme(
        colorScheme = if (gelap) SkemaGelap else SkemaTerang,
        typography = Tipografi,
        shapes = Bentuk,
        content = isi
    )
}
