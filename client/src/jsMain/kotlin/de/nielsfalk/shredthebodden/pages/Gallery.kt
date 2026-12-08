package de.nielsfalk.shredthebodden.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.navigation.BasePath
import com.varabyte.kobweb.silk.components.graphics.Image
import com.varabyte.kobweb.silk.components.graphics.ImageLoading
import com.varabyte.kobweb.silk.components.layout.SimpleGrid
import com.varabyte.kobweb.silk.components.layout.numColumns
import com.varabyte.kobweb.silk.components.text.SpanText
import de.nielsfalk.shredthebodden.gallery.GalleryImage
import de.nielsfalk.shredthebodden.gallery.ImageManifest
import de.nielsfalk.shredthebodden.gallery.imageDescription
import de.nielsfalk.shredthebodden.ui.Theme
import kotlinx.browser.window
import kotlinx.coroutines.await
import kotlinx.serialization.json.Json
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px

private val galleryJson = Json { ignoreUnknownKeys = true }

@Page
@Composable
fun GalleryPage() {
    var images by remember { mutableStateOf<List<GalleryImage>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val response = window.fetch(BasePath.prependTo("/images.json")).await()
            if (!response.ok) {
                error = "Could not load the gallery (HTTP ${response.status.toInt()})."
            } else {
                images = galleryJson
                    .decodeFromString<ImageManifest>(response.text().await())
                    .images
            }
        } catch (_: Throwable) {
            error = "Could not load the gallery."
        } finally {
            loading = false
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
                "The static grid is here. Sorting, full-size view, and voting arrive in T04 and T05.",
                modifier = Modifier.color(Theme.muted).fontSize(1.05.cssRem),
            )
        }
        when {
            loading -> SpanText("Loading gallery…", modifier = Modifier.color(Theme.muted))
            error != null -> SpanText(error.orEmpty(), modifier = Modifier.color(Theme.neonMagenta))
            else -> SimpleGrid(
                numColumns = numColumns(1, sm = 2, md = 3, lg = 4),
                modifier = Modifier.fillMaxWidth().maxWidth(1400.px).gap(1.cssRem),
            ) {
                images.forEach { image ->
                    Image(
                        src = image.thumbnail,
                        description = imageDescription(image.name),
                        modifier = Modifier.width(100.percent).borderRadius(0.75.cssRem),
                        loading = ImageLoading.Lazy,
                    )
                }
            }
        }
    }
}
