package de.nielsfalk.shredthebodden.gallery

import kotlinx.serialization.Serializable

@Serializable
data class ImageManifest(val images: List<GalleryImage>)

@Serializable
data class GalleryImage(
    val name: String,
    val date: Long,
    val thumbnail: String,
    val jpg: String,
)

/**
 * Turns a generated image name such as `logo-52-grunge` into a readable
 * description for screen readers.
 */
fun imageDescription(name: String): String {
    val readable = name
        .replace('-', ' ')
        .replace('_', ' ')
        .replace(Regex("\\s+"), " ")
        .trim()
    return "Shred the Bodden design: $readable"
}
