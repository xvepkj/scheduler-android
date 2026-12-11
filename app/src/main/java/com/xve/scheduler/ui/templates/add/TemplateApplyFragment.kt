package com.xve.scheduler.ui.templates.add

import android.app.DatePickerDialog
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.*
import androidx.annotation.RequiresApi
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import ca.antonious.materialdaypicker.MaterialDayPicker
import com.xve.scheduler.MainActivity
import com.xve.scheduler.R
import com.xve.scheduler.core.ActiveTemplate
import com.xve.scheduler.core.Date
import com.xve.scheduler.core.RepeatCriteria
import com.xve.scheduler.core.RepeatType
import com.xve.scheduler.ui.home.HomeViewModel

class TemplateApplyFragment : Fragment() {

  companion object {
    fun newInstance() = TemplateApplyFragment()
  }

  private lateinit var customAddDateButton: Button
  private lateinit var customDateLinearLayout: LinearLayout
  private lateinit var viewModel: TemplateApplyViewModel
  private lateinit var homeViewModel: HomeViewModel
  private  lateinit var repeatView : LinearLayout
  private  lateinit var customview : LinearLayout
  private lateinit var repeat : RadioButton
  private lateinit var customselec : RadioButton
  private lateinit var weekly : RadioButton
  private lateinit var monthly : RadioButton
  private lateinit var frequency : RadioButton
  private lateinit var enterfrequency : EditText
  private lateinit var enterfrequencyLayout : View
  private lateinit var daypicker : MaterialDayPicker
  private lateinit var applyButton: Button
  private lateinit var datepicker : LinearLayout

