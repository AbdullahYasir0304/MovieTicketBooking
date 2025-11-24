package com.zsquare.movieticketbooking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment

class OTPFragment : Fragment() {

    private lateinit var otpEt: EditText
    private lateinit var verifyBtn: Button

    // For demo purposes, OTP is always 1234
    private val demoOtp = "1234"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_o_t_p, container, false)

        otpEt = view.findViewById(R.id.et_otp)
        verifyBtn = view.findViewById(R.id.btn_verify)

        verifyBtn.setOnClickListener {
            val otp = otpEt.text.toString()
            if (otp == demoOtp) {
                Toast.makeText(requireContext(), "OTP Verified", Toast.LENGTH_SHORT).show()
                // Automatically log in after OTP verification
                val sharedPrefs = activity?.getSharedPreferences(MainActivity.PREFS_NAME, 0)
                val email = sharedPrefs?.getString(MainActivity.KEY_EMAIL, "") ?: ""
                val password = sharedPrefs?.getString(MainActivity.KEY_PASSWORD, "") ?: ""
                (activity as MainActivity).saveLogin(email, password)
            } else {
                otpEt.error = "Invalid OTP"
            }
        }

        return view
    }
}
