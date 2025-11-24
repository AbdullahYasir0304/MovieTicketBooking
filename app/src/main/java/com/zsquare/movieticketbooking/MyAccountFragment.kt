package com.zsquare.movieticketbooking

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment

class MyAccountFragment : Fragment() {

  /*  companion object {
         const val PREFS_THEME = "ThemePrefs"
         const val KEY_IS_DARK = "is_dark_theme"
    }  */

    private lateinit var txtEmail: TextView
    private lateinit var txtPassword: TextView
   // private lateinit var btnToggleTheme: Button
   // private lateinit var btnMyTickets: Button
    private lateinit var btnLogout: Button
   // private lateinit var txtBookingInfo: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_my_account, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        txtEmail = view.findViewById(R.id.txtEmail)
        txtPassword = view.findViewById(R.id.txtPassword)
       // btnToggleTheme = view.findViewById(R.id.btnToggleTheme)
       // btnMyTickets = view.findViewById(R.id.btnMyTickets)
        btnLogout = view.findViewById(R.id.btnLogout)
        //txtBookingInfo = view.findViewById(R.id.txtBookingInfo)

        // Show saved email and password
        val sharedPrefs = requireActivity().getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
        val email = sharedPrefs.getString(MainActivity.KEY_EMAIL, "Not set")
        val password = sharedPrefs.getString(MainActivity.KEY_PASSWORD, "Not set")

        txtEmail.text = "Email: $email"
        txtPassword.text = "Password: $password"

        // Toggle theme
       // val themePrefs = requireActivity().getSharedPreferences(PREFS_THEME, Context.MODE_PRIVATE)
      //  var isDarkTheme = themePrefs.getBoolean(KEY_IS_DARK, false)
      //  setTheme(isDarkTheme)

        /*btnToggleTheme.setOnClickListener {
            isDarkTheme = !isDarkTheme
            themePrefs.edit().putBoolean(KEY_IS_DARK, isDarkTheme).apply()

            // Show toast
            Toast.makeText(requireContext(),
                if (isDarkTheme) "Dark Theme Enabled" else "Light Theme Enabled",
                Toast.LENGTH_SHORT).show()

            // Recreate the activity to apply theme
            requireActivity().recreate()
        }    */



        // Show booked ticket info
        /*btnMyTickets.setOnClickListener {
            val prefs = requireContext().getSharedPreferences("BookingMemory", 0)
            val movie = prefs.getString("movieName", "No movie booked")
            val date = prefs.getString("bookingDate", "-")
            val seat = prefs.getString("seatNumber", "-")

            txtBookingInfo.text = "Movie: $movie\nDay: $date\nSeat: $seat"

            if (movie == "No movie booked") {
                Toast.makeText(requireContext(), "No tickets found", Toast.LENGTH_SHORT).show()
            }
        }     */

        // Logout
        btnLogout.setOnClickListener {
            (activity as? MainActivity)?.logout()
            Toast.makeText(requireContext(), "Logged out successfully", Toast.LENGTH_SHORT).show()
        }
    }

  /*  private fun setTheme(isDark: Boolean) {
        AppCompatDelegate.setDefaultNightMode(
            if (isDark) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )   
    }  */
}
