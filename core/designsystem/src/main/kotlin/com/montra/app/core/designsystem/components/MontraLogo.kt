package com.montra.app.core.designsystem.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.montra.app.core.designsystem.R
import kotlinx.coroutines.launch

/**
 * Presentation variants for the centralized Montra brand mark.
 */
enum class MontraLogoVariant {
    /** Full square official Montra mark (leaf emblem + "Montra" wordmark + pale-mint wave). */
    Full,

    /** Compact layered leaf emblem extracted from the official mark for dense mobile toolbars. */
    CompactLeaf
}

/**
 * Reusable Montra brand logo backed by the single centralized official drawable assets.
 * Preserves the exact original aspect ratio, leaf emblem, forest-green wordmark, and colors.
 */
@Composable
fun MontraBrandLogo(
    modifier: Modifier = Modifier,
    variant: MontraLogoVariant = MontraLogoVariant.Full,
    cornerRadius: Dp = 20.dp,
    shadowElevation: Dp = 2.dp,
    fadeIn: Boolean = false,
    fadeDurationMillis: Int = 650,
    contentDescription: String = "Montra logo"
) {
    val alphaAnim = remember(fadeIn) { Animatable(if (fadeIn) 0f else 1f) }
    val scaleAnim = remember(fadeIn) { Animatable(if (fadeIn) 0.95f else 1f) }

    LaunchedEffect(fadeIn) {
        if (fadeIn) {
            val spec = tween<Float>(durationMillis = fadeDurationMillis, easing = FastOutSlowInEasing)
            launch { alphaAnim.animateTo(1f, animationSpec = spec) }
            launch { scaleAnim.animateTo(1f, animationSpec = spec) }
        }
    }

    val animModifier = modifier.graphicsLayer {
        alpha = alphaAnim.value
        scaleX = scaleAnim.value
        scaleY = scaleAnim.value
    }

    when (variant) {
        MontraLogoVariant.Full -> {
            val shape = RoundedCornerShape(cornerRadius)
            Surface(
                modifier = animModifier
                    .aspectRatio(1f)
                    .clip(shape),
                shape = shape,
                color = Color.White,
                shadowElevation = shadowElevation,
                border = BorderStroke(0.5.dp, Color(0xFFE1EEE4))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.montra_brand_logo),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        MontraLogoVariant.CompactLeaf -> {
            Image(
                painter = painterResource(id = R.drawable.montra_leaf_emblem),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = animModifier.aspectRatio(1f)
            )
        }
    }
}
