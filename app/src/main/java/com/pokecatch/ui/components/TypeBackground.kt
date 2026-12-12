package com.pokecatch.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.ui.graphics.Color

/**
 * Draws a type-flavoured background scene: a sky gradient in the top 65 %
 * and a ground band in the lower 35 %, both derived from the type colour palette.
 * No network calls, no assets — purely procedural.
 */
@Composable
fun TypeBackground(type: String, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit = {}) {
    val (sky1, sky2, ground1, ground2) = sceneColours(type)
    Box(modifier) {
        Canvas(Modifier.fillMaxSize()) {
            val groundY = size.height * 0.60f
            drawRect(
                brush = Brush.verticalGradient(listOf(sky1, sky2), 0f, groundY),
                size = Size(size.width, groundY),
            )
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(sky2.copy(alpha = 0f), ground1.copy(alpha = 0.6f)),
                    startY = groundY - size.height * 0.08f,
                    endY   = groundY + size.height * 0.04f,
                ),
                topLeft = Offset(0f, groundY - size.height * 0.08f),
                size = Size(size.width, size.height * 0.12f),
            )
            drawRect(
                brush = Brush.verticalGradient(listOf(ground1, ground2), groundY, size.height),
                topLeft = Offset(0f, groundY),
                size = Size(size.width, size.height - groundY),
            )
        }
        content()
    }
}

private data class SceneColours(val sky1: Color, val sky2: Color, val ground1: Color, val ground2: Color)

private fun sceneColours(type: String): SceneColours = when (type.lowercase()) {
    "fire"     -> SceneColours(Color(0xFFFF6B35), Color(0xFFFFB347), Color(0xFF8B2500), Color(0xFF4A1200))
    "water"    -> SceneColours(Color(0xFF4A90D9), Color(0xFF87CEEB), Color(0xFF1565C0), Color(0xFF0D3B6E))
    "grass"    -> SceneColours(Color(0xFF87CEEB), Color(0xFFB0E0A8), Color(0xFF2E7D32), Color(0xFF1B5E20))
    "electric" -> SceneColours(Color(0xFF1A1A2E), Color(0xFF6B6B00), Color(0xFF1A1200), Color(0xFF0D0A00))
    "ice"      -> SceneColours(Color(0xFFB3E5FC), Color(0xFFE1F5FE), Color(0xFF90CAF9), Color(0xFFBBDEFB))
    "fighting" -> SceneColours(Color(0xFF8B1A1A), Color(0xFFD44000), Color(0xFF5D2E00), Color(0xFF3E1A00))
    "poison"   -> SceneColours(Color(0xFF4A0080), Color(0xFF7B1FA2), Color(0xFF2D0040), Color(0xFF1A0028))
    "ground"   -> SceneColours(Color(0xFFD4A057), Color(0xFFE8C98A), Color(0xFF8B6914), Color(0xFF5D430A))
    "flying"   -> SceneColours(Color(0xFF64B5F6), Color(0xFFE3F2FD), Color(0xFF90A4AE), Color(0xFF607D8B))
    "psychic"  -> SceneColours(Color(0xFF880E4F), Color(0xFFE91E8C), Color(0xFF4A0030), Color(0xFF2D001C))
    "bug"      -> SceneColours(Color(0xFF558B2F), Color(0xFF8BC34A), Color(0xFF33691E), Color(0xFF1B5E20))
    "rock"     -> SceneColours(Color(0xFF757575), Color(0xFFBDBDBD), Color(0xFF424242), Color(0xFF212121))
    "ghost"    -> SceneColours(Color(0xFF0D0D1A), Color(0xFF311B92), Color(0xFF050514), Color(0xFF000008))
    "dragon"   -> SceneColours(Color(0xFF0D1B4A), Color(0xFF1A237E), Color(0xFF050D2D), Color(0xFF020810))
    "dark"     -> SceneColours(Color(0xFF1A1A1A), Color(0xFF37474F), Color(0xFF0A0A0A), Color(0xFF000000))
    "steel"    -> SceneColours(Color(0xFF78909C), Color(0xFFB0BEC5), Color(0xFF546E7A), Color(0xFF37474F))
    "fairy"    -> SceneColours(Color(0xFFF48FB1), Color(0xFFFFCDD2), Color(0xFFAD1457), Color(0xFF880E4F))
    "normal"   -> SceneColours(Color(0xFF87CEEB), Color(0xFFD4E8F5), Color(0xFF8D6E63), Color(0xFF5D4037))
    else       -> SceneColours(Color(0xFF87CEEB), Color(0xFFD4E8F5), Color(0xFF5D8A4E), Color(0xFF3A5E30))
}
