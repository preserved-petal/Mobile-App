package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PetalGold
import com.example.ui.theme.PetalRose
import com.example.ui.viewmodel.MainTab

@Composable
fun BottomNavBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("main_bottom_nav_bar"),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedTab == MainTab.HOME,
            onClick = { onTabSelected(MainTab.HOME) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    contentDescription = "Home"
                )
            },
            label = { Text("Home", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.testTag("nav_tab_home")
        )

        NavigationBarItem(
            selected = selectedTab == MainTab.SHOP,
            onClick = { onTabSelected(MainTab.SHOP) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainTab.SHOP) Icons.Filled.Storefront else Icons.Outlined.Storefront,
                    contentDescription = "Shop"
                )
            },
            label = { Text("Shop", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.testTag("nav_tab_shop")
        )

        NavigationBarItem(
            selected = selectedTab == MainTab.CUSTOM_STUDIO,
            onClick = { onTabSelected(MainTab.CUSTOM_STUDIO) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainTab.CUSTOM_STUDIO) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                    contentDescription = "Custom Studio"
                )
            },
            label = { Text("Studio", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PetalGold,
                selectedTextColor = PetalGold,
                indicatorColor = PetalGold.copy(alpha = 0.2f)
            ),
            modifier = Modifier.testTag("nav_tab_studio")
        )

        NavigationBarItem(
            selected = selectedTab == MainTab.AI_CONCIERGE,
            onClick = { onTabSelected(MainTab.AI_CONCIERGE) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainTab.AI_CONCIERGE) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome,
                    contentDescription = "Gemini AI Concierge"
                )
            },
            label = { Text("AI Concierge", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = PetalRose,
                selectedTextColor = PetalRose,
                indicatorColor = PetalRose.copy(alpha = 0.2f)
            ),
            modifier = Modifier.testTag("nav_tab_ai_concierge")
        )

        NavigationBarItem(
            selected = selectedTab == MainTab.FLOWER_GUIDE,
            onClick = { onTabSelected(MainTab.FLOWER_GUIDE) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainTab.FLOWER_GUIDE) Icons.Filled.LocalFlorist else Icons.Outlined.LocalFlorist,
                    contentDescription = "Flower Care Guide"
                )
            },
            label = { Text("Care Guide", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.secondary,
                selectedTextColor = MaterialTheme.colorScheme.secondary,
                indicatorColor = MaterialTheme.colorScheme.secondaryContainer
            ),
            modifier = Modifier.testTag("nav_tab_guide")
        )

        NavigationBarItem(
            selected = selectedTab == MainTab.ORDERS_TRACKER,
            onClick = { onTabSelected(MainTab.ORDERS_TRACKER) },
            icon = {
                Icon(
                    imageVector = if (selectedTab == MainTab.ORDERS_TRACKER) Icons.Filled.LocalShipping else Icons.Outlined.LocalShipping,
                    contentDescription = "Commissions Tracker"
                )
            },
            label = { Text("Tracker", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                selectedTextColor = MaterialTheme.colorScheme.primary,
                indicatorColor = MaterialTheme.colorScheme.primaryContainer
            ),
            modifier = Modifier.testTag("nav_tab_orders")
        )
    }
}
