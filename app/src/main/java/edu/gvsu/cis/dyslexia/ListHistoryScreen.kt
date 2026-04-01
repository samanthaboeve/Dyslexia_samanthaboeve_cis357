package edu.gvsu.cis.dyslexia


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


@Composable
fun ListHistoryScreen(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel,
    goToSelectedHistory: (Int) -> Unit,
    goToWordScreen: () -> Unit
) {
    val historyList = viewModel.gameHistory.collectAsState().value

    Column(modifier = modifier.padding(16.dp)) {


        Button(onClick = goToWordScreen) {
            Text("Word Screen")
        }


        Column(modifier = Modifier.padding(vertical = 16.dp)) {
            Text("Sort History By:", modifier = Modifier.padding(bottom = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { viewModel.sortByWord() }) { Text("Word") }
                Button(onClick = { viewModel.sortByPoints() }) { Text("Points") }
                Button(onClick = { viewModel.sortByMoves() }) { Text("Moves") }
                Button(onClick = { viewModel.sortByTime() }) { Text("Time") }
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(historyList) { index, record ->


                // Making the color light green for complete and light red for incomplete
                val gameColor = if (record.points > 0) Color.Green
                else Color.Red

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { goToSelectedHistory(index) }
                        .background(gameColor)
                        .padding(12.dp)
                ) {
                    Column {
                        Text("Word: ${record.secretWord}")

                    }
                }
            }
        }
    }
}