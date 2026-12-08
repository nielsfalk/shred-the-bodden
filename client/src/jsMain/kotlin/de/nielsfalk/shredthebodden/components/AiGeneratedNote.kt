package de.nielsfalk.shredthebodden.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.silk.components.text.SpanText
import de.nielsfalk.shredthebodden.ui.Theme
import org.jetbrains.compose.web.css.cssRem

/**
 * States that an image was generated with artificial intelligence. Article 50
 * of the EU AI Act asks for a notice that is clearly visible and readable, so
 * the text keeps the normal size and the regular text colour.
 */
@Composable
fun AiGeneratedNote(
    text: String,
    modifier: Modifier = Modifier,
) {
    SpanText(
        text,
        modifier = modifier.fontSize(1.cssRem).lineHeight(1.5).color(Theme.text),
    )
}
