package org.knp.bingeboard.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.knp.liquidglass.components.GlassDock
import org.knp.liquidglass.components.GlassDockItem
import org.knp.liquidglass.icons.GlassIcons

data class BottomNavItem(
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("Home", GlassIcons.Home),
    BottomNavItem("Watchlist", GlassIcons.Tv),
    BottomNavItem("Settings", GlassIcons.Settings)
)

/**
 * Floating glass bottom navigation dock, backed by the liquid-glass-ui
 * [GlassDock]/[GlassDockItem] components.
 */
@Composable
fun GlassBottomNav(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassDock {
            bottomNavItems.forEachIndexed { index, item ->
                GlassDockItem(
                    icon = item.icon,
                    label = item.label,
                    selected = index == selectedIndex,
                    onClick = { onItemSelected(index) }
                )
            }
        }
    }
}
