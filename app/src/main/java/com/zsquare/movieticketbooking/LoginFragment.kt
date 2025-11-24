package com.zsquare.movieticketbooking

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment

class LoginFragment : Fragment() {

    private lateinit var emailEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var loginBtn: Button
    private lateinit var signupLink: TextView
    private lateinit var forgotLink: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_login, container, false)

        emailEt = view.findViewById(R.id.et_email)
        passwordEt = view.findViewById(R.id.et_password)
        loginBtn = view.findViewById(R.id.btn_login)
        signupLink = view.findViewById(R.id.tv_signup)
        forgotLink = view.findViewById(R.id.tv_forgot)

        loginBtn.setOnClickListener {
            val email = emailEt.text.toString()
            val password = passwordEt.text.toString()

            val storedEmail = activity?.getSharedPreferences(MainActivity.PREFS_NAME, 0)
                ?.getString(MainActivity.KEY_EMAIL, null)
            val storedPassword = activity?.getSharedPreferences(MainActivity.PREFS_NAME, 0)
                ?.getString(MainActivity.KEY_PASSWORD, null)

            if (email == storedEmail && password == storedPassword) {
                (activity as MainActivity).saveLogin(email, password)
            } else {
                emailEt.error = "Invalid credentials"
                passwordEt.error = "Invalid credentials"
            }
        }

        signupLink.setOnClickListener {
            (activity as MainActivity).openFragment(SignUpFragment())
        }

        forgotLink.setOnClickListener {
            (activity as MainActivity).openFragment(ForgotPasswordFragment())
        }

        return view
    }
}
