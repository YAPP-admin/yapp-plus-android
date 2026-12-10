package com.yapp.plus.feature.community.settlement.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.yapp.plus.core.designsystem.R
import com.yapp.plus.core.designsystem.components.surface.YappClickableSurface
import com.yapp.plus.core.designsystem.components.text.YappText
import com.yapp.plus.core.designsystem.theme.YappMainColor
import com.yapp.plus.core.designsystem.theme.YappTypography
import com.yapp.plus.domain.settlement.model.SettlementPhoto
import com.yapp.plus.feature.community.settlement.SettlementReceiptViewer
import java.time.Instant

@Composable
internal fun SettlementProofs(
    photos: List<SettlementPhoto>,
    onReload: () -> Unit,
) {
    val available = photos.filter { it.url != null }
    if (available.isEmpty()) return
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        YappText(
            stringResource(R.string.community_proof_label),
            YappTypography.scaleT4Medium,
            YappMainColor.textSubtle,
            Modifier.width(64.dp),
        )
        LazyRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(available, key = { _, photo -> photo.id }) { index, photo ->
                val description = stringResource(R.string.community_open_proof, index + 1)
                YappClickableSurface(
                    onClick = {
                        selected = photo.id
                        if (photo.activeUrl(Instant.now()) == null) onReload()
                    },
                    shape = RoundedCornerShape(8.dp),
                    color = YappMainColor.basement,
                    border = BorderStroke(1.dp, YappMainColor.dividerMuted),
                    modifier = Modifier.size(48.dp).semantics { contentDescription = description },
                ) {
                    ProtectedPhoto(photo.activeUrl(Instant.now()), Modifier.fillMaxSize())
                }
            }
        }
    }
    if (selected != null) {
        SettlementReceiptViewer(photos, selected) { selected = null }
    }
}
