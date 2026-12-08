package de.nielsfalk.shredthebodden.gallery

import de.nielsfalk.dataTables.Data
import io.kotest.core.spec.style.FreeSpec
import kotlin.test.assertTrue

class GalleryOrderTest : FreeSpec({
    "the generated order file decides the gallery sequence" - {
        @Data("order" , "manifest" , "expected") OrderCase {
              "c,a"   ǀ "a,b,c"    ǀ "c,a,b"
              "a"     ǀ "a,b"      ǀ "a,b"
              ""      ǀ "a,b"      ǀ "a,b"
              "x"     ǀ "a,b"      ǀ "a,b"
        }.each {
            "order \"$order\" over manifest \"$manifest\"" {
                val images = manifest.toNames().map { galleryImage(it) }

                val ordered = orderedGalleryImages(images, order.toNames())

                assertTrue(ordered.map { it.name } == expected.toNames())
            }
        }
    }

    "viewer navigation wraps around the gallery" - {
        @Data("current" , "count" , "next" , "previous") NavigationCase {
              0         ǀ 3       ǀ 1      ǀ 2
              1         ǀ 3       ǀ 2      ǀ 0
              2         ǀ 3       ǀ 0      ǀ 1
              0         ǀ 0       ǀ 0      ǀ 0
        }.each {
            "index $current of $count" {
                val nextIndex = nextImageIndex(current, count)
                val previousIndex = previousImageIndex(current, count)

                assertTrue(nextIndex == next && previousIndex == previous)
            }
        }
    }
})

private fun String.toNames(): List<String> = split(",").filter { it.isNotBlank() }

private fun galleryImage(name: String) = GalleryImage(
    name = name,
    thumbnail = "/images/thumbnail/$name.jpg",
    full = "/images/full/$name.jpg",
)
