package com.zsquare.movieticketbooking

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import android.widget.GridLayout
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ChooseSeatFragment : Fragment() {

    companion object {
        private const val ARG_MOVIE = "arg_movie"

        fun newInstance(movie: Movie): ChooseSeatFragment {
            val fragment = ChooseSeatFragment()
            val args = Bundle()
            args.putParcelable(ARG_MOVIE, movie)
            fragment.arguments = args
            return fragment
        }
    }

    private var selectedSeats = mutableSetOf<String>()
    private var selectedDate: String? = null
    private var movie: Movie? = null

    // NEW fixed structure: movie → date → seats
    private val bookings: MutableMap<String, MutableMap<String, MutableSet<String>>> =
        mutableMapOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        movie = arguments?.getParcelable(ARG_MOVIE)

        loadBookings()
        movie?.let { cacheMovie(it) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_choose_seat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val movieTitle = movie?.title ?: "Unknown"

        val txtMovieName = view.findViewById<TextView>(R.id.txtMovieName)
        val spinnerDates = view.findViewById<Spinner>(R.id.spinnerDates)
        val gridSeats = view.findViewById<GridLayout>(R.id.gridSeats)
        val confirmBtn = view.findViewById<Button>(R.id.btnConfirmSeat)

        txtMovieName.text = "Booking for: $movieTitle"

        val weekdays = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday")
        spinnerDates.adapter =
            ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, weekdays)

        spinnerDates.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                selectedDate = weekdays[pos]
                selectedSeats.clear()
                populateSeats(gridSeats)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        confirmBtn.setOnClickListener {
            if (selectedSeats.isEmpty() || selectedDate == null) {
                Toast.makeText(requireContext(), "Please select date and seats", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val seatList = selectedSeats.joinToString(", ")
            val totalPrice = selectedSeats.size * 5

            saveBookings()

            // Navigate to MovieSlipFragment
            val fragment = MovieSlipFragment.newInstance(
                movieName = movie?.title ?: "Unknown Movie",
                seats = seatList,
                price = totalPrice
            )

            (activity as MainActivity).openFragment(fragment)
        }

    }

    private fun populateSeats(grid: GridLayout) {
        grid.removeAllViews()
        val rows = listOf("A", "B", "C", "D", "E")
        val cols = 4
        grid.columnCount = cols

        val movieName = movie?.title ?: return

        // Get bookings for ONE movie and ONE date
        val movieBookings = bookings[movieName] ?: mutableMapOf()
        val bookedSeats = movieBookings[selectedDate] ?: mutableSetOf()

        for (r in rows) {
            for (c in 1..cols) {
                val seat = "$r$c"
                val btn = Button(requireContext())
                btn.text = seat

                when {
                    bookedSeats.contains(seat) ->
                        btn.setBackgroundColor(ContextCompat.getColor(requireContext(), android.R.color.holo_red_dark))
                    selectedSeats.contains(seat) ->
                        btn.setBackgroundColor(ContextCompat.getColor(requireContext(), android.R.color.holo_blue_light))
                    else ->
                        btn.setBackgroundColor(ContextCompat.getColor(requireContext(), android.R.color.darker_gray))
                }

                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = GridLayout.LayoutParams.WRAP_CONTENT
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 8, 8, 8)
                }
                btn.layoutParams = params

                btn.setOnClickListener {
                    if (bookedSeats.contains(seat)) return@setOnClickListener
                    if (selectedSeats.contains(seat)) selectedSeats.remove(seat)
                    else selectedSeats.add(seat)
                    populateSeats(grid)
                }

                grid.addView(btn)
            }
        }
    }

    private fun saveBookings() {
        val movieName = movie?.title ?: return
        val date = selectedDate ?: return

        val movieBooking = bookings.getOrPut(movieName) { mutableMapOf() }
        val seatSet = movieBooking.getOrPut(date) { mutableSetOf() }

        seatSet.addAll(selectedSeats)

        movieBooking[date] = seatSet
        bookings[movieName] = movieBooking

        val prefs = requireContext().getSharedPreferences("BookingMemory", Context.MODE_PRIVATE)
        prefs.edit().putString("booking_map", Gson().toJson(bookings)).apply()
    }

    private fun loadBookings() {
        val prefs = requireContext().getSharedPreferences("BookingMemory", Context.MODE_PRIVATE)
        val json = prefs.getString("booking_map", null) ?: return

        val type = object : TypeToken<
                MutableMap<String, MutableMap<String, MutableSet<String>>>>() {}.type
        val map: MutableMap<String, MutableMap<String, MutableSet<String>>> =
            Gson().fromJson(json, type)

        bookings.putAll(map)
    }

    private fun cacheMovie(movie: Movie) {
        val prefs = requireContext().getSharedPreferences("MovieCachePrefs", Context.MODE_PRIVATE)
        val gson = Gson()
        val type = object : TypeToken<MutableList<Movie>>() {}.type
        val list: MutableList<Movie> =
            gson.fromJson(prefs.getString("cached_movies", "[]"), type)

        if (!list.any { it.title == movie.title }) list.add(movie)
        if (list.size > 10) list.subList(10, list.size).clear()

        prefs.edit().putString("cached_movies", gson.toJson(list)).apply()
    }
}
