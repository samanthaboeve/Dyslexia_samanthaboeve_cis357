package edu.gvsu.cis.dyslexia

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: AppViewModel,
    goToWordScreen: () -> Unit
) {
    val range by viewModel.wordLengthRange.collectAsState()
    // Converting int range from view model into float for range slider
    var sliderPosition by remember { mutableStateOf(range.first.toFloat()..range.last.toFloat()) }

    Column(modifier = modifier.padding(16.dp)) {

        Text(
            text = "Select Word Length Range: ${sliderPosition.start.toInt()} - ${sliderPosition.endInclusive.toInt()}",
            modifier = Modifier.padding(bottom = 8.dp)
        )


        RangeSlider(
            value = sliderPosition,
            onValueChange = { sliderPosition = it },
            valueRange = 3f..15f,
            steps = 12,
            onValueChangeFinished = {

                viewModel.setWordLengthRange(sliderPosition.start.toInt()..sliderPosition.endInclusive.toInt())
            }
        )

        val controller = rememberColorPickerController()

        // Using a color picker for the background color
        HsvColorPicker(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp),
            controller = controller,
            initialColor = viewModel.letterBgColor.collectAsState().value,
            onColorChanged = { colorEnvelope ->
                viewModel.setLetterBgColor(
                    colorEnvelope.color.red,
                    colorEnvelope.color.green,
                    colorEnvelope.color.blue
                )
            }
        )


        Button(onClick = goToWordScreen, modifier = Modifier.padding(top = 16.dp)) {
            Text("Word Screen")
        }
    }
}