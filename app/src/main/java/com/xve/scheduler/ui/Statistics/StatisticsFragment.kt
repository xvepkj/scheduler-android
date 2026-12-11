package com.xve.scheduler.ui.Statistics

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.xve.scheduler.MainActivity
import com.xve.scheduler.R

class StatisticsFragment : Fragment() {

  companion object {
    fun newInstance() = StatisticsFragment()
    private const val COUNT_ALL_TIME = -1
    private const val COUNT_LAST_MONTH = 30
    private const val COUNT_LAST_WEEK = 7
    private const val COUNT_TODAY = 1
  }

  private lateinit var viewModel: StatisticsViewModel
  private lateinit var statsList: LinearLayout
  private lateinit var totalPercent: TextView
  private lateinit var totalText: TextView

  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    val root = inflater.inflate(R.layout.statistics_fragment, container, false)
    (activity as MainActivity?)?.supportActionBar?.title = "Statistics"
    viewModel = ViewModelProvider(requireActivity())[StatisticsViewModel::class.java]
    statsList = root.findViewById(R.id.linear_layout_stats)
    totalPercent = root.findViewById(R.id.stats_total_percent)
    totalText = root.findViewById(R.id.stats_total_text)

    val range = root.findViewById<MaterialButtonToggleGroup>(R.id.stats_range)
    range.addOnButtonCheckedListener { _, id, checked ->
      if (!checked) return@addOnButtonCheckedListener
      loadStatisticstoUI(
        when (id) {
          R.id.range_today -> COUNT_TODAY
          R.id.range_week -> COUNT_LAST_WEEK
          R.id.range_month -> COUNT_LAST_MONTH
          else -> COUNT_ALL_TIME
        }
      )
    }
    loadStatisticstoUI(COUNT_ALL_TIME)
    return root
  }

  private fun hm(ms: Long): String {
    val min = ms / 60000L
    return "${min / 60}h ${min % 60}m"
  }

  private fun pct(done: Long, total: Long) = if (total <= 0) 0 else ((done * 100) / total).toInt().coerceIn(0, 100)

  fun loadStatisticstoUI(numDays: Int) {
    statsList.removeAllViews()
    var allDone = 0L
    var allTotal = 0L
    viewModel.tags.forEachIndexed { index, tag ->
      if (!tag.isActive) return@forEachIndexed
      val (done, total) = viewModel.loadTotals(index, numDays)
      allDone += done; allTotal += total
      val view: View = layoutInflater.inflate(R.layout.stats_item, statsList, false)
      view.findViewById<TextView>(R.id.name_field).text = tag.name
      view.findViewById<TextView>(R.id.statistics_field).text = "${hm(done)} of ${hm(total)}"
      val dot = GradientDrawable(); dot.shape = GradientDrawable.OVAL; dot.setColor(tag.color)
      view.findViewById<View>(R.id.stats_dot).background = dot
      val bar = view.findViewById<LinearProgressIndicator>(R.id.stats_bar)
      bar.progress = pct(done, total)
      bar.setIndicatorColor(tag.color)
      statsList.addView(view)
    }
    totalPercent.text = if (allTotal == 0L) "–" else "${pct(allDone, allTotal)}%"
    totalText.text = if (allTotal == 0L) "Nothing tracked in this period yet" else "${hm(allDone)} of ${hm(allTotal)}"
  }
}
