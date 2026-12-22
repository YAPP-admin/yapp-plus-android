package com.yapp.plus.feature.community.gathering

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.theme.YappTheme

@Preview(showBackground = true)
@Composable
internal fun GatheringMediaImagePreview() {
    YappTheme { GatheringImage(null, null, Modifier.size(72.dp)) }
}

@Preview(showBackground = true)
@Composable
internal fun GatheringMediaGraphicPreview() {
    YappTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GatheringGraphic(R.raw.gathering_heart, null, Modifier.size(16.dp))
            GatheringGraphic(R.raw.gathering_comment, null, Modifier.size(16.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
internal fun GatheringMediaStampsPreview() {
    YappTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Image(painterResource(R.drawable.gathering_stamp_complete), null, Modifier.size(36.dp))
            Image(painterResource(R.drawable.gathering_stamp_none), null, Modifier.size(36.dp))
        }
    }
}
