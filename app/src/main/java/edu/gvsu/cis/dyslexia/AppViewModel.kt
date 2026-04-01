package edu.gvsu.cis.dyslexia

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class AppViewModel : ViewModel() {

    // Creating the HTTP client
    private val userClient = HttpClient() {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true }) // Ignore unknown JSON fields
        }
        install(Logging) {
            level = LogLevel.ALL // Log all requests/responses for debugging
        }
    }

    // Definition of the current word
    private val _definition = MutableStateFlow("")
    val definition = _definition.asStateFlow()

    // Words to use if API can not get a word
    private val backupWordStock = listOf(
        "piano", "violin", "viola", "cello", "bass", "guitar", "ukulele",
        "mandolin", "banjo", "harp", "flute", "piccolo", "oboe", "clarinet", "bassoon",
        "saxophone", "trumpet", "trombone", "tuba", "horn", "accordion", "harmonica",
        "organ", "xylophone", "marimba", "vibraphone", "timpani", "snare", "cymbals", "bongos"
    )


    private val _selectedWord = MutableStateFlow<String>("")
    val selectedWord = _selectedWord.asStateFlow()


    private val _letters = MutableStateFlow(listOf<Letter?>())
    val letters = _letters.asStateFlow()


    private val _removedLetter = MutableStateFlow<Letter?>(null)
    val removedLetter = _removedLetter.asStateFlow()

    private var remLetOriginalPos: Int? = null // Original position of removed letter

    // Variables to track the number of moves
    private val _wordMoveCount = MutableStateFlow(0)
    val moveCount = _wordMoveCount.asStateFlow()

    // Variables to track the score of the game
    private val _score = MutableStateFlow(0)
    val score = _score.asStateFlow()

    // Variables to track the time
    private var _startTimeMillis: Long = 0L
    private val _totalTime = MutableStateFlow(0L)
    val totalTime = _totalTime.asStateFlow()

    // Variable to use in the wordSolved function
    private val _solved = MutableStateFlow(false)
    val solved = _solved.asStateFlow()


    val letterScore = mapOf(
        'A' to 1, 'B' to 3, 'C' to 2, 'D' to 4, 'E' to 1, 'F' to 3, 'G' to 1,
        'H' to 2, 'I' to 1, 'J' to 3, 'K' to 1, 'L' to 4, 'M' to 1, 'N' to 3,
        'O' to 1, 'P' to 4, 'Q' to 2, 'R' to 3, 'S' to 1, 'T' to 4, 'U' to 1,
        'V' to 3, 'W' to 1, 'X' to 4, 'Y' to 3, 'Z' to 2
    )


    data class Letter(val character: Char = '#', val point: Int = 1)


    data class WordRecord(
        val secretWord: String,
        val points: Int = 0,
        val moves: Int = 0,
        val seconds: Long = 0L
    )


    private val _gameHistory = MutableStateFlow(listOf<WordRecord>())
    val gameHistory = _gameHistory.asStateFlow()


    private val _wordLengthRange = MutableStateFlow(3..15)
    val wordLengthRange = _wordLengthRange.asStateFlow()

    // Setting the default background color to light pink
    private val _letterBgColor = MutableStateFlow(Color(0xFFFFC0CB))
    val letterBgColor = _letterBgColor.asStateFlow()

    init {
        selectNewWord()
    }


    fun setWordLengthRange(range: IntRange) {
        _wordLengthRange.value = range
    }

    fun setLetterBgColor(r: Float, g: Float, b: Float) {
        _letterBgColor.value = Color(r, g, b)
    }

    // Selecting a word from the API to use in game
    fun selectNewWord() {
        viewModelScope.launch(Dispatchers.IO) {

            // Making API request
            val quotes: List<Quote> =
                userClient.get("https://zenquotes.io/api/quotes").body()

            // Choosing a random quote
            val randomQuote = quotes.randomOrNull()?.q

            // Cleaning up word to use in game
            val words = randomQuote
                ?.split(" ", "\n", ".", ",", "!", "?")
                ?.filter { it.isNotBlank() }

            // Pick random word or use from backup words if API can not get a word
            val newWord = words?.randomOrNull() ?: backupWordStock.random()

            // Making the letters uppercase
            val gameWord = newWord.uppercase()


            _selectedWord.value = gameWord


            _letters.value = gameWord.map { char ->
                Letter(char, letterScore[char] ?: 1)
            }.shuffled()

            _removedLetter.value = null
            _wordMoveCount.value = 0
            _startTimeMillis = System.currentTimeMillis()
            _solved.value = false

            // Record incomplete word in history
            if (!_solved.value && gameWord.isNotEmpty()) {
                val elapsedTime = (System.currentTimeMillis() - _startTimeMillis) / 1000
                _gameHistory.update {
                    it + WordRecord(gameWord, 0, _wordMoveCount.value, elapsedTime)
                }
            }
        }
    }

    // Getting definition from dictionary API
    fun fetchDefinition(word: String) {
        viewModelScope.launch(Dispatchers.IO) {

            // Make API request to dictionary API
            val response =
                userClient.get("https://api.dictionaryapi.dev/api/v2/entries/en/$word")

            // Convert response into data class
            val result: List<DictionaryResponse> = response.body()

            // Extracting definition from response
            val def =
                result.firstOrNull()
                    ?.meanings?.firstOrNull()
                    ?.definitions?.firstOrNull()
                    ?.definition
                    ?: "No definition found."

            // Update UI to use in congratulations message
            _definition.value = def
        }
    }

    fun removeLetterAt(pos: Int) {
        if (pos < 0 || pos >= letters.value.size) return
        val currentList = _letters.value.toMutableList()
        val letter = currentList[pos] ?: return
        _removedLetter.value = letter
        remLetOriginalPos = pos
        currentList[pos] = null
        _letters.value = currentList
    }

    fun unremoveLetter() {
        val letter = _removedLetter.value ?: return
        val originalPos = remLetOriginalPos ?: return
        val currentList = _letters.value.toMutableList()
        val nullIndex = currentList.indexOf(null)
        if (nullIndex == -1) return
        if (nullIndex != originalPos) _wordMoveCount.value += 1
        currentList[nullIndex] = letter
        _letters.value = currentList
        _removedLetter.value = null

        // Check if the word is solved
        if (wordSolved()) {
            val solvedTime = System.currentTimeMillis() - _startTimeMillis
            _totalTime.value = solvedTime
            val wordScore = _letters.value.filterNotNull().sumOf { it.point }
            _score.value += wordScore
            _solved.value = true

            val solvedWord = _selectedWord.value

            // Fetch definition when solved
            fetchDefinition(solvedWord.lowercase())


            _gameHistory.update {
                it + WordRecord(_selectedWord.value, wordScore, _wordMoveCount.value, solvedTime / 1000)
            }
        }
    }


    fun swapLetters(aPos: Int, bPos: Int) {
        if (aPos >= _letters.value.size || bPos >= _letters.value.size) return
        if (aPos == bPos) return
        val mutCopy = _letters.value.toMutableList()
        val temp = mutCopy[aPos]
        mutCopy[aPos] = mutCopy[bPos]
        mutCopy[bPos] = temp
        _letters.update { mutCopy }
    }

    // Check if the word has been solved
    fun wordSolved(): Boolean {
        return _letters.value.map { it?.character ?: "" }.joinToString("") == _selectedWord.value
    }


    fun sortByWord() {
        _gameHistory.update { it.sortedBy { it.secretWord }
        }
    }
    fun sortByPoints() {
        _gameHistory.update { it.sortedBy { it.points }
        }
    }
    fun sortByMoves() {
        _gameHistory.update { it.sortedByDescending { it.moves }
        }
    }
    fun sortByTime() { _gameHistory.update { it.sortedByDescending { it.seconds }
    }
    }
}