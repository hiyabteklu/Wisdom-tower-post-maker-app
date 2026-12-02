package com.wisdomtower.post

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.random.Random

/**
 * Three persistent local brand photo folders inside the app so the user can upload and organize
 * their recurring Backgrounds, Frame Photos, and Cut-out PNGs without scrolling through the entire device gallery.
 */
enum class PhotoBucketFolder(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val icon: ImageVector
) {
    BACKGROUNDS(
        id = "backgrounds",
        title = "Background Images",
        shortTitle = "Backgrounds",
        subtitle = "Full-canvas backdrops, gradients & brand textures",
        icon = Icons.Outlined.Image
    ),
    FRAMES(
        id = "frames",
        title = "Frame Images",
        shortTitle = "Frames",
        subtitle = "Photos for device mockups, cards & frame slots",
        icon = Icons.Outlined.PhotoCamera
    ),
    CUTOUTS(
        id = "cutouts",
        title = "Cut-out Images",
        shortTitle = "Cut-outs",
        subtitle = "Transparent PNG subjects, portraits & 3D objects",
        icon = Icons.Outlined.Tune
    )
}

data class BucketPhotoItem(
    val file: File,
    val uriString: String,
    val folder: PhotoBucketFolder,
    val addedAtMs: Long
)

/**
 * Describes why the local storage bucket sheet was opened.
 * Every photo picker button in the app opens the bucket first, pre-selected to the matching folder,
 * while also offering "Pick from Gallery" and "Upload to Folder".
 */
sealed class PhotoBucketRequest(val defaultFolder: PhotoBucketFolder) {
    object Background : PhotoBucketRequest(PhotoBucketFolder.BACKGROUNDS)
    data class SingleFrame(val slotIndex: Int) : PhotoBucketRequest(PhotoBucketFolder.FRAMES)
    data class MultiFrame(val maxSlots: Int) : PhotoBucketRequest(PhotoBucketFolder.FRAMES)
    object Cutout : PhotoBucketRequest(PhotoBucketFolder.CUTOUTS)
    data class Manage(val initialFolder: PhotoBucketFolder = PhotoBucketFolder.BACKGROUNDS) : PhotoBucketRequest(initialFolder)
}

object PostPhotoBuckets {
    private fun folderDir(context: Context, folder: PhotoBucketFolder): File =
        File(File(context.filesDir, "buckets"), folder.id).also { it.mkdirs() }

    fun list(context: Context, folder: PhotoBucketFolder): List<BucketPhotoItem> = runCatching {
        val dir = folderDir(context, folder)
        dir.listFiles { f -> f.isFile && (f.name.endsWith(".png", true) || f.name.endsWith(".jpg", true) || f.name.endsWith(".jpeg", true) || f.name.endsWith(".webp", true)) }
            ?.sortedByDescending { it.lastModified() }
            ?.map { file ->
                BucketPhotoItem(
                    file = file,
                    uriString = Uri.fromFile(file).toString(),
                    folder = folder,
                    addedAtMs = file.lastModified()
                )
            } ?: emptyList()
    }.getOrDefault(emptyList())

    fun counts(context: Context): Map<PhotoBucketFolder, Int> =
        PhotoBucketFolder.values().associateWith { folder ->
            runCatching {
                folderDir(context, folder).listFiles { f -> f.isFile }?.size ?: 0
            }.getOrDefault(0)
        }

    /**
     * Copies a content:// or file:// Uri into the persistent local folder bucket.
     * Preserves original bytes (including PNG alpha transparency for Cut-outs) and validates decodability.
     */
    fun importToBucket(context: Context, folder: PhotoBucketFolder, sourceUri: Uri): String? {
        val dir = folderDir(context, folder)
        val ext = if (folder == PhotoBucketFolder.CUTOUTS) "png" else "jpg"
        val out = File(dir, "${folder.id}_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}.$ext")
        val copied = runCatching {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                out.outputStream().use { output -> input.copyTo(output) }
            } != null
        }.getOrDefault(false)
        if (!copied) return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(out.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            out.delete()
            return null
        }
        return Uri.fromFile(out).toString()
    }

    fun deleteFromBucket(item: BucketPhotoItem): Boolean = runCatching {
        if (item.file.exists()) item.file.delete() else false
    }.getOrDefault(false)
}

/**
 * Applies a chosen image URI (or list of URIs) to [doc] according to the [request].
 */
