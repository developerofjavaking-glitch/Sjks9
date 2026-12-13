package com.apexhighway.game.boom.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asComposeColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.apexhighway.game.boom.assets.GameAssetCache
import com.apexhighway.game.boom.data.PlayerProgress
import com.apexhighway.game.boom.model.BirdSkinSpec
import com.apexhighway.game.boom.model.GameCatalog
import com.apexhighway.game.boom.ui.components.ApexPanel
import com.apexhighway.game.boom.ui.components.AssetImage
import com.apexhighway.game.boom.ui.components.CoinPill
import com.apexhighway.game.boom.ui.components.RacingStripeBar
import com.apexhighway.game.boom.ui.components.chamferShape
import com.apexhighway.game.boom.ui.theme.ApexColors

@Composable
fun BirdNestScreen(
    progress: PlayerProgress,
    onSelectOrBuySkin: (BirdSkinSpec) -> Unit,
    onBack: () -> Unit
) {
    var inspectedSkinId by remember(progress.selectedSkinId) {
        mutableStateOf(progress.selectedSkinId)
    }
    val inspectedSkin = remember(inspectedSkinId) {
        GameCatalog.birdSkins.find { it.id == inspectedSkinId } ?: GameCatalog.birdSkins.first()
    }
    val inspectedFilter: ColorFilter? = remember(inspectedSkin) {
        if (inspectedSkin.id == "classic") null else {
            GameAssetCache.createPaintFilter(
                inspectedSkin.hueDeg,
                inspectedSkin.saturation,
                inspectedSkin.brightness,
                inspectedSkin.grayscale
            ).asComposeColorFilter()
        }
    }

    val hoverAnim = rememberInfiniteTransition(label = "nestBirdHover")
    val hoverY by hoverAnim.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(820),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hoverY"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB050914))
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "BIRD NEST",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                }

                CoinPill(amountText = progress.totalCoins.toString())
            }

            Spacer(Modifier.height(10.dp))

            // Inspected Bird Spotlight Showcase
            ApexPanel(
                modifier = Modifier.fillMaxWidth(),
                accent = inspectedSkin.swatch.copy(alpha = 0.65f),
                cutDp = 16.dp
            ) {
                Column {
                    RacingStripeBar(leftColor = inspectedSkin.swatch, rightColor = ApexColors.Cyan)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        AssetImage(
                            assetPath = "flappy/flappybirdbg.png",
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x40040914),
                                            Color(0xB8081122)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (inspectedSkin.id == progress.selectedSkinId) "ACTIVE FLYER" else "PREVIEWING",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = inspectedSkin.swatch
                                )
                                Text(
                                    text = inspectedSkin.name.uppercase(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = inspectedSkin.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFE2E8F0)
                                )
                                Spacer(Modifier.height(10.dp))

                                val unlocked = progress.unlockedSkinIds.contains(inspectedSkin.id)
                                val equipped = progress.selectedSkinId == inspectedSkin.id
                                val canAfford = progress.totalCoins >= inspectedSkin.price

                                Button(
                                    onClick = { onSelectOrBuySkin(inspectedSkin) },
                                    enabled = unlocked || canAfford,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("spotlight_action_button"),
                                    shape = chamferShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = when {
                                            equipped -> ApexColors.Emerald
                                            unlocked -> ApexColors.Cyan
                                            canAfford -> ApexColors.Gold
                                            else -> Color(0xFF334155)
                                        },
                                        contentColor = Color(0xFF070C16)
                                    ),
                                    contentPadding = PaddingValues(horizontal = 16.dp)
                                ) {
                                    Text(
                                        text = when {
                                            equipped -> "EQUIPPED"
                                            unlocked -> "EQUIP BIRD"
                                            else -> "UNLOCK • ${inspectedSkin.price} C"
                                        },
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Spacer(Modifier.width(12.dp))

                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                inspectedSkin.swatch.copy(alpha = 0.38f),
                                                Color.Transparent
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                AssetImage(
                                    assetPath = "flappy/flappybird.gif",
                                    contentDescription = inspectedSkin.name,
                                    colorFilter = inspectedFilter,
                                    modifier = Modifier
                                        .size(84.dp)
                                        .graphicsLayer { translationY = hoverY }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "FLOCK & PLUMAGE SKINS (${progress.unlockedSkinIds.size}/${GameCatalog.birdSkins.size})",
                style = MaterialTheme.typography.labelLarge,
                color = ApexColors.MutedText
            )

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(GameCatalog.birdSkins, key = { it.id }) { skin ->
                    val unlocked = progress.unlockedSkinIds.contains(skin.id)
                    val equipped = progress.selectedSkinId == skin.id
                    val canAfford = progress.totalCoins >= skin.price
                    val isInspected = skin.id == inspectedSkinId
                    val itemFilter: ColorFilter? = remember(skin) {
                        if (skin.id == "classic") null else {
                            GameAssetCache.createPaintFilter(
                                skin.hueDeg,
                                skin.saturation,
                                skin.brightness,
                                skin.grayscale
                            ).asComposeColorFilter()
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bird_skin_${skin.id}")
                            .clickable { inspectedSkinId = skin.id },
                        shape = chamferShape(12.dp),
                        color = if (isInspected) Color(0xFF111C33) else ApexColors.CarbonPanel,
                        border = BorderStroke(
                            width = if (equipped || isInspected) 1.5.dp else 1.dp,
                            color = when {
                                equipped -> ApexColors.Emerald
                                isInspected -> skin.swatch
                                else -> ApexColors.Hairline
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(chamferShape(8.dp))
                                    .background(skin.swatch.copy(alpha = 0.14f))
                                    .border(1.dp, skin.swatch.copy(alpha = 0.45f), chamferShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                AssetImage(
                                    assetPath = "flappy/flappybird.gif",
                                    contentDescription = skin.name,
                                    colorFilter = itemFilter,
                                    modifier = Modifier.size(44.dp)
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(skin.swatch)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = skin.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = skin.tagline,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ApexColors.MutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    inspectedSkinId = skin.id
                                    onSelectOrBuySkin(skin)
                                },
                                enabled = unlocked || canAfford,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("select_skin_${skin.id}"),
                                shape = chamferShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = when {
                                        equipped -> ApexColors.Emerald
                                        unlocked -> ApexColors.Cyan
                                        canAfford -> ApexColors.Gold
                                        else -> Color(0xFF283449)
                                    },
                                    contentColor = if (unlocked || canAfford) Color(0xFF070C16) else ApexColors.MutedText
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp)
                            ) {
                                when {
                                    equipped -> {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Equipped",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("ACTIVE", style = MaterialTheme.typography.labelLarge)
                                    }
                                    unlocked -> {
                                        Text("EQUIP", style = MaterialTheme.typography.labelLarge)
                                    }
                                    else -> {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = "Locked",
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("${skin.price} C", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
