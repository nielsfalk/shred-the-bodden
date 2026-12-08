#!/usr/bin/env kotlin
// Generates derived images for the shred-the-bodden gallery.
//
//   original/* -> client/src/jsMain/resources/public/images/thumbnail/*
//                 336x180, black borders trimmed, aspect kept, padding
//   original/* -> client/src/jsMain/resources/public/images/full/*
//                 max 1920x1080, aspect kept, never upscaled
//
// Transparency is kept. An original with transparent pixels becomes a .png
// with transparent padding; every other original becomes a .jpg with black
// padding. Each output gets the original's creation and modification time and
// the original's macOS Finder tags. Files in thumbnail/ and full/ that have no
// matching file in original/ are deleted, so the folders always mirror the
// originals.
//
// The script also writes images/gallery-order.json: the default gallery order,
// with Finder-tagged "Green" images first, then the rest by creation date
// (newest first). The client reads that file instead of sorting on its own.
//
// Run with: kotlin shred-the-bodden/images/build-images.kts
// Override the source folder with: IMAGES_DIR=/path/to/images kotlin build-images.kts
// Override the output folder with: OUTPUT_DIR=/path/to/output kotlin build-images.kts

import java.awt.Color
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.BasicFileAttributes
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.system.exitProcess

System.setProperty("java.awt.headless", "true")

val thumbWidth = 336
val thumbHeight = 180
val maxFullSizeWidth = 1920
val maxFullSizeHeight = 1080
val jpegQuality = 0.9f
// For the PNG writer a lower quality value means stronger compression; 0 is the strongest.
val pngCompressionQuality = 0.0f
val blackThreshold = 24
val alphaThreshold = 16
val imageExtensions = setOf("png", "jpg", "jpeg", "bmp", "gif", "tif", "tiff")
val finderTagsAttribute = "com.apple.metadata:_kMDItemUserTags"
val xattrCommand = "/usr/bin/xattr"
val supportsFinderTags =
    System.getProperty("os.name").startsWith("Mac", ignoreCase = true) && File(xattrCommand).canExecute()
val orderFileName = "gallery-order.json"

/** One generated image, used to write the default gallery order. */
data class GalleryEntry(val name: String, val green: Boolean, val created: Long)

fun main() {
    val imagesDir = resolveImagesDir()
    val originalDir = File(imagesDir, "original")
    val outputDir = resolveOutputDir(imagesDir)
    val thumbnailDir = File(outputDir, "thumbnail").apply { mkdirs() }
    val fullSizeDir = File(outputDir, "full").apply { mkdirs() }

    println("Images folder: $imagesDir")

    val originals = originalDir.listFiles { file -> file.isFile && !file.isHidden }
        ?.sortedBy { it.name.lowercase() }
        .orEmpty()

    if (originals.isEmpty()) {
        println("No originals found in $originalDir - nothing to do.")
        return
    }

    val collisions = originals.groupBy { baseName(it) }.filterValues { it.size > 1 }
    if (collisions.isNotEmpty()) {
        collisions.forEach { (name, files) ->
            System.err.println("Output name collision for $name: ${files.joinToString { it.name }}")
        }
        exitProcess(1)
    }

    // Both possible file names count as expected until the format is known, so
    // a failed original never loses its existing output.
    val expectedNames = originals.flatMap { file -> OutputFormat.entries.map { outputName(file, it) } }.toMutableSet()

    var written = 0
    var failures = 0
    var transparentImages = 0
    val entries = mutableListOf<GalleryEntry>()

    originals.forEachIndexed { index, file ->
        val prefix = "[${index + 1}/${originals.size}] ${file.name}"
        try {
            if (file.extension.lowercase() !in imageExtensions) {
                throw IllegalArgumentException("unsupported file type '${file.extension}'")
            }
            val source = ImageIO.read(file)
                ?: throw IllegalArgumentException("no image reader available for this file")

            val format = outputFormat(source)
            val transparent = format == OutputFormat.PNG
            val name = outputName(file, format)
            expectedNames.remove(outputName(file, format.other()))

            val thumbnail = createThumbnail(source, transparent)
            writeImage(thumbnail, File(thumbnailDir, name))

            val fullSize = createFullSize(source, transparent)
            writeImage(fullSize, File(fullSizeDir, name))

            val sourceAttributes = Files.readAttributes(file.toPath(), BasicFileAttributes::class.java)
            applyTimestamps(File(thumbnailDir, name), sourceAttributes)
            applyTimestamps(File(fullSizeDir, name), sourceAttributes)

            val finderTags = readFinderTags(file)
            applyFinderTags(File(thumbnailDir, name), finderTags)
            applyFinderTags(File(fullSizeDir, name), finderTags)

            val created = sourceAttributes.creationTime().toMillis()
                .takeIf { it > 0 }
                ?: sourceAttributes.lastModifiedTime().toMillis()
            entries += GalleryEntry(
                name = baseName(file),
                green = hasGreenTag(finderTags),
                created = created,
            )

            written++
            if (transparent) transparentImages++
            println(
                "$prefix -> $name  ok " +
                    "(${source.width}x${source.height} -> thumb ${thumbnail.width}x${thumbnail.height}, " +
                    "full ${fullSize.width}x${fullSize.height}, ${if (transparent) "transparent" else "opaque"})",
            )
        } catch (e: Exception) {
            failures++
            println("$prefix  FAILED: ${e.message}")
        }
    }

    val deleted = listOf(thumbnailDir, fullSizeDir).sumOf { dir -> deleteStale(dir, expectedNames) }
    val orderFile = File(outputDir, orderFileName)
    writeGalleryOrder(orderFile, entries)

    println()
    println(
        "Done: $written/${originals.size} originals processed, " +
            "$deleted stale file(s) deleted, $failures failure(s).",
    )
    println("Order: ${entries.count { it.green }} green first, then newest by creation date -> $orderFile")
    println("Format: $transparentImages with transparency as png, ${written - transparentImages} as jpg")
    if (failures > 0) exitProcess(1)
}

