package de.nielsfalk.shredthebodden

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.minHeight
import com.varabyte.kobweb.core.App
import com.varabyte.kobweb.silk.SilkApp
import com.varabyte.kobweb.silk.components.layout.Surface
import de.nielsfalk.shredthebodden.ui.GlobalStyleSheet
import de.nielsfalk.shredthebodden.ui.Theme
import org.jetbrains.compose.web.css.Style
import org.jetbrains.compose.web.css.vh

@App
@Composable
fun AppEntry(content: @Composable () -> Unit) {
    SilkApp {
        Style(GlobalStyleSheet)
        Surface(
            Modifier
                .minHeight(100.vh)
                .backgroundColor(Theme.background)
                .color(Theme.text),
        ) {
            content()
        }
    }
}
