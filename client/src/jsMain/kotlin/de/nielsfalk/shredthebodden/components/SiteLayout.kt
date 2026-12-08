package de.nielsfalk.shredthebodden.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.core.layout.Layout
import org.jetbrains.compose.web.css.vh

/**
 * The header uses Silk links, which read the page context. Keep it in a
 * `@Layout` instead of `AppEntry`, because the app entry renders outside that
 * context.
 */
@Layout
@Composable
fun SiteLayout(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().minHeight(100.vh)) {
        SiteHeader()
        content()
    }
}
