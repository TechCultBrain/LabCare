package com.example.labcare.feature.home.ui

import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.labcare.R
import com.example.labcare.data.catalog.AdvertisementEntity
import com.example.labcare.data.catalog.PackageEntity
import com.example.labcare.data.catalog.TestEntity
import com.example.labcare.ui.components.LabCareHeader
import com.example.labcare.ui.theme.spacing
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onNotifications: () -> Unit,
    onSearch: () -> Unit,
    onViewAllTests: () -> Unit,
    onViewAllPackages: () -> Unit,
    onTestSelected: (String) -> Unit = {},
    onPackageSelected: (String) -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
) {
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val tests by viewModel.tests.collectAsStateWithLifecycle()
    val advertisements by viewModel.advertisements.collectAsStateWithLifecycle()
    val packages by viewModel.packages.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()

    HomeScreenContent(
        advertisements = advertisements,
        isLoading = isLoading,
        tests = tests,
        packages = packages,
        unreadCount = unreadCount,
        onNotifications = onNotifications,
        onSearch = onSearch,
        onViewAllTests = onViewAllTests,
        onViewAllPackages = onViewAllPackages,
        onTestSelected = onTestSelected,
        onPackageSelected = onPackageSelected
    )
}

@Composable
fun HomeScreenContent(
    advertisements: List<AdvertisementEntity>,
    tests: List<TestEntity>,
    packages: List<PackageEntity>,
    unreadCount: Int = 0,
    onNotifications: () -> Unit,
    onSearch: () -> Unit,
    onViewAllTests: () -> Unit,
    onViewAllPackages: () -> Unit,
    onTestSelected: (String) -> Unit,
    onPackageSelected: (String) -> Unit,
    isLoading: Boolean = false
) {
    val spacing = MaterialTheme.spacing
    val availableTests = tests.filter { it.isAvailable }
    val availablePackages = packages.filter { it.isAvailable }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = spacing.large),
        verticalArrangement = Arrangement.spacedBy(spacing.medium)
    ) {
        item {
            LabCareHeader(
                title = "LabCare",
                subtitle = "Care that fits your day",
                leadingIcon = painterResource(R.drawable.ic_logo),
                leadingIconDescription = "LabCare",
                trailingContent = {
                    IconButton(onClick = onNotifications) {
                        BadgedBox(badge = {
                            if (unreadCount > 0) Badge { Text(if (unreadCount > 99) "99+" else unreadCount.toString()) }
                        }) {
                            Icon(Icons.Filled.NotificationsNone, contentDescription = "Notifications")
                        }
                    }
                }
            )
        }
        item {
            Card(
                onClick = onSearch,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = spacing.large),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                ) {
                    Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        "Search tests and packages",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            if (isLoading && advertisements.isEmpty()) {
                HomeShimmer(
                    Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                )
            } else {
                AdvertisementCarousel(advertisements, onViewAllTests, onViewAllPackages)
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                HomeSectionHeader("Available tests", onViewAllTests)
                when {
                    isLoading && availableTests.isEmpty() -> HomeLoadingRow()
                    availableTests.isEmpty() -> HomeEmptyCard(
                        "No tests available",
                        "New lab tests will appear here when available."
                    )

                    else -> LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium)
                    ) {
                        items(availableTests.take(3), key = { it.id }) { test ->
                            TestPreviewCard(
                                test,
                                Modifier.width(150.dp)
                            ) { onTestSelected(test.id) }
                        }
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.extraSmall)) {
                HomeSectionHeader("Health packages", onViewAllPackages)
                when {
                    isLoading && availablePackages.isEmpty() -> HomeLoadingRow()
                    availablePackages.isEmpty() -> HomeEmptyCard(
                        "No packages available",
                        "Health packages will appear here when available."
                    )

                    else -> LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.medium)) {
                        items(availablePackages.take(3), key = { it.id }) { pkg ->
                            PackagePreviewCard(
                                pkg,
                                Modifier.width(320.dp)
                            ) { onPackageSelected(pkg.id) }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(spacing.small)) }
    }
}

@Composable
private fun HomeEmptyCard(title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Column(
            Modifier.padding(MaterialTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.extraSmall)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun HomeLoadingRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        repeat(2) {
            HomeShimmer(
                Modifier
                    .weight(1f)
                    .height(180.dp)
            )
        }
    }
}

@Composable
private fun HomeShimmer(modifier: Modifier = Modifier) {
    val transition = androidx.compose.animation.core.rememberInfiniteTransition(label = "Loading")
    val progress by transition.animateFloat(
        initialValue = -500f, targetValue = 1000f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(
                1200,
                easing = androidx.compose.animation.core.LinearEasing
            )
        ), label = "Shimmer"
    )
    val base = MaterialTheme.colorScheme.surfaceContainerHigh
    Box(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(base, MaterialTheme.colorScheme.surface, base),
                    start = androidx.compose.ui.geometry.Offset(progress, 0f),
                    end = androidx.compose.ui.geometry.Offset(progress + 500f, 300f)
                )
            )
            .semantics { contentDescription = "Loading content" })
}

