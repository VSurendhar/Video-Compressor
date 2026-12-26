package com.voiddeveleopers.videocompressor.feature.settings.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.voiddeveleopers.videocompressor.core.designsystem.AppColors
import com.voiddeveleopers.videocompressor.core.designsystem.AppIcons
import com.voiddeveleopers.videocompressor.core.designsystem.AppPreview
import com.voiddeveleopers.videocompressor.core.designsystem.AppType
import com.voiddeveleopers.videocompressor.core.designsystem.PreviewColumn

private val CardShape = RoundedCornerShape(20.dp)

private fun Modifier.card() = fillMaxWidth()
    .clip(CardShape)
    .background(AppColors.Surface)
    .border(2.dp, AppColors.Border, CardShape)

@Composable
fun TrustCard(title: String, body: String) {
    Row(Modifier.card().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Icon(AppIcons.Lock, null, Modifier.padding(top = 2.dp).size(22.dp), tint = AppColors.TextPrimary)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = AppType.Label, color = AppColors.TextPrimary)
            Text(body, style = AppType.Body14, color = AppColors.TextSecondary)
        }
    }
}

@Composable
fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Text(
            title,
            style = AppType.Label,
            color = AppColors.TextSecondary,
            modifier = Modifier.padding(top = 28.dp, bottom = 12.dp),
        )
        Column(Modifier.card().padding(vertical = 2.dp), content = content)
    }
}

@Composable
fun RowDivider() {
    Box(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(2.dp).background(AppColors.Border))
}

@Composable
fun SettingsRow(title: String, description: String, modifier: Modifier = Modifier, end: @Composable () -> Unit = {}) {
    Row(
        modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = AppType.Label, color = AppColors.TextPrimary)
            Text(description, style = AppType.Body14, color = AppColors.TextSecondary)
        }
        end()
    }
}

@Composable
fun SwitchRow(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    SettingsRow(title, description, Modifier.toggleable(checked, role = Role.Switch, onValueChange = onChange)) {
        // The row handles the tap, so the switch only shows the state.
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = AppColors.OnPrimary,
                checkedTrackColor = AppColors.Primary,
                uncheckedThumbColor = AppColors.TextPrimary,
                uncheckedTrackColor = AppColors.BorderStrong,
                uncheckedBorderColor = AppColors.BorderStrong,
            ),
        )
    }
}

@Composable
fun ClickRow(title: String, description: String, onClick: () -> Unit) {
    SettingsRow(title, description, Modifier.clickable(role = Role.Button, onClick = onClick))
}

@AppPreview
@Composable
private fun SettingsGroupPreview() = PreviewColumn {
    TrustCard("Everything stays on this phone", "Video Compressor works offline.")
    SettingsGroup("Defaults") {
        SwitchRow("Keep date and location", "New files keep when they were filmed.", checked = true, onChange = {})
        RowDivider()
        SwitchRow("Notify me when a job finishes", "Tells you when it is done.", checked = false, onChange = {})
    }
}
