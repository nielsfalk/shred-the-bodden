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
import com.varabyte.kobweb.compose.ui.modifiers.margin
import com.varabyte.kobweb.compose.ui.modifiers.maxWidth
import com.varabyte.kobweb.compose.ui.modifiers.padding
import com.varabyte.kobweb.compose.ui.toAttrs
import com.varabyte.kobweb.core.Page
import com.varabyte.kobweb.silk.components.navigation.Link
import com.varabyte.kobweb.silk.components.text.SpanText
import de.nielsfalk.shredthebodden.shared.SiteText
import de.nielsfalk.shredthebodden.ui.Theme
import org.jetbrains.compose.web.css.LineStyle
import org.jetbrains.compose.web.css.cssRem
import org.jetbrains.compose.web.css.px
import org.jetbrains.compose.web.dom.Li
import org.jetbrains.compose.web.dom.Ol
import org.jetbrains.compose.web.dom.Text
import org.jetbrains.compose.web.dom.Ul

@Page
@Composable
fun OrderPage() {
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
                .padding(2.cssRem)
                .lineHeight(1.6),
        ) {
            SpanText(
                "Order Merch",
                modifier = Modifier.fontSize(2.5.cssRem).fontWeight(800).color(Theme.neonGreen),
            )
            SpanText(
                "Shred the Bodden sells nothing itself. You can put any design from the gallery on your own " +
                    "merch in four steps:",
                modifier = Modifier.color(Theme.muted),
            )
            Ol(attrs = Modifier.padding(0.px, 0.px, 0.px, 1.5.cssRem).toAttrs()) {
                Li(attrs = Modifier.margin(0.75.cssRem, 0.px).toAttrs()) {
                    Text("Download a design. Open the ")
                    Link(
                        path = "/gallery",
                        text = "gallery",
                        modifier = Modifier.color(Theme.neonGreen),
                    )
                    Text(", click a design and choose Download.")
                }
                Li(attrs = Modifier.margin(0.75.cssRem, 0.px).toAttrs()) {
                    Text("Edit the image. An AI image generator is recommended. Make sure that the design:")
                    Ul(
                        attrs = Modifier.margin(0.5.cssRem, 0.px).padding(0.px, 0.px, 0.px, 1.25.cssRem).toAttrs(),
                    ) {
                        StepDetail("is scaled up to a high resolution, so the print stays sharp,")
                        StepDetail("has no flaws such as crooked kite lines, unnatural body parts or typos, and")
                        StepDetail("has a transparent background, so it suits the colour of the product you have in mind.")
                    }
                }
                Li(attrs = Modifier.margin(0.75.cssRem, 0.px).toAttrs()) {
                    Text("Send the edited image to ")
                    Link(
                        path = "mailto:${SiteText.contactEmail}",
                        text = SiteText.contactEmail,
                        modifier = Modifier.color(Theme.neonGreen),
                    )
                    Text(".")
                }
                Li(attrs = Modifier.margin(0.75.cssRem, 0.px).toAttrs()) {
                    Text("Order your merch with a print-on-demand service such as Spreadshirt.")
                }
            }
        }
    }
}

@Composable
private fun StepDetail(text: String) {
    Li { Text(text) }
}