fun applyBucketSelectionToDoc(
    context: Context,
    doc: PostDoc,
    request: PhotoBucketRequest,
    selectedUris: List<String>
): PostDoc {
    val first = selectedUris.firstOrNull() ?: return doc
    return when (request) {
        is PhotoBucketRequest.Background -> {
            doc.copy(
                backgroundPhotoUri = first,
                backgroundPhotoOpacity = if (doc.backgroundPhotoOpacity <= 0.05f) 1f else doc.backgroundPhotoOpacity
            )
        }
        is PhotoBucketRequest.SingleFrame -> {
            val idx = request.slotIndex
            if (idx == 0) {
                doc.withPhotoUriAt(0, first)
                    .withSlotAdjust(0, PhotoSlotAdjust())
                    .copy(photoZoom = 1f, photoFocusX = 0.5f, photoFocusY = 0.5f)
            } else {
                doc.withPhotoUriAt(idx, first).withSlotAdjust(idx, PhotoSlotAdjust())
            }
        }
        is PhotoBucketRequest.MultiFrame -> {
            val maxSlots = request.maxSlots.coerceIn(1, 4)
            var updated = doc
            val emptyIndices = (0 until maxSlots).filter { updated.photoUriAt(it).isNullOrBlank() }
            val targetIndices = if (emptyIndices.size >= selectedUris.size) {
                emptyIndices
            } else {
                for (i in 0 until maxSlots) {
                    updated = updated.withPhotoUriAt(i, null).withSlotAdjust(i, PhotoSlotAdjust())
                }
                (0 until maxSlots).toList()
            }
            var assigned = 0
            for (u in selectedUris) {
                if (assigned >= targetIndices.size) break
                val slotIdx = targetIndices[assigned]
                updated = updated.withPhotoUriAt(slotIdx, u).withSlotAdjust(slotIdx, PhotoSlotAdjust())
                assigned++
            }
            updated
        }
        is PhotoBucketRequest.Cutout -> {
            if (!PostEngine.hasTransparency(first)) {
                Toast.makeText(
                    context,
                    "Note: This picture has a solid background. Transparent PNGs work best for cut-outs.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            doc.copy(cutoutUri = first, cutoutScale = 1f, cutoutX = 0.5f, cutoutY = 0.94f)
        }
        is PhotoBucketRequest.Manage -> doc
    }
}

/**
 * iOS-style Local Storage Bucket Bottom Sheet.
 * Shows the 3 local folders (Backgrounds, Frame Photos, Cut-outs) BEFORE opening the system gallery picker.
 * Users can:
 * 1. Tap any uploaded image in the bucket to use it right away.
 * 2. Tap "Upload to Folder" to batch-import brand photos from their gallery into the app's persistent folder.
 * 3. Tap "From Gallery" to open the phone's gallery picker directly (with optional auto-save into the current folder).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostBucketPickerSheet(
    request: PhotoBucketRequest,
    onDismiss: () -> Unit,
    onApplyUris: (List<String>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var activeFolder by remember(request) { mutableStateOf(request.defaultFolder) }
    var refreshTick by remember { mutableStateOf(0) }
    var saveGalleryPickToFolder by remember { mutableStateOf(true) }
    var deleteMode by remember { mutableStateOf(false) }

    val multiSelectLimit = when (request) {
        is PhotoBucketRequest.MultiFrame -> request.maxSlots.coerceIn(1, 4)
        else -> 1
    }
    val isManageOnly = request is PhotoBucketRequest.Manage
    val selectedUris = remember(request, activeFolder) { mutableStateListOf<String>() }

    @Suppress("ProduceStateDoesNotAssignValue")
    val items by produceState<List<BucketPhotoItem>>(emptyList(), activeFolder, refreshTick) {
        this.value = withContext(Dispatchers.IO) {
            PostPhotoBuckets.list(context, activeFolder)
        }
    }

    @Suppress("ProduceStateDoesNotAssignValue")
    val folderCounts by produceState<Map<PhotoBucketFolder, Int>>(emptyMap(), refreshTick) {
        this.value = withContext(Dispatchers.IO) {
            PostPhotoBuckets.counts(context)
        }
    }

    // Batch upload into the active folder without closing the sheet
    val uploadToFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val imported = withContext(Dispatchers.IO) {
                    uris.mapNotNull { u -> PostPhotoBuckets.importToBucket(context, activeFolder, u) }
                }
                refreshTick++
                if (imported.isNotEmpty()) {
                    Toast.makeText(
                        context,
                        "Uploaded ${imported.size} photo(s) to ${activeFolder.shortTitle}",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(context, "Could not read selected image(s)", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Pick single photo from system gallery and apply immediately
    val pickSingleFromGalleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val stored = withContext(Dispatchers.IO) {
                    if (saveGalleryPickToFolder) {
                        PostPhotoBuckets.importToBucket(context, activeFolder, uri)
                    } else {
                        if (request is PhotoBucketRequest.Cutout) {
                            PostEngine.importCutout(context, uri)
                        } else {
                            PostStore.importPhoto(context, uri)
                        }
                    }
                }
                if (stored != null) {
                    refreshTick++
                    onApplyUris(listOf(stored))
                    onDismiss()
                } else {
                    Toast.makeText(context, "That file is not a readable image", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Pick multiple photos from system gallery and apply immediately
    val pickMultiFromGalleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val storedList = withContext(Dispatchers.IO) {
                    uris.take(multiSelectLimit).mapNotNull { u ->
                        if (saveGalleryPickToFolder) {
                            PostPhotoBuckets.importToBucket(context, activeFolder, u)
                        } else {
                            PostStore.importPhoto(context, u)
                        }
                    }
                }
                if (storedList.isNotEmpty()) {
                    refreshTick++
                    onApplyUris(storedList)
                    onDismiss()
                } else {
                    Toast.makeText(context, "Could not import selected photo(s)", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PostPalette.Surface,
        contentColor = PostPalette.Text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    val headerTitle = when (request) {
                        is PhotoBucketRequest.Background -> "Select Background Image"
                        is PhotoBucketRequest.SingleFrame -> "Select Frame Image (Photo ${request.slotIndex + 1})"
                        is PhotoBucketRequest.MultiFrame -> "Select 1–${request.maxSlots} Frame Images"
                        is PhotoBucketRequest.Cutout -> "Select Cut-out Subject (PNG)"
                        is PhotoBucketRequest.Manage -> "Brand Photo Folders"
                    }
                    Text(
                        text = headerTitle,
                        color = PostPalette.Text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activeFolder.subtitle,
                        color = PostPalette.Muted,
                        fontSize = 12.sp
                    )
                }
                if (items.isNotEmpty()) {
                    CompactChip(
                        label = if (deleteMode) "Done" else "Manage",
                        icon = if (deleteMode) Icons.Outlined.Check else Icons.Outlined.DeleteOutline,
                        selected = deleteMode,
                        onClick = { deleteMode = !deleteMode }
                    )
                    Spacer(Modifier.width(6.dp))
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = PostPalette.Muted)
                }
            }

            // 3 Folder Switcher Tabs (Backgrounds | Frames | Cut-outs)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PhotoBucketFolder.values().forEach { folder ->
                    val count = folderCounts[folder] ?: 0
                    val isSelected = activeFolder == folder
                    CompactChip(
                        label = "${folder.shortTitle} ($count)",
                        icon = folder.icon,
                        selected = isSelected,
                        onClick = {
                            activeFolder = folder
                            selectedUris.clear()
                        }
                    )
                }
            }

            // Top Action Bar: Upload to Folder & Open Phone Gallery
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(PostPalette.Card)
                    .border(1.dp, PostPalette.Line, RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactButton(
                        label = "Upload to ${activeFolder.shortTitle}",
                        icon = Icons.Outlined.AddPhotoAlternate,
                        primary = isManageOnly || items.isEmpty(),
                        modifier = Modifier.weight(1f),
                        onClick = { uploadToFolderLauncher.launch(arrayOf("image/*")) }
                    )
                    if (!isManageOnly) {
                        CompactButton(
                            label = "From Gallery",
                            icon = Icons.Outlined.PhotoLibrary,
                            primary = items.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (multiSelectLimit > 1) {
                                    pickMultiFromGalleryLauncher.launch(arrayOf("image/*"))
                                } else {
                                    pickSingleFromGalleryLauncher.launch(arrayOf("image/*"))
                                }
                            }
                        )
                    }
                }
                if (!isManageOnly) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "When picking from Gallery, also save a copy in ${activeFolder.shortTitle}",
                            color = PostPalette.Muted,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        CompactChip(
                            label = if (saveGalleryPickToFolder) "Auto-save ON" else "One-off",
                            selected = saveGalleryPickToFolder,
                            onClick = { saveGalleryPickToFolder = !saveGalleryPickToFolder }
                        )
                    }
                }
            }

            // Folder Grid Content
            AnimatedContent(
                targetState = activeFolder to items.isEmpty(),
                transitionSpec = {
                    fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) togetherWith
                        fadeOut(spring(stiffness = Spring.StiffnessMedium))
                },
                label = "bucketGridState"
            ) { (folder, isEmpty) ->
                if (isEmpty) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PostPalette.Ink)
                            .border(1.dp, PostPalette.Line, RoundedCornerShape(14.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = folder.icon,
                            contentDescription = null,
                            tint = PostPalette.Mint,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Your ${folder.title} folder is empty",
                            color = PostPalette.Text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Upload your recurring brand ${folder.shortTitle.lowercase()} once so they're always here without scrolling your phone gallery.",
                            color = PostPalette.Muted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactButton(
                                label = "Upload ${folder.shortTitle}",
                                icon = Icons.Outlined.AddPhotoAlternate,
                                primary = true,
                                onClick = { uploadToFolderLauncher.launch(arrayOf("image/*")) }
                            )
                            if (!isManageOnly) {
                                CompactButton(
                                    label = "Browse Gallery",
                                    icon = Icons.Outlined.PhotoLibrary,
                                    onClick = {
                                        if (multiSelectLimit > 1) {
                                            pickMultiFromGalleryLauncher.launch(arrayOf("image/*"))
                                        } else {
                                            pickSingleFromGalleryLauncher.launch(arrayOf("image/*"))
                                        }
                                    }
                                )
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = 380.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items, key = { it.uriString }) { item ->
                            val selectedIndex = selectedUris.indexOf(item.uriString)
                            val isSelected = selectedIndex >= 0
                            BucketPhotoThumbCard(
                                item = item,
                                isSelected = isSelected,
                                selectionBadge = if (multiSelectLimit > 1 && isSelected) "${selectedIndex + 1}" else null,
                                showDeleteBadge = deleteMode || isManageOnly,
                                onClick = {
                                    if (deleteMode) {
                                        if (PostPhotoBuckets.deleteFromBucket(item)) {
                                            selectedUris.remove(item.uriString)
                                            refreshTick++
                                        }
                                    } else if (isManageOnly) {
                                        Toast.makeText(
                                            context,
                                            "Saved in ${folder.shortTitle}. Tap Manage to delete or pick it in Studio.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else if (multiSelectLimit > 1) {
                                        if (isSelected) {
                                            selectedUris.remove(item.uriString)
                                        } else if (selectedUris.size < multiSelectLimit) {
                                            selectedUris.add(item.uriString)
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "You can select up to $multiSelectLimit photos for this template",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    } else {
                                        onApplyUris(listOf(item.uriString))
                                        onDismiss()
                                    }
                                },
                                onDelete = {
                                    if (PostPhotoBuckets.deleteFromBucket(item)) {
                                        selectedUris.remove(item.uriString)
                                        refreshTick++
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Multi-select confirmation bar (when picking 1..N frame photos)
            if (!isManageOnly && multiSelectLimit > 1 && items.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedUris.isEmpty()) {
                            "Tap 1 to $multiSelectLimit photos above"
                        } else {
                            "${selectedUris.size} of $multiSelectLimit selected"
                        },
                        color = if (selectedUris.isEmpty()) PostPalette.Muted else PostPalette.Mint,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (selectedUris.isNotEmpty()) {
                            CompactButton(
                                label = "Clear",
                                onClick = { selectedUris.clear() }
                            )
                        }
                        CompactButton(
                            label = if (selectedUris.isEmpty()) "Select photos" else "Use ${selectedUris.size} photo(s)",
                            icon = Icons.Outlined.Check,
                            primary = selectedUris.isNotEmpty(),
                            onClick = {
                                if (selectedUris.isNotEmpty()) {
                                    onApplyUris(selectedUris.toList())
                                    onDismiss()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BucketPhotoThumbCard(
    item: BucketPhotoItem,
    isSelected: Boolean,
    selectionBadge: String?,
    showDeleteBadge: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    @Suppress("ProduceStateDoesNotAssignValue")
    val thumb by produceState<Bitmap?>(null, item.uriString) {
        this.value = withContext(Dispatchers.IO) {
            PostImageCache.get(context, item.uriString, 320)
        }
    }
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "bucketThumbScale"
    )
    val borderColor = if (isSelected) PostPalette.Mint else PostPalette.Line
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(if (item.folder == PhotoBucketFolder.CUTOUTS) Color(0xFF141E2B) else PostPalette.Ink)
            .border(borderWidth, borderColor, shape)
            .iosBounceClick(pressedScale = 0.94f, onClick = onClick)
    ) {
        val bmp = thumb
        if (bmp != null && !bmp.isRecycled) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = item.folder.title,
                contentScale = if (item.folder == PhotoBucketFolder.CUTOUTS) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (item.folder == PhotoBucketFolder.CUTOUTS) 6.dp else 0.dp)
            )
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("...", color = PostPalette.Muted, fontSize = 11.sp)
            }
        }

        // Folder type badge in bottom-left for Cut-outs
        if (item.folder == PhotoBucketFolder.CUTOUTS) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xAA0A1017))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text("PNG", color = PostPalette.Mint, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Selection badge
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(PostPalette.Mint),
                contentAlignment = Alignment.Center
            ) {
                if (selectionBadge != null) {
                    Text(
                        text = selectionBadge,
                        color = PostPalette.Ink,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "Selected",
                        tint = PostPalette.Ink,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // Delete button badge
        if (showDeleteBadge) {
            val dangerColor = Color(0xFFFF6B81)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color(0xCC1B0B10))
                    .border(1.dp, dangerColor, CircleShape)
                    .iosBounceClick(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Delete from folder",
                    tint = dangerColor,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

/**
 * Embedded panel for the Brand screen ("Brand photos" tab) so the user can upload and manage
 * their 3 folders (Backgrounds, Frame Photos, Cut-outs) directly inside the Brand workspace.
 */
@Composable
fun BrandPhotoBucketsPanel() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activeFolder by remember { mutableStateOf(PhotoBucketFolder.BACKGROUNDS) }
    var refreshTick by remember { mutableStateOf(0) }
    var fullSheetFolder by remember { mutableStateOf<PhotoBucketFolder?>(null) }

    @Suppress("ProduceStateDoesNotAssignValue")
    val counts by produceState<Map<PhotoBucketFolder, Int>>(emptyMap(), refreshTick) {
        this.value = withContext(Dispatchers.IO) {
            PostPhotoBuckets.counts(context)
        }
    }

    @Suppress("ProduceStateDoesNotAssignValue")
    val items by produceState<List<BucketPhotoItem>>(emptyList(), activeFolder, refreshTick) {
        this.value = withContext(Dispatchers.IO) {
            PostPhotoBuckets.list(context, activeFolder)
        }
    }

    val batchUploadLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val imported = withContext(Dispatchers.IO) {
                    uris.mapNotNull { u -> PostPhotoBuckets.importToBucket(context, activeFolder, u) }
                }
                refreshTick++
                if (imported.isNotEmpty()) {
                    Toast.makeText(
                        context,
                        "Added ${imported.size} photo(s) to ${activeFolder.shortTitle}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Upload your recurring brand Backgrounds, Frame photos, and Cut-out PNGs here. Studio photo pickers open these folders first.",
            color = PostPalette.Muted,
            fontSize = 12.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PhotoBucketFolder.values().forEach { folder ->
                val count = counts[folder] ?: 0
                CompactChip(
                    label = "${folder.shortTitle} ($count)",
                    icon = folder.icon,
                    selected = activeFolder == folder,
                    onClick = { activeFolder = folder }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactButton(
                label = "Upload to ${activeFolder.shortTitle}",
                icon = Icons.Outlined.AddPhotoAlternate,
                primary = true,
                onClick = { batchUploadLauncher.launch(arrayOf("image/*")) }
            )
            CompactButton(
                label = "Open Folder View",
                icon = Icons.Outlined.FolderSpecial,
                onClick = { fullSheetFolder = activeFolder }
            )
        }

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(PostPalette.Card)
                    .border(1.dp, PostPalette.Line, RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "No ${activeFolder.shortTitle.lowercase()} uploaded yet. Tap 'Upload to ${activeFolder.shortTitle}' to add photos from your gallery.",
                    color = PostPalette.Muted,
                    fontSize = 12.sp
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items.forEach { item ->
                    Box(modifier = Modifier.size(74.dp)) {
                        BucketPhotoThumbCard(
                            item = item,
                            isSelected = false,
                            selectionBadge = null,
                            showDeleteBadge = true,
                            onClick = { fullSheetFolder = activeFolder },
                            onDelete = {
                                if (PostPhotoBuckets.deleteFromBucket(item)) {
                                    refreshTick++
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    fullSheetFolder?.let { folder ->
        PostBucketPickerSheet(
            request = PhotoBucketRequest.Manage(folder),
            onDismiss = {
                fullSheetFolder = null
                refreshTick++
            },
            onApplyUris = {}
        )
    }
}
