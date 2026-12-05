package com.santidev.biotrack.ui.composables

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun HomeActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  FilledTonalButton(
    onClick = onClick,
    modifier = modifier
      .fillMaxWidth()
      .height(64.dp),
    colors = ButtonColors(
      containerColor = Color(0xFF0047B7),
      contentColor = Color(0xFFFCFCFC),
      disabledContainerColor = Color(0xFF256862),
      disabledContentColor = Color(0xFFFCFCFC),
    ),
  ) {
    Text(text, style = MaterialTheme.typography.titleLarge)
  }
}