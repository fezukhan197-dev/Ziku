package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserPrivate
import com.example.data.ZikuCatalog
import com.example.ui.components.FramedAvatar
import com.example.ui.theme.ZikuCardElevated
import com.example.ui.theme.ZikuCardSurface
import com.example.ui.theme.ZikuCyan
import com.example.ui.theme.ZikuGold
import com.example.ui.theme.ZikuMidnight
import com.example.ui.theme.ZikuObsidian
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditProfileBottomSheet(
    user: UserPrivate,
    onDismiss: () -> Unit,
    onSave: (displayName: String, country: String, photoUrl: String, gender: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var displayName by remember(user.displayName) { mutableStateOf(user.displayName) }
    var selectedCountry by remember(user.country) {
        mutableStateOf(user.country.ifBlank { "India" })
    }
    var photoUrl by remember(user.photoUrl) { mutableStateOf(user.photoUrl) }
    var selectedGender by remember(user.gender) {
        mutableStateOf(user.gender.ifBlank { "MALE" })
    }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingPhoto = true
            scope.launch {
                val savedUri = savePickedAvatarToAppFiles(context, uri, user.userId)
                if (savedUri != null) {
                    photoUrl = savedUri
                }
                isProcessingPhoto = false
            }
        }
    }

    val countryChoices = remember {
        ZikuCatalog.countries.filter { !it.name.equals("All", ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ZikuMidnight,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Edit Profile",
                        style = MaterialTheme.typography.titleLarge,
                        color = ZikuGold,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Update your Display Name, Country & Profile DP",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.sp
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("edit_profile_close_button")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Edit Profile", tint = Color.White)
                }
            }

            // Profile DP Preview + Zero-Permission Photo Picker
            Surface(
                color = ZikuCardSurface,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ZikuCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FramedAvatar(
                        photoUrl = photoUrl,
                        displayName = displayName.ifBlank { user.displayName },
                        equippedFrame = if (user.equippedFrame != "NONE") user.equippedFrame else "VIP_1",
                        size = 70.dp,
                        animateFrame = false
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Profile Photo (DP)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isProcessingPhoto) "Processing photo..." else "Tap to choose from gallery",
                            color = ZikuCyan,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = !isProcessingPhoto,
                                border = BorderStroke(1.dp, ZikuGold),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("edit_profile_pick_photo_button")
                            ) {
                                Icon(
                                    Icons.Default.PhotoCamera,
                                    contentDescription = "Choose DP Photo",
                                    tint = ZikuGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Change DP", color = ZikuGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            if (photoUrl.isNotBlank()) {
                                TextButton(
                                    onClick = { photoUrl = "" },
                                    modifier = Modifier.testTag("edit_profile_reset_photo_button")
                                ) {
                                    Text("Reset", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Display Name
            OutlinedTextField(
                value = displayName,
                onValueChange = { if (it.length <= 40) displayName = it },
                label = { Text("Display Name") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ZikuCyan,
                    unfocusedBorderColor = ZikuCardElevated,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLabelColor = ZikuCyan,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.7f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_profile_name_input")
            )

            // Gender Picker
            Text(
                text = "Gender",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("MALE" to "♂ Male", "FEMALE" to "♀ Female", "OTHER" to "✦ Other").forEach { (code, label) ->
                    val selected = selectedGender == code
                    FilterChip(
                        selected = selected,
                        onClick = { selectedGender = code },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ZikuCyan,
                            selectedLabelColor = ZikuObsidian,
                            containerColor = ZikuCardSurface,
                            labelColor = Color.White
                        ),
                        modifier = Modifier.testTag("edit_profile_gender_${code.lowercase()}")
                    )
                }
            }

            // Country Selector
            Text(
                text = "Country",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                countryChoices.forEach { country ->
                    val isSelected = selectedCountry.equals(country.name, ignoreCase = true)
                    Surface(
                        color = if (isSelected) ZikuGold.copy(alpha = 0.22f) else ZikuCardSurface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) ZikuGold else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .clickable { selectedCountry = country.name }
                            .testTag("edit_profile_country_${country.name.lowercase().replace(" ", "_")}")
                    ) {
                        Text(
                            text = "${country.flag} ${country.name}",
                            color = if (isSelected) ZikuGold else Color.White,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val clean = displayName.trim()
                    if (clean.isNotEmpty()) {
                        onSave(clean, selectedCountry, photoUrl, selectedGender)
                    }
                },
                enabled = displayName.trim().isNotEmpty() && !isProcessingPhoto,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ZikuGold,
                    contentColor = ZikuObsidian
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("edit_profile_save_button")
            ) {
                Text(
                    text = "Save Profile Changes",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

private suspend fun savePickedAvatarToAppFiles(
    context: Context,
    sourceUri: Uri,
    userId: String
): String? = withContext(Dispatchers.IO) {
    runCatching {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOpts)
        }
        val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
        var sampleSize = 1
        while (maxDim / sampleSize > 800) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = resolver.openInputStream(sourceUri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        } ?: return@runCatching null

        val targetMax = 400
        val scale = minOf(
            targetMax.toFloat() / decoded.width.coerceAtLeast(1),
            targetMax.toFloat() / decoded.height.coerceAtLeast(1),
            1f
        )
        val finalBitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true
            ).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val prefix = "dp_${userId}_"
        context.filesDir.listFiles()?.forEach { old ->
            if (old.name.startsWith(prefix)) old.delete()
        }

        val destFile = File(context.filesDir, "${prefix}${System.currentTimeMillis()}.jpg")
        FileOutputStream(destFile).use { out ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
        }
        finalBitmap.recycle()
        Uri.fromFile(destFile).toString()
    }.getOrNull()
}
