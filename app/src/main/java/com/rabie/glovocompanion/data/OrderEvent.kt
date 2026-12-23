package com.rabie.glovocompanion.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One captured notification from the Glovo Rider app.
 * We only ever read what Android hands us from that app's own notifications —
 * nothing is pulled from Glovo's servers and no Glovo account is touched.
 */
@Entity(tableName = "order_events")
data class OrderEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val title: String,
    val text: String,
    val amount: Double?,   // parsed amount if we could find one, e.g. "24,50 MAD"
    val rawPackage: String
)
