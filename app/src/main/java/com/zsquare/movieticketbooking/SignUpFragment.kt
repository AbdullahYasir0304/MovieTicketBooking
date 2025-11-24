package com.zsquare.movieticketbooking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment

class SignUpFragment : Fragment() {

    private lateinit var emailEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var signupBtn: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_sign_up, container, false)

        emailEt = view.findViewById(R.id.et_email)
        passwordEt = view.findViewById(R.id.et_password)
        signupBtn = view.findViewById(R.id.btn_signup)

        signupBtn.setOnClickListener {
            val email = emailEt.text.toString()
            val password = passwordEt.text.toString()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                val sharedPrefs = activity?.getSharedPreferences(MainActivity.PREFS_NAME, 0)
                sharedPrefs?.edit()?.apply {
                    putString(MainActivity.KEY_EMAIL, email)
                    putString(MainActivity.KEY_PASSWORD, password)
                    apply()
                }

                // Go to OTP verification
                (activity as MainActivity).openFragment(LoginFragment())
            } else {
                emailEt.error = "Enter email"
                passwordEt.error = "Enter password"
            }
        }

        return view
    }
}