/** Output format of a derived image: PNG keeps transparency, JPEG is smaller for opaque images. */
enum class OutputFormat(val extension: String) {
    JPG("jpg"),
    PNG("png"),
    ;

    fun other(): OutputFormat = if (this == JPG) PNG else JPG
}

fun baseName(file: File): String = file.nameWithoutExtension

fun outputName(file: File, format: OutputFormat): String = "${baseName(file)}.${format.extension}"

/** PNG when the image has any pixel that is not fully opaque; JPEG otherwise. */
fun outputFormat(source: BufferedImage): OutputFormat {
    if (!source.colorModel.hasAlpha()) return OutputFormat.JPG
    val row = IntArray(source.width)
    for (y in 0 until source.height) {
        source.getRGB(0, y, source.width, 1, row, 0, source.width)
        if (row.any { it ushr 24 != 255 }) return OutputFormat.PNG
    }
    return OutputFormat.JPG
}

fun resolveImagesDir(): File {
    val override = System.getenv("IMAGES_DIR")
    if (!override.isNullOrBlank()) return File(override).absoluteFile

    val cwd = File(System.getProperty("user.dir")).absoluteFile
    val candidates = listOf(
        cwd,
        File(cwd, "images"),
        File(cwd, "shred-the-bodden/images"),
        cwd.parentFile?.let { File(it, "shred-the-bodden/images") } ?: cwd,
    )
    return candidates.firstOrNull { File(it, "original").isDirectory }
        ?: error("Could not find an 'original' folder. Run from the repo root or set IMAGES_DIR.")
}

/** Derived images live in the Kobweb client's public resources so they ship with the site. */
fun resolveOutputDir(imagesDir: File): File {
    val override = System.getenv("OUTPUT_DIR")
    if (!override.isNullOrBlank()) return File(override).absoluteFile
    return File(imagesDir.parentFile, "client/src/jsMain/resources/public/images").absoluteFile
}

/**
 * 336x180: trim the black or transparent border, scale to fit (upscaling if
 * needed), pad. The padding is transparent for a [transparent] image and black
 * otherwise.
 */
