package com.Guzvowi6.Didlin.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Guzvowi6.Didlin.R
import com.Guzvowi6.Didlin.core.di.ServiceLocator
import com.Guzvowi6.Didlin.core.theme.CoralPrimary
import com.Guzvowi6.Didlin.core.theme.MintSecondary
import com.Guzvowi6.Didlin.core.theme.NavyBorder
import com.Guzvowi6.Didlin.core.theme.NavyElevated
import com.Guzvowi6.Didlin.core.theme.TextMuted
import com.Guzvowi6.Didlin.core.theme.TextPrimary
import com.Guzvowi6.Didlin.core.theme.TextSecondary
import com.Guzvowi6.Didlin.core.ui.AppBackdrop
import com.Guzvowi6.Didlin.core.ui.Blob
import com.Guzvowi6.Didlin.core.ui.SecondaryButton
import com.Guzvowi6.Didlin.core.ui.SectionHeader
import com.Guzvowi6.Didlin.domain.model.TimerMode
import com.Guzvowi6.Didlin.presentation.dialog.ConfirmResetDialog

@Composable
fun SettingsPanel(onMenu: () -> Unit) {
    val model: SettingsViewModel = viewModel(factory = ServiceLocator.factory)
    val state by model.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        model.refresh()
    }

    AppBackdrop(
        overlay = listOf(Color(0xCC0B1222), Color(0xEB070F1C)),
        blobs = listOf(Blob(MintSecondary.copy(alpha = 0.12f), 0.78f, 0.68f, 280.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            SectionHeader(
                title = stringResource(R.string.title_settings),
                menuLabel = stringResource(R.string.cta_menu),
                onMenu = onMenu
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OptionCard(
                    title = stringResource(R.string.settings_timer_title),
                    description = stringResource(R.string.settings_timer_desc)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimerChip(
                            labelRes = R.string.timer_relaxed,
                            selected = state.timerMode == TimerMode.RELAXED,
                            onSelect = { model.selectTimer(TimerMode.RELAXED) },
                            modifier = Modifier.weight(1f)
                        )
                        TimerChip(
                            labelRes = R.string.timer_standard,
                            selected = state.timerMode == TimerMode.STANDARD,
                            onSelect = { model.selectTimer(TimerMode.STANDARD) },
                            modifier = Modifier.weight(1f)
                        )
                        TimerChip(
                            labelRes = R.string.timer_express,
                            selected = state.timerMode == TimerMode.EXPRESS,
                            onSelect = { model.selectTimer(TimerMode.EXPRESS) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OptionCard(
                    title = stringResource(R.string.settings_values_title),
                    description = stringResource(R.string.settings_values_desc)
                ) {
                    SwitchRow(
                        checked = state.showTileValues,
                        onChange = model::toggleTileValues,
                        onLabel = stringResource(R.string.state_switch_on),
                        offLabel = stringResource(R.string.state_switch_off)
                    )
                }

                OptionCard(
                    title = stringResource(R.string.settings_contrast_title),
                    description = stringResource(R.string.settings_contrast_desc)
                ) {
                    SwitchRow(
                        checked = state.highContrast,
                        onChange = model::toggleContrast,
                        onLabel = stringResource(R.string.state_switch_on),
                        offLabel = stringResource(R.string.state_switch_off)
                    )
                }

                OptionCard(
                    title = stringResource(R.string.settings_reset_title),
                    description = stringResource(R.string.settings_reset_desc)
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.cta_reset_progress),
                        accent = CoralPrimary,
                        onClick = model::askReset,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.disclaimer_virtual),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.disclaimer_offline),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (state.confirmReset) {
        ConfirmResetDialog(
            onConfirm = model::confirmReset,
            onCancel = model::cancelReset
        )
    }
}

@Composable
private fun OptionCard(
    title: String,
    description: String,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyElevated.copy(alpha = 0.85f), shape)
            .border(1.dp, Color.White.copy(alpha = 0.08f), shape)
            .padding(14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun TimerChip(
    labelRes: Int,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val label = stringResource(labelRes)
    Box(
        modifier = modifier
            .height(44.dp)
            .background(
                if (selected) CoralPrimary.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f),
                shape
            )
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) CoralPrimary else NavyBorder,
                shape
            )
            .clickable(onClick = onSelect)
            .semantics { stateDescription = label },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) CoralPrimary else TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SwitchRow(
    checked: Boolean,
    onChange: (Boolean) -> Unit,
    onLabel: String,
    offLabel: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (checked) onLabel else offLabel,
            style = MaterialTheme.typography.labelSmall,
            color = if (checked) MintSecondary else TextMuted
        )
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MintSecondary,
                checkedTrackColor = MintSecondary.copy(alpha = 0.3f),
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = NavyBorder
            ),
            modifier = Modifier.semantics {
                stateDescription = if (checked) onLabel else offLabel
            }
        )
    }
}
