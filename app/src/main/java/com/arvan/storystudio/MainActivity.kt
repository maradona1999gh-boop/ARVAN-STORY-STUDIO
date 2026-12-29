package com.arvan.storystudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ArvanStoryStudioTheme {
                StoryStudioHome()
            }
        }
    }
}

@Composable
private fun ArvanStoryStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFB7A0FF),
            secondary = Color(0xFF55D8F2),
            background = Color(0xFF080B1B),
            surface = Color(0xFF151A35)
        ),
        content = content
    )
}

@Composable
private fun StoryStudioHome() {
    val background = Brush.verticalGradient(
        listOf(Color(0xFF17143B), Color(0xFF090D20), Color(0xFF080B17))
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF080B17)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(background)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(Modifier.height(20.dp))
            Text(
                text = "ARVAN",
                color = Color(0xFFB9A5FF),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 5.sp
            )
            Text(
                text = "STORY STUDIO",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "استودیو طراحی استوری",
                color = Color(0xFFD8D5EA),
                fontSize = 18.sp
            )
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF34266F), Color(0xFF173B65), Color(0xFF171B3B))
                        ),
                        RoundedCornerShape(28.dp)
                    )
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("خلق کن. طراحی کن. منتشر کن.", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text("محیط طراحی آفلاین شما", color = Color(0xFFD5D2F2), fontSize = 14.sp)
                }
            }
            Text(
                text = "نسخه پایه در حال ساخت است",
                color = Color(0xFF8F8BAE),
                fontSize = 13.sp
            )
        }
    }
}
