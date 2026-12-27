
package com.example.avito2.presentation.ad_details

import android.content.ActivityNotFoundException
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil3.compose.SubcomposeAsyncImage
import com.example.avito2.domain.model.Ad
import com.example.avito2.domain.model.validSellerPhoneOrNull
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

private val categoryCodes = mapOf(
    "electronics" to "Электроника",
    "home" to "Дом" ,
    "auto" to "Авто",
    "clothing" to "Одежда",
    "hobby" to "Хобби",
    "services" to "Услуги"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdDetailsScreen(
    uiState: AdDetailsUiState,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Объявление") },
                navigationIcon = {
                    TextButton(onClick = onBackClick) {
                        Text("Назад")
                    }
                }
            )
        },
        bottomBar = {
            if (uiState is AdDetailsUiState.Success) {
                AdActionBar(validPhone = uiState.ad.sellerPhone.validSellerPhoneOrNull())
            }
        }
    ) { innerPadding ->

        when (uiState) {
            AdDetailsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is AdDetailsUiState.Success -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        AdImageGallery(uiState.ad)
                    }

                    item {
                        AdPriceSection(uiState.ad)
                    }

                    item {
                        AdInfoSection(uiState.ad)
                    }

                    item {
                        AdLocationSection(uiState.ad)
                    }
                }
            }

            AdDetailsUiState.NotFound -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Объявление не найдено")
                }
            }

            is AdDetailsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ){
                        Text(uiState.message)
                        TextButton(onClick = onRetryClick){
                            Text("Повторить")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdImageGallery(ad: Ad) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val pagerState = rememberPagerState(
            pageCount = { ad.imageUrls.size }
        )

        if (ad.imageUrls.isEmpty()) {
            Text("Нет фотографий")
        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                SubcomposeAsyncImage(
                    model = ad.imageUrls[page],
                    contentDescription = ad.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    loading = { Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                      }
                    },
                    error = { Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Не удалось загрузить фотографию")
                      }
                    }
                )
            }
        }

        if (ad.imageUrls.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(ad.imageUrls.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (pagerState.currentPage == index)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun AdPriceSection(ad: Ad) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("ru-RU")).apply{
                minimumFractionDigits = 0
                maximumFractionDigits = 2
            }.format(ad.price),
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = ad.title,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
fun AdInfoSection(ad: Ad) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Описание",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = ad.description,
            style = MaterialTheme.typography.bodyLarge
        )

        HorizontalDivider()

        Text(
            text = "Характеристики",
            style = MaterialTheme.typography.titleLarge
        )
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Категория")
            Text(categoryCodes[ad.category]?: "Нет категории", modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }

        Row(
            modifier = Modifier.fillMaxWidth()
        ){
            Text("Дата публикации")
            val formattedDate = remember(ad.createdAt) {
                try {
                    val formatter = DateTimeFormatter
                        .ofPattern("dd.MM.yyyy HH:mm", Locale.forLanguageTag("ru-RU"))
                        .withZone(ZoneId.systemDefault())
                    formatter.format(Instant.parse(ad.createdAt))
                } catch (e: DateTimeParseException) {
                    "Дата неизвестна"
                }
            }
            Text(formattedDate, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
        }
    }
}

@Composable
fun AdLocationSection(ad: Ad) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Местоположение",
            style = MaterialTheme.typography.titleLarge
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = "Местоположение"
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(text = ad.location)
            }
        }

    }
}

@Composable
fun AdActionBar(
    validPhone : String?
) {
    val isContactAvailable = validPhone != null
    val context = LocalContext.current

    fun launchIntent(intent: Intent){
        try{
            context.startActivity(intent)
        }
        catch (e: ActivityNotFoundException){
            Toast.makeText(context, "Приложение не найдено", Toast.LENGTH_SHORT).show()
            Log.e("AdDetailsScreen", "Приложение не найдено")
        }
        catch(e: SecurityException){
            Toast.makeText(context, "Не удалось открыть приложение", Toast.LENGTH_SHORT).show()
            Log.e("AdDetailsScreen", "Не удалось открыть приложение")
        }
    }

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
            .fillMaxWidth()
    ){
        if(!isContactAvailable){
            Text("Контакт продавца недоступен", modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(modifier = Modifier.height(10.dp))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    val phone = validPhone?: return@Button
                    launchIntent(Intent(Intent.ACTION_SENDTO, "smsto:$phone".toUri()))
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                enabled = isContactAvailable
            ) {
                Text("Написать")
            }

            Button(
                onClick = {
                    val phone = validPhone?: return@Button
                    launchIntent(Intent(Intent.ACTION_DIAL, "tel:$phone".toUri()))
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                enabled = isContactAvailable
            ) {
                Text("Позвонить")
            }
        }
    }
}
