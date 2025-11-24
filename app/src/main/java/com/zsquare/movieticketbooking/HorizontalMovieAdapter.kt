
package com.zsquare.movieticketbooking
import android.view.ViewGroup
import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions

class HorizontalMovieAdapter(
    private val movies: List<Movie>,
    private val listener: (Movie) -> Unit
) : RecyclerView.Adapter<HorizontalMovieAdapter.MovieViewHolder>() {

    inner class MovieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val poster = itemView.findViewById<ImageView>(R.id.imgPoster)
        val title = itemView.findViewById<TextView>(R.id.txtTitle)
        val rating = itemView.findViewById<TextView>(R.id.txtRating)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.movie_item_horizontal, parent, false)
        return MovieViewHolder(v)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        val movie = movies[position]

        Glide.with(holder.itemView.context)
            .load(movie.posterUrl)
            .into(holder.poster)

        holder.title.text = movie.title
        holder.rating.text = "⭐ ${movie.rating}"

        holder.itemView.setOnClickListener {
            listener(movie)
        }
    }

    override fun getItemCount() = movies.size
}
