@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.tenderbase.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tenderbase.app.DateUtils
import com.tenderbase.app.DeadlineStatus
import com.tenderbase.app.DeadlineTier
import com.tenderbase.app.R
import com.tenderbase.app.Tender
import com.tenderbase.app.TenderTaxonomy
import com.tenderbase.app.ui.TbAvatar
import com.tenderbase.app.ui.components.TbChipFlow
import com.tenderbase.app.ui.components.TbEmptyState
import com.tenderbase.app.ui.components.TbFilterChip
import com.tenderbase.app.ui.components.TbSearchField
import com.tenderbase.app.ui.components.TbSectionHeader
import com.tenderbase.app.ui.components.TbTopBar
import com.tenderbase.app.ui.components.SavedTenderCard
import com.tenderbase.app.ui.components.TbNotificationRow
import com.tenderbase.app.ui.TbNav
import com.tenderbase.app.ui.TbTab
import com.tenderbase.app.ui.theme.TbDimens
import com.tenderbase.app.ui.vm.DiscoveryViewModel
import com.tenderbase.app.ui.vm.NotificationsViewModel
import com.tenderbase.app.ui.vm.QuickChip
import com.tenderbase.app.ui.vm.SavedRow
import com.tenderbase.app.ui.vm.SavedViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.util.Calendar

// ------------------------------------------------------------------- HOME

@Composable
fun HomeScreen(
    vm: DiscoveryViewModel,
    nav: TbNav,
    snack: (String) -> Unit,
    openShare: (Tender) -> Unit,
    onMenuClick: () -> Unit,
    profileName: String,
) {
    var quickFilter by rememberSaveable { mutableStateOf(HomeQuickFilter.ALL) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Status bar-aware top row: hamburger + avatar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = TbDimens.spaceSm,
                    end = TbDimens.spaceLg,
                    top = TbDimens.spaceSm,
                )
                .height(TbDimens.touchMin)
                .statusBarsPaddingCompat(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(
                    androidx.compose.material.icons.filled.Menu,
                    contentDescription = stringResource(R.string.cd_open_menu),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Spacer(Modifier.weight(1f))
            Box(contentAlignment = Alignment.Center) {
                val unread by vm.unreadCount.collectAsStateWithLifecycle()
                IconButton(onClick = { nav.switchTab(TbTab.ALERTS) }) {
                    Icon(
                        Icons.Filled.Notifications,
                        contentDescription = stringResource(R.string.notifications_title),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                if (unread > 0) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 8.dp, end = 8.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        // Greeting + avatar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TbDimens.screenHMargin)
                .padding(bottom = TbDimens.spaceLg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    greetingText(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Box(
                modifier = Modifier
                    .clickable { nav.switchTab(TbTab.PROFILE) }
                    .size(44.dp),
                contentAlignment = Alignment.Center,
            ) {
                TbAvatar(initials = initialsOf(profileName), size = 44.dp)
            }
        }

        // Large search field
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = TbDimens.screenHMargin)
                .clip(RoundedCornerShape(TbDimens.searchCorner))
                .clickable { nav.openSearch() },
        ) {
            TbSearchField(
                query = vm.filters.value.query,
                onQueryChange = {},
                active = false,
                placeholder = stringResource(R.string.search_tap_hint),
            )
        }

        Spacer(Modifier.height(TbDimens.spaceLg))

        // Filter pills (All Tenders / For You / Closing Soon)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TbDimens.screenHMargin),
            horizontalArrangement = Arrangement.spacedBy(TbDimens.spaceSm),
        ) {
            HomePill(
                label = stringResource(R.string.pill_all),
                selected = quickFilter == HomeQuickFilter.ALL,
                onClick = {
                    quickFilter = HomeQuickFilter.ALL
                    vm.clearAllFacetFilters()
                    vm.setSort(com.tenderbase.app.SortOption.NEWEST)
                },
            )
            HomePill(
                label = stringResource(R.string.pill_for_you),
                selected = quickFilter == HomeQuickFilter.FOR_YOU,
                onClick = {
                    quickFilter = HomeQuickFilter.FOR_YOU
                    // For You = My Categories + My Provinces
                    vm.toggleQuick(QuickChip.MY_CATEGORIES)
                    vm.toggleQuick(QuickChip.MY_PROVINCES)
                },
            )
            HomePill(
                label = stringResource(R.string.pill_closing_soon),
                selected = quickFilter == HomeQuickFilter.CLOSING_SOON,
                onClick = {
                    quickFilter = HomeQuickFilter.CLOSING_SOON
                    vm.toggleQuick(QuickChip.CLOSING_SOON)
                    vm.setSort(com.tenderbase.app.SortOption.CLOSING)
                },
            )
        }

        Spacer(Modifier.height(TbDimens.spaceMd))

        DiscoveryFeed(
            vm = vm,
            openDetail = nav.openDetail,
            openShare = openShare,
            openSavedTab = { nav.switchTab(TbTab.SAVED) },
            openDeadlines = nav.openDeadlines,
            snack = snack,
            modifier = Modifier.weight(1f),
        )
    }
}

private enum class HomeQuickFilter { ALL, FOR_YOU, CLOSING_SOON }

@Composable
private fun HomePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(TbDimens.pillCorner),
        color = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surface,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface,
        border = if (selected) null else androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun greetingText(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> stringResource(R.string.greet_morning)
        in 12..17 -> stringResource(R.string.greet_afternoon)
        else -> stringResource(R.string.greet_evening)
    }
}

private fun initialsOf(name: String): String {
    val parts = name.trim().split("\\s+".toRegex()).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "TB"
        parts.size == 1 -> parts[0].take(1).uppercase()
        else -> (parts[0].take(1) + parts.last().take(1)).uppercase()
    }
}

