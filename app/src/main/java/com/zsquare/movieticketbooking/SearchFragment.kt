package com.zsquare.movieticketbooking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.database.*

class SearchFragment : Fragment() {

    private lateinit var dbRef: DatabaseReference
    private val movieList = ArrayList<Movie>()

    companion object {
        fun newInstance() = SearchFragment()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val autoCompleteMovie = view.findViewById<AutoCompleteTextView>(R.id.autoCompleteMovie)
        val btnSearch = view.findViewById<Button>(R.id.btnSearchMovie)

        // Load movies from Firebase
        dbRef = FirebaseDatabase.getInstance().getReference("movies")
        dbRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                movieList.clear()
                val names = ArrayList<String>()
                for (data in snapshot.children) {
                    val movie = data.getValue(Movie::class.java)
                    if (movie != null) {
                        movieList.add(movie)
                        names.add(movie.title ?: "")
                    }
                }

                // Set adapter for suggestions
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, names)
                autoCompleteMovie.setAdapter(adapter)
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        // Search Button
        btnSearch.setOnClickListener {
            val query = autoCompleteMovie.text.toString().trim()
            if (query.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter movie name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val movie = movieList.find { it.title.equals(query, ignoreCase = true) }
            if (movie != null) {
                val fragment = MovieDetailsFragment.newInstance(movie)
                (activity as MainActivity).openFragment(fragment)
            } else {
                Toast.makeText(requireContext(), "Movie not found", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
