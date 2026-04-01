package edu.gvsu.cis.dyslexia

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun SelectedHistoryScreen(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel,
    index: Int,
    goToListHistoryScreen: () -> Unit,
    goToWordScreen: () -> Unit
) {
    val historyList = viewModel.gameHistory.collectAsState().value
    val record = historyList.getOrNull(index)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Button(onClick = goToListHistoryScreen) {
            Text("List")
        }


        Button(onClick = goToWordScreen) {
            Text("Word Screen")
        }

        // Showing the game stats
        if (record != null) {
            Text("Word: ${record.secretWord}")
            Text("Points: ${record.points}")
            Text("Moves: ${record.moves}")
            Text("Time: ${record.seconds} sec")
        }
    }
}