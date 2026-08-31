@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.tenderbase.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tenderbase.app.R
import com.tenderbase.app.ui.components.TbBrandMark
import com.tenderbase.app.ui.theme.TbDimens

/**
 * Primary bottom-nav destinations (4 tabs per premium brief).
 * SEARCH is preserved for deep-link navigation (MainActivity.EXTRA_TAB) but
 * isn't in the bottom bar — search is reached via the home in-page field
 * and the hamburger menu.
 */
enum class TbTab { HOME, SEARCH, SAVED, ALERTS, PROFILE }

/**
 * Navigation callbacks handed to screens; kept explicit (no composition
 * locals) so every screen documents what it can navigate to.
 */
class TbNav(
    val switchTab: (TbTab) -> Unit,
    val openDetail: (Int) -> Unit,
    val openDeadlines: () -> Unit,
    val openDownloads: () -> Unit,
    val openSavedSearches: () -> Unit,
    val openPreferences: (String) -> Unit,
    val openSettings: () -> Unit,
    val openSearch: () -> Unit = { switchTab(TbTab.SEARCH) },
    val closeDrawer: () -> Unit = {},
)

// --------------------------------------------------------- bottom nav bar

@Composable
fun TbBottomBar(
    selected: TbTab,
    onSelect: (TbTab) -> Unit,
    unreadCount: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = androidx.compose.foundation.BorderStroke(
            1.dp, MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        NavigationBar(
            modifier = Modifier.navigationBarsPadding(),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
        ) {
            TbNavItem(
                selected = selected == TbTab.HOME,
                onClick = { onSelect(TbTab.HOME) },
                iconActive = Icons.Filled.Home,
                iconInactive = Icons.Outlined.Home,
                label = stringResource(R.string.nav_home),
                badgeCount = 0,
            )
            TbNavItem(
                selected = selected == TbTab.SAVED,
                onClick = { onSelect(TbTab.SAVED) },
                iconActive = Icons.Filled.Star,
                iconInactive = Icons.Outlined.StarOutline,
                label = stringResource(R.string.nav_saved),
                badgeCount = 0,
            )
            TbNavItem(
                selected = selected == TbTab.ALERTS,
                onClick = { onSelect(TbTab.ALERTS) },
                iconActive = Icons.Filled.Notifications,
                iconInactive = Icons.Outlined.Notifications,
                label = stringResource(R.string.nav_notifications),
                badgeCount = unreadCount,
            )
            TbNavItem(
                selected = selected == TbTab.PROFILE,
                onClick = { onSelect(TbTab.PROFILE) },
                iconActive = Icons.Filled.Person,
                iconInactive = Icons.Outlined.PersonOutline,
                label = stringResource(R.string.nav_profile),
                badgeCount = 0,
            )
        }
    }
}

