package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CommissionRequestFormState
import com.example.data.model.CustomCommissionConfig
import com.example.ui.components.CommissionRequestForm
import com.example.ui.components.PetalSandboxCanvas
import com.example.ui.theme.PetalGold
import com.example.ui.theme.PetalRose
import com.example.ui.theme.PetalSage
import com.example.ui.viewmodel.PetalSandboxElement
import com.example.ui.viewmodel.StudioMode

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomStudioScreen(
    studioMode: StudioMode,
    onSetStudioMode: (StudioMode) -> Unit,
    config: CustomCommissionConfig,
    sandboxElements: List<PetalSandboxElement>,
    totalPrice: Double,
    requestFormState: CommissionRequestFormState,
    requestFormTotalPrice: Double,
    onUpdateOccasion: (String) -> Unit,
    onUpdateEventDate: (String) -> Unit,
    onUpdateFlowerStatus: (String) -> Unit,
    onToggleFlowerType: (String) -> Unit,
    onUpdateCustomFlowerNames: (String) -> Unit,
    onUpdatePreservationNeeds: (String) -> Unit,
    onToggleKeepsakeItem: (String) -> Unit,
    onUpdateInclusion: (String) -> Unit,
    onUpdateEngraving: (String, String) -> Unit,
    onToggleSentiment: (String) -> Unit,
    onUpdateClientDetails: (String, String, String, String) -> Unit,
    onUpdateUrgency: (String) -> Unit,
    onAddCameraPhoto: (Bitmap) -> Unit,
    onAddGalleryPhoto: (String) -> Unit,
    onRemovePhoto: (String) -> Unit,
    onUpdatePhotoCaption: (String, String) -> Unit,
    onSubmitCommissionRequest: () -> Unit,
    onUpdateShape: (String, Double) -> Unit,
    onUpdateStudioInclusion: (String, Double) -> Unit,
    onUpdateCustomerDetails: (String, String, String) -> Unit,
    onAddFlowerToSandbox: (String, Long) -> Unit,
    onResetSandbox: () -> Unit,
    onClearSandbox: () -> Unit,
    onAddToCart: () -> Unit,
    onBookCommission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag("custom_studio_screen")
    ) {
        // Studio Header
        Text(
            text = "Custom Preservation Studio",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Request custom bouquet preservation or arrange botanical petals in our 3D design studio.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Mode Navigation Tabs (Commission Request Form vs 3D Arrangement Sandbox)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                val isFormActive = studioMode == StudioMode.COMMISSION_FORM
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isFormActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSetStudioMode(StudioMode.COMMISSION_FORM) }
                        .testTag("tab_commission_request_form")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = if (isFormActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Commission Form",
                            fontWeight = if (isFormActive) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (isFormActive) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                val is3DActive = studioMode == StudioMode.INTERACTIVE_3D_STUDIO
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (is3DActive) MaterialTheme.colorScheme.primary else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onSetStudioMode(StudioMode.INTERACTIVE_3D_STUDIO) }
                        .testTag("tab_interactive_3d_studio")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (is3DActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "3D Arrangement",
                            fontWeight = if (is3DActive) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (is3DActive) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
            targetState = studioMode,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "studio_mode_switch"
        ) { mode ->
            when (mode) {
                StudioMode.COMMISSION_FORM -> {
                    CommissionRequestForm(
                        formState = requestFormState,
                        totalPrice = requestFormTotalPrice,
                        onUpdateOccasion = onUpdateOccasion,
                        onUpdateEventDate = onUpdateEventDate,
                        onUpdateFlowerStatus = onUpdateFlowerStatus,
                        onToggleFlowerType = onToggleFlowerType,
                        onUpdateCustomFlowerNames = onUpdateCustomFlowerNames,
                        onUpdatePreservationNeeds = onUpdatePreservationNeeds,
                        onToggleKeepsakeItem = onToggleKeepsakeItem,
                        onUpdateInclusion = onUpdateInclusion,
                        onUpdateEngraving = onUpdateEngraving,
                        onToggleSentiment = onToggleSentiment,
                        onUpdateClientDetails = onUpdateClientDetails,
                        onUpdateUrgency = onUpdateUrgency,
                        onAddCameraPhoto = onAddCameraPhoto,
                        onAddGalleryPhoto = onAddGalleryPhoto,
                        onRemovePhoto = onRemovePhoto,
                        onUpdatePhotoCaption = onUpdatePhotoCaption,
                        onSubmitForm = onSubmitCommissionRequest
                    )
                }

                StudioMode.INTERACTIVE_3D_STUDIO -> {
                    InteractiveStudioSection(
                        config = config,
                        sandboxElements = sandboxElements,
                        totalPrice = totalPrice,
                        onUpdateOccasion = onUpdateOccasion,
                        onUpdateFlowerStatus = onUpdateFlowerStatus,
                        onUpdateShape = onUpdateShape,
                        onUpdateInclusion = onUpdateStudioInclusion,
                        onUpdateEngraving = onUpdateEngraving,
                        onUpdateCustomerDetails = onUpdateCustomerDetails,
                        onAddFlowerToSandbox = onAddFlowerToSandbox,
                        onResetSandbox = onResetSandbox,
                        onClearSandbox = onClearSandbox,
                        onAddToCart = onAddToCart,
                        onBookCommission = onBookCommission
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveStudioSection(
    config: CustomCommissionConfig,
    sandboxElements: List<PetalSandboxElement>,
    totalPrice: Double,
    onUpdateOccasion: (String) -> Unit,
    onUpdateFlowerStatus: (String) -> Unit,
    onUpdateShape: (String, Double) -> Unit,
    onUpdateInclusion: (String, Double) -> Unit,
    onUpdateEngraving: (String, String) -> Unit,
    onUpdateCustomerDetails: (String, String, String) -> Unit,
    onAddFlowerToSandbox: (String, Long) -> Unit,
    onResetSandbox: () -> Unit,
    onClearSandbox: () -> Unit,
    onAddToCart: () -> Unit,
    onBookCommission: () -> Unit
) {
    val occasions = listOf(
        "Wedding Bouquet",
        "Memorial & Sympathy",
        "Anniversary Celebration",
        "Birthday / Milestone",
        "Special Gift"
    )

    val flowerStatuses = listOf(
        "Fresh Bouquet (We ship insulated box kit)" to "Recommended for upcoming events",
        "Pre-Dried / Pressed Petals" to "For already dried keepsake flowers",
        "Sentimental Silk / Faux Florals" to "Forever replica preservation"
    )

    val shapes = listOf(
        Triple("Grand Arch Block (8x10\")", 220.0, "Our most popular 3D freestanding centerpiece"),
        Triple("Hexagon Prism Block (7\")", 175.0, "Modern geometric multi-angle display"),
        Triple("Heirloom Walnut Shadowbox (12x16\")", 295.0, "Deep wood frame with vow plaque"),
        Triple("Ring Holder Cone & Trinket Tray Duo", 75.0, "Bedside companion for wedding rings"),
        Triple("Pressed Floating Glass Frame (11x14\")", 140.0, "Delicate pressed glass with brass chain")
    )

    val inclusions = listOf(
        Pair("24k Gold Leaf Flecks", 25.0),
        Pair("Sterling Silver Flakes", 20.0),
        Pair("Pearl Shimmer Swirls", 15.0),
        Pair("Crystal Clear (No Flecks)", 0.0),
        Pair("Luminescent Glow Base", 30.0)
    )

    val fonts = listOf(
        "Calligraphy Script",
        "Modern Minimalist Serif",
        "Timeless Roman Classic"
    )

    Column {
        // Live Visualizer Sandbox
        PetalSandboxCanvas(
            elements = sandboxElements,
            shapeName = config.shape,
            engravingText = config.engravingText,
            inclusion = config.inclusion,
            onAddFlower = onAddFlowerToSandbox,
            onReset = onResetSandbox,
            onClear = onClearSandbox
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Step 1: Occasion
        StudioSectionCard(
            step = "1",
            title = "Select Your Occasion"
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                occasions.forEach { occ ->
                    val isSelected = config.occasion == occ
                    StudioOptionChip(
                        title = occ,
                        isSelected = isSelected,
                        onClick = { onUpdateOccasion(occ) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 2: Flower Status
        StudioSectionCard(
            step = "2",
            title = "Flower Condition & Status"
        ) {
            flowerStatuses.forEach { (status, desc) ->
                val isSelected = config.flowerStatus == status
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onUpdateFlowerStatus(status) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = status,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = desc,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 3: Heirloom Shape & Size
        StudioSectionCard(
            step = "3",
            title = "Heirloom Shape & Display Style"
        ) {
            shapes.forEach { (shapeName, price, desc) ->
                val isSelected = config.shape == shapeName
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) PetalGold.copy(alpha = 0.15f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) PetalGold else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onUpdateShape(shapeName, price) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = shapeName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = desc,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "$${String.format("%.0f", price)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 4: Resin Inclusions
        StudioSectionCard(
            step = "4",
            title = "Resin Inclusions & Accents"
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                inclusions.forEach { (incName, price) ->
                    val isSelected = config.inclusion == incName
                    val priceLabel = if (price == 0.0) "Included" else "+$${String.format("%.0f", price)}"
                    StudioOptionChip(
                        title = "$incName ($priceLabel)",
                        isSelected = isSelected,
                        onClick = { onUpdateInclusion(incName, price) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 5: Laser Engraving & Notes
        StudioSectionCard(
            step = "5",
            title = "Engraving & Personalization"
        ) {
            OutlinedTextField(
                value = config.engravingText,
                onValueChange = { onUpdateEngraving(it, config.fontStyle) },
                label = { Text("Names / Date / Sentiment") },
                placeholder = { Text("e.g., Sarah & Michael • 09.18.24") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("Select Plaque Typography Style:", fontSize = 11.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fonts.forEach { font ->
                    val isSelected = config.fontStyle == font
                    StudioOptionChip(
                        title = font,
                        isSelected = isSelected,
                        onClick = { onUpdateEngraving(config.engravingText, font) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = config.notes,
                onValueChange = { onUpdateCustomerDetails(config.customerName, config.customerEmail, it) },
                label = { Text("Specific Florist / Flower Notes") },
                placeholder = { Text("e.g., Please preserve the ribbon and center David Austin rose...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                minLines = 2
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Commission Summary & Pricing
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "3D Design Summary",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                SummaryRow("Occasion", config.occasion)
                SummaryRow("Shape", config.shape)
                SummaryRow("Inclusion", config.inclusion)
                if (config.engravingText.isNotBlank()) {
                    SummaryRow("Engraving", "\"${config.engravingText}\"")
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Custom Piece",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$${String.format("%.2f", totalPrice)}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onAddToCart,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("studio_add_to_cart_btn")
                    ) {
                        Icon(imageVector = Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Bag", fontSize = 13.sp)
                    }

                    Button(
                        onClick = onBookCommission,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("studio_book_commission_btn")
                    ) {
                        Icon(imageVector = Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Book & Ship Kit", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun StudioSectionCard(
    step: String,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = step,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.Serif
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            content()
        }
    }
}

@Composable
private fun StudioOptionChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
