package com.gmt.playlistmaker

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gmt.playlistmaker.App.Companion.MAIN_SHARED
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


class SearchActivity : AppCompatActivity() {
    private lateinit var searchHistory: SearchHistory
    private var searchText = ""

    private val tracks = ArrayList<Track>()
    private val historyTracks = ArrayList<Track>()

    private lateinit var etSearch: EditText
    private val trackBaseUrl = "https://itunes.apple.com"
    private val retrofit = Retrofit.Builder()
        .baseUrl(trackBaseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val trackService = retrofit.create(TrackApiService::class.java)
    private lateinit var trackRecycler: RecyclerView
    private lateinit var historyRecycler: RecyclerView
    private lateinit var adapter: TrackAdapter
    private lateinit var historyAdapter: TrackAdapter
    private lateinit var historyLinearLayout: LinearLayout
    private lateinit var cleanSearch: ImageView
    private lateinit var placeholder: LinearLayout
    private lateinit var placeholderImage: ImageView
    private lateinit var placeholderMessage: TextView
    private lateinit var placeholderButton: Button
    private lateinit var backButton: ImageView
    private lateinit var historyButton: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        searchHistory = SearchHistory(getSharedPreferences(MAIN_SHARED, MODE_PRIVATE))
        trackRecycler = findViewById(R.id.track_recyclerView)
        historyRecycler = findViewById(R.id.history_recyclerView)
        historyLinearLayout = findViewById(R.id.history)
        placeholder = findViewById(R.id.placeholder)
        placeholderImage = findViewById(R.id.placeholder_image)
        placeholderMessage = findViewById(R.id.placeholder_message)
        placeholderButton = findViewById(R.id.placeholder_button)
        etSearch = findViewById(R.id.et_search)
        cleanSearch = findViewById(R.id.clean_search)
        backButton = findViewById(R.id.back_button)
        historyButton = findViewById(R.id.history_button)

        backButton.setOnClickListener {
            finish()
        }

        etSearch.doOnTextChanged { text, _, _, _ ->
            searchText = text?.toString().orEmpty()
            cleanSearch.isVisible = !text.isNullOrEmpty()
            if (searchText.isEmpty()){
                tracks.clear()
                adapter.notifyDataSetChanged()
                placeholder.isVisible = false
            }
        }

        cleanSearch.setOnClickListener {
            etSearch.setText("")
            hideKeyboard()
        }

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                if (etSearch.text.isNotBlank()){
                    searchTrack()
                }
            }
            false
        }
        historyTracks.addAll(searchHistory.getHistory())
        historyAdapter = TrackAdapter(historyTracks){ track ->
            openPlayer(track)
        }

        adapter = TrackAdapter(tracks) { track ->
            searchHistory.addTrackToHistory(track)
            historyTracks.clear()
            historyTracks.addAll(searchHistory.getHistory())
            historyAdapter.notifyDataSetChanged()
            openPlayer(track)
        }

        trackRecycler.layoutManager = LinearLayoutManager(this)
        trackRecycler.adapter = adapter


        historyRecycler.layoutManager = LinearLayoutManager(this)
        historyRecycler.adapter = historyAdapter

        historyButton.setOnClickListener {
            searchHistory.clearHistory()
            historyTracks.clear()
            historyAdapter.notifyDataSetChanged()
            historyLinearLayout.isVisible =false

        }

        placeholderButton.setOnClickListener { searchTrack() }

        etSearch.setOnFocusChangeListener{ _, _ ->
            updateHistoryVisibility()
        }

        etSearch.addTextChangedListener(object: TextWatcher {
            override fun afterTextChanged(p0: Editable?) {

            }

            override fun beforeTextChanged(
                p0: CharSequence?,
                p1: Int,
                p2: Int,
                p3: Int
            ) {

            }

            override fun onTextChanged(
                p0: CharSequence?,
                p1: Int,
                p2: Int,
                p3: Int
            ) {
               updateHistoryVisibility()
            }

        })

    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(SEARCH_TEXT_KEY, searchText)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        val value = savedInstanceState.getString(SEARCH_TEXT_KEY)
        etSearch.setText(value)
    }

    private fun openPlayer(track: Track) {
        startActivity(PlayerActivity.newIntent(this, track))
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(etSearch.windowToken, 0)
    }
    private fun searchTrack(){
        trackService.search(etSearch.text.toString()).enqueue(object : Callback<TracksResponse>{
            override fun onResponse(
                call: Call<TracksResponse>,
                response: Response<TracksResponse?>
            ) {
                tracks.clear()
                if (response.isSuccessful){
                    val result = response.body()?.results
                    if (result.isNullOrEmpty()){
                        showStat(State.NOTHING_FOUND)
                    } else {
                        tracks.addAll(result)
                        showStat(State.CONTENT)
                    }
                } else {
                    showStat(State.NO_INTERNET)
                }
                adapter.notifyDataSetChanged()

            }

            override fun onFailure(
                call: Call<TracksResponse>,
                t: Throwable
            ) {
                tracks.clear()
                adapter.notifyDataSetChanged()
                showStat(State.NO_INTERNET)
            }
        })
    }
    private fun showStat(state: State) {
        when(state){
            State.CONTENT -> {
                trackRecycler.isVisible = true
                placeholder.isVisible = false
            }
            State.NOTHING_FOUND -> {
                trackRecycler.isVisible = false
                placeholder.isVisible = true
                placeholderImage.setImageResource(R.drawable.ic_not_found)
                placeholderMessage.setText(R.string.nothing_found)
                placeholderButton.isVisible = false
            }
            State.NO_INTERNET -> {
                trackRecycler.isVisible = false
                placeholder.isVisible = true
                placeholderImage.setImageResource(R.drawable.ic_no_internet)
                placeholderMessage.setText(R.string.something_went_wrong)
                placeholderButton.isVisible = true
            }
        }
    }

    private fun updateHistoryVisibility() {
        val shouldShow = historyTracks.isNotEmpty() &&
                etSearch.hasFocus() &&
                etSearch.text.isEmpty()
        historyLinearLayout.visibility = if (shouldShow) View.VISIBLE else View.GONE
    }

    private enum class State { CONTENT, NOTHING_FOUND, NO_INTERNET }

    companion object {
        const val SEARCH_TEXT_KEY = "search_text_key"
    }
}

