package de.nielsfalk.shredthebodden.components

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.TextTransform
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.borderBottom
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.fontFamily
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.letterSpacing
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.textTransform
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.text.SpanText
import de.nielsfalk.shredthebodden.shared.SiteText
import de.nielsfalk.shredthebodden.ui.Theme
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

@Composable
fun SiteHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(1.25.cssRem, 2.cssRem)
            .gap(1.5.cssRem)
            .flexWrap(FlexWrap.Wrap)
            .justifyContent(JustifyContent.SpaceBetween)
            .borderBottom(1.px, LineStyle.Solid, Theme.border),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Link(
            path = "/",
            modifier = Modifier
                .fontFamily("Impact", "Arial Black", "sans-serif")
                .fontSize(1.25.cssRem)
                .letterSpacing(0.08.cssRem)
                .textTransform(TextTransform.Uppercase)
                .color(Theme.neonGreen),
        ) {
            SpanText(SiteText.title)
        }
        Row(modifier = Modifier.gap(1.25.cssRem)) {
            Link("/gallery", modifier = navLinkModifier) { SpanText("Gallery") }
            Link("/order", modifier = navLinkModifier) { SpanText("Order") }
            Link("/imprint", modifier = navLinkModifier) { SpanText("Imprint") }
        }
    }
}

private val navLinkModifier = Modifier
    .color(Theme.muted)
    .fontWeight(600)
    .letterSpacing(0.04.cssRem)