// Small helper to add statusBarsPadding via layout modifier
private fun Modifier.statusBarsPaddingCompat(): Modifier =
    this.then(androidx.compose.foundation.layout.statusBarsPadding())

// ----------------------------------------------------------------- SEARCH

@Composable
fun SearchScreen(
    vm: DiscoveryViewModel,
    nav: TbNav,
    snack: (String) -> Unit,
    openShare: (Tender) -> Unit,
) {
    val query = vm.filters.value.query
    val filters = vm.filters.value
    val recents by vm.recentSearches.collectAsStateWithLifecycle()
    val facets by vm.facets.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboard?.show()
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = TbDimens.spaceSm,
                    vertical = TbDimens.spaceSm,
                )
                .statusBarsPaddingCompat(),
        ) {
            IconButton(onClick = {
                keyboard?.hide()
                focusManager.clearFocus()
                nav.switchTab(TbTab.HOME)
            }) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Box(
                Modifier
                    .weight(1f)
                    .padding(end = TbDimens.spaceSm),
            ) {
                TbSearchField(
                    query = query,
                    onQueryChange = { vm.onType(it) },
                    active = true,
                    placeholder = stringResource(R.string.search_hint_full),
                    onImeSearch = {
                        vm.commitQuery()
                        keyboard?.hide()
                        focusManager.clearFocus()
                    },
                    focusRequester = focusRequester,
                )
            }
        }

        if (query.isBlank() && !filters.hasActiveFilters()) {
            SearchSuggestions(
                recents = recents,
                popularCategories = facets?.categories?.take(8)?.map { it.name }
                    ?: TenderTaxonomy.CATEGORIES.take(8),
                suggested = TenderTaxonomy.SUGGESTED_SEARCHES,
                onPick = { text -> vm.searchFor(text) },
                onRemoveRecent = { vm.removeRecentSearch(it) },
                onClearRecents = { vm.clearRecentSearches() },
                modifier = Modifier.weight(1f),
            )
        } else {
            DiscoveryFeed(
                vm = vm,
                openDetail = nav.openDetail,
                openShare = openShare,
                openSavedTab = { nav.switchTab(TbTab.SAVED) },
                openDeadlines = nav.openDeadlines,
                snack = snack,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SearchSuggestions(
    recents: List<String>,
    popularCategories: List<String>,
    suggested: List<String>,
    onPick: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecents: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.fillMaxWidth()) {
        if (recents.isNotEmpty()) {
            item {
                TbSectionHeader(
                    label = stringResource(R.string.recent_searches),
                    trailing = {
                        TextButton(onClick = onClearRecents) {
                            Text(
                                stringResource(R.string.clear_recents),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    },
                )
            }
            items(recents) { term ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onPick(term) }
                        .padding(horizontal = TbDimens.screenHMargin, vertical = 12.dp),
                ) {
                    Icon(
                        Icons.Filled.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(TbDimens.iconMd),
                    )
                    Spacer(Modifier.width(TbDimens.spaceMd))
                    Text(
                        term,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = { onRemoveRecent(term) }) {
                        Icon(
                            Icons.Filled.Clear,
                            contentDescription = stringResource(R.string.cd_remove_recent, term),
                            tint = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(TbDimens.iconSm),
                        )
                    }
                }
            }
        }

        item {
            TbSectionHeader(label = stringResource(R.string.suggested_searches))
        }
        items(suggested) { term ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { onPick(term) }
                    .padding(horizontal = TbDimens.screenHMargin, vertical = 12.dp),
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(TbDimens.iconSm),
                )
                Spacer(Modifier.width(TbDimens.spaceMd))
                Text(
                    term,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        item {
            TbSectionHeader(label = stringResource(R.string.popular_categories))
        }
        item {
            TbChipFlow(modifier = Modifier.padding(horizontal = TbDimens.screenHMargin)) {
                popularCategories.forEach { cat ->
                    TbFilterChip(
                        label = TenderTaxonomy.displayName(cat),
                        selected = false,
                        onClick = { onPick(TenderTaxonomy.displayName(cat) + " tenders") },
                    )
                }
            }
        }
        item { Spacer(Modifier.height(TbDimens.spaceXxl)) }
    }
}

// ------------------------------------------------------------------ SAVED

@Composable
fun SavedScreen(
    vm: SavedViewModel,
    nav: TbNav,
    openShare: (Tender) -> Unit,
    onMenuClick: () -> Unit,
) {
    val rows by vm.rows.collectAsStateWithLifecycle()
    var tabIndex by rememberSaveable { mutableStateOf(0) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TbTopBar(
            title = stringResource(R.string.saved_title),
            subtitle = stringResource(R.string.no_opportunities_count, rows.size),
            onMenu = onMenuClick,
        )

        // Header explainer
        Column(
            Modifier.padding(
                horizontal = TbDimens.screenHMargin,
                vertical = TbDimens.spaceXs,
            ),
        ) {
            Text(
                stringResource(R.string.find_opportunities),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // Pill filters instead of segmented buttons for premium feel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TbDimens.screenHMargin, vertical = TbDimens.spaceMd),
            horizontalArrangement = Arrangement.spacedBy(TbDimens.spaceSm),
        ) {
            val labels = listOf(
                stringResource(R.string.saved_tab_all),
                stringResource(R.string.saved_tab_closing),
                stringResource(R.string.saved_tab_recent),
            )
            labels.forEachIndexed { index, label ->
                HomePill(
                    label = label,
                    selected = tabIndex == index,
                    onClick = { tabIndex = index },
                )
            }
        }

        val shown = when (tabIndex) {
            1 -> rows.filter { row ->
                val tier = DeadlineStatus.tierOf(row.tender)
                tier == DeadlineTier.URGENT || tier == DeadlineTier.CLOSING_SOON ||
                    tier == DeadlineTier.UPCOMING
            }.sortedBy { DateUtils.toMillis(it.tender.closingAt, it.tender.closingDate) ?: Long.MAX_VALUE }
            2 -> rows.sortedByDescending { it.savedAt }
            else -> rows.sortedBy {
                DateUtils.toMillis(it.tender.closingAt, it.tender.closingDate) ?: Long.MAX_VALUE
            }
        }

        if (shown.isEmpty() && rows.isEmpty()) {
            TbEmptyState(
                icon = Icons.Filled.CheckCircle,
                title = stringResource(R.string.empty_saved_title),
                body = stringResource(R.string.empty_saved_body),
                primaryLabel = stringResource(R.string.find_tenders),
                onPrimaryClick = { nav.switchTab(TbTab.HOME) },
            )
        } else if (shown.isEmpty()) {
            Text(
                stringResource(R.string.saved_no_matches),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    horizontal = TbDimens.screenHMargin,
                    vertical = TbDimens.spaceXxl,
                ),
            )
        } else {
            LazyColumn(Modifier.fillMaxSize()) {
                items(shown, key = { it.tender.id }) { row ->
                    SavedTenderCard(
                        tender = row.tender,
                        done = row.done,
                        total = row.total,
                        hasNote = row.hasNote,
                        onClick = { nav.openDetail(row.tender.id) },
                        onLongClick = { openShare(row.tender) },
                        onRemove = { vm.unsave(row.tender.id) },
                    )
                }
                item { Spacer(Modifier.height(TbDimens.spaceXxl)) }
            }
        }
    }
}

// ----------------------------------------------------------- NOTIFICATIONS

@Composable
fun NotificationsScreen(
    vm: NotificationsViewModel,
    nav: TbNav,
    onMenuClick: () -> Unit,
) {
    val items by vm.items.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TbTopBar(
            title = stringResource(R.string.notifications_title),
            onMenu = onMenuClick,
            actions = {
                if (items.any { !it.isRead }) {
                    TextButton(onClick = { vm.markAllRead() }) {
                        Text(
                            stringResource(R.string.mark_all_read),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            },
        )
        if (items.isEmpty()) {
            TbEmptyState(
                icon = Icons.Filled.Notifications,
                title = stringResource(R.string.empty_notif_title),
                body = stringResource(R.string.empty_notif_body),
            )
        } else {
            val groups = com.tenderbase.app.NotificationGroups.groupBy(items, { it.timestamp })
            LazyColumn(Modifier.fillMaxSize()) {
                com.tenderbase.app.NotificationBucket.entries.forEach { bucket ->
                    val bucketItems = groups[bucket] ?: return@forEach
                    item(key = "hdr-$bucket") {
                        Text(
                            when (bucket) {
                                com.tenderbase.app.NotificationBucket.TODAY ->
                                    stringResource(R.string.group_today)
                                com.tenderbase.app.NotificationBucket.YESTERDAY ->
                                    stringResource(R.string.group_yesterday)
                                else -> stringResource(R.string.group_earlier)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(
                                start = TbDimens.screenHMargin,
                                end = TbDimens.screenHMargin,
                                top = TbDimens.spaceLg,
                                bottom = TbDimens.spaceSm,
                            ),
                        )
                    }
                    items(bucketItems, key = { it.id }) { n ->
                        TbNotificationRow(
                            title = n.title,
                            body = n.body,
                            timestamp = n.timestamp,
                            isRead = n.isRead,
                            onClick = {
                                vm.markRead(n.id)
                                if (n.tenderId > 0) nav.openDetail(n.tenderId)
                            },
                        )
                    }
                }
                item { Spacer(Modifier.height(TbDimens.spaceXxl)) }
            }
        }
    }
}

// --------------------------------------------------------------------- PROFILE

/**
 * Profile hub (4th bottom-nav tab). Grouped rounded cards, avatar header,
 * settings categories, and API status.
 */
@Composable
fun ProfileScreen(
    nav: TbNav,
    profileName: String,
    onMenuClick: () -> Unit,
) {
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val version = remember {
        runCatching {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "1.2"
        }.getOrDefault("1.2")
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        TbTopBar(title = stringResource(R.string.profile_title), onMenu = onMenuClick)

        LazyColumn(Modifier.fillMaxSize()) {
            // Profile header: large avatar + name + tagline
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TbDimens.screenHMargin, vertical = TbDimens.spaceLg),
                ) {
                    TbAvatar(initials = initialsOf(profileName), size = 64.dp)
                    Spacer(Modifier.width(TbDimens.spaceLg))
                    Column(Modifier.weight(1f)) {
                        Text(
                            profileName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            stringResource(R.string.profile_tagline),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item { TbSectionHeader(label = stringResource(R.string.find_opportunities)) }
            item {
                TbSettingsGroup {
                    TbSettingsRow(
                        icon = Icons.Filled.Category,
                        title = stringResource(R.string.more_categories),
                        subtitle = stringResource(R.string.pref_categories_desc),
                        onClick = { nav.openPreferences("categories") },
                    )
                    TbSettingsRow(
                        icon = Icons.Filled.Map,
                        title = stringResource(R.string.more_provinces),
                        subtitle = stringResource(R.string.pref_provinces_desc),
                        onClick = { nav.openPreferences("provinces") },
                    )
                }
            }

            item { TbSectionHeader(label = stringResource(R.string.downloads_title)) }
            item {
                TbSettingsGroup {
                    TbSettingsRow(
                        icon = Icons.Filled.Notifications,
                        title = stringResource(R.string.notifications_title),
                        subtitle = stringResource(R.string.notif_row_title),
                        onClick = { nav.openSettings() },
                    )
                    TbSettingsRow(
                        icon = Icons.Filled.Download,
                        title = stringResource(R.string.more_downloads),
                        subtitle = stringResource(R.string.downloads_count, 0),
                        onClick = nav.openDownloads,
                    )
                    TbSettingsRow(
                        icon = Icons.Filled.Tune,
                        title = stringResource(R.string.more_saved_searches),
                        subtitle = stringResource(R.string.saved_searches_subtitle),
                        onClick = nav.openSavedSearches,
                    )
                }
            }

            item { TbSectionHeader(label = stringResource(R.string.settings_title)) }
            item {
                TbSettingsGroup {
                    TbSettingsRow(
                        icon = Icons.Filled.Settings,
                        title = stringResource(R.string.more_settings),
                        subtitle = stringResource(R.string.settings_row_sub),
                        onClick = nav.openSettings,
                    )
                    TbSettingsRow(
                        icon = Icons.Filled.Description,
                        title = stringResource(R.string.drawer_help),
                        onClick = { showAbout = true },
                    )
                    TbSettingsRow(
                        icon = Icons.Filled.Info,
                        title = stringResource(R.string.more_about),
                        subtitle = stringResource(R.string.version_format, version),
                        onClick = { showAbout = true },
                    )
                }
            }

            item { Spacer(Modifier.height(TbDimens.spaceXxl)) }
        }
    }

    if (showAbout) {
        val notes = remember { com.tenderbase.app.Changelog.releases.first() }
        AlertDialog(
            onDismissRequest = { showAbout = false },
            icon = { Icon(Icons.Filled.Info, contentDescription = null) },
            title = { Text(stringResource(R.string.more_about)) },
            text = {
                Column {
                    Text(
                        stringResource(R.string.version_format, version),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(TbDimens.spaceSm))
                    Text(
                        stringResource(R.string.about_tenderbase_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(TbDimens.spaceMd))
                    Text(
                        "What's new",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(Modifier.height(TbDimens.spaceXs))
                    notes.highlights.forEach { line ->
                        Text(
                            line,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAbout = false }) {
                    Text(stringResource(R.string.about_close))
                }
            },
        )
    }
}

/** Keep a MoreScreen alias for backward-compat (older callers, if any). */
@Composable
fun MoreScreen(nav: TbNav) {
    ProfileScreen(
        nav = nav,
        profileName = stringResource(R.string.app_name),
        onMenuClick = {},
    )
}

// ------------------------------------------------------- shared row widgets

/** Grouped settings surface: rows packed in one rounded container. */
@Composable
fun TbSettingsGroup(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TbDimens.screenHMargin, vertical = TbDimens.spaceSm),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp, MaterialTheme.colorScheme.outlineVariant
        ),
        tonalElevation = 0.dp,
    ) {
        Column(content = content)
    }
}

@Composable
fun TbSettingsRow(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(horizontal = TbDimens.spaceLg, vertical = 14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Spacer(Modifier.width(TbDimens.spaceMd))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) trailing() else {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(TbDimens.iconMd),
            )
        }
    }
}
