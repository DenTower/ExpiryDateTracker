package com.example.expirydatetracker.presentation.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.expirydatetracker.R
import com.example.expirydatetracker.domain.model.Product
import com.example.expirydatetracker.domain.model.ProductStatus
import com.example.expirydatetracker.presentation.viewmodel.ProductViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: ProductViewModel = hiltViewModel(),
    onProductClick: (Long) -> Unit = {}
) {
    val products by viewModel.products.collectAsState()

    if (products.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.msg_no_products),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val expiringSoon = products.filter {
        it.status == ProductStatus.FRESH && it.expiryDate != null &&
                ChronoUnit.DAYS.between(LocalDate.now(), it.expiryDate) in 0..3
    }.sortedBy { it.expiryDate }

    val fresh = products.filter {
        it.status == ProductStatus.FRESH && it.expiryDate != null &&
                ChronoUnit.DAYS.between(LocalDate.now(), it.expiryDate) > 3
    }.sortedBy { it.expiryDate }

    val expired = products.filter {
        it.status == ProductStatus.EXPIRED
    }.sortedByDescending { it.expiryDate }

    val noDate = products.filter {
        it.status == ProductStatus.FRESH && it.expiryDate == null
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (expired.isNotEmpty()) {
            item {
                if (expiringSoon.isNotEmpty() || fresh.isNotEmpty()) Spacer(Modifier.height(8.dp))
                SectionHeader(
                    title = stringResource(R.string.section_expired),
                    count = expired.size,
                    color = Color(0xFFF44336)
                )
            }
            items(expired, key = { it.id }) { product ->
                SwipeableTimelineCard(
                    product = product,
                    accentColor = Color(0xFFF44336),
                    onClick = { onProductClick(product.id) },
                    onSwipe = { viewModel.markConsumed(product) }
                )
            }
        }

        if (expiringSoon.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_expiring_soon),
                    count = expiringSoon.size,
                    color = Color(0xFFFF9800)
                )
            }
            items(expiringSoon, key = { it.id }) { product ->
                SwipeableTimelineCard(
                    product = product,
                    accentColor = Color(0xFFFF9800),
                    onClick = { onProductClick(product.id) },
                    onSwipe = { viewModel.markConsumed(product) }
                )
            }
        }

        if (fresh.isNotEmpty()) {
            item {
                if (expiringSoon.isNotEmpty()) Spacer(Modifier.height(8.dp))
                SectionHeader(
                    title = stringResource(R.string.section_fresh),
                    count = fresh.size,
                    color = Color(0xFF4CAF50)
                )
            }
            items(fresh, key = { it.id }) { product ->
                SwipeableTimelineCard(
                    product = product,
                    accentColor = Color(0xFF4CAF50),
                    onClick = { onProductClick(product.id) },
                    onSwipe = { viewModel.markConsumed(product) }
                )
            }
        }

        if (noDate.isNotEmpty()) {
            item {
                if (expiringSoon.isNotEmpty() || fresh.isNotEmpty() || expired.isNotEmpty()) Spacer(Modifier.height(8.dp))
                SectionHeader(
                    title = stringResource(R.string.section_no_date),
                    count = noDate.size,
                    color = Color(0xFF9E9E9E)
                )
            }
            items(noDate, key = { it.id }) { product ->
                SwipeableTimelineCard(
                    product = product,
                    accentColor = Color(0xFF9E9E9E),
                    onClick = { onProductClick(product.id) },
                    onSwipe = { viewModel.markConsumed(product) }
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, count: Int, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(color.copy(alpha = 0.12f))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        Spacer(Modifier.weight(1f))
        HorizontalDivider(
            modifier = Modifier.weight(3f),
            color = color.copy(alpha = 0.2f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTimelineCard(
    product: Product,
    accentColor: Color,
    onClick: () -> Unit,
    onSwipe: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState()

    LaunchedEffect(dismissState.currentValue) {
        if (dismissState.currentValue == SwipeToDismissBoxValue.EndToStart) {
            onSwipe()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = product.status != ProductStatus.CONSUMED,
        backgroundContent = {
            val color by animateColorAsState(
                targetValue = if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart)
                    MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                label = "swipe-color"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(12.dp))
                    .background(color)
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Done,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    ) {
        TimelineProductCard(
            product = product,
            accentColor = accentColor,
            onClick = onClick
        )
    }
}

@Composable
private fun TimelineProductCard(
    product: Product,
    accentColor: Color,
    onClick: () -> Unit
) {
    val daysLeft = product.expiryDate?.let {
        ChronoUnit.DAYS.between(LocalDate.now(), it).toInt()
    }

    val cardColor = MaterialTheme.colorScheme.surfaceContainerLow

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Blurred background image
            if (product.imageUrl != null) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .matchParentSize()
                        .blur(20.dp),
                    contentScale = ContentScale.Crop,
                    alpha = 0.3f
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left accent bar
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(90.dp)
                        .background(accentColor)
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Product image thumbnail
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (product.imageUrl != null) {
                            AsyncImage(
                                model = product.imageUrl,
                                contentDescription = product.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                Icons.Outlined.ShoppingCart,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = product.expiryDate
                            ?.format(DateTimeFormatter.ofPattern(stringResource(R.string.date_format_full)))
                            ?: stringResource(R.string.msg_date_not_set),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Big countdown
                if (daysLeft != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        Text(
                            text = when {
                                daysLeft < 0 -> "${-daysLeft}"
                                else -> "$daysLeft"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                        Text(
                            text = stringResource(R.string.unit_days_full),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = MaterialTheme.typography.labelSmall.lineHeight
                        )
                    }
                }
            }
        }
        }
    }
}