@Composable
private fun androidx.compose.material3.NavigationBarItemScope.TbNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    iconActive: ImageVector,
    iconInactive: ImageVector,
    label: String,
    badgeCount: Int,
) {
    androidx.compose.material3.NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            val icon: @Composable () -> Unit = {
                Icon(
                    if (selected) iconActive else iconInactive,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (badgeCount > 0) {
                BadgedBox(
                    badge = {
                        Badge { Text(if (badgeCount > 99) "99+" else "$badgeCount") }
                    }
                ) { icon() }
            } else {
                icon()
            }
        },
        label = {
            Text(
                label,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        alwaysShowLabel = true,
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

// ----------------------------------------------------------- drawer sheet

/** Compact avatar circle with user initials — used in the drawer and home greeting. */
@Composable
fun TbAvatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 40.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            initials,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
fun TbDrawerContent(
    nav: TbNav,
    currentTab: TbTab,
    profileName: String = "TenderBase User",
    profileSubtitle: String = "",
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerShape = RoundedCornerShape(topEnd = TbDimens.sheetCorner, bottomEnd = TbDimens.sheetCorner),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TbDimens.screenHMargin, vertical = TbDimens.spaceXl),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TbBrandMark(size = 44.dp)
                    Spacer(Modifier.width(TbDimens.spaceMd))
                    Column {
                        Text(
                            stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            if (profileSubtitle.isNotBlank()) profileSubtitle
                            else stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(TbDimens.spaceXl))
                Surface(
                    onClick = {
                        nav.closeDrawer()
                        nav.switchTab(TbTab.PROFILE)
                    },
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(TbDimens.spaceMd),
                    ) {
                        TbAvatar(initials = initialsOf(profileName), size = 42.dp)
                        Spacer(Modifier.width(TbDimens.spaceMd))
                        Column(Modifier.weight(1f)) {
                            Text(
                                profileName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                stringResource(R.string.profile_title),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(TbDimens.spaceSm))

            // Primary section
            DrawerSection(label = stringResource(R.string.drawer_latest)) {
                DrawerItem(
                    icon = Icons.Filled.Home,
                    label = stringResource(R.string.drawer_latest),
                    selected = currentTab == TbTab.HOME,
                    onClick = {
                        nav.closeDrawer()
                        nav.switchTab(TbTab.HOME)
                    },
                )
                DrawerItem(
                    icon = Icons.Filled.Search,
                    label = stringResource(R.string.drawer_search),
                    selected = currentTab == TbTab.SEARCH,
                    onClick = {
                        nav.closeDrawer()
                        nav.openSearch()
                    },
                )
                DrawerItem(
                    icon = Icons.Filled.Category,
                    label = stringResource(R.string.drawer_categories),
                    onClick = {
                        nav.closeDrawer()
                        nav.openPreferences("categories")
                    },
                )
                DrawerItem(
                    icon = Icons.Filled.Map,
                    label = stringResource(R.string.drawer_provinces),
                    onClick = {
                        nav.closeDrawer()
                        nav.openPreferences("provinces")
                    },
                )
            }

            Spacer(Modifier.height(TbDimens.spaceSm))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(TbDimens.spaceSm))

            DrawerSection(label = stringResource(R.string.drawer_downloads)) {
                DrawerItem(
                    icon = Icons.Filled.Description,
                    label = stringResource(R.string.drawer_downloads),
                    onClick = {
                        nav.closeDrawer()
                        nav.openDownloads()
                    },
                )
                DrawerItem(
                    icon = Icons.Filled.Tune,
                    label = stringResource(R.string.drawer_saved_searches),
                    onClick = {
                        nav.closeDrawer()
                        nav.openSavedSearches()
                    },
                )
                DrawerItem(
                    icon = Icons.Filled.CheckCircle,
                    label = stringResource(R.string.drawer_deadlines),
                    onClick = {
                        nav.closeDrawer()
                        nav.openDeadlines()
                    },
                )
            }

            Spacer(Modifier.height(TbDimens.spaceSm))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(TbDimens.spaceSm))

            DrawerSection(label = stringResource(R.string.drawer_settings)) {
                DrawerItem(
                    icon = Icons.Filled.Settings,
                    label = stringResource(R.string.drawer_settings),
                    onClick = {
                        nav.closeDrawer()
                        nav.openSettings()
                    },
                )
                DrawerItem(
                    icon = Icons.Filled.Help,
                    label = stringResource(R.string.drawer_help),
                    onClick = { nav.closeDrawer() /* TODO: help */ },
                )
                DrawerItem(
                    icon = Icons.Filled.Info,
                    label = stringResource(R.string.drawer_about),
                    onClick = {
                        nav.closeDrawer()
                        nav.openSettings()
                    },
                )
            }

            Spacer(Modifier.height(TbDimens.spaceXxl))
        }
    }
}

@Composable
private fun DrawerSection(label: String, content: @Composable () -> Unit) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(
                horizontal = TbDimens.screenHMargin,
                vertical = TbDimens.spaceXs,
            ),
        )
        content()
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    selected: Boolean = false,
) {
    NavigationDrawerItem(
        icon = {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        label = {
            Text(
                label,
                style = MaterialTheme.typography.titleSmall,
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
            )
        },
        selected = selected,
        onClick = onClick,
        modifier = Modifier
            .padding(horizontal = TbDimens.spaceSm, vertical = 2.dp),
        shape = MaterialTheme.shapes.medium,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
        ),
    )
}

private fun initialsOf(name: String): String {
    val parts = name.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "TB"
        parts.size == 1 -> parts[0].take(1).uppercase()
        else -> (parts[0].take(1) + parts.last().take(1)).uppercase()
    }
}
