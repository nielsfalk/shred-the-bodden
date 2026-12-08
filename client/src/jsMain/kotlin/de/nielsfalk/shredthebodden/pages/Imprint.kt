package de.nielsfalk.shredthebodden.pages

import androidx.compose.runtime.Composable
import com.varabyte.kobweb.compose.foundation.layout.Column
import com.varabyte.kobweb.compose.ui.Alignment
import com.varabyte.kobweb.compose.ui.Modifier
import com.varabyte.kobweb.compose.ui.modifiers.backgroundColor
import com.varabyte.kobweb.compose.ui.modifiers.border
import com.varabyte.kobweb.compose.ui.modifiers.borderRadius
import com.varabyte.kobweb.compose.ui.modifiers.color
import com.varabyte.kobweb.compose.ui.modifiers.fillMaxWidth
import com.varabyte.kobweb.compose.ui.modifiers.fontSize
import com.varabyte.kobweb.compose.ui.modifiers.fontWeight
import com.varabyte.kobweb.compose.ui.modifiers.gap
import com.varabyte.kobweb.compose.ui.modifiers.lineHeight
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.text.SpanText
import de.nielsfalk.shredthebodden.shared.SiteText
import de.nielsfalk.shredthebodden.ui.Theme
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px

@Page
@Composable
fun ImprintPage() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(3.cssRem, 2.cssRem),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .maxWidth(720.px)
                .gap(1.25.cssRem)
                .backgroundColor(Theme.surface)
                .borderRadius(1.cssRem)
                .border(1.px, LineStyle.Solid, Theme.border)
                .padding(2.cssRem),
        ) {
            SpanText(
                "Imprint",
                modifier = Modifier.fontSize(2.5.cssRem).fontWeight(800).color(Theme.neonGreen),
            )

            Column(modifier = Modifier.gap(0.25.cssRem).lineHeight(1.6)) {
                SpanText("Niels Falk")
                SpanText("Heidefalterweg 10")
                SpanText("12683 Berlin")
                SpanText("Germany")
                Link(
                    path = "mailto:${SiteText.contactEmail}",
                    text = SiteText.contactEmail,
                    modifier = Modifier.color(Theme.neonGreen),
                )
                Link(
                    path = "tel:+4915777755957",
                    text = "+49 1577 7755957",
                    modifier = Modifier.color(Theme.neonGreen),
                )
                SpanText("VAT ID: DE290833696")
            }

            SpanText(
                "Person responsible for the content under § 10 paragraph 3 MDStV (State Treaty on Media Services): " +
                    "Niels Falk (address as above)",
                modifier = Modifier.color(Theme.muted).lineHeight(1.6),
            )

            SpanText(
                "AI-generated images",
                modifier = Modifier.fontSize(1.25.cssRem).fontWeight(700),
            )
            SpanText(
                "All images and designs shown on this website were generated with artificial intelligence. " +
                    "Notice under Article 50 of Regulation (EU) 2024/1689 (AI Act).",
                modifier = Modifier.lineHeight(1.6),
            )

            SpanText(
                "Liability notice: Despite careful control of the content, we accept no liability for the content " +
                    "of external links. The operators of the linked pages are solely responsible for their content.",
                modifier = Modifier.color(Theme.muted).lineHeight(1.6),
            )
        }
    }
}
