package com.practicum.playlistmaker.presentation.ui.search

import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.domain.model.Track
import java.text.SimpleDateFormat
import java.util.Locale

class MusicAdapter(
    initial: List<Track>
) : RecyclerView.Adapter<MusicAdapter.MusicViewHolder>() {

    companion object {
        private val timeFormat = SimpleDateFormat("mm:ss", Locale.getDefault())
    }

    private val items = ArrayList<Track>(initial)
    private var onItemClickListener: ((Track) -> Unit)? = null
    fun setOnItemClickListener(listener: (Track) -> Unit) { onItemClickListener = listener }

    fun submit(newItems: List<Track>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MusicViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.music_card, parent, false)
        return MusicViewHolder(view)
    }

    override fun onBindViewHolder(holder: MusicViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class MusicViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val trackName = itemView.findViewById<TextView>(R.id.track_name)
        private val artistName = itemView.findViewById<TextView>(R.id.artist_name)
        private val trackTime = itemView.findViewById<TextView>(R.id.track_time)
        private val albumImg = itemView.findViewById<ImageView>(R.id.album_img)

        init {
            itemView.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClickListener?.invoke(items[position])
                }
            }
        }

        fun bind(model: Track) {
            trackName.text = model.trackName
            artistName.text = model.artistName
            trackTime.text = timeFormat.format(model.trackTimeMillis)
            Glide.with(itemView)
                .load(model.artworkUrl100)
                .placeholder(R.drawable.music_placeholder)
                .centerCrop()
                .transform(RoundedCorners(
                    TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP,
                        2f,
                        itemView.context.resources.displayMetrics
                    ).toInt()
                ))
                .into(albumImg)
        }
    }
}