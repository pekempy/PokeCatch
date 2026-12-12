package com.pokecatch.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pokecatch.ui.theme.TypeBug
import com.pokecatch.ui.theme.TypeDark
import com.pokecatch.ui.theme.TypeDragon
import com.pokecatch.ui.theme.TypeElectric
import com.pokecatch.ui.theme.TypeFairy
import com.pokecatch.ui.theme.TypeFighting
import com.pokecatch.ui.theme.TypeFire
import com.pokecatch.ui.theme.TypeFlying
import com.pokecatch.ui.theme.TypeGhost
import com.pokecatch.ui.theme.TypeGrass
import com.pokecatch.ui.theme.TypeGround
import com.pokecatch.ui.theme.TypeIce
import com.pokecatch.ui.theme.TypeNormal
import com.pokecatch.ui.theme.TypePoison
import com.pokecatch.ui.theme.TypePsychic
import com.pokecatch.ui.theme.TypeRock
import com.pokecatch.ui.theme.TypeSteel
import com.pokecatch.ui.theme.TypeUnknown
import com.pokecatch.ui.theme.TypeWater

fun typeColor(type: String): Color = when (type.lowercase()) {
    "normal" -> TypeNormal
    "fire" -> TypeFire
    "water" -> TypeWater
    "grass" -> TypeGrass
    "electric" -> TypeElectric
    "ice" -> TypeIce
    "fighting" -> TypeFighting
    "poison" -> TypePoison
    "ground" -> TypeGround
    "flying" -> TypeFlying
    "psychic" -> TypePsychic
    "bug" -> TypeBug
    "rock" -> TypeRock
    "ghost" -> TypeGhost
    "dragon" -> TypeDragon
    "dark" -> TypeDark
    "steel" -> TypeSteel
    "fairy" -> TypeFairy
    else -> TypeUnknown
}

@Composable
fun TypeBadge(
    typeName: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = typeColor(typeName),
        modifier = modifier,
    ) {
        Text(
            text = typeName.uppercase(),
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}
