import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.view.drawToBitmap
import androidx.fragment.app.Fragment
import com.zsquare.movieticketbooking.HomeFragment
import com.zsquare.movieticketbooking.MainActivity
import com.zsquare.movieticketbooking.R
import java.text.SimpleDateFormat
import java.util.*

class MovieSlipFragment : Fragment() {

    companion object {
        private const val ARG_MOVIE = "movie"
        private const val ARG_SEATS = "seats"
        private const val ARG_PRICE = "price"

        fun newInstance(movieName: String, seats: String, price: Int): MovieSlipFragment {
            val fragment = MovieSlipFragment()
            val bundle = Bundle()
            bundle.putString(ARG_MOVIE, movieName)
            bundle.putString(ARG_SEATS, seats)
            bundle.putInt(ARG_PRICE, price)
            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_movie_slip, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val movie = arguments?.getString(ARG_MOVIE)
        val seats = arguments?.getString(ARG_SEATS)
        val price = arguments?.getInt(ARG_PRICE)

        val txtMovie = view.findViewById<TextView>(R.id.txtMovieSlipName)
        val txtSeats = view.findViewById<TextView>(R.id.txtSlipSeats)
        val txtPrice = view.findViewById<TextView>(R.id.txtSlipPrice)
        val txtTicketNumber = view.findViewById<TextView>(R.id.txtTicketNumber)
        val btnDone = view.findViewById<Button>(R.id.btnSlipDone)
        val btnScreenshot = view.findViewById<Button>(R.id.btnTakeScreenshot)

        txtMovie.text = "Movie: $movie"
        txtSeats.text = "Seats: $seats"
        txtPrice.text = "Total: $${price}"

        // Unique ticket number
        val ticketNumber = "TICKET-${System.currentTimeMillis()}"
        txtTicketNumber.text = "Ticket No: $ticketNumber"

        btnDone.setOnClickListener {
            (activity as MainActivity).openFragment(HomeFragment())
        }

        btnScreenshot.setOnClickListener {
            saveScreenshotToGallery(view, ticketNumber)
        }
    }

    private fun saveScreenshotToGallery(view: View, ticketNumber: String) {
        try {
            val bitmap: Bitmap = view.drawToBitmap()
            val filename = "MovieTicket_${ticketNumber}_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.png"

            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MovieTickets")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }

            val resolver = requireContext().contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

            uri?.let {
                resolver.openOutputStream(it).use { out ->
                    if (out != null) {
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                }
            }

            android.widget.Toast.makeText(requireContext(), "Screenshot saved to Gallery!", android.widget.Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(requireContext(), "Failed to save screenshot", android.widget.Toast.LENGTH_SHORT).show()
        }
    }
}