fun createThumbnail(source: BufferedImage, transparent: Boolean): BufferedImage {
    val trimmed = trimBlackBorder(source)
    val scaled = scaleToFit(trimmed, thumbWidth, thumbHeight, allowUpscale = true)

    val canvas =
        BufferedImage(thumbWidth, thumbHeight, if (transparent) BufferedImage.TYPE_INT_ARGB else BufferedImage.TYPE_INT_RGB)
    val g = canvas.createGraphics()
    try {
        if (!transparent) {
            g.color = Color.BLACK
            g.fillRect(0, 0, thumbWidth, thumbHeight)
        }
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.drawImage(scaled, (thumbWidth - scaled.width) / 2, (thumbHeight - scaled.height) / 2, null)
    } finally {
        g.dispose()
    }
    return canvas
}

/** Up to 1920x1080, aspect kept, never upscaled; transparency is kept or flattened onto black. */
fun createFullSize(source: BufferedImage, transparent: Boolean): BufferedImage {
    val trimmed = trimBlackBorder(source)
    val scaled = scaleToFit(trimmed, maxFullSizeWidth, maxFullSizeHeight, allowUpscale = false)

    val image =
        BufferedImage(scaled.width, scaled.height, if (transparent) BufferedImage.TYPE_INT_ARGB else BufferedImage.TYPE_INT_RGB)
    val g = image.createGraphics()
    try {
        if (!transparent) {
            g.color = Color.BLACK
            g.fillRect(0, 0, scaled.width, scaled.height)
        }
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
        g.drawImage(scaled, 0, 0, null)
    } finally {
        g.dispose()
    }
    return image
}

fun scaleToFit(source: BufferedImage, maxWidth: Int, maxHeight: Int, allowUpscale: Boolean): BufferedImage {
    val ratio = min(maxWidth.toDouble() / source.width, maxHeight.toDouble() / source.height)
    val scale = if (allowUpscale) ratio else min(1.0, ratio)
    val targetWidth = max(1, min(maxWidth, (source.width * scale).roundToInt()))
    val targetHeight = max(1, min(maxHeight, (source.height * scale).roundToInt()))
    if (targetWidth == source.width && targetHeight == source.height) return source
    return scaleSmooth(source, targetWidth, targetHeight)
}

