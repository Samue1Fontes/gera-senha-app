package com.senhafacil.app.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.senhafacil.app.R
import com.senhafacil.app.domain.model.PasswordOption
import com.senhafacil.app.ui.theme.GeraSenhaThemeTokens
import com.senhafacil.app.ui.util.pressScale

@Composable
fun PasswordOptionSelector(
    selectedOption: PasswordOption,
    onOptionSelected: (PasswordOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OptionButton(
                label = stringResource(R.string.option_letters_only),
                isSelected = selectedOption == PasswordOption.LETTERS_ONLY,
                onClick = { onOptionSelected(PasswordOption.LETTERS_ONLY) },
                modifier = Modifier.weight(1f)
            )
            OptionButton(
                label = stringResource(R.string.option_numbers_only),
                isSelected = selectedOption == PasswordOption.NUMBERS_ONLY,
                onClick = { onOptionSelected(PasswordOption.NUMBERS_ONLY) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OptionButton(
                label = stringResource(R.string.option_alphanumeric),
                isSelected = selectedOption == PasswordOption.ALPHANUMERIC,
                onClick = { onOptionSelected(PasswordOption.ALPHANUMERIC) },
                modifier = Modifier.weight(1f)
            )
            OptionButton(
                label = stringResource(R.string.option_special_only),
                isSelected = selectedOption == PasswordOption.SPECIAL_ONLY,
                onClick = { onOptionSelected(PasswordOption.SPECIAL_ONLY) },
                modifier = Modifier.weight(1f)
            )
        }

        OptionButton(
            label = stringResource(R.string.option_complete),
            isSelected = selectedOption == PasswordOption.COMPLETE,
            onClick = { onOptionSelected(PasswordOption.COMPLETE) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun OptionButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = GeraSenhaThemeTokens.extendedColors
    val interactionSource = remember { MutableInteractionSource() }
    val containerColor = if (isSelected) {
        extendedColors.optionSelectedContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val contentColor = if (isSelected) {
        extendedColors.optionSelectedContent
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val borderColor = if (isSelected) {
        extendedColors.optionSelectedContainer
    } else {
        MaterialTheme.colorScheme.outline
    }

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = MaterialTheme.shapes.medium,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        modifier = modifier
            .height(48.dp)
            .pressScale(interactionSource = interactionSource, pressedScale = 0.96f)
            .semantics {
                role = Role.RadioButton
                selected = isSelected
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@StringRes
fun PasswordOption.labelRes(): Int = when (this) {
    PasswordOption.NUMBERS_ONLY -> R.string.option_numbers_only
    PasswordOption.LETTERS_ONLY -> R.string.option_letters_only
    PasswordOption.ALPHANUMERIC -> R.string.option_alphanumeric
    PasswordOption.SPECIAL_ONLY -> R.string.option_special_only
    PasswordOption.COMPLETE -> R.string.option_complete
}
