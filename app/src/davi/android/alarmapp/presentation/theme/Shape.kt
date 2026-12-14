package davi.android.alarmapp.presentation.theme

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.PathParser

// Outlines of MaterialShapes.Cookie6Sided and MaterialShapes.Pill in a 1x1 box.
// Wear Compose does not have them, only the handheld Material3 library does.
val CookieShape = pathShape(
        "M0.717 0.873C0.700 0.883 0.684 0.894 0.670 0.908C0.669 0.909 0.669 0.909 0.668 0.909" +
        "C0.574 1.000 0.426 1.000 0.332 0.909C0.304 0.882 0.269 0.862 0.232 0.851" +
        "C0.231 0.851 0.230 0.851 0.230 0.851C0.104 0.814 0.030 0.686 0.062 0.559" +
        "C0.071 0.521 0.071 0.481 0.062 0.443C0.062 0.442 0.061 0.442 0.061 0.441" +
        "C0.030 0.314 0.104 0.186 0.230 0.150C0.267 0.139 0.302 0.119 0.330 0.092" +
        "C0.331 0.091 0.331 0.091 0.332 0.091C0.426 0.000 0.574 0.000 0.668 0.091" +
        "C0.696 0.118 0.731 0.138 0.768 0.149C0.769 0.149 0.770 0.149 0.770 0.149" +
        "C0.896 0.186 0.970 0.314 0.938 0.441C0.929 0.479 0.929 0.519 0.938 0.557" +
        "C0.938 0.558 0.939 0.558 0.939 0.559C0.970 0.686 0.896 0.814 0.770 0.850" +
        "C0.751 0.856 0.733 0.863 0.717 0.873Z"
)

val PillShape = pathShape(
        "M0.873 0.127C0.940 0.194 0.985 0.284 0.995 0.384C0.997 0.399 0.998 0.413 1.000 0.428" +
        "C0.999 0.544 0.953 0.655 0.871 0.737C0.826 0.781 0.781 0.826 0.737 0.871" +
        "C0.655 0.953 0.544 0.999 0.428 1.000C0.413 0.998 0.399 0.997 0.384 0.995" +
        "C0.184 0.975 0.025 0.816 0.005 0.616C0.003 0.601 0.002 0.587 0.000 0.572" +
        "C0.001 0.456 0.047 0.345 0.129 0.263C0.174 0.219 0.219 0.174 0.263 0.129" +
        "C0.345 0.047 0.456 0.001 0.572 0.000C0.587 0.002 0.601 0.003 0.616 0.005" +
        "C0.716 0.015 0.806 0.060 0.873 0.127Z"
)

private fun pathShape(pathData: String): Shape = GenericShape { size, _ ->
    addPath(PathParser().parsePathString(pathData).toPath())
    transform(Matrix().apply { scale(size.width, size.height) })
}
