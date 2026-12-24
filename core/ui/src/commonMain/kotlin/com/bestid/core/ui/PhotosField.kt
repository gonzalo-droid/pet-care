package com.bestid.core.ui

import com.bestid.core.ui.resources.photos_view
import com.bestid.core.ui.resources.photos_label
import com.bestid.core.ui.resources.photos_description
import com.bestid.core.ui.resources.photos_add
import com.bestid.core.ui.resources.photo_take
import com.bestid.core.ui.resources.photo_remove
import com.bestid.core.ui.resources.photo_gallery
import com.bestid.core.ui.resources.Res
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.bestid.core.designsystem.component.DashedButton
import com.bestid.core.designsystem.component.FieldLabelText
import com.bestid.core.designsystem.component.OptionsSheet
import com.bestid.core.designsystem.component.PhotoThumb
import com.bestid.core.designsystem.component.SheetOption
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.domain.usecase.ImportPhotos
import com.bestid.core.domain.usecase.ImportedPhotos
import com.bestid.core.model.Photo
import com.bestid.core.platform.image.ImagePickerResult
import com.bestid.core.platform.image.rememberImagePickerLauncher
import com.bestid.core.platform.image.rememberOpenAppSettings
import org.jetbrains.compose.resources.stringResource

/** Fotos que puede llevar un registro de salud o un documento. */
const val MAX_RECORD_PHOTOS = 6

/** Las fotos de un formulario: se importan al elegirlas y se asocian al guardar. */
data class PhotosState(
    val photos: List<Photo> = emptyList(),
    val importing: Boolean = false,
    val failed: Int = 0,
    val cameraDenied: Boolean = false,
)

/** Procesa lo que devolvió la cámara o la galería. [update] recibe el estado mientras importa y al terminar. */
suspend fun ImportPhotos.into(state: PhotosState, result: ImagePickerResult, update: (PhotosState) -> Unit) {
    when (result) {
        ImagePickerResult.CameraDenied -> update(state.copy(cameraDenied = true))
        is ImagePickerResult.Picked -> {
            val images = result.images.take(MAX_RECORD_PHOTOS - state.photos.size)
            update(state.copy(importing = true, failed = 0, cameraDenied = false))
            val imported = attempt { invoke(images) }.getOrElse { ImportedPhotos(emptyList(), images.size) }
            update(PhotosState(state.photos + imported.photos, failed = imported.failed))
        }
    }
}

/** Fotos de un registro: miniaturas que se ven o se quitan, y "Agregar foto" con la cámara o la galería. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhotosField(state: PhotosState, onPicked: (ImagePickerResult) -> Unit, onRemove: (Photo) -> Unit, onOpen: (String) -> Unit) {
    val picker = rememberImagePickerLauncher(onPicked)
    val openSettings = rememberOpenAppSettings()
    var adding by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Photo?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
        FieldLabelText(stringResource(Res.string.photos_label), optional = true)
        if (state.photos.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs), verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.xs)) {
                state.photos.forEachIndexed { index, photo ->
                    PhotoThumb(photo.path, onClick = { selected = photo }, contentDescription = stringResource(Res.string.photos_description, index + 1))
                }
            }
        }
        if (state.photos.size < MAX_RECORD_PHOTOS) {
            DashedButton(stringResource(Res.string.photos_add), onClick = { adding = true }, icon = BestIdIcons.PhotoCamera, loading = state.importing)
        }
        if (state.cameraDenied) CameraDeniedCard(onOpenSettings = openSettings)
        if (state.failed > 0) PhotoFailedCard(state.failed)
    }
    if (adding) {
        OptionsSheet(
            title = stringResource(Res.string.photos_add),
            options = buildList {
                if (picker.canTakePhoto) add(SheetOption(stringResource(Res.string.photo_take), BestIdIcons.PhotoCamera) { picker.takePhoto() })
                add(SheetOption(stringResource(Res.string.photo_gallery), BestIdIcons.Image) { picker.pickFromGallery(MAX_RECORD_PHOTOS - state.photos.size) })
            },
            onDismiss = { adding = false },
        )
    }
    selected?.let { photo ->
        OptionsSheet(
            title = stringResource(Res.string.photos_description, state.photos.indexOf(photo) + 1),
            options = listOf(
                SheetOption(stringResource(Res.string.photos_view), BestIdIcons.Image) { onOpen(photo.path) },
                SheetOption(stringResource(Res.string.photo_remove), BestIdIcons.Delete, destructive = true) { onRemove(photo) },
            ),
            onDismiss = { selected = null },
        )
    }
}
