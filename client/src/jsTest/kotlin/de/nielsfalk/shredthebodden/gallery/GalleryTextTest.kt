package de.nielsfalk.shredthebodden.gallery

import de.nielsfalk.dataTables.Data
import io.kotest.core.spec.style.FreeSpec
import kotlin.test.assertTrue

class GalleryTextTest : FreeSpec({
    "generated image names become readable descriptions" - {
        @Data("name"                   , "expected"                                       ) ImageName {
              "003_expressionism"      ǀ "Shred the Bodden design: 003 expressionism"
              "logo-52-grunge"         ǀ "Shred the Bodden design: logo 52 grunge"
              "mermaid_logo-04-gothic" ǀ "Shred the Bodden design: mermaid logo 04 gothic"
        }.each {
            "$name becomes '$expected'" {
                assertTrue(imageDescription(name) == expected)
            }
        }
    }
})
