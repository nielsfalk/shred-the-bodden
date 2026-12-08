package de.nielsfalk.shredthebodden.gallery

import kotlin.math.abs

/** The least distance in CSS pixels a swipe must cover to change the image. */
const val SWIPE_MIN_DISTANCE = 50.0

/** The gallery image a swipe in the full-size viewer leads to. */
enum class SwipeDirection {
    Next,
    Previous,
    ;

    /** The image the viewer shows after this swipe from [current] in a gallery of [count] images. */
    fun targetIndex(current: Int,
        count: Int,
    ): Int =
        when (this) {
            Next -> nextImageIndex(current, count)
            Previous -> previousImageIndex(current, count)
        }
}

/**
 * Decides where a swipe in the full-size viewer leads. A swipe to the left or
 * up shows the next image, a swipe to the right or down the previous one, so
 * the image moves with the finger.
 *
 * Only the dominant axis counts, the axis with the larger absolute distance
 * ([dx] is horizontal, [dy] vertical), and the swipe must cover [minDistance]
 * on it. A shorter touch is a tap, which returns `null`.
 */
fun swipeDirection(
    dx: Double,
    dy: Double,
    minDistance: Double = SWIPE_MIN_DISTANCE,
): SwipeDirection? {
    val dominant = if (abs(dx) >= abs(dy)) dx else dy

    return when {
        dominant <= -minDistance -> SwipeDirection.Next
        dominant >= minDistance -> SwipeDirection.Previous
        else -> null
    }
}
