package com.zsquare.movieticketbooking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class HomeFragment : Fragment() {

    private lateinit var dbRef: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val rvPopular = view.findViewById<RecyclerView>(R.id.rvPopular)
        val rvTrending = view.findViewById<RecyclerView>(R.id.rvTrending)

        rvPopular.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rvTrending.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        dbRef = FirebaseDatabase.getInstance().getReference("movies")

        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val popularList = ArrayList<Movie>()
                val trendingList = ArrayList<Movie>()

                for (data in snapshot.children) {
                    val movie = data.getValue(Movie::class.java)
                    if (movie != null) {
                        when (movie.category?.lowercase()) {
                            "popular" -> popularList.add(movie)
                            "trending" -> trendingList.add(movie)
                        }
                    }
                }

                rvPopular.adapter = HorizontalMovieAdapter(popularList) { movie ->
                    (activity as? MainActivity)?.openFragment(MovieDetailsFragment.newInstance(movie))
                }

                rvTrending.adapter = HorizontalMovieAdapter(trendingList) { movie ->
                    (activity as? MainActivity)?.openFragment(MovieDetailsFragment.newInstance(movie))
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }
}
