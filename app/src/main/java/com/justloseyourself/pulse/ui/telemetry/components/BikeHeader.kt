package com.justloseyourself.pulse.ui.telemetry.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import coil3.compose.AsyncImage
import com.justloseyourself.pulse.R
import com.justloseyourself.pulse.domain.model.Bike
import com.justloseyourself.pulse.ui.theme.Dimens
import com.justloseyourself.pulse.ui.theme.PulseTheme

@Composable
fun BikeHeader(bike: Bike, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Dimens.HeaderVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = bike.imageUrl,
            contentDescription = bike.model,
            modifier = Modifier
                .size(Dimens.HeaderImageSize)
                .clip(RoundedCornerShape(Dimens.HeaderImageCorner)),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.ic_launcher_foreground),
            error = painterResource(R.drawable.ic_launcher_foreground),
        )
        Spacer(modifier = Modifier.width(Dimens.HeaderImageGap))
        Column {
            Text(
                text = "${bike.model} ${bike.variant}",
                style = MaterialTheme.typography.titleLarge,
            )
            val firmware = bike.firmwareVersion
            if (firmware != null) {
                Text(
                    text = "Firmware $firmware",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BikeHeaderPreview() {
    PulseTheme {
        BikeHeader(
            bike = Bike(
                model = "Stark VARG MX 1.2",
                variant = "Alpha",
                firmwareVersion = "3.4.1",
                imageUrl = null,
            ),
        )
    }
}
