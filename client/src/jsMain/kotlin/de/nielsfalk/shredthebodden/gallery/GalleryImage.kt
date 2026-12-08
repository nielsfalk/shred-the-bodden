package de.nielsfalk.shredthebodden.gallery

import kotlinx.serialization.Serializable

@Serializable
data class ImageManifest(val images: List<GalleryImage>)

@Serializable
data class GalleryImage(
    val name: String,
    val thumbnail: String,
    val full: String,
)

/**
 * Applies the curated order from `images/gallery-order.json`, which
 * `images/build-images.kts` writes. Images missing from the order file keep
 * their manifest position at the end so a newly added design still shows up.
 */
fun orderedGalleryImages(images: List<GalleryImage>, order: List<String>): List<GalleryImage> {
    val byName = images.associateBy { it.name }
    val ordered = order.mapNotNull { byName[it] }
    val orderedNames = ordered.mapTo(HashSet()) { it.name }
    return ordered + images.filterNot { it.name in orderedNames }
}

fun nextImageIndex(current: Int, count: Int): Int =
    if (count <= 0) 0 else (current + 1) % count

fun previousImageIndex(current: Int, count: Int): Int =
    if (count <= 0) 0 else (current - 1 + count) % count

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
