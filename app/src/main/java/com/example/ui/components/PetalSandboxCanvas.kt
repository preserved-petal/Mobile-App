package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PetalGold
import com.example.ui.theme.PetalRose
import com.example.ui.theme.PetalSage
import com.example.ui.viewmodel.PetalSandboxElement

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PetalSandboxCanvas(
    elements: List<PetalSandboxElement>,
    shapeName: String,
    engravingText: String,
    inclusion: String,
    onAddFlower: (String, Long) -> Unit,
    onReset: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("petal_sandbox_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = PetalGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Live Resin Block Visualizer",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                )
                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onReset,
                    modifier = Modifier.size(32.dp).testTag("sandbox_reset_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                IconButton(
                    onClick = onClear,
                    modifier = Modifier.size(32.dp).testTag("sandbox_clear_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = "Previewing $shapeName with $inclusion",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Canvas Container representing the Arch or Block Frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(topStart = 80.dp, topEnd = 80.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFF9F6F0).copy(alpha = 0.95f),
                                Color(0xFFEDE6DD).copy(alpha = 0.9f),
                                Color(0xFFE2D6CA).copy(alpha = 0.85f)
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                PetalGold.copy(alpha = 0.7f),
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        ),
                        shape = RoundedCornerShape(topStart = 80.dp, topEnd = 80.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Interactive Drawing Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height

                    // Subtle resin reflection shine line
                    val reflectionPath = Path().apply {
                        moveTo(canvasWidth * 0.15f, 0f)
                        lineTo(canvasWidth * 0.35f, 0f)
                        lineTo(0f, canvasHeight * 0.55f)
                        lineTo(0f, canvasHeight * 0.35f)
                        close()
                    }
                    drawPath(
                        path = reflectionPath,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.35f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        )
                    )

                    // Draw Gold / Metallic Flecks if inclusion selected
                    if (inclusion.contains("Gold", ignoreCase = true) || inclusion.contains("Foil", ignoreCase = true)) {
                        val fleckPositions = listOf(
                            Offset(canvasWidth * 0.2f, canvasHeight * 0.25f),
                            Offset(canvasWidth * 0.75f, canvasHeight * 0.2f),
                            Offset(canvasWidth * 0.85f, canvasHeight * 0.5f),
                            Offset(canvasWidth * 0.15f, canvasHeight * 0.65f),
                            Offset(canvasWidth * 0.6f, canvasHeight * 0.75f),
                            Offset(canvasWidth * 0.35f, canvasHeight * 0.82f),
                            Offset(canvasWidth * 0.5f, canvasHeight * 0.18f)
                        )
                        fleckPositions.forEach { pos ->
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFFFDF79), Color(0xFFC79853)),
                                    center = pos,
                                    radius = 8f
                                ),
                                radius = 7f,
                                center = pos
                            )
                        }
                    }

                    // Draw the Petals and Botanical elements
                    elements.forEach { elem ->
                        val elemCenter = Offset(canvasWidth * elem.x, canvasHeight * elem.y)
                        val baseRadius = 26f * elem.scale

                        when {
                            elem.name.contains("Rose", ignoreCase = true) -> {
                                // Draw layered circular rose petals
                                drawCircle(
                                    color = Color(elem.colorHex).copy(alpha = 0.4f),
                                    radius = baseRadius * 1.3f,
                                    center = elemCenter
                                )
                                drawCircle(
                                    color = Color(elem.colorHex).copy(alpha = 0.85f),
                                    radius = baseRadius,
                                    center = elemCenter
                                )
                                drawCircle(
                                    color = Color(elem.colorHex).copy(alpha = 0.95f),
                                    radius = baseRadius * 0.6f,
                                    center = elemCenter.copy(x = elemCenter.x + 2f, y = elemCenter.y - 2f)
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.4f),
                                    radius = baseRadius * 0.25f,
                                    center = elemCenter
                                )
                            }
                            elem.name.contains("Peony", ignoreCase = true) -> {
                                // Soft ruffled peony
                                for (i in 0..4) {
                                    val angle = (i * 72f) * (Math.PI / 180f)
                                    val offset = Offset(
                                        elemCenter.x + (Math.cos(angle) * baseRadius * 0.5f).toFloat(),
                                        elemCenter.y + (Math.sin(angle) * baseRadius * 0.5f).toFloat()
                                    )
                                    drawCircle(
                                        color = Color(elem.colorHex).copy(alpha = 0.75f),
                                        radius = baseRadius * 0.65f,
                                        center = offset
                                    )
                                }
                                drawCircle(
                                    color = Color(0xFFFFF0D0),
                                    radius = baseRadius * 0.35f,
                                    center = elemCenter
                                )
                            }
                            elem.name.contains("Eucalyptus", ignoreCase = true) -> {
                                // Foliage leaves
                                val leafColor = Color(elem.colorHex)
                                val p1 = Offset(elemCenter.x - baseRadius * 0.8f, elemCenter.y)
                                val p2 = Offset(elemCenter.x + baseRadius * 0.8f, elemCenter.y)
                                drawOval(
                                    color = leafColor.copy(alpha = 0.85f),
                                    topLeft = Offset(elemCenter.x - baseRadius, elemCenter.y - baseRadius * 0.4f),
                                    size = Size(baseRadius * 2f, baseRadius * 0.8f)
                                )
                                drawOval(
                                    color = leafColor.copy(alpha = 0.75f),
                                    topLeft = Offset(elemCenter.x - baseRadius * 0.6f, elemCenter.y - baseRadius * 0.9f),
                                    size = Size(baseRadius * 1.2f, baseRadius * 0.6f)
                                )
                            }
                            elem.name.contains("Baby", ignoreCase = true) -> {
                                // Tiny baby breath cluster
                                val clusterOffsets = listOf(
                                    Offset(elemCenter.x - 12f, elemCenter.y - 10f),
                                    Offset(elemCenter.x + 10f, elemCenter.y - 8f),
                                    Offset(elemCenter.x - 6f, elemCenter.y + 12f),
                                    Offset(elemCenter.x + 14f, elemCenter.y + 6f),
                                    Offset(elemCenter.x, elemCenter.y)
                                )
                                clusterOffsets.forEach { cPos ->
                                    drawCircle(color = Color.White, radius = 5f, center = cPos)
                                }
                            }
                            else -> {
                                // Decorative accent / foil
                                drawCircle(
                                    color = Color(elem.colorHex).copy(alpha = 0.9f),
                                    radius = baseRadius * 0.7f,
                                    center = elemCenter
                                )
                            }
                        }
                    }
                }

                // Engraved Plaque at the Bottom
                if (engravingText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFF3B2E24).copy(alpha = 0.85f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp)
                    ) {
                        Text(
                            text = engravingText,
                            color = Color(0xFFFFE6A7),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            fontFamily = FontFamily.Serif,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Tap to add blooms to your preview:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Quick Flower Add Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AssistChip(
                    onClick = { onAddFlower("English Pink Rose", 0xFFE89A98) },
                    label = { Text("+ Pink Rose", fontSize = 11.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = PetalRose.copy(alpha = 0.1f)
                    )
                )

                AssistChip(
                    onClick = { onAddFlower("Crimson Velvet Rose", 0xFF8B1E2D) },
                    label = { Text("+ Red Rose", fontSize = 11.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Color(0xFF8B1E2D).copy(alpha = 0.1f)
                    )
                )

                AssistChip(
                    onClick = { onAddFlower("Cream Peony", 0xFFFFF8EA) },
                    label = { Text("+ Peony", fontSize = 11.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = Color(0xFFFFF8EA)
                    )
                )

                AssistChip(
                    onClick = { onAddFlower("Sage Eucalyptus", 0xFF5D7F6D) },
                    label = { Text("+ Eucalyptus", fontSize = 11.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = PetalSage.copy(alpha = 0.1f)
                    )
                )

                AssistChip(
                    onClick = { onAddFlower("Baby's Breath", 0xFFFFFFFF) },
                    label = { Text("+ Baby's Breath", fontSize = 11.sp) }
                )

                AssistChip(
                    onClick = { onAddFlower("24k Gold Foil", 0xFFD4AF37) },
                    label = { Text("+ Gold Flecks", fontSize = 11.sp) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = PetalGold.copy(alpha = 0.15f)
                    )
                )
            }
        }
    }
}
