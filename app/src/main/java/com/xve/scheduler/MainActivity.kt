package com.xve.scheduler

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.navigation.NavigationView
import com.xve.scheduler.intro.SchedulerIntro
import com.xve.scheduler.util.Notifications
import io.paperdb.Paper

class MainActivity : AppCompatActivity() {

  private lateinit var appBarConfiguration: AppBarConfiguration
  private lateinit var drawerLayout: DrawerLayout
  private var introOpen = false

  // Android 13+: ask once for permission to show event reminders
  private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge() // draw behind system bars (Android 15+ does this anyway); insets handled below
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)
    val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
    setSupportActionBar(toolbar)
    drawerLayout = findViewById(R.id.drawer_layout)
    val navView: NavigationView = findViewById(R.id.nav_view)

    // Content must not hide under the gesture bar / 3-button bar
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.nav_host_fragment)) { v, insets ->
      val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
      v.updatePadding(left = bars.left, right = bars.right, bottom = bars.bottom)
      insets
    }

    val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
    val navController = navHostFragment.navController
    appBarConfiguration = AppBarConfiguration(
      setOf(R.id.settingsFragment, R.id.homeFragment, R.id.statisticsfragment, R.id.templateFragment, R.id.tagsFragment),
      drawerLayout
    )
    setupActionBarWithNavController(navController, appBarConfiguration)
    navView.setupWithNavController(navController)

    onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
      override fun handleOnBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
          drawerLayout.closeDrawer(GravityCompat.START)
        } else {
          isEnabled = false
          onBackPressedDispatcher.onBackPressed()
          isEnabled = true
        }
      }
    })

    Paper.init(applicationContext)
    if (!Paper.book().contains("initialized")) {
      introOpen = true // ask for notifications only after the intro is closed
      startActivity(Intent(applicationContext, SchedulerIntro::class.java))
    }
  }

  override fun onResume() {
    super.onResume()
    if (introOpen) { introOpen = false; return }
    // After the intro (first run) or on later launches: ask once for notification permission
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && Paper.book().contains("initialized")
      && !Paper.book().contains("notifAsked") && Notifications.needsPermission(this)) {
      Paper.book().write("notifAsked", true)
      notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  override fun onSupportNavigateUp(): Boolean {
    val navController = findNavController(R.id.nav_host_fragment)
    return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
  }
}
