package com.gmt.playlistmaker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.Group
import androidx.core.view.isVisible
import com.bumptech.glide.Glide
import com.google.gson.Gson
import java.text.SimpleDateFormat
import java.util.Locale

class PlayerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        val backButton = findViewById<View>(R.id.player_back_button)
        backButton.setOnClickListener { finish() }

        val track = Gson().fromJson(intent.getStringExtra(EXTRA_TRACK), Track::class.java)
        if (track == null) {
            finish()
            return
        }
        showTrack(track)

    }

    private fun showTrack(track: Track) {
        findViewById<TextView>(R.id.player_track_name).text = track.trackName
        findViewById<TextView>(R.id.player_artist_name).text = track.artistName
        findViewById<TextView>(R.id.player_duration_value).text =
            SimpleDateFormat("mm:ss", Locale.getDefault()).format(track.trackTimeMillis)

        showInfo(R.id.player_album_group, R.id.player_album_value, track.collectionName)
        showInfo(R.id.player_year_group, R.id.player_year_value, track.releaseDate?.take(4))
        showInfo(R.id.player_genre_group, R.id.player_genre_value, track.primaryGenreName)
        showInfo(R.id.player_country_group, R.id.player_country_value, track.country)

        showCover(track)
    }

    private fun showInfo(groupId: Int, valueId: Int, value: String?) {
        findViewById<TextView>(valueId).text = value
        findViewById<Group>(groupId).isVisible = !value.isNullOrBlank()
    }

    private fun showCover(track: Track) {
        val placeholder = AppCompatResources.getDrawable(this, R.drawable.ic_player_cover_placeholder)

        Glide.with(this)
            .load(track.getCoverArtwork())
            .placeholder(placeholder)
            .error(placeholder)
            .centerCrop()
            .into(findViewById<ImageView>(R.id.player_cover))
    }

    companion object {
        private const val EXTRA_TRACK = "extra_track"

        fun newIntent(context: Context, track: Track): Intent =
            Intent(context, PlayerActivity::class.java)
                .putExtra(EXTRA_TRACK, Gson().toJson(track))
    }
}