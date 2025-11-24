package com.zsquare.movieticketbooking

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    companion object {
        const val PREFS_NAME = "MovieAppPrefs"
        const val KEY_EMAIL = "email"
        const val KEY_PASSWORD = "password"
        const val KEY_LOGGED_IN = "is_logged_in"
    }

    private lateinit var sharedPrefs: SharedPreferences
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {



        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sharedPrefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        bottomNav = findViewById(R.id.bottom_nav)

        // Initially hide bottom navigation
        bottomNav.visibility = View.GONE

        // Show login/signup flow if not logged in
        if (!isLoggedIn()) {
            openFragment(LoginFragment(), addToBackStack = false)
        } else {
            showHome()
        }

        // Bottom Navigation listener
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    openFragment(HomeFragment(), addToBackStack = false)
                    true
                }
                R.id.nav_search -> {
                    openFragment(SearchFragment(), addToBackStack = false)
                    true
                }
                R.id.nav_account -> {
                    openFragment(MyAccountFragment(), addToBackStack = false)
                    true
                }
                else -> false
            }
        }
    }

    // Check if user is logged in
    private fun isLoggedIn(): Boolean {
        return sharedPrefs.getBoolean(KEY_LOGGED_IN, false)
    }

    // Show HomeFragment and bottom navigation
    fun showHome() {
        bottomNav.visibility = View.VISIBLE
        openFragment(HomeFragment(), addToBackStack = false)
    }

    // Open any fragment
    fun openFragment(fragment: Fragment, addToBackStack: Boolean = true) {
        val transaction = supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
        if (addToBackStack) transaction.addToBackStack(null)
        transaction.commit()
    }

    // Save login credentials and show home
    fun saveLogin(email: String, password: String) {
        sharedPrefs.edit().apply {
            putString(KEY_EMAIL, email)
            putString(KEY_PASSWORD, password)
            putBoolean(KEY_LOGGED_IN, true) // mark user as logged in
            apply()
        }
        showHome()
    }

    // Logout user (does not erase credentials)
    fun logout() {
        sharedPrefs.edit().putBoolean(KEY_LOGGED_IN, false).apply()
        bottomNav.visibility = View.GONE
        openFragment(LoginFragment(), addToBackStack = false)
    }
}
