package de.nielsfalk.shredthebodden.pages

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.components.text.SpanText
import com.varabyte.kobweb.silk.style.CssStyle
import com.varabyte.kobweb.silk.style.base
import com.varabyte.kobweb.silk.style.toAttrs
import de.nielsfalk.shredthebodden.shared.SiteText
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.dom.Div

val HeadlineTextStyle = CssStyle.base {
    Modifier.fontSize(3.cssRem)
}

@Page
@Composable
fun IndexPage() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(2.cssRem).gap(1.cssRem),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Div(HeadlineTextStyle.toAttrs()) { SpanText(SiteText.title) }
        SpanText(SiteText.tagline)
        SpanText("Project scaffold ready. The gallery arrives in T03.")
    }
}
