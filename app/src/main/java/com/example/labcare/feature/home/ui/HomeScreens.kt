package com.example.labcare.feature.home.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import kotlinx.coroutines.delay
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun HomeScreen(
    onNotifications: () -> Unit,
    onSearch: () -> Unit,
    onViewAllTests: () -> Unit,
    onViewAllPackages: () -> Unit,
    onTestSelected: (String) -> Unit = {},
    onPackageSelected: (String) -> Unit = {},
    viewModel: HomeViewModel = koinViewModel()
) {
    val tests by viewModel.tests.collectAsStateWithLifecycle()
    val advertisements by viewModel.advertisements.collectAsStateWithLifecycle()
    val packages by viewModel.packages.collectAsStateWithLifecycle()

    HomeScreenContent(
        advertisements = advertisements,
        tests = tests,
        packages = packages,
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
    onNotifications: () -> Unit,
    onSearch: () -> Unit,
    onViewAllTests: () -> Unit,
    onViewAllPackages: () -> Unit,
    onTestSelected: (String) -> Unit,
    onPackageSelected: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 20.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_logo),
                    contentDescription = "LabCare",
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Welcome",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Your health journey starts here",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onNotifications) {
                    Icon(Icons.Filled.NotificationsNone, contentDescription = "Notifications")
                }
            }
        }
        item {
            Card(
                onClick = onSearch,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("Search", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (advertisements.isNotEmpty()) {
            item { AdvertisementCarousel(advertisements, onViewAllTests, onViewAllPackages) }
        }
        item { HomeSectionHeader(title = "Available Tests", onViewAll = onViewAllTests) }
        if (tests.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(tests.take(3), key = { it.id }) { test ->
                        TestPreviewCard(test = test, onClick = { onTestSelected(test.id) })
                    }
                }
            }
        }
        item { HomeSectionHeader(title = "Packages", onViewAll = onViewAllPackages) }
        if (packages.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(packages.take(3), key = { it.id }) { healthPackage ->
                        PackagePreviewCard(
                            healthPackage = healthPackage,
                            onClick = { onPackageSelected(healthPackage.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AdvertisementCarousel(
    advertisements: List<AdvertisementEntity>,
    onExploreTests: () -> Unit,
    onExplorePackages: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { advertisements.size })
    LaunchedEffect(advertisements.size) {
        if (advertisements.size > 1) {
            while (true) {
                delay(4_500.milliseconds)
                pagerState.animateScrollToPage((pagerState.currentPage + 1) % advertisements.size)
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth(),
            pageSpacing = 10.dp
        ) { page ->
            val ad = advertisements[page]
            val background = Brush.linearGradient(
                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.tertiary)
            )
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(background)
                        .padding(18.dp)
                ) {
                    if (ad.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = ad.imageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(22.dp))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.35f))
                                .clip(RoundedCornerShape(22.dp))
                        )
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            ad.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 1
                        )

                        Text(
                            ad.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {

                            TextButton(onClick = if (ad.actionLabel == "Test") onExploreTests else onExplorePackages) {
                                Text(
                                    "Explore ${ad.actionTarget} ->",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }


                    }

                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            advertisements.indices.forEach { index ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(if (pagerState.currentPage == index) 16.dp else 6.dp, 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (pagerState.currentPage == index) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
}

@Composable
private fun HomeSectionHeader(title: String, onViewAll: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        TextButton(
            onClick = onViewAll,
            modifier = Modifier.semantics { contentDescription = "View all $title" },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary)
        ) { Text("View all") }
    }
}

@Composable
private fun TestPreviewCard(test: TestEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(150.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AsyncImage(
                model = test.imageUrl.takeIf(String::isNotBlank) ?: R.drawable.ic_testplc,
                contentDescription = test.name,
                placeholder = painterResource(R.drawable.ic_testplc),
                error = painterResource(R.drawable.ic_testplc),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
            )
            Text(
                test.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                test.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .semantics { contentDescription = "Book Now for ${test.name}" },
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) { Text("Book Now", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun PackagePreviewCard(healthPackage: PackageEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(320.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = healthPackage.imageUrl.takeIf(String::isNotBlank) ?: R.drawable.ic_testplc,
                contentDescription = healthPackage.name,
                placeholder = painterResource(R.drawable.ic_testplc),
                error = painterResource(R.drawable.ic_testplc),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        healthPackage.name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "(${healthPackage.testNames.size} Tests)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                healthPackage.testNames.chunked(2).forEach { names ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        names.forEach { testName ->
                            Text(
                                "• $testName",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (names.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onClick,
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        modifier = Modifier.semantics {
                            contentDescription = "Book Now for ${healthPackage.name}"
                        }
                    ) { Text("Book Now", fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen() {
    Text("Notifications screen", modifier = Modifier.padding(16.dp))
}

@Composable
fun SearchScreen(
    onTestSelected: (String) -> Unit = {},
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
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(20.dp)) {
        Text("Search", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Search tests") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) }
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { test ->
                Text(
                    text = test.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTestSelected(test.id) }
                        .padding(vertical = 12.dp),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
