package de.nielsfalk.shredthebodden

import de.nielsfalk.dataTables.Data
import io.kotest.core.spec.style.FreeSpec
import kotlin.test.assertTrue

/**
 * Smoke test for the Kotlin/JS test setup: Kotest FreeSpec, power asserts and
 * a kotlin-datatable-plugin data table.
 *
 * Note: `kotlin.assert` does not exist on Kotlin/JS, so the power-assert
 * plugin transforms `kotlin.test.assertTrue` instead (see the powerAssert block).
 */
class ToolingSmokeTest : FreeSpec({
    "Kotest, power asserts and data tables are wired" - {
        @Data("word"     , "expectedLength") BrandWord {
              "Shred"    ǀ 5
              "Bodden"   ǀ 6
              "Kitesurf" ǀ 8
        }.each {
            "$word has $expectedLength letters" {
                assertTrue(word.length == expectedLength)
            }
        }
    }
})
