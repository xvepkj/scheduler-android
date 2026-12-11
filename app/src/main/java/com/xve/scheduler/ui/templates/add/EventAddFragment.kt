package com.xve.scheduler.ui.templates.add

import android.os.Bundle
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.xve.scheduler.MainActivity
import com.xve.scheduler.R
import com.xve.scheduler.core.EventType
import com.xve.scheduler.core.ScheduledEvent
import com.xve.scheduler.core.Time
import com.xve.scheduler.ui.home.HomeFragment
import com.xve.scheduler.ui.home.HomeViewModel
import com.xve.scheduler.ui.tags.TagsViewModel

class EventAddFragment : Fragment() {

  companion object {
    fun newInstance() = EventAddFragment()
  }

  private lateinit var viewModel: EventAddViewModel
  private lateinit var templateAddViewModel: TemplateAddViewModel
  private lateinit var homeViewModel: HomeViewModel
  private lateinit var tagsViewModel: TagsViewModel

  private lateinit var startTimeButton: Button
  private lateinit var endTimeButton: Button
  private lateinit var nameLayout: TextInputLayout
  private lateinit var nameEditText: TextInputEditText

  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    (activity as MainActivity?)?.supportActionBar?.title = "Add event"
    val root = inflater.inflate(R.layout.event_add_fragment, container, false)
    startTimeButton = root.findViewById(R.id.eventAddStartTime)
    endTimeButton = root.findViewById(R.id.eventAddEndTime)
    nameLayout = root.findViewById(R.id.eventAddNameLayout)
    nameEditText = root.findViewById(R.id.eventAddNameTextField)
    val addButton: Button = root.findViewById(R.id.eventAddAddButton)
    val untracked: RadioButton = root.findViewById(R.id.untracked)
    val tracked: RadioButton = root.findViewById(R.id.tracked)
    val logged: RadioButton = root.findViewById(R.id.logged)
    val spinner: Spinner = root.findViewById(R.id.select_Tag)
    val spinnerLabel: TextView = root.findViewById(R.id.select_Tag_label)

    viewModel = ViewModelProvider(this)[EventAddViewModel::class.java]
    templateAddViewModel = ViewModelProvider(requireActivity())[TemplateAddViewModel::class.java]
    homeViewModel = ViewModelProvider(requireActivity())[HomeViewModel::class.java]
    tagsViewModel = ViewModelProvider(requireActivity())[TagsViewModel::class.java]

    // Sensible default: the next full hour, one hour long (was 00:00 – 00:00)
    if (savedInstanceState == null) {
      val start = (Time.now().h + 1).coerceAtMost(23)
      setStartTime(Time(start, 0))
      setEndTime(if (start < 23) Time(start + 1, 0) else Time(23, 59))
    } else {
      setStartTime(viewModel.startTime); setEndTime(viewModel.endTime)
    }

    // Tag picker only matters for tracked/logged events
    fun showTag(show: Boolean) {
      spinner.visibility = if (show) VISIBLE else GONE
      spinnerLabel.visibility = spinner.visibility
    }
    untracked.setOnClickListener { showTag(false) }
    tracked.setOnClickListener { showTag(true) }
    logged.setOnClickListener { showTag(true) }

    val tagNames = mutableListOf<String>()
    val tagIds = mutableListOf<Int>()
    tagsViewModel.tags.forEachIndexed { index, tag ->
      if (tag.isActive) { tagNames.add(tag.name); tagIds.add(index) }
    }
    val adapter = ArrayAdapter(requireContext(), R.layout.spinner_main, tagNames)
    adapter.setDropDownViewResource(R.layout.spinner_item)
    spinner.adapter = adapter

    startTimeButton.setOnClickListener { pickTime("Start time", viewModel.startTime) { setStartTime(it) } }
    endTimeButton.setOnClickListener { pickTime("End time", viewModel.endTime) { setEndTime(it) } }

    nameEditText.doAfterTextChanged { nameLayout.error = null }

    addButton.setOnClickListener {
      val name = nameEditText.text.toString().trim()
      if (name.isEmpty()) {
        nameLayout.error = "Give the event a name"
        return@setOnClickListener
      }
      if (viewModel.endTime < viewModel.startTime) {
        Toast.makeText(context, "End time cannot be earlier than start time", Toast.LENGTH_SHORT).show()
        return@setOnClickListener
      }
      hideKeyboard()
      val eventType = when {
        tracked.isChecked -> EventType.TRACKED
        logged.isChecked -> EventType.LOGGED
        else -> EventType.UNTRACKED
      }
      val tagId = if (tagIds.isEmpty()) 0 else tagIds[spinner.selectedItemPosition.coerceAtLeast(0)]
      val event = ScheduledEvent(name, viewModel.startTime, viewModel.endTime, eventType, tagId)
      if (!HomeFragment.fromhome) templateAddViewModel.events.value?.add(event)
      else homeViewModel.addCustomEvent(event, HomeFragment.selecteddate)

      viewModel.startTime = Time(0, 0)
      viewModel.endTime = Time(0, 0)
      nameEditText.setText("")
      if (!HomeFragment.fromhome) findNavController().navigate(R.id.action_eventAddFragment_to_templateAddFragment)
      else findNavController().navigate(R.id.action_eventAddFragment_to_homeFragment)
    }
    return root
  }

  private fun pickTime(title: String, current: Time, onPicked: (Time) -> Unit) {
    hideKeyboard()
    val picker = MaterialTimePicker.Builder()
      .setTitleText(title)
      .setTimeFormat(if (DateFormat.is24HourFormat(requireContext())) TimeFormat.CLOCK_24H else TimeFormat.CLOCK_12H)
      .setHour(current.h)
      .setMinute(current.m)
      .build()
    picker.addOnPositiveButtonClickListener { onPicked(Time(picker.hour, picker.minute)) }
    picker.show(childFragmentManager, "time")
  }

  private fun hideKeyboard() {
    val imm = requireContext().getSystemService(InputMethodManager::class.java)
    imm.hideSoftInputFromWindow(nameEditText.windowToken, 0)
    nameEditText.clearFocus()
  }

  fun setStartTime(t: Time) {
    viewModel.startTime = t
    startTimeButton.text = t.toString()
  }

  fun setEndTime(t: Time) {
    viewModel.endTime = t
    endTimeButton.text = t.toString()
  }
}
