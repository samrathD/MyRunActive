package com.example.samrath_dhillon_myruns2.Settings

import android.content.Intent
import android.os.Bundle
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.PreferenceManager
import com.example.samrath_dhillon_myruns2.R

class SettingsFragment : PreferenceFragmentCompat() {

    private val unitKey: String = "UNIT_DIALOG"
    private val commentKey: String = "COMMENT_DIALOG"

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        val manager: PreferenceManager = preferenceManager
        manager.sharedPreferencesName = "SETTINGS_PREFERENCE"

        // Load the preferences from XML
        setPreferencesFromResource(R.xml.preference, rootKey)

        // User Profile Preference
        val userProfilePref = findPreference<Preference>("userProfile")
        userProfilePref?.onPreferenceClickListener = Preference.OnPreferenceClickListener {
            // Navigate to user profile activity
            val intent = Intent(activity, UserProfile::class.java)
            startActivity(intent)
            true
        }

    }
}
