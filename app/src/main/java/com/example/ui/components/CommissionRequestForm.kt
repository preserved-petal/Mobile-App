package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.BouquetPhoto
import com.example.data.model.CommissionRequestFormState
import com.example.ui.theme.PetalGold
import com.example.ui.theme.PetalRose
import com.example.ui.theme.PetalSage
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CommissionRequestForm(
    formState: CommissionRequestFormState,
    totalPrice: Double,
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
    onUpdateClientDetails: (name: String, email: String, phone: String, cityState: String) -> Unit,
    onUpdateUrgency: (String) -> Unit,
    onAddCameraPhoto: (Bitmap) -> Unit,
    onAddGalleryPhoto: (String) -> Unit,
    onRemovePhoto: (String) -> Unit,
    onUpdatePhotoCaption: (String, String) -> Unit,
    onSubmitForm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var editingPhotoId by remember { mutableStateOf<String?>(null) }
    var newCaptionText by remember { mutableStateOf("") }
    var showPermissionExplanation by remember { mutableStateOf(false) }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            onAddCameraPhoto(it)
        }
    }

    // Camera permission request launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            cameraLauncher.launch(null)
        } else {
            showPermissionExplanation = true
        }
    }

    // Gallery picker launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            onAddGalleryPhoto(it.toString())
        }
    }

    fun launchCameraFlow() {
        val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
            cameraLauncher.launch(null)
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val occasions = listOf(
        "Wedding Bouquet",
        "Memorial & Sympathy",
        "Anniversary Celebration",
        "Engagement / Proposal",
        "Graduation / Milestone",
        "Mother's Day / Gift"
    )

    val datePresets = listOf(
        "Upcoming (Next 30 Days)",
        "This Upcoming Weekend",
        "Event took place 1-3 days ago (Fresh)",
        "Already Dried / Vintage Keepsake"
    )

    val flowerFreshnessOptions = listOf(
        "Fresh Blooms (Require Insulated Cold Shipping Kit)" to "We send an emergency cold insulated box with ice packs and packing materials",
        "Currently in Water Vase (Event in last 2-4 days)" to "Stems kept hydrated; ready for immediate express boxing",
        "Pre-Dried / Pressed Petals" to "Already dehydrated or sentimental vintage blossoms",
        "Silk / Artificial Replica" to "Artisan replica arrangement forever encased in glass-like resin"
    )

    val popularFlowers = listOf(
        "Garden Roses",
        "Peonies",
        "Hydrangeas",
        "Silver Dollar Eucalyptus",
        "Baby's Breath",
        "Ranunculus",
        "Anemones",
        "Calla Lilies",
        "Orchids",
        "Sunflowers",
        "Delphinium",
        "Lavender",
        "Fern Fronds"
    )

    val keepsakeOptions = listOf(
        Triple("Grand Arch Resin Block (8x10\")", 240.0, "Our flagship 3D resin centerpiece showcasing full dimensional blooms"),
        Triple("Heirloom Walnut Shadowbox (12x16\")", 295.0, "Deep solid American walnut frame with museum-grade UV conservation glass"),
        Triple("Hexagon Prism Block (7\")", 175.0, "Modern faceted geometric resin block with multi-angle crystal reflections"),
        Triple("Pressed Floating Glass Frame (11x14\")", 140.0, "Pressed flat botanical arrangement floating between dual glass panes"),
        Triple("Hexagon Resin Coasters (Set of 4)", 68.0, "Everyday luxury coasters cast with real petals and 24k gold leaf foil"),
        Triple("Ring Cone & Floral Trinket Dish Duo", 54.0, "Bedside jewelry station preserving delicate focal petals with pearl shimmer"),
        Triple("18k Gold Petal Locket & Earrings Duo", 85.0, "Wearable heirloom jewelry encasing micro-petals in gold vermeil bezels"),
        Triple("Botanical Keepsake Holiday Ornaments (Pair)", 45.0, "Set of 2 crystal resin disc ornaments with silk satin ribbon hanging loops")
    )

    val inclusions = listOf(
        Pair("24k Gold Leaf Flecks", 25.0),
        Pair("Sterling Silver Leaf", 20.0),
        Pair("Pearl Shimmer Swirls", 15.0),
        Pair("Crystal Clear (Pure Botanical)", 0.0),
        Pair("Luminescent Glow Accent", 30.0)
    )

    val fonts = listOf(
        "Calligraphy Script",
        "Modern Minimalist Serif",
        "Timeless Roman Classic"
    )

    val sentiments = listOf(
        "Bouquet Ribbon Wrap",
        "Wedding Invitation / Vow Fragment",
        "Groom's Lapel Boutonnière",
        "Sentimental Pin or Locket Charm",
        "Lace from Wedding Gown"
    )

    val urgencyOptions = listOf(
        Pair("Standard Artisan Timeline (6-8 Weeks)", "Handcrafted and cured across multiple resin layers with optical polishing"),
        Pair("Express Priority Creation (3-4 Weeks) [+$50]", "Expedited silica dehydration and priority master pouring schedule"),
        Pair("Emergency Fresh Flower Rescue [+$75]", "Next-day overnight insulated preservation kit dispatched to your doorstep")
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("commission_request_form")
    ) {
        // Form Intro Hero Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PetalGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFlorist,
                            contentDescription = null,
                            tint = Color(0xFF332000),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Bespoke Bouquet Preservation Commission",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = "Describe your floral needs & upload bouquet photos via camera",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 1: Occasion & Event Timing
        FormSectionCard(
            stepNumber = "1",
            title = "Occasion & Event Timeline"
        ) {
            Text(
                text = "What sentimental event are these flowers celebrating?",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                occasions.forEach { occ ->
                    val isSelected = formState.occasion == occ
                    OptionChip(
                        title = occ,
                        isSelected = isSelected,
                        onClick = { onUpdateOccasion(occ) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "When was (or will) the bouquet be arranged / cut?",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                datePresets.forEach { preset ->
                    val isSelected = formState.eventDate == preset
                    OptionChip(
                        title = preset,
                        isSelected = isSelected,
                        onClick = { onUpdateEventDate(preset) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 2: Flower Status & Species
        FormSectionCard(
            stepNumber = "2",
            title = "Bouquet Condition & Flower Species"
        ) {
            Text(
                text = "Current Condition of the Blooms:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            flowerFreshnessOptions.forEach { (status, desc) ->
                val isSelected = formState.flowerStatus == status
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

                    Spacer(modifier = Modifier.width(10.dp))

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

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Key Flower Varieties in Your Bouquet (Tap all that apply):",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                popularFlowers.forEach { flower ->
                    val isChecked = formState.selectedFlowerTypes.contains(flower)
                    AssistChip(
                        onClick = { onToggleFlowerType(flower) },
                        label = { Text(flower, fontSize = 11.sp) },
                        leadingIcon = if (isChecked) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                        } else null,
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isChecked) PetalSage.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                            labelColor = if (isChecked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        ),
                        border = AssistChipDefaults.assistChipBorder(
                            enabled = true,
                            borderColor = if (isChecked) PetalSage else MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = formState.customFlowerNames,
                onValueChange = onUpdateCustomFlowerNames,
                label = { Text("Other flowers or specific florist blend") },
                placeholder = { Text("e.g., Peach Juliet roses, Italian Ruscus, White Lisianthus") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 3: Detailed Bouquet Preservation Needs
        FormSectionCard(
            stepNumber = "3",
            title = "Describe Your Bouquet Preservation Needs"
        ) {
            Text(
                text = "Tell our preservation artists about your vision, favorite blooms, sentimental elements, or special layout desires:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = formState.preservationNeedsDescription,
                onValueChange = onUpdatePreservationNeeds,
                label = { Text("Preservation Needs & Instructions *") },
                placeholder = {
                    Text(
                        "e.g., Please preserve the central large blush rose in full 3D bloom. Keep the silk ivory ribbon wrapping visible. We want to preserve the groom's boutonnière inside a ring cone companion piece. Please maintain natural green stem tones..."
                    )
                },
                minLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("preservation_needs_input"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Suggestion Chips
            Text(
                text = "Tap to add quick requirements to description:",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val suggestions = listOf(
                    "Center the largest focal rose",
                    "Preserve original bouquet ribbon",
                    "Keep groom's boutonnière separate",
                    "Include gold leaf flecks around edges",
                    "Arrange with natural stem depth",
                    "Preserve anemone dark centers"
                )

                suggestions.forEach { suggestion ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.clickable {
                            val currentText = formState.preservationNeedsDescription
                            val newText = if (currentText.isBlank()) suggestion else "$currentText • $suggestion"
                            onUpdatePreservationNeeds(newText)
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(12.dp), tint = PetalGold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(suggestion, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 4: Camera & Photo Upload (CRITICAL USER REQUIREMENT)
        FormSectionCard(
            stepNumber = "4",
            title = "Bouquet Photo Upload via Camera"
        ) {
            Text(
                text = "Upload photos of your bouquet so our artisans can analyze bloom volume, moisture level, and color pigmentation.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Camera & Gallery Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { launchCameraFlow() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("camera_capture_button")
                ) {
                    Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = "Camera Input", modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Take Live Photo", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Camera Input", fontSize = 9.sp, color = Color.White.copy(alpha = 0.8f))
                    }
                }

                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("gallery_picker_button")
                ) {
                    Icon(imageVector = Icons.Default.PhotoLibrary, contentDescription = "Gallery", modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Pick from Gallery", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text("Photo Library", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Uploaded Photos Carousel / Grid
            if (formState.uploadedPhotos.isNotEmpty()) {
                Text(
                    text = "Uploaded Bouquet Photos (${formState.uploadedPhotos.size}):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(formState.uploadedPhotos, key = { it.id }) { photo ->
                        BouquetPhotoCard(
                            photo = photo,
                            onRemove = { onRemovePhoto(photo.id) },
                            onEditCaption = {
                                editingPhotoId = photo.id
                                newCaptionText = photo.caption
                            }
                        )
                    }
                }
            } else {
                // Empty state prompt
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = null,
                            tint = PetalGold,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "No Bouquet Photos Uploaded Yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "Tap 'Take Live Photo' to snap your bouquet directly with your camera or select from library.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Photography Tips helper box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = PetalSage.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = PetalSage,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tip: Natural window lighting helps our florists best see pigment depth and fragile petals.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 5: Desired Keepsakes Suite (Multi-Select)
        FormSectionCard(
            stepNumber = "5",
            title = "Select Desired Keepsake Formats"
        ) {
            Text(
                text = "Choose one or multiple heirloom pieces to create from your flowers:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            keepsakeOptions.forEach { (title, price, desc) ->
                val isSelected = formState.selectedKeepsakeItems.contains(title)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) PetalGold.copy(alpha = 0.15f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) PetalGold else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { onToggleKeepsakeItem(title) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { onToggleKeepsakeItem(title) },
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = desc,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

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

        // Step 6: Inclusions & Engravings
        FormSectionCard(
            stepNumber = "6",
            title = "Resin Accents & Laser Engraving"
        ) {
            Text(
                text = "Resin Inclusions & Metallic Accents:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                inclusions.forEach { (incName, price) ->
                    val isSelected = formState.inclusion == incName
                    val priceLabel = if (price == 0.0) "Included" else "+$${String.format("%.0f", price)}"
                    OptionChip(
                        title = "$incName ($priceLabel)",
                        isSelected = isSelected,
                        onClick = { onUpdateInclusion(incName) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = formState.engravingText,
                onValueChange = { onUpdateEngraving(it, formState.fontStyle) },
                label = { Text("Names, Wedding Date or Sentiments to Engrave") },
                placeholder = { Text("e.g., Olivia & James • 08.24.2025") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("Plaque Typography Style:", fontSize = 11.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                fonts.forEach { font ->
                    val isSelected = formState.fontStyle == font
                    OptionChip(
                        title = font,
                        isSelected = isSelected,
                        onClick = { onUpdateEngraving(formState.engravingText, font) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Physical Sentiments to Encase in Resin:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            sentiments.forEach { sentimentItem ->
                val isChecked = formState.encaseSentiments.contains(sentimentItem)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleSentiment(sentimentItem) }
                        .padding(vertical = 2.dp)
                ) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = { onToggleSentiment(sentimentItem) },
                        colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(sentimentItem, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Step 7: Turnaround Priority & Client Contact
        FormSectionCard(
            stepNumber = "7",
            title = "Timeline Priority & Contact Details"
        ) {
            Text(
                text = "Preservation Turnaround Priority:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            urgencyOptions.forEach { (urgencyTitle, desc) ->
                val isSelected = formState.urgencyLevel == urgencyTitle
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
                        .clickable { onUpdateUrgency(urgencyTitle) }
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

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = urgencyTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = desc,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text("Client & Delivery Details:", fontSize = 12.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = formState.clientName,
                onValueChange = { onUpdateClientDetails(it, formState.clientEmail, formState.clientPhone, formState.shippingCityState) },
                label = { Text("Your Full Name *") },
                placeholder = { Text("e.g., Charlotte Evans") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = formState.clientEmail,
                onValueChange = { onUpdateClientDetails(formState.clientName, it, formState.clientPhone, formState.shippingCityState) },
                label = { Text("Email Address *") },
                placeholder = { Text("charlotte@example.com") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = formState.clientPhone,
                    onValueChange = { onUpdateClientDetails(formState.clientName, formState.clientEmail, it, formState.shippingCityState) },
                    label = { Text("Phone Number") },
                    placeholder = { Text("(555) 234-5678") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = formState.shippingCityState,
                    onValueChange = { onUpdateClientDetails(formState.clientName, formState.clientEmail, formState.clientPhone, it) },
                    label = { Text("City & State") },
                    placeholder = { Text("Seattle, WA") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Commission Summary & Submission Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = PetalGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Preservation Commission Quote",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                SummaryLine("Occasion", formState.occasion)
                SummaryLine("Keepsakes (${formState.selectedKeepsakeItems.size})", formState.selectedKeepsakeItems.joinToString(", "))
                SummaryLine("Resin Inclusions", formState.inclusion)
                if (formState.engravingText.isNotBlank()) {
                    SummaryLine("Engraving", "\"${formState.engravingText}\" (${formState.fontStyle})")
                }
                SummaryLine("Bouquet Photos Uploaded", "${formState.uploadedPhotos.size} photo(s)")
                SummaryLine("Preservation Kit", "Insulated Cold Shipping Box Included (Free)")

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Estimated Total Commission",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Includes full multi-layer UV casting & polishing",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "$${String.format("%.2f", totalPrice)}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onSubmitForm,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("submit_commission_request_btn")
                ) {
                    if (formState.isSubmitting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Submitting Commission Request...")
                    } else {
                        Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Submit Commission Request & Ship Kit",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Dialog for editing photo caption
    if (editingPhotoId != null) {
        val currentPhotoId = editingPhotoId!!
        AlertDialog(
            onDismissRequest = { editingPhotoId = null },
            title = { Text("Edit Bouquet Photo Note", fontFamily = FontFamily.Serif) },
            text = {
                Column {
                    Text("Add a tag or special note for this bouquet picture:", fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newCaptionText,
                        onValueChange = { newCaptionText = it },
                        label = { Text("Photo Angle / Blossom Tag") },
                        placeholder = { Text("e.g., Close-up of pink David Austin rose") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePhotoCaption(currentPhotoId, newCaptionText)
                        editingPhotoId = null
                    }
                ) {
                    Text("Save Tag")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPhotoId = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Camera permission rationale dialog if denied
    if (showPermissionExplanation) {
        AlertDialog(
            onDismissRequest = { showPermissionExplanation = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = PetalGold) },
            title = { Text("Camera Access") },
            text = {
                Text("Camera permission allows you to take live photos of your bouquet directly inside the app to share with our floral preservationists.")
            },
            confirmButton = {
                Button(onClick = {
                    showPermissionExplanation = false
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                }) {
                    Text("Grant Permission")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionExplanation = false }) {
                    Text("Dismiss")
                }
            }
        )
    }
}

@Composable
private fun BouquetPhotoCard(
    photo: BouquetPhoto,
    onRemove: () -> Unit,
    onEditCaption: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .width(160.dp)
            .testTag("bouquet_photo_card")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val imageModel = remember(photo.uriString) {
                    if (photo.uriString.startsWith("/")) File(photo.uriString) else photo.uriString
                }

                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(imageModel)
                        .crossfade(true)
                        .build(),
                    contentDescription = photo.caption,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Camera Badge or Gallery Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (photo.isCameraCapture) PetalGold else MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (photo.isCameraCapture) Icons.Default.PhotoCamera else Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(10.dp),
                            tint = if (photo.isCameraCapture) Color(0xFF332000) else Color.White
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (photo.isCameraCapture) "CAMERA" else "GALLERY",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (photo.isCameraCapture) Color(0xFF332000) else Color.White
                        )
                    }
                }

                // Delete button
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(26.dp)
                        .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove photo",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = photo.caption,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onEditCaption,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit caption",
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FormSectionCard(
    stepNumber: String,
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
                        text = stepNumber,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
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
private fun OptionChip(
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
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
            modifier = Modifier.weight(0.55f)
        )
    }
}