/** Progressive halving keeps downscaled images sharp and free of aliasing. */
fun scaleSmooth(source: BufferedImage, targetWidth: Int, targetHeight: Int): BufferedImage {
    var current = source
    var width = source.width
    var height = source.height
    while (width > targetWidth * 2 || height > targetHeight * 2) {
        width = max(targetWidth, width / 2)
        height = max(targetHeight, height / 2)
        current = drawScaled(current, width, height, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
    }
    return drawScaled(current, targetWidth, targetHeight, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
}

fun drawScaled(source: BufferedImage, width: Int, height: Int, interpolation: Any): BufferedImage {
    val out = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
    val g = out.createGraphics()
    try {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolation)
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
        g.drawImage(source, 0, 0, width, height, null)
    } finally {
        g.dispose()
    }
    return out
}

/**
 * Removes rows and columns that are entirely black/transparent on the outside.
 * Returns the source unchanged when there is nothing to trim or the image is
 * completely black.
 */
fun trimBlackBorder(source: BufferedImage): BufferedImage {
    val width = source.width
    val height = source.height
    val row = IntArray(width)

    var top = -1
    var bottom = -1
    var left = width
    var right = -1

    for (y in 0 until height) {
        source.getRGB(0, y, width, 1, row, 0, width)
        var first = -1
        var last = -1
        for (x in 0 until width) {
            if (!isBlack(row[x])) {
                if (first < 0) first = x
                last = x
            }
        }
        if (first >= 0) {
            if (top < 0) top = y
            bottom = y
            if (first < left) left = first
            if (last > right) right = last
        }
    }

    if (top < 0 || bottom < top || left > right) return source
    if (left == 0 && top == 0 && right == width - 1 && bottom == height - 1) return source

    return source.getSubimage(left, top, right - left + 1, bottom - top + 1)
}

fun isBlack(argb: Int): Boolean {
    val alpha = argb ushr 24 and 0xff
    if (alpha <= alphaThreshold) return true
    val red = argb ushr 16 and 0xff
    val green = argb ushr 8 and 0xff
    val blue = argb and 0xff
    return red <= blackThreshold && green <= blackThreshold && blue <= blackThreshold
}

/** Writes a JPEG with the configured quality or a PNG with the strongest compression. */
fun writeImage(image: BufferedImage, target: File) {
    val isPng = target.extension.equals("png", ignoreCase = true)
    val writer = ImageIO.getImageWritersByFormatName(if (isPng) "png" else "jpeg").next()
    val temp = File(target.parentFile, target.name + ".tmp")
    try {
        ImageIO.createImageOutputStream(temp).use { output ->
            writer.output = output
            val param = writer.defaultWriteParam
            param.compressionMode = ImageWriteParam.MODE_EXPLICIT
            param.compressionQuality = if (isPng) pngCompressionQuality else jpegQuality
            writer.write(null, IIOImage(image, null, null), param)
        }
        try {
            Files.move(
                temp.toPath(),
                target.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE,
            )
        } catch (_: Exception) {
            Files.move(temp.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    } finally {
        writer.dispose()
        temp.delete()
    }
}

/** Gives [target] the original's creation and modification time. */
fun applyTimestamps(target: File, source: BasicFileAttributes) {
    val path = target.toPath()
    Files.setLastModifiedTime(path, source.lastModifiedTime())
    try {
        Files.setAttribute(path, "creationTime", source.creationTime())
    } catch (_: Exception) {
        // Creation time is not settable on every file system; modification time still matches.
    }
}

/** Reads the raw Finder tag property list so it can be copied byte for byte. */
fun readFinderTags(source: File): ByteArray? {
    if (!supportsFinderTags) return null
    val hex = runCommand(xattrCommand, "-px", finderTagsAttribute, source.path) ?: return null
    return hex.filterNot { it.isWhitespace() }.hexToBytesOrNull()
}

/** Copies Finder tags to [target]; removes them when the source has none. */
fun applyFinderTags(target: File, tags: ByteArray?) {
    if (!supportsFinderTags) return
    if (tags == null) {
        runCommand(xattrCommand, "-d", finderTagsAttribute, target.path)
    } else {
        val result = runCommand(xattrCommand, "-wx", finderTagsAttribute, tags.toHex(), target.path)
        if (result == null) System.err.println("warning: could not apply Finder tags to ${target.name}")
    }
}

fun runCommand(vararg command: String): String? {
    val process = ProcessBuilder(*command).redirectErrorStream(true).start()
    val output = process.inputStream.bufferedReader().readText()
    return if (process.waitFor() == 0) output else null
}

fun String.hexToBytesOrNull(): ByteArray? {
    if (length % 2 != 0) return null
    val bytes = ByteArray(length / 2)
    for (index in bytes.indices) {
        val value = substring(index * 2, index * 2 + 2).toIntOrNull(16) ?: return null
        bytes[index] = value.toByte()
    }
    return bytes
}

fun ByteArray.toHex(): String = joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }

/** True when the Finder tag property list contains a tag named "Green". */
fun hasGreenTag(tags: ByteArray?): Boolean =
    tags != null && tags.toString(Charsets.ISO_8859_1).contains("Green\n")

/** Writes the default order: green-tagged first, then newest by creation date. */
fun writeGalleryOrder(target: File, entries: List<GalleryEntry>) {
    val ordered = entries.sortedWith(
        compareByDescending<GalleryEntry> { it.green }
            .thenByDescending { it.created }
            .thenBy { it.name },
    )
    val json = if (ordered.isEmpty()) {
        "[]\n"
    } else {
        ordered.joinToString(",\n", prefix = "[\n", postfix = "\n]\n") { "  \"${it.name.escapeJson()}\"" }
    }
    target.parentFile.mkdirs()
    target.writeText(json)
}

fun String.escapeJson(): String = replace("\\", "\\\\").replace("\"", "\\\"")

/** Deletes files in [dir] whose name is not expected. Hidden files (.DS_Store) are kept. */
fun deleteStale(dir: File, expectedNames: Set<String>): Int {
    var deleted = 0
    dir.listFiles { file -> file.isFile && !file.isHidden }?.forEach { file ->
        if (file.name !in expectedNames) {
            if (file.delete()) {
                deleted++
                println("deleted stale ${dir.name}/${file.name}")
            } else {
                System.err.println("could not delete stale ${dir.name}/${file.name}")
            }
        }
    }
    return deleted
}

main()
