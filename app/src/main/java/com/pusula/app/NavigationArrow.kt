package com.pusula.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable fun NavigationArrow(onClick: () -> Unit) {
    val color = MaterialTheme.colorScheme.onPrimaryContainer
    FilledIconButton(onClick = onClick, modifier = Modifier.size(52.dp).semantics { contentDescription = "Geri dön" }, colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Canvas(Modifier.size(30.dp)) {
            val stroke = 3.dp.toPx()
            drawLine(color, Offset(size.width * .82f, size.height * .5f), Offset(size.width * .18f, size.height * .5f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(color, Offset(size.width * .18f, size.height * .5f), Offset(size.width * .47f, size.height * .2f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(color, Offset(size.width * .18f, size.height * .5f), Offset(size.width * .47f, size.height * .8f), strokeWidth = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}
