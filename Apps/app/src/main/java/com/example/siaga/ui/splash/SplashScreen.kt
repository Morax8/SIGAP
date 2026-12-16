package com.example.siaga.ui.splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.siaga.R
import com.example.siaga.ui.components.SiagaBackdrop
import com.example.siaga.ui.theme.SIAGATheme
import com.example.siaga.ui.theme.SiagaSpace
import com.example.siaga.ui.theme.SiagaTextPrimary
import com.example.siaga.ui.theme.SiagaTextSecondary

/**
 * Splash: tampil selama socket menyambung (maks. 2,5 detik, lihat
 * MainActivity). Warna latarnya sama dengan splash sistem Android 12+, jadi
 * perpindahannya tidak berkedip.
 */
@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    SiagaBackdrop(modifier = modifier, glowCenterY = 0.45f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = SiagaSpace.page),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.mic_badge),
                contentDescription = null,
                modifier = Modifier.size(144.dp),
            )
            Spacer(Modifier.height(SiagaSpace.l))
            Text(
                text = "S!GAP",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                color = SiagaTextPrimary,
                modifier = Modifier.semantics { contentDescription = "SIGAP" },
            )
            Spacer(Modifier.height(SiagaSpace.xs))
            Text(
                text = "Bantuan darurat, cukup dengan suara.",
                style = MaterialTheme.typography.bodyMedium,
                color = SiagaTextSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SplashScreenPreview() {
    SIAGATheme { SplashScreen() }
}
