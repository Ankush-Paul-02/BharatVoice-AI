package com.bharatvoice.ai.core.accessibility

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * Enforces BharatVoice AI's senior accessibility minimum touch target of 64dp.
 */
fun Modifier.seniorTouchTarget(): Modifier = this.defaultMinSize(minWidth = 64.dp, minHeight = 64.dp)

fun Modifier.semanticHeading(): Modifier = this.semantics { heading() }

fun Modifier.politeLiveRegion(description: String? = null): Modifier = this.semantics {
    liveRegion = LiveRegionMode.Polite
    if (description != null) {
        contentDescription = description
    }
}

fun Modifier.assertiveLiveRegion(description: String? = null): Modifier = this.semantics {
    liveRegion = LiveRegionMode.Assertive
    if (description != null) {
        contentDescription = description
    }
}
