package org.knp.bingeboard.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.knp.bingeboard.R
import org.knp.bingeboard.notifications.NotificationsToggleViewModel
import org.knp.liquidglass.components.GlassIconButton
import org.knp.liquidglass.components.GlassStatusDot
import org.knp.liquidglass.icons.GlassIcon
import org.knp.liquidglass.icons.GlassIcons
import org.knp.liquidglass.theme.LiquidGlassColors

/**
 * Reusable app header with a monochromatic title and glass icon-button
 * actions from liquid-glass-ui.
 */
@Composable
fun AppHeader(
    title: String = "BingeBoard",
    showActions: Boolean = true,
    onSearchClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(top = 12.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // App Logo and title — monochromatic
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(44.dp)
                    .padding(end = 6.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (showActions) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(onClick = onSearchClick) {
                    GlassIcon(
                        imageVector = GlassIcons.Search,
                        contentDescription = "Search"
                    )
                }

                // Notification toggle (bell)
                val toggleViewModel: NotificationsToggleViewModel = hiltViewModel()
                val notificationsEnabled by toggleViewModel.enabled.collectAsStateWithLifecycle()
                Box {
                    GlassIconButton(
                        onClick = { toggleViewModel.toggle() },
                        contentColor = if (notificationsEnabled) {
                            LiquidGlassColors.TextPrimary
                        } else {
                            LiquidGlassColors.TextTertiary
                        }
                    ) {
                        GlassIcon(
                            imageVector = when {
                                notificationsEnabled -> GlassIcons.Notifications
                                else -> GlassIcons.NotificationsOff
                            },
                            contentDescription = if (notificationsEnabled) "Disable notifications" else "Enable notifications"
                        )
                    }
                    if (notificationsEnabled) {
                        GlassStatusDot(
                            color = LiquidGlassColors.Accent,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-4).dp, y = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
