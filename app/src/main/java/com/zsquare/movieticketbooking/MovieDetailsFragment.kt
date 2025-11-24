package com.zsquare.movieticketbooking

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide

class MovieDetailsFragment : Fragment() {

    companion object {
        private const val ARG_MOVIE = "arg_movie"

        fun newInstance(movie: Movie): MovieDetailsFragment {
            val fragment = MovieDetailsFragment()
            val args = Bundle()
            args.putParcelable(ARG_MOVIE, movie)
            fragment.arguments = args
            return fragment
        }
    }

    private var movie: Movie? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        movie = arguments?.getParcelable(ARG_MOVIE)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_movie_details, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val poster = view.findViewById<ImageView>(R.id.detailPoster)
        val title = view.findViewById<TextView>(R.id.detailTitle)
        val genre = view.findViewById<TextView>(R.id.detailGenre)
        val rating = view.findViewById<TextView>(R.id.detailRating)
        val content = view.findViewById<TextView>(R.id.detailContent)
        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val btnBookTickets = view.findViewById<Button>(R.id.btnBookTickets)

        val tabOverview = view.findViewById<TextView>(R.id.tabOverview)
        val tabCast = view.findViewById<TextView>(R.id.tabCast)
        val tabReviews = view.findViewById<TextView>(R.id.tabReviews)
        val tabTrailer = view.findViewById<TextView>(R.id.tabTrailer)

        movie?.let { m ->

            title.text = m.title
            genre.text = "Genre: ${m.genre}"
            rating.text = "Rating: ${m.rating}"

            Glide.with(requireContext())
                .load(m.posterUrl)
                .placeholder(R.drawable.placeholder)
                .into(poster)

            // DEFAULT → Overview
            content.text = m.description ?: "No overview available"
            selectTab(tabOverview, tabCast, tabReviews, tabTrailer)

            // OVERVIEW TAB
            tabOverview.setOnClickListener {
                content.text = m.description ?: "No overview available"
                selectTab(tabOverview, tabCast, tabReviews, tabTrailer)
            }

            // CAST TAB
            tabCast.setOnClickListener {
                val castText = if (!m.cast.isNullOrEmpty()) {
                    m.cast!!.joinToString("\n")
                } else {
                    "No cast available"
                }
                content.text = castText
                selectTab(tabCast, tabOverview, tabReviews, tabTrailer)
            }

            // REVIEWS TAB
            tabReviews.setOnClickListener {
                content.text = m.review ?: "No reviews available"
                selectTab(tabReviews, tabOverview, tabCast, tabTrailer)
            }

            // TRAILER TAB → Open YouTube
            tabTrailer.setOnClickListener {
                m.trailerUrl?.let { url ->
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    startActivity(intent)
                }
                selectTab(tabTrailer, tabOverview, tabCast, tabReviews)
            }

            // BOOK TICKETS
            btnBookTickets.setOnClickListener {
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, ChooseSeatFragment.newInstance(m))
                    .addToBackStack(null)
                    .commit()
            }
        }

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun selectTab(selected: TextView, vararg others: TextView) {
        selected.setTextColor(resources.getColor(R.color.white))
        for (tab in others) {
            tab.setTextColor(resources.getColor(R.color.gray))
        }
    }
}
