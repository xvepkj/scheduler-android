package com.xve.scheduler.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.xve.scheduler.MainActivity
import com.xve.scheduler.R
import com.xve.scheduler.core.Date
import com.xve.scheduler.core.EventType
import com.xve.scheduler.core.ScheduledEvent
import com.xve.scheduler.ui.logger.LoggerViewModel
import com.xve.scheduler.ui.tags.TagsViewModel
import com.xve.scheduler.util.Notifications

class HomeFragment : Fragment() {

  companion object {
    fun newInstance() = HomeFragment()
    var fromhome: Boolean = false
    var customToFuture: Boolean = false
    var selecteddate: Date = Date.current()
  }

  private lateinit var viewModel: HomeViewModel
  private lateinit var tagsViewModel: TagsViewModel
  private lateinit var loggerViewModel: LoggerViewModel

  private lateinit var linearLayout: LinearLayout
  private lateinit var emptyView: View
  private lateinit var dayTitle: TextView
  private lateinit var daySubtitle: TextView

  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    val root = inflater.inflate(R.layout.home_fragment, container, false)
    linearLayout = root.findViewById(R.id.homeLinearLayout)
    emptyView = root.findViewById(R.id.home_empty)
    dayTitle = root.findViewById(R.id.day_title)
    daySubtitle = root.findViewById(R.id.day_subtitle)

    viewModel = ViewModelProvider(requireActivity())[HomeViewModel::class.java]
    loggerViewModel = ViewModelProvider(requireActivity())[LoggerViewModel::class.java]
    tagsViewModel = ViewModelProvider(requireActivity())[TagsViewModel::class.java]

    viewModel.schedule.observe(viewLifecycleOwner) { schedule -> loadScheduleToUI(schedule) }

    if (customToFuture) {
      customToFuture = false
    } else {
      selecteddate = Date.current()
    }
    loadSchedule(selecteddate)

    // Day switcher
    root.findViewById<Button>(R.id.prev_day).setOnClickListener { loadSchedule(selecteddate.plusDays(-1)) }
    root.findViewById<Button>(R.id.next_day).setOnClickListener { loadSchedule(selecteddate.plusDays(1)) }
    root.findViewById<View>(R.id.day_label_box).setOnClickListener { openDatePicker() }

    root.findViewById<ExtendedFloatingActionButton>(R.id.addcustomevent).setOnClickListener {
      fromhome = true
      if (selecteddate != Date.current()) customToFuture = true
      findNavController().navigate(R.id.action_homeFragment_to_eventAddFragment)
    }
    Notifications.createChannel(requireContext())
    return root
  }

  override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
    super.onViewCreated(view, savedInstanceState)
    // Toolbar calendar button (MenuProvider replaces the deprecated setHasOptionsMenu)
    requireActivity().addMenuProvider(object : MenuProvider {
      override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) = menuInflater.inflate(R.menu.home_menu, menu)
      override fun onMenuItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.calendar) { openDatePicker(); return true }
        return false
      }
    }, viewLifecycleOwner, Lifecycle.State.RESUMED)
  }

  private fun openDatePicker() {
    val picker = MaterialDatePicker.Builder.datePicker()
      .setTitleText("Go to date")
      .setSelection(selecteddate.toUtcMillis())
      .build()
    picker.addOnPositiveButtonClickListener { ms -> loadSchedule(Date.fromUtcMillis(ms)) }
    picker.show(childFragmentManager, "date")
  }

  fun loadSchedule(d: Date) {
    selecteddate = d
    (activity as MainActivity?)?.supportActionBar?.title = getString(R.string.app_name)
    dayTitle.text = d.relativeLabel()
    daySubtitle.text = d.longLabel()
    viewModel.loadSchedule(d)
  }

  private fun loadScheduleToUI(schedule: List<ScheduledEvent>) {
    linearLayout.removeAllViews()
    emptyView.visibility = if (schedule.isEmpty()) View.VISIBLE else View.GONE
    val isToday = selecteddate == Date.current()
    for (i in schedule.indices) {
      val event = schedule[i]
      val view: View = layoutInflater.inflate(R.layout.event_home, linearLayout, false)
      val eventName = view.findViewById<TextView>(R.id.eventdetails)
      val startTime = view.findViewById<TextView>(R.id.starttime)
      val endTime = view.findViewById<TextView>(R.id.endtime)
      val deleteButton = view.findViewById<Button>(R.id.removeevent)
      val trackedCheck = view.findViewById<MaterialCheckBox>(R.id.tracked_checkbox)
      val logProgress = view.findViewById<TextView>(R.id.log_progress_text)
      val tagStripe = view.findViewById<View>(R.id.event_tag_color)
      val tagName = view.findViewById<TextView>(R.id.event_tag_name)

      // Tag colour + name (tracked/logged events only, as before)
      if (event.eventType != EventType.UNTRACKED) {
        var tag = tagsViewModel.get(event.tagId)
        if (!tag.isActive) tag = tagsViewModel.get(0)
        tagStripe.setBackgroundColor(tag.color)
        tagName.text = "· ${tag.name}"
        tagName.visibility = View.VISIBLE
      }

      eventName.text = event.name
      startTime.text = event.startTime.toString()
      endTime.text = event.endTime.toString()

      // Template events on other days can't be removed one by one (same rule as before)
      if (!isToday && event.index == -1) deleteButton.visibility = View.GONE

      when (event.eventType) {
        EventType.TRACKED -> {
          trackedCheck.visibility = View.VISIBLE
          trackedCheck.isEnabled = isToday
        }
        EventType.LOGGED -> {
          logProgress.visibility = View.VISIBLE
          logProgress.isEnabled = isToday
          logProgress.text = "${kotlin.math.round(event.log_progress * 100.0).toInt()}%"
        }
        else -> {}
      }
      trackedCheck.isChecked = event.completed == 1
      trackedCheck.setOnClickListener {
        viewModel.updateEvent(i, if (trackedCheck.isChecked) 1 else 0)
        loadSchedule(Date.current())
      }
      logProgress.setOnClickListener {
        viewModel.logged_event_index = i
        findNavController().navigate(R.id.action_homeFragment_to_loggerFragment)
      }
      deleteButton.setOnClickListener {
        if (isToday) viewModel.removeEvent(i, selecteddate)
        else viewModel.removeEvent(event.index, selecteddate)
        loadSchedule(selecteddate) // stay on the same day (it used to jump back to today)
      }
      linearLayout.addView(view)
    }
  }
}
