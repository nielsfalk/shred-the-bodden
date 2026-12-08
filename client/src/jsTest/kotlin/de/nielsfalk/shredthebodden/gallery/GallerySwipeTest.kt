package de.nielsfalk.shredthebodden.gallery

import de.nielsfalk.dataTables.Data
import io.kotest.core.spec.style.FreeSpec
import kotlin.test.assertTrue

class GallerySwipeTest : FreeSpec({
    "a swipe navigates along its dominant axis" - {
        @Data("dx"  , "dy"  , "expected"             ) DirectionCase {
              -80.0 ǀ 0.0   ǀ SwipeDirection.Next
              80.0  ǀ 0.0   ǀ SwipeDirection.Previous
              0.0   ǀ -80.0 ǀ SwipeDirection.Next
              0.0   ǀ 80.0  ǀ SwipeDirection.Previous
              -60.0 ǀ 20.0  ǀ SwipeDirection.Next
              60.0  ǀ -20.0 ǀ SwipeDirection.Previous
              -20.0 ǀ -60.0 ǀ SwipeDirection.Next
              20.0  ǀ 60.0  ǀ SwipeDirection.Previous
              -50.0 ǀ 0.0   ǀ SwipeDirection.Next
              0.0   ǀ 50.0  ǀ SwipeDirection.Previous
              -49.0 ǀ -30.0 ǀ null
              30.0  ǀ 49.0  ǀ null
              0.0   ǀ 0.0   ǀ null
        }.each {
            "swiping $dx by $dy" {
                val direction = swipeDirection(dx, dy)

                assertTrue(direction == expected)
            }
        }
    }

    "a swipe leads to the next or previous image" - {
        @Data("current" , "count" , "dx"  , "dy"  , "expected") TargetCase {
              0         ǀ 3       ǀ -80.0 ǀ 0.0   ǀ 1
              0         ǀ 3       ǀ 80.0  ǀ 0.0   ǀ 2
              2         ǀ 3       ǀ 0.0   ǀ -80.0 ǀ 0
              0         ǀ 3       ǀ 0.0   ǀ 80.0  ǀ 2
              1         ǀ 3       ǀ 5.0   ǀ 5.0   ǀ 1
              0         ǀ 0       ǀ -80.0 ǀ 0.0   ǀ 0
        }.each {
            "swiping $dx by $dy at index $current of $count" {
                val target = swipeDirection(dx, dy)?.targetIndex(current, count)

                assertTrue((target ?: current) == expected)
            }
        }
    }
})
