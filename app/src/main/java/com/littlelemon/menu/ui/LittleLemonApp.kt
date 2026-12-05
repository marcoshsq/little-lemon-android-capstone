package com.littlelemon.menu.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.littlelemon.menu.R
import com.littlelemon.menu.data.UserPreferences
import com.littlelemon.menu.data.Dish
import com.littlelemon.menu.data.MenuCategory
import com.littlelemon.menu.data.MenuRepository
import com.littlelemon.menu.data.MenuSortOption
import com.littlelemon.menu.ui.theme.*

@Composable
fun LittleLemonApp() {
    val context = LocalContext.current.applicationContext
    val preferences = remember(context) { UserPreferences(context) }
    var profile by remember { mutableStateOf(preferences.readProfile()) }
    val registered = profile != null
    val storedMenu = remember(context) { MenuRepository.observeDishes(context) }
    val dishes by storedMenu.collectAsState(initial = emptyList())
    var isLoading by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }
    var refreshAttempt by remember { mutableIntStateOf(0) }
    LaunchedEffect(registered, refreshAttempt) {
        if (!registered) return@LaunchedEffect
        isLoading = true
        loadFailed = false
        try {
            MenuRepository.refresh(context)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            loadFailed = true
        } finally {
            isLoading = false
        }
    }
    // A new controller/graph on registration or logout discards the old back stack.
    key(registered) {
        val navController = rememberNavController()
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            NavHost(
                navController,
                startDestination = if (registered) "home" else "onboarding",
                modifier = Modifier.safeDrawingPadding()
            ) {
                composable("onboarding") {
                    OnboardingScreen(preferences, onRegistered = { profile = preferences.readProfile() })
                }
                composable("home") {
                    if (registered) {
                        HomeScreen(
                            dishes = dishes,
                            isLoading = isLoading,
                            loadFailed = loadFailed,
                            onRetry = { refreshAttempt++ },
                            onProfileClick = { navController.navigate("profile") { launchSingleTop = true } },
                            onDishClick = { id -> navController.navigate("dish/$id") { launchSingleTop = true } }
                        )
                    }
                }
                composable("profile") {
                    val savedProfile = preferences.readProfile()
                    if (registered && savedProfile != null) {
                        ProfileScreen(
                            savedProfile, preferences,
                            onBack = { navController.popBackStack() },
                            onLoggedOut = { profile = null }
                        )
                    }
                }
                composable(
                    route = "dish/{dishId}",
                    arguments = listOf(navArgument("dishId") { type = NavType.StringType })
                ) { entry ->
                    if (registered) {
                        val dish = MenuRepository.findById(entry.arguments?.getString("dishId"), dishes)
                        DishDetailsScreen(dish, onBack = { navController.popBackStack() }, isLoading = isLoading)
                    }
                }
            }
        }
    }
}

@Composable
internal fun LemonLogo(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.logo_description)
    Row(
        modifier.semantics(mergeDescendants = true) { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(painterResource(R.drawable.lemon_icon), null, Modifier.size(34.dp, 40.dp))
        Spacer(Modifier.width(8.dp))
        Text("LITTLE LEMON", style = MaterialTheme.typography.labelLarge, letterSpacing = 2.sp, color = LemonGreen)
    }
}

@Composable
private fun BrandHeader(onProfileClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        LemonLogo()
        IconButton(onClick = onProfileClick) {
            Icon(painterResource(R.drawable.ic_profile), contentDescription = "Profile", tint = LemonGreen)
        }
    }
}

