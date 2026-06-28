package com.justloseyourself.pulse.ui.telemetry.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.justloseyourself.pulse.domain.model.Diagnostic
import com.justloseyourself.pulse.domain.model.Severity
import com.justloseyourself.pulse.ui.theme.Dimens
import com.justloseyourself.pulse.ui.theme.PulseTheme

@Composable
fun WarningsList(
    warnings: List<Diagnostic>,
    faultCodes: List<Diagnostic>,
    modifier: Modifier = Modifier,
) {
    if (warnings.isEmpty() && faultCodes.isEmpty()) return

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Dimens.CardPadding)) {
            if (faultCodes.isNotEmpty()) {
                Text(text = "Faults", style = MaterialTheme.typography.titleMedium)
                faultCodes.forEach { DiagnosticItem(it) }
                if (warnings.isNotEmpty()) Spacer(modifier = Modifier.height(Dimens.SectionGap))
            }
            if (warnings.isNotEmpty()) {
                Text(text = "Warnings", style = MaterialTheme.typography.titleMedium)
                warnings.forEach { DiagnosticItem(it) }
            }
        }
    }
}

@Composable
private fun DiagnosticItem(diagnostic: Diagnostic) {
    Column(modifier = Modifier.padding(vertical = Dimens.DiagnosticItemGap)) {
        Text(text = diagnostic.code, style = MaterialTheme.typography.titleSmall)
        Text(
            text = "${diagnostic.message} (${diagnostic.severity.label()})",
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

private fun Severity.label(): String = when (this) {
    Severity.Info -> "info"
    Severity.Warning -> "warning"
    Severity.Critical -> "critical"
    is Severity.Unknown -> "$raw (new)"
}

@Preview(showBackground = true)
@Composable
private fun WarningsListPreview() {
    PulseTheme {
        WarningsList(
            warnings = listOf(
                Diagnostic("W_MOT_TEMP_HIGH", "Motor temperature elevated", Severity.Warning),
                Diagnostic("W_BAT_LOW", "Battery low", Severity.Info),
            ),
            faultCodes = emptyList(),
        )
    }
}
