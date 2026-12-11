package de.nielsfalk.shredthebodden.ui

import org.jetbrains.compose.web.css.Color
import org.jetbrains.compose.web.css.StyleSheet
import org.jetbrains.compose.web.css.backgroundColor

/**
 * Styles the document body, which is rendered outside the app's composables.
 * Mount it once with `Style(GlobalStyleSheet)` in `AppEntry`.
 */
object GlobalStyleSheet : StyleSheet() {
    init {
        "body" style {
            backgroundColor(Color.black)
        }
    }
}
