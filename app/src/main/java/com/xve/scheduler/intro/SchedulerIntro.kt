package com.xve.scheduler.intro

import android.os.Bundle
import androidx.fragment.app.Fragment
import com.xve.scheduler.R
import com.github.appintro.AppIntro2
import com.github.appintro.AppIntroFragment

class SchedulerIntro : AppIntro2() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showStatusBar(true)      // no surprise full-screen mode
        isWizardMode = false

        // Call addSlide passing your Fragments.
        // You can use AppIntroFragment to use a pre-built fragment
        addSlide(
            AppIntroFragment.newInstance(
            title = "Welcome!",
            description = "Plan your day, keep to it, and see where your time goes.",
             imageDrawable = R.drawable.clock_image,
             backgroundDrawable = R.drawable.intro_screen1
        ))
        addSlide(
            AppIntroFragment.newInstance(
                title = "Add Events",
                description = "Untracked events are just plans. Tracked ones get a checkbox, logged ones a progress %. Group them with tags.",
                imageDrawable = R.drawable.add_event,
                backgroundDrawable = R.drawable.intro_screen2
            ))
        addSlide(
            AppIntroFragment.newInstance(
                title = "Add Templates",
                description = "A template is a set of events, like your workday. Apply it to repeat on chosen days.",
                imageDrawable = R.drawable.template,
                backgroundDrawable = R.drawable.intro_screen1
            ))
        addSlide(
            AppIntroFragment.newInstance(
                title = "Active Templates",
                description = "See and remove applied templates any time from the Templates screen.",
                imageDrawable = R.drawable.active_templates,
                backgroundDrawable = R.drawable.intro_screen2
            ))
    }

    override fun onSkipPressed(currentFragment: Fragment?) {
        super.onSkipPressed(currentFragment)
        // Decide what to do when the user clicks on "Skip"
        finish()
    }

    override fun onDonePressed(currentFragment: Fragment?) {
        super.onDonePressed(currentFragment)
        // Decide what to do when the user clicks on "Done"
        finish()
    }
}