@Composable
fun HomeScreen(
    onDishClick: (String) -> Unit,
    dishes: List<Dish> = emptyList(),
    isLoading: Boolean = false,
    loadFailed: Boolean = false,
    onRetry: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    var selectedCategoryNames by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedSortName by rememberSaveable { mutableStateOf(MenuSortOption.DEFAULT.name) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    val selectedCategories = selectedCategoryNames.map { MenuCategory.valueOf(it) }.toSet()
    val selectedSort = MenuSortOption.valueOf(selectedSortName)
    val visibleDishes = MenuRepository.sortDishes(
        MenuRepository.searchByName(searchQuery, MenuRepository.inCategories(selectedCategories, dishes)),
        selectedSort
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("menu_list"),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item(key = "brand") { BrandHeader(onProfileClick) }
        item(key = "hero") { HeroSection(searchQuery, onSearchChange = { searchQuery = it }) }
        item(key = "load_state") {
            if (isLoading || loadFailed) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                    Text(stringResource(if (isLoading) R.string.loading_menu else R.string.menu_load_failed),
                        style = MaterialTheme.typography.bodyMedium, color = LemonGreen)
                    if (loadFailed) {
                        TextButton(onClick = onRetry) { Text(stringResource(R.string.retry)) }
                    }
                }
            }
        }
        item(key = "intro") {
            Text("ORDER FOR DELIVERY!",
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 12.dp)
                    .semantics { heading() },
                style = MaterialTheme.typography.titleLarge)
        }
        item(key = "filters") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.testTag("category_filters")
            ) {
                items(MenuCategory.entries, key = { it.name }) { category ->
                    FilterChip(
                        selected = category in selectedCategories,
                        onClick = {
                            selectedCategoryNames = ArrayList(
                                if (category.name in selectedCategoryNames)
                                    selectedCategoryNames.filterNot { it == category.name }
                                else selectedCategoryNames + category.name
                            )
                        },
                        label = { Text(category.label) },
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.heightIn(min = 48.dp).testTag("category_" + category.name),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = LemonLightGray, labelColor = LemonGreen,
                            selectedContainerColor = LemonGreen, selectedLabelColor = Color.White
                        ),
                        border = null
                    )
                }
            }
        }
        item(key = "sort") {
            Box(Modifier.padding(horizontal = 12.dp)) {
                TextButton(onClick = { sortMenuExpanded = true }) {
                    Text(stringResource(R.string.sort_by, selectedSort.label))
                }
                DropdownMenu(expanded = sortMenuExpanded, onDismissRequest = { sortMenuExpanded = false }) {
                    MenuSortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                selectedSortName = option.name
                                sortMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }
        item(key = "count") {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.our_menu), style = MaterialTheme.typography.titleMedium)
                Text(pluralStringResource(R.plurals.dish_count, visibleDishes.size, visibleDishes.size),
                    style = MaterialTheme.typography.bodyMedium, color = LemonGreen,
                    modifier = Modifier.testTag("dish_count"))
            }
        }
        if (visibleDishes.isEmpty() && !isLoading && !loadFailed) {
            item(key = "empty") {
                Text(stringResource(R.string.no_dishes_found),
                    Modifier.fillMaxWidth().padding(20.dp),
                    style = MaterialTheme.typography.bodyLarge, color = LemonGreen)
            }
        }
        items(visibleDishes, key = { it.id }) { dish ->
            MenuRow(dish, onClick = { onDishClick(dish.id) })
            HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = LemonLightGray)
        }
    }
}

@Composable
private fun HeroSection(searchQuery: String, onSearchChange: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().background(LemonGreen).padding(20.dp)) {
        Text(stringResource(R.string.restaurant_name), style = MaterialTheme.typography.displayLarge,
            color = LemonYellow, modifier = Modifier.semantics { heading() })
        Text(stringResource(R.string.restaurant_location), style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.restaurant_description), style = MaterialTheme.typography.bodyLarge,
                color = Color.White, modifier = Modifier.weight(1f))
            Image(
                painterResource(R.drawable.greek_salad), stringResource(R.string.hero_description),
                Modifier.size(width = 116.dp, height = 140.dp).clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(Modifier.height(16.dp))
        Surface(color = Color.White, shape = RoundedCornerShape(12.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                label = { Text(stringResource(R.string.search_dishes)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    { TextButton(onClick = { onSearchChange("") }) { Text(stringResource(R.string.clear_search)) } }
                } else null
            )
        }
    }
}

