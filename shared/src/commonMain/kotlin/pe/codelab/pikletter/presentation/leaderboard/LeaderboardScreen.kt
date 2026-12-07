package pe.codelab.pikletter.presentation.leaderboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pe.codelab.pikletter.domain.model.PlayerScore

@Composable
fun LeaderboardScreen(
    entries: List<PlayerScore>,
    loading: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val muted = colors.onSurface.copy(alpha = 0.58f)
    Spacer(Modifier.height(20.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text("GLOBAL", color = colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Black)
            Text("LEADERBOARD", color = colors.onSurface, fontSize = 25.sp, fontWeight = FontWeight.Black)
        }
        OutlinedButton(onClick = onBack) { Text("BACK") }
    }
    Spacer(Modifier.height(16.dp))
    when {
        loading && entries.isEmpty() -> Text("Loading leaderboard...", color = muted)
        entries.isEmpty() -> Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surface),
            shape = RoundedCornerShape(18.dp)
        ) {
            Text(
                "No scores yet. Play your first match to appear here!",
                modifier = Modifier.padding(22.dp),
                color = muted,
                textAlign = TextAlign.Center
            )
        }
        else -> entries.forEach { player ->
            val medal = when (player.position) {
                1 -> "🏆"
                2 -> "🥈"
                3 -> "🥉"
                else -> "#${player.position}"
            }
            val winnerBackground = if (player.position == 1) {
                if (colors.background == Color(0xFF0B1020)) Color(0xFF342B57) else Color(0xFFEDE8FF)
            } else colors.surface
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = winnerBackground),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(medal, modifier = Modifier.size(42.dp), fontSize = 22.sp, fontWeight = FontWeight.Black)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(player.nickname, color = colors.onSurface, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(if (player.connected) "PLAYER RANK #${player.position}" else "OFFLINE • RANK #${player.position}", color = muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("${player.score} pts", color = colors.primary, fontWeight = FontWeight.Black, fontSize = 17.sp)
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Button(
        onClick = onRefresh,
        enabled = !loading,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
    ) {
        Text(if (loading) "REFRESHING..." else "REFRESH RANKING")
    }
}
