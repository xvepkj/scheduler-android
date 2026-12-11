package com.xve.scheduler.ui.settings.main

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.xve.scheduler.BuildConfig
import com.xve.scheduler.MainActivity
import com.xve.scheduler.R
import com.xve.scheduler.intro.SchedulerIntro

class SettingsFragment : Fragment() {

  companion object {
    fun newInstance() = SettingsFragment()
  }

  private lateinit var notifState: TextView

  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    (activity as MainActivity?)?.supportActionBar?.title = "Settings"
    val root = inflater.inflate(R.layout.settings_fragment, container, false)
    notifState = root.findViewById(R.id.settings_notifications_state)
    root.findViewById<TextView>(R.id.settings_version).text = "Version ${BuildConfig.VERSION_NAME}"

    root.findViewById<View>(R.id.imageView3).setOnClickListener {
      findNavController().navigate(R.id.action_settingsFragment_to_blankFragment)
    }
    root.findViewById<View>(R.id.imageView4).setOnClickListener {
      startActivity(Intent(activity, SchedulerIntro::class.java))
    }
    root.findViewById<View>(R.id.settings_notifications).setOnClickListener {
      startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, requireContext().packageName))
    }
    return root
  }

  override fun onResume() {
    super.onResume()
    val on = NotificationManagerCompat.from(requireContext()).areNotificationsEnabled()
    notifState.text = if (on) "On · you get a notification when an event starts"
                      else "Off · tap to allow notifications"
  }
}
