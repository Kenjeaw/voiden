package com.example.voiden.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.voiden.R
import com.example.voiden.data.model.AppInfo
import com.example.voiden.ui.theme.Spacing16
import com.example.voiden.ui.theme.Spacing24
import com.example.voiden.ui.theme.Spacing32

@Composable
fun AppActionSheet(
    appInfo: AppInfo,
    isFavorite: Boolean,
    isMindful: Boolean,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleMindful: () -> Unit,
    onRemove: () -> Unit
) {
    BottomSheetSurface(onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Spacing32)
        ) {
            Text(
                text = appInfo.label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = Spacing24, vertical = Spacing16)
            )

            BottomSheetActionRow(
                painter = painterResource(
                    id = if (isFavorite) R.drawable.ic_star_filled else R.drawable.ic_star_outline
                ),
                text = if (isFavorite) "Remove from Favorites" else "Add to Favorites",
                tint = MaterialTheme.colorScheme.onSurface,
                onClick = {
                    onToggleFavorite()
                    onDismiss()
                }
            )

            BottomSheetActionRow(
                painter = painterResource(id = R.drawable.ic_mindful),
                text = if (isMindful) "Remove from Mindful" else "Set as Mindful",
                tint = if (isMindful) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                onClick = {
                    onToggleMindful()
                    onDismiss()
                }
            )

            BottomSheetActionRow(
                painter = painterResource(id = R.drawable.ic_visibility_off),
                text = "Remove app",
                tint = MaterialTheme.colorScheme.onSurface,
                onClick = {
                    onRemove()
                    onDismiss()
                }
            )
        }
    }
}
