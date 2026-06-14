package com.example.a221084_farahadriana_mrnelson_project2.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.a221084_farahadriana_mrnelson_project2.R

@Composable
fun AppScaffold(
    navController: NavHostController,
    content: @Composable () -> Unit
) {
    Scaffold(
        topBar = {
            TopBar(
                onProfileClick = { navController.navigate("profile") }
            )
        },
        bottomBar = {
            BottomBar(navController = navController)
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            content()
        }
    }
}

@Composable
fun TopBar(
    modifier: Modifier = Modifier,
    onProfileClick: () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = stringResource(R.string.logo),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Icon(
            Icons.Default.Person,
            contentDescription = "Profile",
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .size(32.dp)
                .clickable { onProfileClick() }
        )

    }
}

//data class BottomNavItem(
//    val label: String,
//    val route: String,
//    val icon: ImageVector
//)

@Composable
fun BottomBar(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = 1.dp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(70.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // My Usage
            BottomNavItem(
                route = "usage",
                currentRoute = currentRoute,
                icon = { tint ->
                    Icon(painter = painterResource(R.drawable.barcharticon),
                        contentDescription = "My Usage",
                        tint = tint, modifier = Modifier.size(24.dp))
                },
                label = "My Usage",
                navController = navController
            )
            // Monthly
            BottomNavItem(
                route = "monthlyTracking",
                currentRoute = currentRoute,
                icon = { tint ->
                    Icon(imageVector = Icons.Default.Analytics,
                        contentDescription = "Daily Trend",
                        tint = tint, modifier = Modifier.size(24.dp))
                },
                label = "Trend",
                navController = navController
            )

            // Home
            val isHomeActive = currentRoute == "home"
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(y = (-10).dp)
                    .size(70.dp)
                    .clip(CircleShape)
                    .background(
                        if (isHomeActive)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.surfaceVariant
                    )
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.surface,
                        shape = CircleShape
                    )
                    .clickable {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home",
                    tint = if (isHomeActive)
                        MaterialTheme.colorScheme.onPrimary
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(45.dp)
                )
            }

            // Scan
            BottomNavItem(
                route = "scanAppliance",
                currentRoute = currentRoute,
                icon = { tint ->
                    Icon(imageVector = Icons.Default.DocumentScanner,
                        contentDescription = "Scan",
                        tint = tint, modifier = Modifier.size(24.dp))
                },
                label = "Scan",
                navController = navController
            )

            // My Appliances
            BottomNavItem(
                route = "appliances",
                currentRoute = currentRoute,
                icon = { tint ->
                    Icon(painter = painterResource(R.drawable.appliancesicon),
                        contentDescription = "My Appliances",
                        tint = tint, modifier = Modifier.size(24.dp))
                },
                label = "Appliances",
                navController = navController
            )
        }
    }
}
// Helper composable for a standard bottom nav item (reduces repetition)
@Composable
private fun RowScope.BottomNavItem(
    route: String,
    currentRoute: String?,
    icon: @Composable (Color) -> Unit,
    label: String,
    navController: NavHostController
) {
    val isActive = currentRoute == route
    val tint = if (isActive) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .clip(MaterialTheme.shapes.medium)
            .clickable {
                navController.navigate(route) {
                    popUpTo(route) { inclusive = false }
                    launchSingleTop = true
                    restoreState = true
                }
            }
            .padding(vertical = 6.dp)
    ) {
        icon(tint)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

