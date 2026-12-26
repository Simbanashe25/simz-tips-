package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DividerHairline
import com.example.ui.theme.PillBackground
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceSubtle

@Composable
fun rememberShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1150, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )
    return Brush.linearGradient(
        colors = listOf(
            DividerHairline,
            SurfaceSubtle,
            PillBackground,
            DividerHairline
        ),
        start = Offset(translate - 320f, 0f),
        end = Offset(translate, 220f)
    )
}

@Composable
fun SkeletonBox(
    brush: Brush,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(6.dp)
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush)
    )
}

/**
 * Matches the ResultsScreen league sections and MatchRow layout while loading.
 */
@Composable
fun ResultsSkeletonContent(
    modifier: Modifier = Modifier,
    sectionCount: Int = 2,
    rowsPerSection: Int = 4
) {
    val brush = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("results_skeleton")
    ) {
        repeat(sectionCount) { section ->
            // League section header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = if (section == 0) 14.dp else 20.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SkeletonBox(brush, Modifier.size(20.dp), CircleShape)
                    Spacer(modifier = Modifier.width(10.dp))
                    SkeletonBox(brush, Modifier.width(136.dp).height(13.dp))
                }
                SkeletonBox(brush, Modifier.width(64.dp).height(12.dp))
            }

            // Match rows container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceCard)
            ) {
                repeat(rowsPerSection) { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.width(46.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SkeletonBox(brush, Modifier.width(34.dp).height(11.dp))
                            SkeletonBox(brush, Modifier.width(24.dp).height(9.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SkeletonBox(brush, Modifier.size(22.dp), CircleShape)
                                Spacer(modifier = Modifier.width(10.dp))
                                SkeletonBox(brush, Modifier.width(116.dp).height(12.dp))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SkeletonBox(brush, Modifier.size(22.dp), CircleShape)
                                Spacer(modifier = Modifier.width(10.dp))
                                SkeletonBox(brush, Modifier.width(96.dp).height(12.dp))
                            }
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SkeletonBox(brush, Modifier.width(20.dp).height(14.dp))
                            SkeletonBox(brush, Modifier.width(20.dp).height(14.dp))
                        }
                    }
                    if (row < rowsPerSection - 1) {
                        HorizontalDivider(thickness = 1.dp, color = DividerHairline)
                    }
                }
            }
        }
    }
}

/**
 * Matches the FilteredMatchCard layout on FiltersScreen while loading.
 */
@Composable
fun FiltersSkeletonContent(
    modifier: Modifier = Modifier,
    cardCount: Int = 5
) {
    val brush = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("filters_skeleton"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        repeat(cardCount) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, DividerHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // League + status micro row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SkeletonBox(brush, Modifier.size(18.dp), CircleShape)
                            Spacer(modifier = Modifier.width(6.dp))
                            SkeletonBox(brush, Modifier.width(66.dp).height(10.dp))
                        }
                        SkeletonBox(brush, Modifier.width(38.dp).height(10.dp))
                    }

                    // Teams + score row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SkeletonBox(brush, Modifier.size(26.dp), CircleShape)
                            Spacer(modifier = Modifier.width(8.dp))
                            SkeletonBox(brush, Modifier.width(74.dp).height(12.dp))
                        }
                        SkeletonBox(brush, Modifier.width(44.dp).height(16.dp))
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            SkeletonBox(brush, Modifier.width(74.dp).height(12.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            SkeletonBox(brush, Modifier.size(26.dp), CircleShape)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(thickness = 1.dp, color = DividerHairline)

                    // Bottom insight strip
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceSubtle)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(5) { SkeletonBox(brush, Modifier.size(7.dp), CircleShape) }
                            }
                            SkeletonBox(brush, Modifier.width(84.dp).height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(5) { SkeletonBox(brush, Modifier.size(7.dp), CircleShape) }
                            }
                        }
                        SkeletonBox(
                            brush,
                            Modifier
                                .fillMaxWidth(0.78f)
                                .height(9.dp)
                                .align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable card skeleton for MatchDetailScreen sections while live API data fetches.
 */
@Composable
fun MatchDetailSectionSkeleton(
    modifier: Modifier = Modifier,
    rowCount: Int = 4,
    showSplitHeader: Boolean = true
) {
    val brush = rememberShimmerBrush()
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("detail_section_skeleton"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showSplitHeader) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SkeletonBox(brush, Modifier.width(92.dp).height(12.dp))
                    SkeletonBox(brush, Modifier.width(64.dp).height(12.dp))
                }
                HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            }
            repeat(rowCount) { idx ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SkeletonBox(brush, Modifier.size(20.dp), CircleShape)
                        Spacer(modifier = Modifier.width(10.dp))
                        SkeletonBox(
                            brush,
                            Modifier
                                .width(if (idx % 2 == 0) 128.dp else 98.dp)
                                .height(11.dp)
                        )
                    }
                    SkeletonBox(brush, Modifier.width(44.dp).height(11.dp))
                }
            }
        }
    }
}

/**
 * Matches standing rows inside LeagueTableScreen when standings are still loading.
 */
@Composable
fun LeagueTableSkeletonRows(
    modifier: Modifier = Modifier,
    rowCount: Int = 10
) {
    val brush = rememberShimmerBrush()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceCard)
            .testTag("league_table_skeleton")
    ) {
        repeat(rowCount) { idx ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkeletonBox(brush, Modifier.width(24.dp).height(12.dp))
                Spacer(modifier = Modifier.width(18.dp))
                SkeletonBox(brush, Modifier.size(22.dp), CircleShape)
                Spacer(modifier = Modifier.width(10.dp))
                SkeletonBox(
                    brush,
                    Modifier
                        .weight(1f)
                        .height(12.dp)
                        .padding(end = 24.dp)
                )
                SkeletonBox(brush, Modifier.width(22.dp).height(11.dp))
                Spacer(modifier = Modifier.width(14.dp))
                SkeletonBox(brush, Modifier.width(44.dp).height(11.dp))
                Spacer(modifier = Modifier.width(14.dp))
                SkeletonBox(brush, Modifier.width(26.dp).height(11.dp))
                Spacer(modifier = Modifier.width(14.dp))
                SkeletonBox(brush, Modifier.width(22.dp).height(13.dp))
            }
            if (idx < rowCount - 1) {
                HorizontalDivider(thickness = 1.dp, color = DividerHairline)
            }
        }
    }
}
