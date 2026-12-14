package com.gmt.playlistmaker

import android.content.SharedPreferences
import com.google.gson.Gson
import androidx.core.content.edit

class SearchHistory(private val sharedPreferences: SharedPreferences) {
    val gson = Gson()
    fun getHistory(): MutableList<Track> {
        val json = sharedPreferences.getString(TRACK_KEY, null) ?: return mutableListOf()
        return gson.fromJson(json, Array<Track>::class.java).toMutableList()
    }

    fun writeTrackToHistory(tracks: ArrayList<Track>) {
        val json = gson.toJson(tracks)
        sharedPreferences.edit {
            putString(TRACK_KEY, json)
        }
    }
    fun clearHistory(){
        sharedPreferences.edit{
            remove(TRACK_KEY)
        }
    }
    fun addTrackToHistory(track: Track){
        val history = getHistory()
        history.removeAll {it.trackId == track.trackId}
        history.add(0, track)

        if(history.size > MAX_HISTORY_SIZE){
            history.removeAt(history.lastIndex)
        }
        writeTrackToHistory(history as ArrayList<Track>)
    }
    companion object{
        const val TRACK_KEY = "track_key"
        const val MAX_HISTORY_SIZE = 10
    }
}