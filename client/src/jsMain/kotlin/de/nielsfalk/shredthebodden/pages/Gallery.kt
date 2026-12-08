package de.nielsfalk.shredthebodden.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.css.Cursor
import com.varabyte.kobweb.compose.css.ObjectFit
import com.varabyte.kobweb.compose.css.Overflow
import com.varabyte.kobweb.compose.foundation.layout.Arrangement
import com.varabyte.kobweb.compose.foundation.layout.Box
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.cursor
import com.varabyte.kobweb.compose.ui.modifiers.display
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxSize
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.height
import com.varabyte.kobweb.compose.ui.modifiers.letterSpacing
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.objectFit
import com.varabyte.kobweb.compose.ui.modifiers.onClick
import com.varabyte.kobweb.compose.ui.modifiers.overflow
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.position
import com.varabyte.kobweb.compose.ui.modifiers.setVariable
import com.varabyte.kobweb.compose.ui.modifiers.top
import com.varabyte.kobweb.compose.ui.modifiers.left
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.compose.ui.modifiers.zIndex
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.silk.components.forms.Button
import com.varabyte.kobweb.silk.components.forms.ButtonSize
import com.varabyte.kobweb.silk.components.forms.ButtonVars
import com.varabyte.kobweb.silk.components.graphics.Image
import com.varabyte.kobweb.silk.components.graphics.ImageLoading
import com.varabyte.kobweb.silk.components.layout.SimpleGrid
import com.varabyte.kobweb.silk.components.layout.numColumns
import com.varabyte.kobweb.silk.components.text.SpanText
import de.nielsfalk.shredthebodden.gallery.GalleryImage
import de.nielsfalk.shredthebodden.gallery.ImageManifest
import de.nielsfalk.shredthebodden.gallery.imageDescription
import de.nielsfalk.shredthebodden.gallery.nextImageIndex
import de.nielsfalk.shredthebodden.gallery.orderedGalleryImages
import de.nielsfalk.shredthebodden.components.AiGeneratedNote
import de.nielsfalk.shredthebodden.gallery.previousImageIndex
import de.nielsfalk.shredthebodden.shared.SiteText
import de.nielsfalk.shredthebodden.ui.Theme
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.await
import kotlinx.serialization.json.Json
import org.jetbrains.compose.web.css.DisplayStyle
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.Position
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.css.vh
import org.w3c.dom.HTMLAnchorElement

private val galleryJson = Json { ignoreUnknownKeys = true }

@Page
@Composable
fun GalleryPage() {
    var images by remember { mutableStateOf<List<GalleryImage>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        try {
            val response = window.fetch(BasePath.prependTo("/images.json")).await()
            if (!response.ok) {
                error = "Could not load the gallery (HTTP ${response.status.toInt()})."
            } else {
                val manifest = galleryJson.decodeFromString<ImageManifest>(response.text().await())
                images = orderedGalleryImages(manifest.images, loadGalleryOrder())
            }
        } catch (_: Throwable) {
            error = "Could not load the gallery."
        } finally {
            loading = false
        }
    }

    DisposableEffect(selectedIndex) {
        if (selectedIndex == null) {
            return@DisposableEffect onDispose {}
        }

        val body = document.body
        val previousOverflow = body?.style?.getPropertyValue("overflow").orEmpty()
        body?.style?.setProperty("overflow", "hidden")

        val previousOnKeyDown = window.onkeydown
        window.onkeydown = { event ->
            when (event.key) {
                "Escape" -> {
                    selectedIndex = null
                    event.preventDefault()
                }
                "ArrowLeft" -> {
                    selectedIndex = previousImageIndex(selectedIndex ?: 0, images.size)
                    event.preventDefault()
                }
                "ArrowRight" -> {
                    selectedIndex = nextImageIndex(selectedIndex ?: 0, images.size)
                    event.preventDefault()
                }
            }
        }

        onDispose {
            window.onkeydown = previousOnKeyDown
            if (previousOverflow.isEmpty()) {
                body?.style?.removeProperty("overflow")
            } else {
                body?.style?.setProperty("overflow", previousOverflow)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(2.cssRem).gap(1.5.cssRem),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.fillMaxWidth().maxWidth(1400.px).gap(0.5.cssRem)) {
            SpanText(
                "Gallery",
                modifier = Modifier.fontSize(2.5.cssRem).fontWeight(800).color(Theme.neonGreen),
            )
            SpanText(
                "Green-tagged favourites first, then the newest designs. Click a thumbnail to view it full size.",
                modifier = Modifier.color(Theme.muted).fontSize(1.05.cssRem),
            )
            AiGeneratedNote(SiteText.aiGallery)
        }
        when {
            loading -> SpanText("Loading gallery…", modifier = Modifier.color(Theme.muted))
            error != null -> SpanText(error.orEmpty(), modifier = Modifier.color(Theme.neonMagenta))
            else -> SimpleGrid(
                numColumns = numColumns(1, sm = 2, md = 3, lg = 4),
                modifier = Modifier.fillMaxWidth().maxWidth(1400.px).gap(1.cssRem),
            ) {
                images.forEachIndexed { index, image ->
                    Thumbnail(image = image, onClick = { selectedIndex = index })
                }
            }
        }
    }

    selectedIndex?.let { index ->
        FullSizeViewer(
            images = images,
            index = index,
            onClose = { selectedIndex = null },
            onSelect = { selectedIndex = it },
        )
    }
}

private suspend fun loadGalleryOrder(): List<String> =
    try {
        val response = window.fetch(BasePath.prependTo("/images/gallery-order.json")).await()
        if (response.ok) {
            galleryJson.decodeFromString<List<String>>(response.text().await())
        } else {
            emptyList()
        }
    } catch (_: Throwable) {
        emptyList()
    }

@Composable
private fun Thumbnail(image: GalleryImage, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(100.percent)
            .borderRadius(0.75.cssRem)
            .overflow(Overflow.Hidden)
            .border(1.px, LineStyle.Solid, Theme.border)
            .cursor(Cursor.Pointer)
            .onClick { onClick() },
    ) {
        Image(
            src = image.thumbnail,
            description = imageDescription(image.name),
            modifier = Modifier.width(100.percent).display(DisplayStyle.Block),
            loading = ImageLoading.Lazy,
        )
    }
}

