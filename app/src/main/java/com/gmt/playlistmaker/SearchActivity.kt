package com.gmt.playlistmaker

import android.os.Bundle
import android.util.Log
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
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory


class SearchActivity : AppCompatActivity() {
    private var searchText = ""
    private val tracks = ArrayList<Track>()

    private lateinit var etSearch: EditText
    private val trackBaseUrl = "https://itunes.apple.com"
    private val retrofit = Retrofit.Builder()
        .baseUrl(trackBaseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    private val adapter = TrackAdapter(tracks)
    private val trackService = retrofit.create(TrackApiService::class.java)
    private lateinit var recycler: RecyclerView
    private lateinit var placeholder: LinearLayout
    private lateinit var placeholderImage: ImageView
    private lateinit var placeholderMessage: TextView
    private lateinit var placeholderButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        val backButton = findViewById<ImageView>(R.id.back_button)
        backButton.setOnClickListener {
            finish()
        }

        etSearch = findViewById(R.id.et_search)
        val cleanSearch = findViewById<ImageView>(R.id.clean_search)

        etSearch.doOnTextChanged { text, _, _, _ ->
            searchText = text?.toString().orEmpty()
            cleanSearch.isVisible = !text.isNullOrEmpty()
        }

        cleanSearch.setOnClickListener {
            etSearch.setText("")
            tracks.clear()
            adapter.notifyDataSetChanged()
            placeholder.isVisible = false
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(etSearch.windowToken, 0)
        }

        etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                if (etSearch.text.isNotBlank()){
                    searchTrack()
                }
            }
            false
        }

        recycler = findViewById(R.id.track_recyclerView)
        recycler.layoutManager = LinearLayoutManager(this)

        recycler.adapter = adapter

        placeholder = findViewById(R.id.placeholder)
        placeholderImage = findViewById(R.id.placeholder_image)
        placeholderMessage = findViewById(R.id.placeholder_message)
        placeholderButton = findViewById(R.id.placeholder_button)

        placeholderButton.setOnClickListener { searchTrack() }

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
    companion object {
        const val SEARCH_TEXT_KEY = "search_text_key"
    }

    private fun searchTrack(){
        trackService.search(etSearch.text.toString()).enqueue(object : Callback<TracksResponse>{
            override fun onResponse(
                call: Call<TracksResponse?>,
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
                call: Call<TracksResponse?>,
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
                recycler.isVisible = true
                placeholder.isVisible = false
            }
            State.NOTHING_FOUND -> {
                recycler.isVisible = false
                placeholder.isVisible = true
                placeholderImage.setImageResource(R.drawable.ic_not_found)
                placeholderMessage.setText(R.string.nothing_found)
                placeholderButton.isVisible = false
            }
            State.NO_INTERNET -> {
                recycler.isVisible = false
                placeholder.isVisible = true
                placeholderImage.setImageResource(R.drawable.ic_no_internet)
                placeholderMessage.setText(R.string.something_went_wrong)
                placeholderButton.isVisible = true
            }
        }
    }
    private enum class State { CONTENT, NOTHING_FOUND, NO_INTERNET }
}

