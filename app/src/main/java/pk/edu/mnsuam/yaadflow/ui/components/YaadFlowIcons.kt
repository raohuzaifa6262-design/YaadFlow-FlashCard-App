package pk.edu.mnsuam.yaadflow.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight bespoke vector icon pack (eliminates material-icons-extended dependency
 * to keep release APK compact for low-end 2 GB RAM Android devices).
 */
object YaadIcons {
    private fun strokeIcon(
        name: String,
        block: androidx.compose.ui.graphics.vector.ImageVector.Builder.() -> Unit
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply(block).build()

    val Home: ImageVector by lazy {
        strokeIcon("Home") {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 10.5f); lineTo(12f, 3f); lineTo(21f, 10.5f)
                moveTo(5f, 9.5f); lineTo(5f, 20f); lineTo(19f, 20f); lineTo(19f, 9.5f)
                moveTo(9.5f, 20f); lineTo(9.5f, 14f); lineTo(14.5f, 14f); lineTo(14.5f, 20f)
            }
        }
    }

    val Decks: ImageVector by lazy {
        strokeIcon("Decks") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 6f); lineTo(20f, 6f); lineTo(20f, 18f); lineTo(4f, 18f); close()
                moveTo(7f, 3f); lineTo(17f, 3f)
                moveTo(8f, 11f); lineTo(16f, 11f)
                moveTo(8f, 14.5f); lineTo(13f, 14.5f)
            }
        }
    }

    val Insights: ImageVector by lazy {
        strokeIcon("Insights") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 19f); lineTo(20f, 19f)
                moveTo(7f, 19f); lineTo(7f, 12f)
                moveTo(12f, 19f); lineTo(12f, 6f)
                moveTo(17f, 19f); lineTo(17f, 9f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(4f, 12f); lineTo(20f, 12f)
                moveTo(4f, 17f); lineTo(20f, 17f)
            }
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(8f, 5f); lineTo(10f, 5f); lineTo(10f, 9f); lineTo(8f, 9f); close()
                moveTo(14f, 10f); lineTo(16f, 10f); lineTo(16f, 14f); lineTo(14f, 14f); close()
                moveTo(9f, 15f); lineTo(11f, 15f); lineTo(11f, 19f); lineTo(9f, 19f); close()
            }
        }
    }

    val Play: ImageVector by lazy {
        strokeIcon("Play") {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.NonZero) {
                moveTo(7f, 5f); lineTo(19f, 12f); lineTo(7f, 19f); close()
            }
        }
    }

    val Flame: ImageVector by lazy {
        strokeIcon("Flame") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12.2f, 2f)
                curveTo(13.8f, 5.2f, 18f, 7.6f, 18f, 13f)
                curveTo(18f, 17.1f, 15.3f, 20.5f, 12f, 20.5f)
                curveTo(8.7f, 20.5f, 6f, 17.5f, 6f, 13.6f)
                curveTo(6f, 11f, 7.2f, 9f, 8.6f, 7.6f)
                curveTo(8.8f, 9.6f, 9.7f, 10.6f, 10.4f, 10.8f)
                curveTo(10f, 7.7f, 10.7f, 4.4f, 12.2f, 2f)
                close()
            }
        }
    }

    val BookmarkFilled: ImageVector by lazy {
        strokeIcon("BookmarkFilled") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(6f, 4f); lineTo(18f, 4f); lineTo(18f, 21f); lineTo(12f, 16.5f); lineTo(6f, 21f); close()
            }
        }
    }

    val BookmarkOutline: ImageVector by lazy {
        strokeIcon("BookmarkOutline") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(6f, 4f); lineTo(18f, 4f); lineTo(18f, 20f); lineTo(12f, 15.5f); lineTo(6f, 20f); close()
            }
        }
    }

    val Speaker: ImageVector by lazy {
        strokeIcon("Speaker") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 9.5f); lineTo(8f, 9.5f); lineTo(13f, 5.5f); lineTo(13f, 18.5f); lineTo(8f, 14.5f); lineTo(4f, 14.5f); close()
                moveTo(16.5f, 8.5f); curveTo(18f, 10.2f, 18f, 13.8f, 16.5f, 15.5f)
                moveTo(19f, 6f); curveTo(21.5f, 9f, 21.5f, 15f, 19f, 18f)
            }
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("Close") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round) {
                moveTo(6f, 6f); lineTo(18f, 18f)
                moveTo(18f, 6f); lineTo(6f, 18f)
            }
        }
    }

    val Undo: ImageVector by lazy {
        strokeIcon("Undo") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(8f, 7f); lineTo(4f, 11f); lineTo(8f, 15f)
                moveTo(4f, 11f); lineTo(14.5f, 11f); curveTo(18f, 11f, 20f, 13f, 20f, 16f); curveTo(20f, 17.5f, 19.2f, 19f, 18f, 19.5f)
            }
        }
    }

    val Plus: ImageVector by lazy {
        strokeIcon("Plus") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 5f); lineTo(12f, 19f)
                moveTo(5f, 12f); lineTo(19f, 12f)
            }
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("Search") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round) {
                moveTo(11f, 4f); curveTo(14.87f, 4f, 18f, 7.13f, 18f, 11f)
                curveTo(18f, 14.87f, 14.87f, 18f, 11f, 18f)
                curveTo(7.13f, 18f, 4f, 14.87f, 4f, 11f)
                curveTo(4f, 7.13f, 7.13f, 4f, 11f, 4f)
                moveTo(16.2f, 16.2f); lineTo(20f, 20f)
            }
        }
    }

    val Flip: ImageVector by lazy {
        strokeIcon("Flip") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 9f); curveTo(6f, 5f, 11f, 4f, 16f, 6f); lineTo(20f, 8f)
                moveTo(17f, 4f); lineTo(20f, 8f); lineTo(15.5f, 9f)
                moveTo(20f, 15f); curveTo(18f, 19f, 13f, 20f, 8f, 18f); lineTo(4f, 16f)
                moveTo(7f, 20f); lineTo(4f, 16f); lineTo(8.5f, 15f)
            }
        }
    }

    val Share: ImageVector by lazy {
        strokeIcon("Share") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 15f); lineTo(12f, 4f)
                moveTo(8f, 8f); lineTo(12f, 4f); lineTo(16f, 8f)
                moveTo(5f, 14f); lineTo(5f, 19f); lineTo(19f, 19f); lineTo(19f, 14f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        strokeIcon("Trash") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(4f, 7f); lineTo(20f, 7f)
                moveTo(9f, 7f); lineTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 7f)
                moveTo(6f, 7f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(18f, 7f)
            }
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2.4f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 6.5f)
            }
        }
    }

    val Back: ImageVector by lazy {
        strokeIcon("Back") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2.2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f)
            }
        }
    }

    val Shield: ImageVector by lazy {
        strokeIcon("Shield") {
            path(fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round) {
                moveTo(12f, 3f); lineTo(19f, 6f); lineTo(19f, 11.5f)
                curveTo(19f, 16f, 15.8f, 19.5f, 12f, 21f)
                curveTo(8.2f, 19.5f, 5f, 16f, 5f, 11.5f); lineTo(5f, 6f); close()
                moveTo(9f, 12f); lineTo(11f, 14f); lineTo(15.5f, 9.5f)
            }
        }
    }

    val Spark: ImageVector by lazy {
        strokeIcon("Spark") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 2f); lineTo(14.3f, 9.7f); lineTo(22f, 12f); lineTo(14.3f, 14.3f)
                lineTo(12f, 22f); lineTo(9.7f, 14.3f); lineTo(2f, 12f); lineTo(9.7f, 9.7f); close()
            }
        }
    }
}
