package com.example.labcare.feature.catalog.ui.details

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.labcare.R
import com.example.labcare.data.catalog.TestEntity
import com.example.labcare.feature.catalog.ui.tests.TestCatalogViewModel
import com.example.labcare.feature.cart.ui.CartViewModel
import com.example.labcare.data.catalog.CartItemType
import com.example.labcare.ui.components.LabCareButton
import org.koin.androidx.compose.koinViewModel

@Composable
fun TestDetailsScreen(
    testId: String,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    viewModel: TestCatalogViewModel = koinViewModel()
) {
    val testFlow = remember(testId) { viewModel.observeTest(testId) }
    val test by testFlow.collectAsStateWithLifecycle(initialValue = null)
    val selectedTests by viewModel.selectedTests.collectAsStateWithLifecycle()

    Scaffold { padding ->
        if (test == null) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) { Text("Loading test details…", style = MaterialTheme.typography.bodyLarge) }
        } else {
            TestDetailsContent(
                test = requireNotNull(test),
                modifier = Modifier.fillMaxSize(),
                onBack = onBack,
                inCart = selectedTests.any { it.id == testId },
                onAdd = {
                    viewModel.addToSelectedTests(requireNotNull(test))
                    onOpenCart()
                }
            )
        }
    }
}

@Composable
private fun TestDetailsContent(
    test: TestEntity,
    modifier: Modifier,
    onBack: () -> Unit,
    inCart: Boolean,
    onAdd: () -> Unit
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back")
            }
            Column {
                Text(
                    "Test Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "A closer look at test",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = test.imageUrl.takeIf(String::isNotBlank) ?: R.drawable.ic_testplc,
                        contentDescription = test.name,
                        placeholder = painterResource(R.drawable.ic_testplc),
                        error = painterResource(R.drawable.ic_testplc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(112.dp).clip(CircleShape)
                    )
                    Spacer(Modifier.width(18.dp))
                    Column {
                        Text(test.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Text(test.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                Text("Parameters", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                test.parameters.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        row.forEach { parameter ->
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Card(
                                    modifier = Modifier.size(8.dp),
                                    shape = CircleShape,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary)
                                ) {}
                                Spacer(Modifier.width(8.dp))
                                Text(parameter, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary)
                ) {
                    Text(
                        "You will get the report in ${test.reportAvailableDuration}",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
        LabCareButton(onClick = onAdd, enabled = !inCart, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 16.dp)) {
            Text(if (inCart) "In cart" else "Add to cart")
        }
    }
}

@Composable
fun PackageDetailsScreen(
    packageId: String,
    onBack: () -> Unit,
    onOpenCart: () -> Unit,
    viewModel: com.example.labcare.feature.home.ui.HomeViewModel = koinViewModel(),
    cartViewModel: CartViewModel = koinViewModel()
) {
    val packageFlow = remember(packageId) { viewModel.observePackage(packageId) }
    val healthPackage by packageFlow.collectAsStateWithLifecycle(initialValue = null)
    val packageDetails = healthPackage
    val cartItems by cartViewModel.items.collectAsStateWithLifecycle()
    val inCart = cartItems.any { it.type == CartItemType.PACKAGE && it.id == packageId }

    if (packageDetails == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Loading package details…", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back")
                }
                Column {
                    Text(
                        "Package Overview",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "A closer look at your care plan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        AsyncImage(
                            model = packageDetails.imageUrl.takeIf(String::isNotBlank) ?: R.drawable.ic_testplc,
                            contentDescription = packageDetails.name,
                            placeholder = painterResource(R.drawable.ic_testplc),
                            error = painterResource(R.drawable.ic_testplc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(190.dp)
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            packageDetails.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            packageDetails.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("Included tests", style = MaterialTheme.typography.labelMedium)
                            Text("${packageDetails.testNames.size} tests", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Report delivery", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Results are ready in ${packageDetails.reportAvailableDuration}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("What’s included", style = MaterialTheme.typography.titleLarge)
                        packageDetails.testNames.forEachIndexed { index, testName ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${index + 1}".padStart(2, '0'),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(testName, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                        }
                    }
                }
            }
            LabCareButton(
                onClick = {
                    cartViewModel.addPackage(packageDetails.id)
                    onOpenCart()
                },
                enabled = !inCart,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(if (inCart) "In cart" else "Add to cart")
            }
        }
    }
}
