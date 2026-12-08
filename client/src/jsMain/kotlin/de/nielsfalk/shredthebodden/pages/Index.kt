package de.nielsfalk.shredthebodden.pages

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.css.JustifyContent
import com.varabyte.kobweb.compose.css.TextAlign
import com.varabyte.kobweb.compose.css.TextTransform
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.foundation.layout.Row
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.graphics.Colors
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.boxShadow
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.flexWrap
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.justifyContent
import com.varabyte.kobweb.compose.ui.modifiers.letterSpacing
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.modifiers.textAlign
import com.varabyte.kobweb.compose.ui.modifiers.textTransform
import com.varabyte.kobweb.compose.ui.modifiers.width
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.components.graphics.Image
import com.varabyte.kobweb.silk.components.graphics.ImageLoading
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.text.SpanText
import de.nielsfalk.shredthebodden.components.AiGeneratedNote
import de.nielsfalk.shredthebodden.shared.SiteText
import de.nielsfalk.shredthebodden.ui.Theme
import org.jetbrains.compose.web.css.FlexWrap
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.percent
import org.jetbrains.compose.web.css.px

private const val HERO_IMAGE = "/images/full/logo-52-grunge-schwarz-silver-popping_bearbeitet.png"

@Page
@Composable
fun IndexPage() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(3.cssRem, 2.cssRem).gap(2.cssRem),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.width(100.percent).maxWidth(620.px).gap(0.75.cssRem),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // The notice stands above the hero image, so it is visible without scrolling.
            AiGeneratedNote(SiteText.aiSingleImage)
            Image(
                src = HERO_IMAGE,
                description = "Shred the Bodden mermaid kiteboarder in neon green and magenta",
                modifier = Modifier
                    .width(100.percent)
                    .borderRadius(1.5.cssRem)
                    .boxShadow(0.px, 0.px, 40.px, 0.px, Theme.neonMagenta.copyf(alpha = 0.25f)),
                loading = ImageLoading.Eager,
            )
        }
        Column(
            modifier = Modifier.maxWidth(720.px).gap(1.25.cssRem),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SpanText(
                "Non-commercial kitesurfing merch",
                modifier = Modifier
                    .color(Theme.muted)
                    .fontSize(1.1.cssRem)
                    .textAlign(TextAlign.Center),
            )
            Row(
                modifier = Modifier
                    .gap(1.cssRem)
                    .flexWrap(FlexWrap.Wrap)
                    .justifyContent(JustifyContent.Center),
            ) {
                CtaLink("/gallery", "Enter gallery", primary = true)
                CtaLink("/imprint", "Imprint", primary = false)
            }
        }
    }
}

@Composable
private fun CtaLink(path: String, text: String, primary: Boolean) {
    Link(
        path = path,
        modifier = Modifier
            .backgroundColor(if (primary) Theme.neonGreen else Theme.surface)
            .color(if (primary) Colors.Black else Theme.text)
            .padding(0.75.cssRem, 1.5.cssRem)
            .borderRadius(999.px)
            .border(1.px, LineStyle.Solid, if (primary) Theme.neonGreen else Theme.border)
            .fontWeight(700)
            .textTransform(TextTransform.Uppercase)
            .letterSpacing(0.08.cssRem),
    ) {
        SpanText(text)
    }
}
