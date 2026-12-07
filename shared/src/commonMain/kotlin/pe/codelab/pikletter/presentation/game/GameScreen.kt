
package pe.codelab.pikletter.presentation.game

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Facebook
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.codelab.pikletter.domain.model.GamePage
import pe.codelab.pikletter.domain.model.GameUiState
import pe.codelab.pikletter.platform.PixelRushAudio
import pe.codelab.pikletter.presentation.leaderboard.LeaderboardScreen

private const val PIXEL_RUSH_URL =
    "https://codelab.pe/pixel-rush/"

private const val WHATSAPP_SHARE_URL =
    "https://wa.me/?text=Join%20me%20in%20PIK%20LETTER%21%20Play%20now%3A%20https%3A%2F%2Fcodelab.pe%2Fpixel-rush%2F"

private const val FACEBOOK_SHARE_URL =
    "https://www.facebook.com/sharer/sharer.php?u=https%3A%2F%2Fcodelab.pe%2Fpixel-rush%2F"

private const val TELEGRAM_SHARE_URL =
    "https://t.me/share/url?url=https%3A%2F%2Fcodelab.pe%2Fpixel-rush%2F&text=Join%20me%20in%20PIK%20LETTER%21"


@Composable
fun GameScreen(
    state: GameUiState,
    controller: GameController
) {
    val colors = MaterialTheme.colorScheme
    val muted = if (state.isDarkTheme) {
        Color(0xFF9AA6BF)
    } else {
        Color(0xFF68738A)
    }

    val uriHandler = LocalUriHandler.current
    val clipboardManager = LocalClipboardManager.current

    var showHelp by remember { mutableStateOf(false) }
    var showShare by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // HEADER
            Header(
                isDarkTheme = state.isDarkTheme,
                isMusicEnabled = state.isMusicEnabled,
                onToggleTheme = controller::toggleTheme,
                onToggleMusic = {
                    if (state.isMusicEnabled) {
                        PixelRushAudio.stopMusic()
                    } else {
                        PixelRushAudio.startMusic()
                    }
                    controller.toggleMusic()
                },
                onHelp = { showHelp = true },
                onShare = { showShare = true }
            )

            // MAIN CONTENT
            when (state.page) {
                GamePage.HOME -> HomeContent(state, controller)

                GamePage.LEADERBOARD -> LeaderboardScreen(
                    entries = state.leaderboard,
                    loading = state.isLeaderboardLoading,
                    onBack = controller::closeLeaderboard,
                    onRefresh = controller::refreshLeaderboard
                )
            }

            Spacer(Modifier.height(28.dp))

            // FOOTER
            Text(
                text = "PIK LETTER  •  MULTIPLAYER WORD CHALLENGE",
                color = muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(8.dp))
        }
    }

    // HELP DIALOG
    if (showHelp) {
        HelpDialog(
            onDismiss = { showHelp = false }
        )
    }

    // SHARE DIALOG
    if (showShare) {
        ShareDialog(
            onDismiss = { showShare = false },
            onWhatsApp = {
                uriHandler.openUri(WHATSAPP_SHARE_URL)
                showShare = false
            },
            onFacebook = {
                uriHandler.openUri(FACEBOOK_SHARE_URL)
                showShare = false
            },
            onTelegram = {
                uriHandler.openUri(TELEGRAM_SHARE_URL)
                showShare = false
            },
            onCopyLink = {
                clipboardManager.setText(
                    AnnotatedString(PIXEL_RUSH_URL)
                )
                showShare = false
            }
        )
    }
}


// ========================================
// HEADER
// ========================================

@Composable
private fun Header(
    isDarkTheme: Boolean,
    isMusicEnabled: Boolean,
    onToggleTheme: () -> Unit,
    onToggleMusic: () -> Unit,
    onHelp: () -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // ============================
        // CENTERED TITLE
        // ============================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "PIK LETTER",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp,
                maxLines = 1
            )
        }

        // ============================
        // HEADER CONTROLS
        // ============================
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            // LEFT: MUSIC + SHARE
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // MUSIC
                GradientIconButton(
                    icon = if (isMusicEnabled)
                        Icons.Filled.MusicNote
                    else
                        Icons.Filled.MusicOff,
                    description = if (isMusicEnabled)
                        "Disable music"
                    else
                        "Enable music",
                    onClick = onToggleMusic,
                    active = isMusicEnabled
                )

                // SHARE
                HeaderIconButton(
                    icon = Icons.Filled.Share,
                    description = "Invite friends",
                    onClick = onShare
                )
            }

            // RIGHT: HELP + THEME
            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                // HELP
                HeaderIconButton(
                    icon = Icons.Filled.HelpOutline,
                    description = "How to play",
                    onClick = onHelp
                )

                // THEME
                HeaderIconButton(
                    icon = if (isDarkTheme)
                        Icons.Filled.LightMode
                    else
                        Icons.Filled.DarkMode,
                    description = "Toggle theme",
                    onClick = onToggleTheme
                )
            }
        }
    }

}

