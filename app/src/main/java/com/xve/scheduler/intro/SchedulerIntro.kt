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
            AppIntroFragment.createInstance(
                title = "Welcome!",
                description = "Plan your day, keep to it, and see where your time goes.",
                imageDrawable = R.drawable.clock_image,
                backgroundColorRes = R.color.m3_surfaceContainer,
                titleColorRes = R.color.m3_onSurface,
                descriptionColorRes = R.color.m3_onSurfaceVariant
            ))
        addSlide(
            AppIntroFragment.createInstance(
                title = "Add events",
                description = "Untracked events are just plans. Tracked ones get a checkbox, logged ones a progress %. Group them with tags.",
                imageDrawable = R.drawable.intro_events,
                backgroundColorRes = R.color.m3_surfaceContainer,
                titleColorRes = R.color.m3_onSurface,
                descriptionColorRes = R.color.m3_onSurfaceVariant
            ))
        addSlide(
            AppIntroFragment.createInstance(
                title = "Templates",
                description = "A template is a set of events, like your workday. Apply it to repeat on chosen days.",
                imageDrawable = R.drawable.intro_templates,
                backgroundColorRes = R.color.m3_surfaceContainer,
                titleColorRes = R.color.m3_onSurface,
                descriptionColorRes = R.color.m3_onSurfaceVariant
            ))
        addSlide(
            AppIntroFragment.createInstance(
                title = "Active templates",
                description = "See and remove applied templates any time from the Templates screen.",
                imageDrawable = R.drawable.intro_active,
                backgroundColorRes = R.color.m3_surfaceContainer,
                titleColorRes = R.color.m3_onSurface,
                descriptionColorRes = R.color.m3_onSurfaceVariant
            ))
        setIndicatorColor(
            selectedIndicatorColor = getColor(R.color.m3_primary),
            unselectedIndicatorColor = getColor(R.color.m3_outlineVariant))
        setNextArrowColor(getColor(R.color.m3_primary))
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