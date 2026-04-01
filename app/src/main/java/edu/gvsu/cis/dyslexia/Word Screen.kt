package edu.gvsu.cis.dyslexia

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.gvsu.cis.dyslexia.ui.theme.DyslexiaTheme
import kotlin.math.roundToInt

@Composable
fun WordScreen(modifier: Modifier = Modifier, viewModel: AppViewModel,
               goToSettings: ()-> Unit,
               goToHistory:()-> Unit ) {
    val letters by viewModel.letters.collectAsState()
    val removedLetter by viewModel.removedLetter.collectAsState()

    val selectedWord by viewModel.selectedWord.collectAsState()

    val moveCount by viewModel.moveCount.collectAsState()
    val score by viewModel.score.collectAsState()
    val totalTime by viewModel.totalTime.collectAsState()

    val solved by viewModel.solved.collectAsState()

    val screenWidth = LocalConfiguration.current.screenWidthDp
    val letterSize = remember(letters) {
        (0.8 * screenWidth / letters.size).roundToInt()
    }

    val bgColor by viewModel.letterBgColor.collectAsState()

    val definition by viewModel.definition.collectAsState()

    // UI variables and logic for drag control
    var textBoxSize by remember { mutableStateOf(IntSize.Zero) }
    var dragDistance by remember { mutableStateOf(Offset.Zero) }
    var dragBeginAt by remember { mutableStateOf(Offset.Zero) }
    var blankBoxIndex by remember { mutableStateOf<Int?>(null) }
    var pointerIndex by remember { mutableStateOf<Int?>(null) }

    // Convert x-offset to zero-based index of letter box in the Row of LetterBox
    fun offsetToTextBoxIndex(xOffset: Float): Int {
        val xPercentage = (xOffset / textBoxSize.width).coerceIn(0f, 1f)
        return (xPercentage * letters.size).toInt().coerceIn(0, letters.size - 1)
    }

    val dragNDrop = Modifier.pointerInput(Unit) {
        detectDragGestures(
            onDragStart = {
                dragBeginAt = it
                dragDistance = Offset.Zero
                blankBoxIndex = offsetToTextBoxIndex(it.x)
                blankBoxIndex?.let { idx -> viewModel.removeLetterAt(idx) }
            },
            onDragEnd = {
                blankBoxIndex = null
                pointerIndex = null
                dragBeginAt = Offset.Zero
                dragDistance = Offset.Zero
                viewModel.unremoveLetter()
            },
            onDrag = { change, dragAmount ->
                change.consume()
                dragDistance += dragAmount
                val currentOffsetX = dragBeginAt.x + dragDistance.x
                pointerIndex = offsetToTextBoxIndex(currentOffsetX)
                if (pointerIndex != null && blankBoxIndex != null && pointerIndex != blankBoxIndex) {
                    viewModel.swapLetters(pointerIndex!!, blankBoxIndex!!)
                    blankBoxIndex = pointerIndex
                }
            }
        )
    }



    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row {
            Button(onClick = { viewModel.selectNewWord() }) {
                Text("New Word")
            }
            Spacer(modifier = Modifier.width(16.dp))

            Button(onClick = goToSettings) {
                Text("Settings")
            }
            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = goToHistory) {
                Text("History")
            }
        }

        // Adding the number of moves and total score per word
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Number of Moves: $moveCount",
            fontSize = 20.sp,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Score: $score",
            fontSize = 20.sp,
            color = Color.Black
        )

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            // Adding a background image to the game
            Image(
                painter = painterResource(id = R.drawable.waterlilies),
                contentDescription = "Background Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop


            )
            // Extra letter for dragging effect
            removedLetter?.let { removed ->
                BigLetter(
                    letter = removed,
                    size = letterSize.dp,
                    bgColor = bgColor,
                    modifier = Modifier.offset{
                        val offCenter = dragBeginAt.x - textBoxSize.width / 2
                        if (blankBoxIndex == null)
                            IntOffset.Zero
                        else IntOffset(
                            x = (dragDistance.x + offCenter).roundToInt(),
                            y = dragDistance.y.roundToInt()
                        )
                    }
                )
            }

            Row(
                modifier = dragNDrop
                    .onGloballyPositioned { textBoxSize = it.size }
                    .background(Color.Gray)
            ) {
                letters.forEach { letter ->
                    BigLetter(letter = letter, size = letterSize.dp, bgColor = bgColor)
                }

            }

            if (solved) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Converting the time into seconds
                    val seconds = (totalTime / 1000.0).toString().take(4)

                    // Creating the Congratulatory message
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ){
                        Text(
                            text = "Congratulations!\nYou solved $selectedWord!\nMoves: $moveCount\nTime: $seconds seconds\nDefinition: $definition",
                            color = Color.Black,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                }
            }
        }
    }
}

@Composable
fun BigLetter(
    modifier: Modifier = Modifier,
    size: Dp,
    letter: AppViewModel.Letter?,
    bgColor: Color
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            // Using the color picker to change the background color
            .background(if (letter != null) bgColor else Color.White)
            .size(size)
            .border(1.dp, Color.Black, shape = RoundedCornerShape(4.dp))
    ) {
        if (letter != null) {
            // Main letter in the center
            Text(letter.character.toString(),
                fontSize = (0.6 * size.value).sp
            )
            // Numeric score in the top-right corner
            Text(
                letter.point.toString(),
                fontSize = (0.25 * size.value).sp,
                modifier = Modifier
                    .align(Alignment.BottomEnd).padding(2.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WordScreenPreview() {
    DyslexiaTheme {
        WordScreen(viewModel = viewModel(),
            goToHistory = {},
            goToSettings = {})
    }
}