@Composable
private fun MenuRow(dish: Dish, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = Modifier.fillMaxWidth().testTag("dish_" + dish.id), color = Color.White) {
        Row(
            Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(dish.name, style = MaterialTheme.typography.titleMedium)
                Text(dish.summary, style = MaterialTheme.typography.bodyMedium, color = LemonGreen,
                    maxLines = 3, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(dish.formattedPrice, style = MaterialTheme.typography.labelLarge, color = LemonGreen)
                    Spacer(Modifier.width(6.dp))
                    Icon(painterResource(R.drawable.ic_chevron), null, Modifier.size(16.dp), tint = LemonGreen)
                }
            }
            Image(painterResource(dish.imageRes), dish.name,
                Modifier.size(96.dp).clip(RoundedCornerShape(12.dp)), contentScale = if (dish.imageRes == R.drawable.lemon_icon) ContentScale.Fit else ContentScale.Crop)
        }
    }
}

@Composable
fun DishDetailsScreen(dish: Dish?, onBack: () -> Unit, isLoading: Boolean = false) {
    Column(Modifier.fillMaxSize().testTag("details_screen")) {
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("back_to_menu")) {
                Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back_to_menu))
            }
            Text(stringResource(R.string.dish_details), style = MaterialTheme.typography.titleMedium)
        }
        if (dish == null) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(stringResource(if (isLoading) R.string.loading_menu else R.string.dish_unavailable),
                    style = MaterialTheme.typography.headlineLarge)
                Text(stringResource(R.string.dish_unavailable_body))
                Button(onClick = onBack) { Text(stringResource(R.string.back_to_menu)) }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().testTag("dish_details_list"),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item(key = "image") {
                    Image(painterResource(dish.imageRes), dish.name,
                        Modifier.fillMaxWidth().height(240.dp), contentScale = if (dish.imageRes == R.drawable.lemon_icon) ContentScale.Fit else ContentScale.Crop)
                }
                item(key = "title") {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = LemonCream, shape = RoundedCornerShape(6.dp)) {
                            Text(dish.category.label.uppercase(), Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelMedium, color = LemonDarkGray)
                        }
                        Text(dish.name, style = MaterialTheme.typography.headlineLarge,
                            modifier = Modifier.testTag("detail_name").semantics { heading() })
                        Text(dish.formattedPrice, style = MaterialTheme.typography.titleLarge, color = LemonGreen,
                            modifier = Modifier.testTag("detail_price"))
                        Text(stringResource(R.string.price_note), style = MaterialTheme.typography.bodyMedium, color = LemonGreen)
                    }
                    HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = LemonLightGray)
                }
                item(key = "description") {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeading(stringResource(R.string.about_dish))
                        Text(dish.description.ifBlank { stringResource(R.string.description_not_provided) },
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.testTag("detail_description"))
                    }
                }
                item(key = "ingredients_heading") {
                    SectionHeading(stringResource(R.string.ingredients), Modifier.padding(horizontal = 20.dp))
                }
                if (dish.ingredients.isEmpty()) {
                    item(key = "ingredients_unavailable") {
                        Text(stringResource(R.string.ingredients_not_provided),
                            Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyLarge)
                    }
                }
                items(dish.ingredients, key = { it }) { ingredient ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(6.dp).background(LemonGreen, RoundedCornerShape(3.dp)))
                        Text(ingredient, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                item(key = "kitchen_note") {
                    Column(
                        Modifier.padding(20.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(LemonLightGray).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(if (dish.allergens.isBlank()) stringResource(R.string.allergens_not_provided)
                            else stringResource(R.string.allergens, dish.allergens), style = MaterialTheme.typography.labelLarge)
                        Text(stringResource(R.string.kitchen_note), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.kitchen_description), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun HomePreview() {
    LittleLemonTheme { HomeScreen(onDishClick = {}) }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun DetailsPreview() {
    LittleLemonTheme { DishDetailsScreen(null, onBack = {}) }
}