@Composable
private fun AdvertisementCarousel(
    advertisements: List<AdvertisementEntity>,
    onExploreTests: () -> Unit,
    onExplorePackages: () -> Unit
) {
    val cards = advertisements.ifEmpty {
        listOf(
            AdvertisementEntity(
                "welcome", "Your next step to better health",
                "Explore available tests and health packages, all in one place.",
                "Explore tests", "tests", "", 0
            )
        )
    }
    val pagerState = rememberPagerState(pageCount = { cards.size })
    Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
        HorizontalPager(state = pagerState, pageSpacing = MaterialTheme.spacing.medium) { page ->
            val ad = cards[page]
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        )
                ) {
                    if (ad.imageUrl.isNotBlank()) {
                        AsyncImage(
                            ad.imageUrl, null, contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            Modifier
                                .matchParentSize()
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f))
                        )
                    }
                    Column(
                        Modifier.padding(MaterialTheme.spacing.large),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                    ) {
                        Text(
                            if (advertisements.isEmpty()) "WELCOME TO LABCARE" else "FEATURED",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            ad.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            ad.message, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        TextButton(
                            onClick = if (ad.actionTarget.contains(
                                    "package",
                                    ignoreCase = true
                                )
                            ) onExplorePackages else onExploreTests,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(ad.actionLabel.ifBlank { "Explore" } + " →")
                        }
                    }
                }
            }
        }
        if (cards.size > 1) Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            cards.indices.forEach { index ->
                Box(
                    Modifier
                        .padding(horizontal = 3.dp)
                        .size(if (pagerState.currentPage == index) 16.dp else 6.dp, 6.dp)
                        .clip(CircleShape)
                        .background(if (pagerState.currentPage == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
    }
}

@Composable
private fun HomeSectionHeader(title: String, onViewAll: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        TextButton(
            onClick = onViewAll,
            modifier = Modifier.semantics {
                contentDescription = "View all $title"
            }) { Text("View all") }
    }
}

@Composable
private fun TestPreviewCard(test: TestEntity, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = modifier.padding(bottom = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            Modifier.padding(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            CatalogRoundImage(test.imageUrl, Modifier.size(64.dp))
            Text(
                test.name, style = MaterialTheme.typography.titleMedium,
                maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold
            )
            Text(
                test.description, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) { Text("Book Now", style = MaterialTheme.typography.labelLarge) }
        }
    }
}

@Composable
private fun PackagePreviewCard(
    healthPackage: PackageEntity,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tests = healthPackage.testNames.asSequence()
        .flatMap { it.split(',') }
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toList()
    Card(
        onClick = onClick,
        modifier = modifier.padding(bottom = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            Modifier.padding(MaterialTheme.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
                CatalogRoundImage(healthPackage.imageUrl, Modifier.size(52.dp))
                Column(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small)) {
                        Text(
                            healthPackage.name,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 2
                        )
                        Text("(${tests.size} Tests)", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        text = if (tests.isNotEmpty()) tests.joinToString(", ") else healthPackage.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Button(
                onClick = onClick,
                modifier = Modifier
                    .align(Alignment.End)
                    .width(152.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) { Text("Book Now") }
        }
    }
}

@Composable
private fun CatalogRoundImage(imageUrl: String, modifier: Modifier = Modifier) {
    AsyncImage(
        model = imageUrl.takeIf(String::isNotBlank) ?: R.drawable.ic_testplc,
        contentDescription = null,
        placeholder = painterResource(R.drawable.ic_testplc),
        error = painterResource(R.drawable.ic_testplc),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
    )
}

@Composable
fun NotificationsScreen(
    onBack: () -> Unit = {},
    viewModel: NotificationViewModel = koinViewModel()
) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadCount.collectAsStateWithLifecycle()
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LabCareHeader(
                title = "Notifications",
                subtitle = if (unreadCount > 0) "You have $unreadCount unread notifications" else "All caught up!",
                onBack = onBack,
                trailingContent = {
                    if (unreadCount > 0) {
                        IconButton(onClick = { viewModel.markAllAsRead() }) {
                            Icon(Icons.Default.DoneAll, contentDescription = "Mark all as read")
                        }
                    }
                }
            )



            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(notifications, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.markAsRead(item.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (item.isRead)
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            else
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!item.isRead) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(
                                                    MaterialTheme.colorScheme.primary,
                                                    CircleShape
                                                )
                                        )
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = item.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = dateFormat.format(Date(item.timestampEpochMillis)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                            IconButton(onClick = { viewModel.delete(item.id) }) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Delete notification",
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
                if (notifications.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    Icons.Filled.NotificationsNone,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "No notifications yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
fun SearchScreen(
    onTestSelected: (String) -> Unit = {},
    onBackClick: () -> Unit = {},
    viewModel: com.example.labcare.feature.catalog.ui.tests.TestCatalogViewModel = koinViewModel()
) {
    val tests by viewModel.tests.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    val filtered = remember(tests, query) {
        tests.filter {
            it.name.contains(query, ignoreCase = true) || it.description.contains(
                query,
                ignoreCase = true
            )
        }
    }
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LabCareHeader(
                title = "Search",
                onBack = onBackClick
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                placeholder = { Text("Search tests") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filtered, key = { it.id }) { test ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTestSelected(test.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(
                                alpha = 0.5f
                            )
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = test.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (test.description.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = test.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (tests.isEmpty()) "Loading tests…" else "No tests match your search.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }

}