@Composable
private fun FullSizeViewer(
    images: List<GalleryImage>,
    index: Int,
    onClose: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val image = images[index]

    Box(
        modifier = Modifier
            .position(Position.Fixed)
            .top(0.px)
            .left(0.px)
            .fillMaxSize()
            .backgroundColor(Theme.background.copyf(alpha = 0.96f))
            .zIndex(1000)
            .onClick { onClose() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .width(100.percent)
                .maxWidth(1500.px)
                .padding(1.cssRem)
                .gap(0.75.cssRem),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onClick { it.stopPropagation() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ViewerButton("Back", onClose)
                SpanText(
                    "${index + 1} / ${images.size}",
                    modifier = Modifier
                        .color(Theme.muted)
                        .fontSize(0.9.cssRem)
                        .fontWeight(700)
                        .letterSpacing(0.04.cssRem),
                )
            }
            Image(
                src = image.full,
                description = imageDescription(image.name),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.vh)
                    .objectFit(ObjectFit.Contain)
                    .borderRadius(0.75.cssRem)
                    .onClick { it.stopPropagation() },
                loading = ImageLoading.Eager,
            )
            AiGeneratedNote(SiteText.aiSingleImage)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onClick { it.stopPropagation() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(modifier = Modifier.gap(0.75.cssRem)) {
                    ViewerButton("‹ Previous", onClick = { onSelect(previousImageIndex(index, images.size)) })
                    ViewerButton("Download", onClick = { downloadImage(image.full) })
                    ViewerButton("Next ›", onClick = { onSelect(nextImageIndex(index, images.size)) })
                }
            }
        }
    }
}

/** Saves the image at [path] under its own file name. */
private fun downloadImage(path: String) {
    val link = document.createElement("a") as HTMLAnchorElement
    link.href = BasePath.prependTo(path)
    link.download = path.substringAfterLast('/')
    link.click()
}

@Composable
private fun ViewerButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = { onClick() },
        modifier = Modifier
            .setVariable(ButtonVars.BackgroundDefaultColor, Theme.surface)
            .setVariable(ButtonVars.BackgroundHoverColor, Theme.border)
            .setVariable(ButtonVars.BackgroundPressedColor, Theme.background)
            .setVariable(ButtonVars.Color, Theme.text)
            .setVariable(ButtonVars.BackgroundFocusColor, Theme.neonGreen)
            .border(1.px, LineStyle.Solid, Theme.border),
        size = ButtonSize.SM,
        focusBorderColor = Theme.neonGreen,
    ) {
        SpanText(text, modifier = Modifier.fontWeight(700))
    }
}
