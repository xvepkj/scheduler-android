package com.xve.scheduler.ui.templates.add

import android.annotation.SuppressLint
import android.graphics.PorterDuff
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.xve.scheduler.MainActivity
import com.xve.scheduler.R
import com.xve.scheduler.core.EventType
import com.xve.scheduler.core.ScheduleTemplate
import com.xve.scheduler.core.ScheduledEvent
import com.xve.scheduler.databinding.TemplateAddFragmentBinding
import com.xve.scheduler.ui.home.HomeFragment
import com.xve.scheduler.ui.tags.TagsViewModel
import com.xve.scheduler.ui.templates.main.TemplateFragment
import com.xve.scheduler.ui.templates.main.TemplateViewModel

class TemplateAddFragment : Fragment() {

  companion object {
    fun newInstance() = TemplateAddFragment()
  }

  private var _binding: TemplateAddFragmentBinding? = null
  private val binding get() = _binding!!

  private lateinit var viewModel: TemplateAddViewModel
  private lateinit var templateViewModel: TemplateViewModel
  private lateinit var templateApplyViewModel: TemplateApplyViewModel
  private lateinit var tagsViewModel: TagsViewModel

  override fun onCreateView(
    inflater: LayoutInflater,
    container: ViewGroup?,
    savedInstanceState: Bundle?
  ): View? {
    _binding = TemplateAddFragmentBinding.inflate(inflater, container, false)
    if(TemplateFragment.TemplateEdit) {
      (activity as MainActivity?)?.supportActionBar?.title = "Edit Template"
      binding.templateEditFinish.visibility= VISIBLE
      binding.templateAddFinish.visibility = GONE
    }
    else {
      (activity as MainActivity?)?.supportActionBar?.title = "New Template"
      binding.templateEditFinish.visibility= GONE
      binding.templateAddFinish.visibility = VISIBLE
    }
    viewModel = ViewModelProvider(requireActivity()).get(TemplateAddViewModel::class.java)
    templateViewModel = ViewModelProvider(requireActivity()).get(TemplateViewModel::class.java)
    templateApplyViewModel= ViewModelProvider(requireActivity()).get(TemplateApplyViewModel::class.java)
    tagsViewModel = ViewModelProvider(requireActivity()).get(TagsViewModel::class.java)
    viewModel.events.observe(viewLifecycleOwner, Observer<List<ScheduledEvent>> { events ->
      showEvents(
        events
      )
    })
    Log.d("DBG",viewModel.template_name)
    val templateNames : List<String> = templateViewModel.getTemplateNames()
    binding.templateAddNameField.doOnTextChanged{_,_,_,_ ->
      val input = binding.templateAddNameField.text.toString()
      for(templateName in templateNames) {
        if (!TemplateFragment.TemplateEdit && input.trim().equals(templateName, ignoreCase = true)) {
          binding.templateAddNameLayout.error = "You already have a template with this name"
          break
        }
        else
          binding.templateAddNameLayout.error = null
      }
    }
    binding.templateAddNameField.isEnabled = !TemplateFragment.TemplateEdit
    binding.templateAddFinish.isEnabled = !TemplateFragment.TemplateEdit
    binding.templateEditFinish.isEnabled = TemplateFragment.TemplateEdit
    binding.templateAddNameField.setText(viewModel.template_name)
    binding.templateAddEventAdd.setOnClickListener {
      // viewModel.addEvent(ScheduledEvent("test", Time(0, 0), Time(1, 0)))
      HomeFragment.fromhome = false
      viewModel.template_name = binding.templateAddNameField.text.toString()
      findNavController().navigate(R.id.action_templateAddFragment_to_eventAddFragment)
    }

    binding.templateAddFinish.setOnClickListener {
      if (!valid(templateNames)) return@setOnClickListener
      val newTemplate = ScheduleTemplate(binding.templateAddNameField.text.toString().trim())
      for (e in viewModel.events.value!!) newTemplate.add(e)
      templateViewModel.addTemplate(newTemplate)
      viewModel.clear()
      findNavController().navigate(R.id.action_templateAddFragment_to_templateFragment)
    }

    binding.templateEditFinish.setOnClickListener {
      if (!valid(emptyList())) return@setOnClickListener
      val newTemplate = ScheduleTemplate(binding.templateAddNameField.text.toString().trim())
      for (e in viewModel.events.value!!) newTemplate.add(e)
      templateViewModel.removeTemplate(templateApplyViewModel.template)
      templateViewModel.addTemplate(newTemplate)
      viewModel.clear()
      findNavController().navigate(R.id.action_templateAddFragment_to_templateFragment)
    }
    return binding.root
  }
  /** Save only with a unique, non-empty name and at least one event (both were allowed before). */
  private fun valid(existing: List<String>): Boolean {
    val name = binding.templateAddNameField.text.toString().trim()
    when {
      name.isEmpty() -> { binding.templateAddNameLayout.error = "Give the template a name"; return false }
      existing.any { it.equals(name, ignoreCase = true) } -> {
        binding.templateAddNameLayout.error = "You already have a template with this name"; return false
      }
      viewModel.events.value.isNullOrEmpty() -> {
        android.widget.Toast.makeText(context, "Add at least one event", android.widget.Toast.LENGTH_SHORT).show(); return false
      }
    }
    return true
  }

  fun showEvents(events: List<ScheduledEvent>) {
    binding.templateAddEventList.removeAllViews()
    binding.templateAddEmpty.visibility = if (events.isEmpty()) VISIBLE else GONE
    for (i in events.indices) {
      val event = events[i]
      // Same card as the Home screen, without the checkbox/progress (nothing to tick in a template)
      val view: View = layoutInflater.inflate(R.layout.event_home, binding.templateAddEventList, false)
      view.findViewById<TextView>(R.id.eventdetails).text = event.name
      view.findViewById<TextView>(R.id.starttime).text = event.startTime.toString()
      view.findViewById<TextView>(R.id.endtime).text = event.endTime.toString()
      if (event.eventType != EventType.UNTRACKED) {
        var tag = tagsViewModel.get(event.tagId)
        if (!tag.isActive) tag = tagsViewModel.get(0)
        view.findViewById<View>(R.id.event_tag_color).setBackgroundColor(tag.color)
        val tagName = view.findViewById<TextView>(R.id.event_tag_name)
        tagName.text = "· ${tag.name} · " + if (event.eventType == EventType.TRACKED) "tracked" else "logged"
        tagName.visibility = VISIBLE
      }
      view.findViewById<android.widget.Button>(R.id.removeevent).setOnClickListener {
        viewModel.events.value?.removeAt(i)
        showEvents(events)
      }
      binding.templateAddEventList.addView(view)
    }
  }
}
