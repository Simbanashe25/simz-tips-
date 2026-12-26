package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DividerHairline
import com.example.ui.theme.EmeraldOnPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.SurfaceCanvas
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DateItem(
    val dateString: String, // "YYYY-MM-DD"
    val dayOfWeek: String,  // "Mon", "Today", "Yesterday", "Tomorrow"
    val dayNumber: String,  // "26"
    val monthName: String   // "Dec"
)

@Composable
fun DateStripBar(
    selectedDate: String?,
    onDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    showAllOption: Boolean = false,
    onAllSelected: () -> Unit = {}
) {
    val dateItems = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayCal = Calendar.getInstance()
        val todayFmt = fmt.format(todayCal.time)

        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val yesterdayFmt = fmt.format(yesterdayCal.time)

        val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowFmt = fmt.format(tomorrowCal.time)

        val dayOfWeekFmt = SimpleDateFormat("EEE", Locale.ENGLISH)
        val dayNumFmt = SimpleDateFormat("d", Locale.ENGLISH)
        val monthFmt = SimpleDateFormat("MMM", Locale.ENGLISH)

        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -5) }
        val list = mutableListOf<DateItem>()
        for (i in 0..14) { // 5 days back, Today, + 9 days forward
            val dStr = fmt.format(cal.time)
            val dayLabel = when (dStr) {
                todayFmt -> "Today"
                yesterdayFmt -> "Yest"
                tomorrowFmt -> "Tmrw"
                else -> dayOfWeekFmt.format(cal.time)
            }
            list.add(
                DateItem(
                    dateString = dStr,
                    dayOfWeek = dayLabel,
                    dayNumber = dayNumFmt.format(cal.time),
                    monthName = monthFmt.format(cal.time)
                )
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = if (showAllOption) 4 else 3)

    if (showAllOption) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(16.dp))
            DateAllChip(
                isSelected = selectedDate == null,
                onClick = onAllSelected
            )
            LazyRow(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 8.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(dateItems, key = { it.dateString }) { item ->
                    DateChip(
                        item = item,
                        isSelected = item.dateString == selectedDate,
                        onClick = { onDateSelected(item.dateString) }
                    )
                }
            }
        }
    } else {
        LazyRow(
            state = listState,
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(dateItems, key = { it.dateString }) { item ->
                DateChip(
                    item = item,
                    isSelected = item.dateString == selectedDate,
                    onClick = { onDateSelected(item.dateString) }
                )
            }
        }
    }
}

@Composable
private fun DateAllChip(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .width(56.dp)
            .height(50.dp)
            .clip(shape)
            .background(if (isSelected) EmeraldPrimary else SurfaceCanvas)
            .then(
                if (isSelected) Modifier
                else Modifier.border(BorderStroke(1.dp, DividerHairline), shape)
            )
            .clickable(onClick = onClick)
            .testTag("date_chip_all")
            .padding(vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "All",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (isSelected) EmeraldOnPrimary else TextPrimary,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    fontSize = 12.sp
                ),
                maxLines = 1
            )
            Text(
                text = "Dates",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isSelected) EmeraldOnPrimary else TextSecondary,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DateChip(
    item: DateItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .width(66.dp)
            .height(50.dp)
            .clip(shape)
            .background(if (isSelected) EmeraldPrimary else SurfaceCanvas)
            .then(
                if (isSelected) Modifier
                else Modifier.border(BorderStroke(1.dp, DividerHairline), shape)
            )
            .clickable(onClick = onClick)
            .testTag("date_chip_${item.dateString}")
            .padding(vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = item.dayOfWeek,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (isSelected) EmeraldOnPrimary else TextSecondary,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
            Text(
                text = "${item.dayNumber} ${item.monthName}",
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (isSelected) EmeraldOnPrimary else TextPrimary,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    fontSize = 11.5.sp
                ),
                maxLines = 1
            )
        }
    }
}

fun formatSelectedDateTitle(dateStr: String): String {
    if (dateStr.isBlank()) return "Today"
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val todayCal = Calendar.getInstance()
    val todayStr = fmt.format(todayCal.time)
    if (dateStr == todayStr) return "Today"

    val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    if (dateStr == fmt.format(yesterdayCal.time)) return "Yesterday"

    val tomorrowCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }
    if (dateStr == fmt.format(tomorrowCal.time)) return "Tomorrow"

    return runCatching {
        val parsed = fmt.parse(dateStr)
        if (parsed != null) SimpleDateFormat("EEE, d MMM", Locale.ENGLISH).format(parsed)
        else dateStr
    }.getOrDefault(dateStr)
}
