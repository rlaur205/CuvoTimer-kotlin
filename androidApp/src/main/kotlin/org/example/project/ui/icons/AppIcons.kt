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

    private fun fillIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd, pathBuilder = block)
        }.build()

    val Sun by lazy {
        strokeIcon("Sun") {
            moveTo(17f, 12f)
            arcTo(5f, 5f, 0f, false, true, 7f, 12f)
            arcTo(5f, 5f, 0f, false, true, 17f, 12f)
            moveTo(12f, 2f); lineTo(12f, 4f)
            moveTo(12f, 20f); lineTo(12f, 22f)
            moveTo(2f, 12f); lineTo(4f, 12f)
            moveTo(20f, 12f); lineTo(22f, 12f)
            moveTo(5f, 5f); lineTo(6.5f, 6.5f)
            moveTo(17.5f, 17.5f); lineTo(19f, 19f)
            moveTo(5f, 19f); lineTo(6.5f, 17.5f)
            moveTo(17.5f, 6.5f); lineTo(19f, 5f)
        }
    }

    val Moon by lazy {
        strokeIcon("Moon") {
            moveTo(20.7f, 14.6f)
            curveTo(14.2f, 16.6f, 7.6f, 10.3f, 9.5f, 3.4f)
            curveTo(4f, 5f, 1.8f, 11.1f, 4.4f, 16.2f)
            curveTo(7.6f, 22.6f, 17.6f, 22.6f, 20.7f, 14.6f)
            close()
        }
    }

    val SystemAppearance by lazy {
        strokeIcon("SystemAppearance") {
            moveTo(20f, 12f)
            arcTo(8f, 8f, 0f, false, true, 4f, 12f)
            arcTo(8f, 8f, 0f, false, true, 20f, 12f)
            moveTo(12f, 4f); lineTo(12f, 20f)
            moveTo(12.5f, 7f); lineTo(16f, 7f)
            moveTo(12.5f, 10f); lineTo(18f, 10f)
            moveTo(12.5f, 13f); lineTo(18f, 13f)
            moveTo(12.5f, 16f); lineTo(16f, 16f)
        }
    }

    val NavigationChart by lazy {
        strokeIcon("NavigationChart", 1.7f) {
            moveTo(3f, 13f); lineTo(7f, 13f); lineTo(7f, 21f); lineTo(3f, 21f); close()
            moveTo(10f, 8f); lineTo(14f, 8f); lineTo(14f, 21f); lineTo(10f, 21f); close()
            moveTo(17f, 3f); lineTo(21f, 3f); lineTo(21f, 21f); lineTo(17f, 21f); close()
        }
    }

    val NavigationChartFilled by lazy {
        fillIcon("NavigationChartFilled") {
            moveTo(3f, 12f); lineTo(6f, 12f); quadTo(7f, 12f, 7f, 13f)
            lineTo(7f, 20f); quadTo(7f, 21f, 6f, 21f); lineTo(3f, 21f)
            quadTo(2f, 21f, 2f, 20f); lineTo(2f, 13f); quadTo(2f, 12f, 3f, 12f); close()
            moveTo(10.5f, 8f); lineTo(13.5f, 8f); quadTo(14.5f, 8f, 14.5f, 9f)
            lineTo(14.5f, 20f); quadTo(14.5f, 21f, 13.5f, 21f); lineTo(10.5f, 21f)
            quadTo(9.5f, 21f, 9.5f, 20f); lineTo(9.5f, 9f); quadTo(9.5f, 8f, 10.5f, 8f); close()
            moveTo(18f, 3f); lineTo(21f, 3f); quadTo(22f, 3f, 22f, 4f)
            lineTo(22f, 20f); quadTo(22f, 21f, 21f, 21f); lineTo(18f, 21f)
            quadTo(17f, 21f, 17f, 20f); lineTo(17f, 4f); quadTo(17f, 3f, 18f, 3f); close()
        }
    }

    val NavigationStopwatchFilled by lazy {
        fillIcon("NavigationStopwatchFilled") {
            moveTo(9f, 2f); lineTo(15f, 2f); lineTo(15f, 4f); lineTo(13f, 4f)
            lineTo(13f, 5.1f); quadTo(15.5f, 5.5f, 17f, 6.8f); lineTo(19f, 4.9f)
            lineTo(20.5f, 6.5f); lineTo(18.6f, 8.5f); quadTo(20.5f, 11f, 20.5f, 14f)
            arcTo(8.5f, 8.5f, 0f, true, true, 11f, 5.1f)
            lineTo(11f, 4f); lineTo(9f, 4f); close()
            moveTo(11.3f, 8f); lineTo(12.7f, 8f); lineTo(12.7f, 14f)
            quadTo(12f, 15f, 11.3f, 14f); close()
        }
    }

    val NavigationTrayFilled by lazy {
        fillIcon("NavigationTrayFilled") {
            moveTo(5f, 5f); lineTo(19f, 5f); lineTo(23f, 13f); lineTo(23f, 18f)
            quadTo(23f, 20f, 21f, 20f); lineTo(3f, 20f); quadTo(1f, 20f, 1f, 18f)
            lineTo(1f, 13f); close()
            moveTo(6.2f, 7f); lineTo(17.8f, 7f); lineTo(20.7f, 13f)
            lineTo(15.9f, 13f); lineTo(14.3f, 15.2f); lineTo(9.7f, 15.2f)
            lineTo(8.1f, 13f); lineTo(3.3f, 13f); close()
        }
    }

    val NavigationArchiveFilled by lazy {
        fillIcon("NavigationArchiveFilled") {
            moveTo(3f, 5f); quadTo(3f, 4f, 4f, 4f); lineTo(20f, 4f)
            quadTo(21f, 4f, 21f, 5f); lineTo(21f, 8f); lineTo(3f, 8f); close()
            moveTo(4.8f, 9.6f); lineTo(19.2f, 9.6f); lineTo(19.2f, 19f)
            quadTo(19.2f, 20.5f, 17.7f, 20.5f); lineTo(6.3f, 20.5f)
            quadTo(4.8f, 20.5f, 4.8f, 19f); close()
            moveTo(9f, 12.5f); lineTo(15f, 12.5f); lineTo(15f, 14f); lineTo(9f, 14f); close()
        }
    }

    val NavigationSettingsFilled by lazy {
        fillIcon("NavigationSettingsFilled") {
            moveTo(10f, 2f); lineTo(14f, 2f); lineTo(14.7f, 5f)
            lineTo(16.6f, 6.1f); lineTo(19.4f, 5.2f); lineTo(21.4f, 8.7f)
            lineTo(19.3f, 10.9f); lineTo(19.3f, 13.1f); lineTo(21.4f, 15.3f)
            lineTo(19.4f, 18.8f); lineTo(16.6f, 17.9f); lineTo(14.7f, 19f)
            lineTo(14f, 22f); lineTo(10f, 22f); lineTo(9.3f, 19f)
            lineTo(7.4f, 17.9f); lineTo(4.6f, 18.8f); lineTo(2.6f, 15.3f)
            lineTo(4.7f, 13.1f); lineTo(4.7f, 10.9f); lineTo(2.6f, 8.7f)
            lineTo(4.6f, 5.2f); lineTo(7.4f, 6.1f); lineTo(9.3f, 5f); close()
            moveTo(12f, 8.7f); arcTo(3.3f, 3.3f, 0f, true, true, 11.99f, 8.7f); close()
        }
    }

    val Share: ImageVector by lazy {
        strokeIcon("Share") {
            moveTo(12f, 16f)
            lineTo(12f, 3f)
            moveTo(8f, 7f)
            lineTo(12f, 3f)
            lineTo(16f, 7f)
            moveTo(7f, 10f)
            lineTo(5f, 10f)
            lineTo(5f, 20f)
            lineTo(19f, 20f)
            lineTo(19f, 10f)
            lineTo(17f, 10f)
        }
    }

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

    val NavigationTray: ImageVector by lazy {
        strokeIcon("NavigationTray", 2f) {
            moveTo(4f, 6f); lineTo(20f, 6f); lineTo(21f, 16f)
            lineTo(19f, 19f); lineTo(5f, 19f); lineTo(3f, 16f); close()
            moveTo(3.5f, 14f); lineTo(8f, 14f); lineTo(9.5f, 16f)
            lineTo(14.5f, 16f); lineTo(16f, 14f); lineTo(20.5f, 14f)
        }
    }

    val NavigationArchive: ImageVector by lazy {
        strokeIcon("NavigationArchive", 2f) {
            moveTo(4f, 4f); lineTo(20f, 4f); lineTo(20f, 8f); lineTo(4f, 8f); close()
            moveTo(6f, 8f); lineTo(6f, 20f); lineTo(18f, 20f); lineTo(18f, 8f)
            moveTo(10f, 12f); lineTo(14f, 12f)
        }
    }

    val NavigationSettings: ImageVector by lazy {
        strokeIcon("NavigationSettings", 1.8f) {
            moveTo(10f, 3f); lineTo(14f, 3f); lineTo(14.6f, 5.3f)
            lineTo(16.3f, 6.3f); lineTo(18.6f, 5.7f); lineTo(20.6f, 9.2f)
            lineTo(18.9f, 10.9f); lineTo(18.9f, 13.1f); lineTo(20.6f, 14.8f)
            lineTo(18.6f, 18.3f); lineTo(16.3f, 17.7f); lineTo(14.6f, 18.7f)
            lineTo(14f, 21f); lineTo(10f, 21f); lineTo(9.4f, 18.7f)
            lineTo(7.7f, 17.7f); lineTo(5.4f, 18.3f); lineTo(3.4f, 14.8f)
            lineTo(5.1f, 13.1f); lineTo(5.1f, 10.9f); lineTo(3.4f, 9.2f)
            lineTo(5.4f, 5.7f); lineTo(7.7f, 6.3f); lineTo(9.4f, 5.3f); close()
            moveTo(12f, 9f); arcTo(3f, 3f, 0f, true, true, 11.99f, 9f); close()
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
