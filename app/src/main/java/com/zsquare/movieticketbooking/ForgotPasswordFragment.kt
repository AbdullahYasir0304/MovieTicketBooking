package com.zsquare.movieticketbooking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment

class ForgotPasswordFragment : Fragment() {

    private lateinit var emailEt: EditText
    private lateinit var resetBtn: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_forgot_password, container, false)

        emailEt = view.findViewById(R.id.et_email)
        resetBtn = view.findViewById(R.id.btn_reset)

        resetBtn.setOnClickListener {
            val email = emailEt.text.toString()
            val sharedPrefs = activity?.getSharedPreferences(MainActivity.PREFS_NAME, 0)
            val storedEmail = sharedPrefs?.getString(MainActivity.KEY_EMAIL, null)

            if (email == storedEmail) {
                Toast.makeText(requireContext(), "OTP sent! Verify now.", Toast.LENGTH_SHORT).show()
                (activity as MainActivity).openFragment(OTPFragment())
            } else {
                emailEt.error = "Email not found"
            }
        }

        return view
    }
}
