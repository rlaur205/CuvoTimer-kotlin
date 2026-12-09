package org.example.project.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Iconografía vectorial minimalista con trazo uniforme (1.8dp) para toda la app.
 */
object AppIcons {

    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 1.85f,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()

    val User: ImageVector by lazy {
        strokeIcon("User", strokeWidth = 1.9f) {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 3f)
            close()
            moveTo(12f, 7f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 7f)
            close()
            moveTo(6.5f, 18.5f)
            curveTo(7.2f, 15.8f, 9.2f, 14.5f, 12f, 14.5f)
            curveTo(14.8f, 14.5f, 16.8f, 15.8f, 17.5f, 18.5f)
        }
    }

    val Play: ImageVector by lazy {
        strokeIcon("Play", strokeWidth = 2f) {
            moveTo(8f, 5f); lineTo(19f, 12f); lineTo(8f, 19f); close()
        }
    }

    val ClockHistory: ImageVector by lazy {
        strokeIcon("ClockHistory") {
            moveTo(4.5f, 10f)
            curveTo(5.4f, 6.5f, 8.4f, 4f, 12f, 4f)
            curveTo(16.4f, 4f, 20f, 7.6f, 20f, 12f)
            curveTo(20f, 16.4f, 16.4f, 20f, 12f, 20f)
            curveTo(8.5f, 20f, 5.6f, 17.9f, 4.5f, 14.8f)
            moveTo(4.5f, 5.8f); lineTo(4.5f, 10f); lineTo(8.7f, 10f)
            moveTo(12f, 7.5f); lineTo(12f, 12f); lineTo(15f, 14f)
        }
    }

    val Stopwatch: ImageVector by lazy {
        strokeIcon("Stopwatch") {
            // Top stem & button
            moveTo(9.5f, 2.5f); lineTo(14.5f, 2.5f)
            moveTo(12f, 2.5f); lineTo(12f, 5.5f)
            // Side pusher
            moveTo(18.5f, 6.5f); lineTo(20f, 5f)
            // Main circle (cx=12, cy=13.5, r=8)
            moveTo(12f, 5.5f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 5.5f)
            close()
            // Hand
            moveTo(12f, 13.5f); lineTo(15.2f, 10.3f)
        }
    }

    val ListTray: ImageVector by lazy {
        strokeIcon("ListTray") {
            moveTo(4f, 6.5f); lineTo(20f, 6.5f)
            moveTo(4f, 12f); lineTo(20f, 12f)
            moveTo(4f, 17.5f); lineTo(14.5f, 17.5f)
        }
    }

    val ChartBar: ImageVector by lazy {
        strokeIcon("ChartBar") {
            moveTo(4f, 20f); lineTo(20f, 20f)
            moveTo(6.5f, 20f); lineTo(6.5f, 13.5f)
            moveTo(12f, 20f); lineTo(12f, 6f)
            moveTo(17.5f, 20f); lineTo(17.5f, 10f)
        }
    }

    val Sessions: ImageVector by lazy {
        strokeIcon("Sessions") {
            // Stacked rounded layers
            moveTo(12f, 3.5f); lineTo(20.5f, 8f); lineTo(12f, 12.5f); lineTo(3.5f, 8f); close()
            moveTo(3.5f, 12.2f); lineTo(12f, 16.7f); lineTo(20.5f, 12.2f)
            moveTo(3.5f, 16.2f); lineTo(12f, 20.7f); lineTo(20.5f, 16.2f)
        }
    }

    val Settings: ImageVector by lazy {
        strokeIcon("Settings") {
            // Sliders minimalist icon (cleaner and more modern than a cluttered gear)
            moveTo(4f, 7f); lineTo(20f, 7f)
            moveTo(4f, 12f); lineTo(20f, 12f)
            moveTo(4f, 17f); lineTo(20f, 17f)
            // Knobs
            moveTo(9f, 5f); lineTo(9f, 9f)
            moveTo(15.5f, 10f); lineTo(15.5f, 14f)
            moveTo(10.5f, 15f); lineTo(10.5f, 19f)
        }
    }

    val Trash: ImageVector by lazy {
        strokeIcon("Trash") {
            moveTo(4.5f, 6.5f); lineTo(19.5f, 6.5f)
            moveTo(9.5f, 6.5f); lineTo(9.5f, 4.3f); lineTo(14.5f, 4.3f); lineTo(14.5f, 6.5f)
            moveTo(6.5f, 6.5f); lineTo(7.4f, 19.2f)
            quadTo(7.5f, 20.5f, 8.8f, 20.5f)
            lineTo(15.2f, 20.5f)
            quadTo(16.5f, 20.5f, 16.6f, 19.2f)
            lineTo(17.5f, 6.5f)
            moveTo(10.2f, 10.5f); lineTo(10.2f, 16.5f)
            moveTo(13.8f, 10.5f); lineTo(13.8f, 16.5f)
        }
    }

    val CubeDiagram: ImageVector by lazy {
        strokeIcon("CubeDiagram") {
            moveTo(12f, 3f); lineTo(20f, 7.5f); lineTo(20f, 16.5f); lineTo(12f, 21f); lineTo(4f, 16.5f); lineTo(4f, 7.5f); close()
            moveTo(4f, 7.5f); lineTo(12f, 12f); lineTo(20f, 7.5f)
            moveTo(12f, 12f); lineTo(12f, 21f)
        }
    }

    val SortArrows: ImageVector by lazy {
        strokeIcon("SortArrows") {
            moveTo(8f, 5f); lineTo(8f, 19f)
            moveTo(4.5f, 8.5f); lineTo(8f, 5f); lineTo(11.5f, 8.5f)
            moveTo(16f, 19f); lineTo(16f, 5f)
            moveTo(12.5f, 15.5f); lineTo(16f, 19f); lineTo(19.5f, 15.5f)
        }
    }

    val Check: ImageVector by lazy {
        strokeIcon("Check", strokeWidth = 2.1f) {
            moveTo(5f, 12.5f); lineTo(9.8f, 17.3f); lineTo(19f, 7.2f)
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokeIcon("ChevronRight", strokeWidth = 2f) {
            moveTo(9.5f, 6.5f); lineTo(15f, 12f); lineTo(9.5f, 17.5f)
        }
    }

    val Lock: ImageVector by lazy {
        strokeIcon("Lock") {
            moveTo(7f, 11f); lineTo(17f, 11f); lineTo(17f, 19.5f); lineTo(7f, 19.5f); close()
            moveTo(9f, 11f); lineTo(9f, 8f)
            arcTo(3f, 3f, 0f, isMoreThanHalf = false, isPositiveArc = true, 15f, 8f)
            lineTo(15f, 11f)
        }
    }

    val Plus: ImageVector by lazy {
        strokeIcon("Plus", strokeWidth = 2.1f) {
            moveTo(12f, 5f); lineTo(12f, 19f)
            moveTo(5f, 12f); lineTo(19f, 12f)
        }
    }

    val Back: ImageVector by lazy {
        strokeIcon("Back", strokeWidth = 2f) {
            moveTo(15f, 5.5f); lineTo(8.5f, 12f); lineTo(15f, 18.5f)
        }
    }

    val Refresh: ImageVector by lazy {
        strokeIcon("Refresh") {
            moveTo(19.2f, 9.5f)
            arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 18.5f, 15.8f)
            moveTo(19.5f, 4.8f); lineTo(19.5f, 9.5f); lineTo(14.8f, 9.5f)
        }
    }

    val Grid: ImageVector by lazy {
        strokeIcon("Grid") {
            moveTo(4f, 4f); lineTo(10.5f, 4f); lineTo(10.5f, 10.5f); lineTo(4f, 10.5f); close()
            moveTo(13.5f, 4f); lineTo(20f, 4f); lineTo(20f, 10.5f); lineTo(13.5f, 10.5f); close()
            moveTo(4f, 13.5f); lineTo(10.5f, 13.5f); lineTo(10.5f, 20f); lineTo(4f, 20f); close()
            moveTo(13.5f, 13.5f); lineTo(20f, 13.5f); lineTo(20f, 20f); lineTo(13.5f, 20f); close()
        }
    }

    val TrendUp: ImageVector by lazy {
        strokeIcon("TrendUp") {
            moveTo(3.5f, 17f); lineTo(9.5f, 11f); lineTo(13.5f, 15f); lineTo(20.5f, 7.5f)
            moveTo(15.5f, 7.5f); lineTo(20.5f, 7.5f); lineTo(20.5f, 12.5f)
        }
    }

    val Trophy: ImageVector by lazy {
        strokeIcon("Trophy") {
            moveTo(7f, 4.5f); lineTo(17f, 4.5f); lineTo(16f, 11f)
            quadTo(15.5f, 14.5f, 12f, 14.5f)
            quadTo(8.5f, 14.5f, 8f, 11f)
            close()
            moveTo(12f, 14.5f); lineTo(12f, 19.5f)
            moveTo(8.5f, 19.5f); lineTo(15.5f, 19.5f)
            moveTo(7f, 6.5f); lineTo(4.2f, 6.5f); lineTo(4.2f, 9f)
            quadTo(4.2f, 11.2f, 7.6f, 11.2f)
            moveTo(17f, 6.5f); lineTo(19.8f, 6.5f); lineTo(19.8f, 9f)
            quadTo(19.8f, 11.2f, 16.4f, 11.2f)
        }
    }

    val LineChart: ImageVector by lazy {
        strokeIcon("LineChart") {
            moveTo(4f, 19.5f); lineTo(20f, 19.5f)
            moveTo(4f, 4.5f); lineTo(4f, 19.5f)
            moveTo(6.5f, 15f); lineTo(10.5f, 10.5f); lineTo(14.5f, 13f); lineTo(19.5f, 7f)
        }
    }

    val Document: ImageVector by lazy {
        strokeIcon("Document") {
            moveTo(6f, 3.5f); lineTo(14.5f, 3.5f); lineTo(18.5f, 7.5f); lineTo(18.5f, 20.5f); lineTo(6f, 20.5f); close()
            moveTo(14.5f, 3.5f); lineTo(14.5f, 7.5f); lineTo(18.5f, 7.5f)
            moveTo(9f, 11.5f); lineTo(15.5f, 11.5f)
            moveTo(9f, 15.5f); lineTo(13.5f, 15.5f)
        }
    }

    val EyeOff: ImageVector by lazy {
        strokeIcon("EyeOff") {
            // Eye contour
            moveTo(3f, 12f)
            quadTo(12f, 4.5f, 21f, 12f)
            quadTo(12f, 19.5f, 3f, 12f)
            close()
            // Slash
            moveTo(4.5f, 4.5f); lineTo(19.5f, 19.5f)
        }
    }

    val ArrowUpRight: ImageVector by lazy {
        strokeIcon("ArrowUpRight", strokeWidth = 2.2f) {
            moveTo(7f, 17f); lineTo(17f, 7f)
            moveTo(9f, 7f); lineTo(17f, 7f); lineTo(17f, 15f)
        }
    }

    val Close: ImageVector by lazy {
        strokeIcon("Close", strokeWidth = 2.3f) {
            moveTo(6.5f, 6.5f); lineTo(17.5f, 17.5f)
            moveTo(17.5f, 6.5f); lineTo(6.5f, 17.5f)
        }
    }

    val Grid3x3: ImageVector by lazy {
        strokeIcon("Grid3x3", strokeWidth = 1.9f) {
            val coords = listOf(4.5f, 10.25f, 16f)
            val s = 3.5f
            for (y in coords) {
                for (x in coords) {
                    moveTo(x, y); lineTo(x + s, y); lineTo(x + s, y + s); lineTo(x, y + s); close()
                }
            }
        }
    }

    val ListBullets: ImageVector by lazy {
        strokeIcon("ListBullets", strokeWidth = 2.1f) {
            moveTo(5f, 7f); lineTo(5.6f, 7f)
            moveTo(9.5f, 7f); lineTo(19.5f, 7f)
            moveTo(5f, 12f); lineTo(5.6f, 12f)
            moveTo(9.5f, 12f); lineTo(19.5f, 12f)
            moveTo(5f, 17f); lineTo(5.6f, 17f)
            moveTo(9.5f, 17f); lineTo(19.5f, 17f)
        }
    }

    val ListCard: ImageVector by lazy {
        strokeIcon("ListCard", strokeWidth = 2.1f) {
            // Outer rounded card
            moveTo(5f, 5.5f); lineTo(19f, 5.5f)
            quadTo(20.5f, 5.5f, 20.5f, 7f); lineTo(20.5f, 17f)
            quadTo(20.5f, 18.5f, 19f, 18.5f); lineTo(5f, 18.5f)
            quadTo(3.5f, 18.5f, 3.5f, 17f); lineTo(3.5f, 7f)
            quadTo(3.5f, 5.5f, 5f, 5.5f); close()
            // Three inner bullet lines
            moveTo(7f, 9.2f); lineTo(7.4f, 9.2f)
            moveTo(10.5f, 9.2f); lineTo(17f, 9.2f)
            moveTo(7f, 12f); lineTo(7.4f, 12f)
            moveTo(10.5f, 12f); lineTo(17f, 12f)
            moveTo(7f, 14.8f); lineTo(7.4f, 14.8f)
            moveTo(10.5f, 14.8f); lineTo(17f, 14.8f)
        }
    }

    val SessionsDeck: ImageVector by lazy {
        strokeIcon("SessionsDeck", strokeWidth = 2.1f) {
            // Top stacked bars
            moveTo(8.5f, 4f); lineTo(15.5f, 4f)
            moveTo(6.5f, 7.2f); lineTo(17.5f, 7.2f)
            // Main front card
            moveTo(6f, 10.5f); lineTo(18f, 10.5f)
            quadTo(19f, 10.5f, 19f, 11.5f); lineTo(19f, 19f)
            quadTo(19f, 20f, 18f, 20f); lineTo(6f, 20f)
            quadTo(5f, 20f, 5f, 19f); lineTo(5f, 11.5f)
            quadTo(5f, 10.5f, 6f, 10.5f); close()
        }
    }

    val Folder: ImageVector by lazy {
        strokeIcon("Folder", strokeWidth = 2.0f) {
            moveTo(3.5f, 6.5f)
            quadTo(3.5f, 5f, 5f, 5f)
            lineTo(9.5f, 5f)
            lineTo(11.5f, 7.5f)
            lineTo(19f, 7.5f)
            quadTo(20.5f, 7.5f, 20.5f, 9f)
            lineTo(20.5f, 17.5f)
            quadTo(20.5f, 19f, 19f, 19f)
            lineTo(5f, 19f)
            quadTo(3.5f, 19f, 3.5f, 17.5f)
            close()
        }
    }
}
