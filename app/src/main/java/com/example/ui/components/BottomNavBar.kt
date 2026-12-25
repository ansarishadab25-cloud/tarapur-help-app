package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.MainTab
import com.example.ui.theme.BrightLimeGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestElevated
import com.example.ui.theme.LocalTarapurColors
import com.example.ui.theme.PureWhite

@Composable
fun TarapurBottomNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalTarapurColors.current
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Deep Forest Green docked bottom bar
        Surface(
            color = DeepForestGreen,
            shadowElevation = 16.dp,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (colors.isDark) 1.dp else 0.dp,
                    color = if (colors.isDark) colors.cardBorder else DeepForestGreen,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomNavItem(
                    label = stringResource(R.string.nav_home),
                    selected = selectedTab == MainTab.HOME,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "nav_home",
                    onClick = { onSelectTab(MainTab.HOME) },
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    label = stringResource(R.string.nav_forum),
                    selected = selectedTab == MainTab.FORUM,
                    selectedIcon = Icons.Filled.Forum,
                    unselectedIcon = Icons.Outlined.Forum,
                    testTag = "nav_forum",
                    onClick = { onSelectTab(MainTab.FORUM) },
                    modifier = Modifier.weight(1f)
                )

                // Center-elevated floating lime button slot for Sarkari Seva
                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("nav_sarkari_seva"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .offset(y = (-14).dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = false, radius = 38.dp),
                                onClick = { onSelectTab(MainTab.SARKARI_SEVA) }
                            )
                            .padding(horizontal = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .shadow(
                                    elevation = if (selectedTab == MainTab.SARKARI_SEVA) 14.dp else 10.dp,
                                    shape = CircleShape,
                                    ambientColor = BrightLimeGreen,
                                    spotColor = BrightLimeGreen
                                )
                                .clip(CircleShape)
                                .background(
                                    androidx.compose.ui.graphics.Brush.linearGradient(
                                        listOf(
                                            androidx.compose.ui.graphics.Color(0xFFD9F97A),
                                            BrightLimeGreen
                                        )
                                    )
                                )
                                .border(
                                    width = if (selectedTab == MainTab.SARKARI_SEVA) 3.dp else 2.5.dp,
                                    color = if (selectedTab == MainTab.SARKARI_SEVA) PureWhite else DeepForestGreen,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selectedTab == MainTab.SARKARI_SEVA) {
                                    Icons.Filled.AccountBalance
                                } else {
                                    Icons.Outlined.AccountBalance
                                },
                                contentDescription = stringResource(R.string.nav_sarkari_seva),
                                tint = DeepForestGreen,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = stringResource(R.string.nav_sarkari_seva),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selectedTab == MainTab.SARKARI_SEVA) BrightLimeGreen else PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                BottomNavItem(
                    label = stringResource(R.string.nav_my_tasks),
                    selected = selectedTab == MainTab.MY_TASKS,
                    selectedIcon = Icons.Filled.Assignment,
                    unselectedIcon = Icons.Outlined.Assignment,
                    testTag = "nav_my_tasks",
                    onClick = { onSelectTab(MainTab.MY_TASKS) },
                    modifier = Modifier.weight(1f)
                )

                BottomNavItem(
                    label = stringResource(R.string.nav_profile),
                    selected = selectedTab == MainTab.PROFILE,
                    selectedIcon = Icons.Filled.Person,
                    unselectedIcon = Icons.Outlined.Person,
                    testTag = "nav_profile",
                    onClick = { onSelectTab(MainTab.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillBg by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) BrightLimeGreen.copy(alpha = 0.22f) else DeepForestGreen,
        label = "nav_pill_bg"
    )
    val tintColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) BrightLimeGreen else PureWhite.copy(alpha = 0.70f),
        label = "nav_icon_tint"
    )
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(pillBg)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = tintColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
            color = tintColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TarapurNavigationRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DeepForestGreen,
        modifier = modifier
            .fillMaxHeight()
            .width(92.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 24.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            BottomNavItem(
                label = stringResource(R.string.nav_home),
                selected = selectedTab == MainTab.HOME,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                testTag = "rail_home",
                onClick = { onSelectTab(MainTab.HOME) }
            )

            BottomNavItem(
                label = stringResource(R.string.nav_forum),
                selected = selectedTab == MainTab.FORUM,
                selectedIcon = Icons.Filled.Forum,
                unselectedIcon = Icons.Outlined.Forum,
                testTag = "rail_forum",
                onClick = { onSelectTab(MainTab.FORUM) }
            )

            // Prominent Lime Sarkari Seva Hub button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectTab(MainTab.SARKARI_SEVA) }
                    .padding(6.dp)
                    .testTag("rail_sarkari_seva")
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(BrightLimeGreen)
                        .border(2.dp, ForestElevated, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalance,
                        contentDescription = stringResource(R.string.nav_sarkari_seva),
                        tint = DeepForestGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Seva",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = BrightLimeGreen
                )
            }

            BottomNavItem(
                label = stringResource(R.string.nav_my_tasks),
                selected = selectedTab == MainTab.MY_TASKS,
                selectedIcon = Icons.Filled.Assignment,
                unselectedIcon = Icons.Outlined.Assignment,
                testTag = "rail_my_tasks",
                onClick = { onSelectTab(MainTab.MY_TASKS) }
            )

            BottomNavItem(
                label = stringResource(R.string.nav_profile),
                selected = selectedTab == MainTab.PROFILE,
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "rail_profile",
                onClick = { onSelectTab(MainTab.PROFILE) }
            )
        }
    }
}