  @RequiresApi(Build.VERSION_CODES.N)
  override fun onCreateView(
    inflater: LayoutInflater, container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View? {
    (activity as MainActivity?)?.supportActionBar?.title = "Apply template"
    val root =inflater.inflate(R.layout.template_apply_fragment, container, false)
    repeatView = root.findViewById(R.id.templateapplyrepeatview)
    customview = root.findViewById(R.id.templatecustomview)
    repeat = root.findViewById(R.id.templateapplyrepeat)
    customselec = root.findViewById(R.id.templateapplycustomselec)
    weekly = root.findViewById(R.id.templateapplyweekly)
    monthly = root.findViewById(R.id.templateapplymonthly)
    frequency = root.findViewById(R.id.templateapplyfrequency)
    enterfrequency = root.findViewById(R.id.enterfrequency)
    enterfrequencyLayout = root.findViewById(R.id.enterfrequencyLayout)
    daypicker = root.findViewById(R.id.day_picker)
    datepicker = root.findViewById(R.id.datepickerlayout)
    applyButton = root.findViewById(R.id.applyTemplateButton)
    customAddDateButton = root.findViewById(R.id.applyCustomAddDate)
    customDateLinearLayout = root.findViewById(R.id.applyCustomDatesList)
    viewModel = ViewModelProvider(requireActivity()).get(TemplateApplyViewModel::class.java)
    homeViewModel = ViewModelProvider(requireActivity()).get(HomeViewModel::class.java)

    viewModel.customDatesList.clear()
    root.findViewById<TextView>(R.id.applyTemplateName).text = viewModel.template.name

    repeat.setOnClickListener(){
      repeatView.visibility = VISIBLE
      customview.visibility = GONE
    }
    customselec.setOnClickListener(){
      repeatView.visibility = GONE
      customview.visibility = VISIBLE
    }
    weekly.setOnClickListener(){
      enterfrequencyLayout.visibility=GONE
      daypicker.visibility= VISIBLE
      datepicker.visibility=GONE
    }
    frequency.setOnClickListener(){
      enterfrequencyLayout.visibility= VISIBLE
      daypicker.visibility= GONE
      datepicker.visibility=GONE
    }
    monthly.setOnClickListener(){
      enterfrequencyLayout.visibility=GONE
      daypicker.visibility= GONE
      datepicker.visibility= VISIBLE
    }

    // Default to weekly so the screen never starts with nothing chosen
    weekly.isChecked = true
    daypicker.visibility = VISIBLE
    enterfrequency.setOnClickListener { (enterfrequencyLayout as com.google.android.material.textfield.TextInputLayout).error = null }

    applyButton.setOnClickListener {
      val repeats = repeat.isChecked
      if (!validate(root)) return@setOnClickListener
      val activeTemplate = ActiveTemplate(viewModel.template.name, repeats)
      if (repeats) {
        val repeatType = when {
          weekly.isChecked -> RepeatType.WEEKLY
          monthly.isChecked -> RepeatType.MONTHLY
          frequency.isChecked -> RepeatType.FREQUENCY
          else -> RepeatType.MONTHLY // For now
        }
        val list: MutableList<Int> = mutableListOf()
        when (repeatType) {
          RepeatType.WEEKLY -> {
            for (d in daypicker.selectedDays) {
              list.add(
                when(d) {
                  MaterialDayPicker.Weekday.SUNDAY -> 1
                  MaterialDayPicker.Weekday.MONDAY -> 2
                  MaterialDayPicker.Weekday.TUESDAY -> 3
                  MaterialDayPicker.Weekday.WEDNESDAY -> 4
                  MaterialDayPicker.Weekday.THURSDAY -> 5
                  MaterialDayPicker.Weekday.FRIDAY -> 6
                  MaterialDayPicker.Weekday.SATURDAY -> 7
                }
              )
            }
          }
          RepeatType.FREQUENCY -> list.add(enterfrequency.text.toString().toInt())
          RepeatType.MONTHLY -> list.addAll(monthDays(root))
        }
        activeTemplate.setRepeatCriteria(RepeatCriteria(Date.current(), repeatType, list))
      } else {
        for (d in viewModel.customDatesList) {
          activeTemplate.addDay(d)
        }
      }
      Log.d("DBG", activeTemplate.toString())
      homeViewModel.addToPool(activeTemplate)
      findNavController().navigate(R.id.action_templateApplyFragment_to_homeFragment)
    }

    customAddDateButton.setOnClickListener {
      val datePicker = context?.let { DatePickerDialog(it,R.style.DialogTheme) }
      datePicker?.setOnDateSetListener { _, year, month, day ->
        val d = Date(day, month + 1, year)
        viewModel.customDatesList.add(d)
        refreshCustomDatesList()
      }
      datePicker?.show()
      datePicker?.getButton(DatePickerDialog.BUTTON_POSITIVE)!!
        .setTextColor(ContextCompat.getColor(requireActivity(), R.color.dark_pink))
      datePicker?.getButton(DatePickerDialog.BUTTON_NEGATIVE)!!
        .setTextColor(ContextCompat.getColor(requireActivity(), R.color.dark_pink))
    }

    return root
  }

  /** Checked days of the month (1..31; the old screen stopped at 30). */
  private fun monthDays(root: View): List<Int> = (1..31).filter { i ->
    root.findViewById<ToggleButton>(resources.getIdentifier("date$i", "id", requireContext().packageName)).isChecked
  }

  /** Stop empty / invalid choices (empty frequency used to crash the app). */
  private fun validate(root: View): Boolean {
    fun say(msg: String): Boolean { Toast.makeText(context, msg, Toast.LENGTH_SHORT).show(); return false }
    if (!repeat.isChecked) return if (viewModel.customDatesList.isEmpty()) say("Add at least one date") else true
    return when {
      weekly.isChecked -> if (daypicker.selectedDays.isEmpty()) say("Pick at least one weekday") else true
      monthly.isChecked -> if (monthDays(root).isEmpty()) say("Pick at least one date of the month") else true
      frequency.isChecked -> {
        val n = enterfrequency.text.toString().toIntOrNull()
        if (n == null || n < 1) { (enterfrequencyLayout as com.google.android.material.textfield.TextInputLayout).error = "Enter a number of days (1 or more)"; false } else true
      }
      else -> say("Choose weekly, monthly or every few days")
    }
  }

  fun refreshCustomDatesList() {
    customDateLinearLayout.removeAllViews()
    for (d in viewModel.customDatesList.toList()) {
      val chip = com.google.android.material.chip.Chip(requireContext())
      chip.text = d.longLabel()
      chip.isCloseIconVisible = true
      chip.setOnCloseIconClickListener { viewModel.customDatesList.remove(d); refreshCustomDatesList() }
      customDateLinearLayout.addView(chip)
    }
  }

  override fun onActivityCreated(savedInstanceState: Bundle?) {
    super.onActivityCreated(savedInstanceState)
    // TODO: Use the ViewModel
  }

}