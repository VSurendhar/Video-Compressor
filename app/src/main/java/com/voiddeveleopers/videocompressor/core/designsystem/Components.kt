package com.voiddeveleopers.videocompressor.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AppIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .alpha(if (enabled) 1f else 0.50f)
            .size(44.dp)
            .clip(shape)
            .background(if (pressed) AppColors.Elevated else AppColors.Surface)
            .border(2.dp, AppColors.Border, shape)
            .clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, Modifier.size(iconSize), tint = AppColors.TextPrimary)
    }
}

@Composable
fun AppChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .heightIn(min = 36.dp)
            .clip(CircleShape)
            .background(if (selected) AppColors.Primary else AppColors.Surface)
            .border(2.dp, if (selected) AppColors.Primary else AppColors.Border, CircleShape)
            .selectable(selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = if (selected) AppType.Label else AppType.Medium14,
            color = if (selected) AppColors.OnPrimary else AppColors.TextSecondary,
            maxLines = 1,
        )
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) =
    AppButton(text, onClick, modifier, AppColors.Primary, AppColors.Primary, AppColors.OnPrimary, AppType.Button)

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) =
    AppButton(text, onClick, modifier, AppColors.Elevated, AppColors.BorderStrong, AppColors.TextPrimary, AppType.Title)

@Composable
private fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    fill: Color,
    edge: Color,
    content: Color,
    style: TextStyle,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(fill)
            .border(2.dp, edge, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = style, color = content, textAlign = TextAlign.Center)
    }
}

@AppPreview
@Composable
private fun AppIconButtonPreview() = PreviewColumn {
    AppIconButton(AppIcons.Search, "Search", {})
    AppIconButton(AppIcons.Sort, "Sort", {}, enabled = false)
}

@AppPreview
@Composable
private fun AppChipPreview() = PreviewColumn {
    AppChip("All", selected = true, onClick = {})
    AppChip("Camera", selected = false, onClick = {})
}

@AppPreview
@Composable
private fun PrimaryButtonPreview() = PreviewColumn {
    PrimaryButton("Allow access", {})
}

@AppPreview
@Composable
private fun SecondaryButtonPreview() = PreviewColumn {
    SecondaryButton("Try again", {})
}