@Composable
private fun GradientIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    active: Boolean = true
) {
    val colors = MaterialTheme.colorScheme

    val backgroundBrush = Brush.linearGradient(
        colors = listOf(
            colors.primary.copy(alpha = if (active) 0.18f else 0.07f),
            colors.secondary.copy(alpha = if (active) 0.10f else 0.04f)
        )
    )

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(backgroundBrush)
            .border(
                width = 0.8.dp,
                color = colors.primary.copy(alpha = 0.35f),
                shape = CircleShape
            )
            .clickable(
                onClick = onClick,
                role = Role.Button
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(19.dp),
            tint = if (active)
                colors.primary
            else
                colors.onSurface.copy(alpha = 0.55f)
        )
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    GradientIconButton(
        icon = icon,
        description = description,
        onClick = onClick
    )
}


// ========================================
// HOME CONTENT
// ========================================

@Composable
private fun HomeContent(
    state: GameUiState,
    controller: GameController
) {
    if (state.isMatchActive) {
        GamePlaySection(state, controller)
    } else if (state.isMatchFinished) {
        MatchResultsSection(state, controller)
    } else {
        LobbySection(state, controller)
    }

    if (state.page == GamePage.HOME) {
        if (
            state.feedback.isNotBlank() &&
            !state.isMatchActive &&
            !state.isMatchFinished
        ) {
            Spacer(Modifier.height(12.dp))

            Text(
                text = state.feedback,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                fontSize = 13.sp
            )
        }

        Spacer(Modifier.height(20.dp))

        OutlinedButton(
            onClick = controller::openLeaderboard,
            enabled = state.connection.isConnected,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(
                text = "🏆  GLOBAL LEADERBOARD",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}


// ========================================
// HELP DIALOG
// ========================================

@Composable
private fun HelpDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column {
                Text(
                    text = "HOW TO PLAY",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = "PIK LETTER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HelpItem(
                    number = "01",
                    title = "JOIN THE ARENA",
                    description = "Enter your nickname and join the multiplayer queue."
                )

                HelpItem(
                    number = "02",
                    title = "CHALLENGE YOURSELF",
                    description = "Compete against other players and answer each word challenge before time runs out."
                )

                HelpItem(
                    number = "03",
                    title = "BE FAST",
                    description = "Think quickly. Your performance and position in each round determine your points."
                )

                HelpItem(
                    number = "04",
                    title = "CLIMB THE RANKING",
                    description = "Complete the match, collect points and check your position on the global leaderboard."
                )

                Text(
                    text = "Stay focused. Every second counts!",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "GOT IT!",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}


@Composable
private fun HelpItem(
    number: String,
    title: String,
    description: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(34.dp),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(3.dp))

            Text(
                text = description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}


// ========================================
// SHARE DIALOG
// ========================================

@Composable
private fun ShareDialog(
    onDismiss: () -> Unit,
    onWhatsApp: () -> Unit,
    onFacebook: () -> Unit,
    onTelegram: () -> Unit,
    onCopyLink: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShareOptionButton(
                    text = "SHARE ON WHATSAPP",
                    icon = Icons.Filled.Whatsapp,
                    onClick = onWhatsApp
                )

                ShareOptionButton(
                    text = "SHARE ON FACEBOOK",
                    icon = Icons.Filled.Facebook,
                    onClick = onFacebook
                )

                ShareOptionButton(
                    text = "SHARE ON TELEGRAM",
                    icon = Icons.AutoMirrored.Filled.Send,
                    onClick = onTelegram
                )

                ShareOptionButton(
                    text = "COPY GAME LINK",
                    icon = Icons.Filled.Link,
                    onClick = onCopyLink
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = PIXEL_RUSH_URL,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "CLOSE",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    )
}

@Composable
private fun ShareOptionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
