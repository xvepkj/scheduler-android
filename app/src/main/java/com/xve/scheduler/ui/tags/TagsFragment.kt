package com.xve.scheduler.ui.tags

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.google.android.material.color.MaterialColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import com.xve.scheduler.MainActivity
import com.xve.scheduler.R
import com.xve.scheduler.core.Tag

class TagsFragment : Fragment() {

  companion object {
    fun newInstance() = TagsFragment()
  }

  private lateinit var viewModel: TagsViewModel
  private lateinit var linearLayout: LinearLayout

  private val palette by lazy {
    listOf(
      R.color.WeldonBlue, R.color.ElectricBrown, R.color.CyberGrape, R.color.Melon, R.color.Flavescent,
      R.color.Cornsilk, R.color.MagicMint, R.color.DeepSaffron, R.color.LightGold, R.color.PhilippineSilver,
      R.color.Deer, R.color.Bone, R.color.PaleRobinEggBlue
    ).map { ResourcesCompat.getColor(resources, it, null) }
  }

  override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
    val root = inflater.inflate(R.layout.tags_fragment, container, false)
    (activity as MainActivity?)?.supportActionBar?.title = "Tags"
    linearLayout = root.findViewById(R.id.tag_lin_layout)
    viewModel = ViewModelProvider(this)[TagsViewModel::class.java]

    root.findViewById<View>(R.id.tag_add_btn).setOnClickListener {
      showDialog("", palette[0], "New tag") { name, color -> viewModel.add(Tag(name, color)) }
    }
    loadTagList()
    return root
  }

  private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

  /** Name field + colour swatches. [onSave] runs only for a non-blank name. */
  private fun showDialog(tagName: String, tagColor: Int, title: String, onSave: (String, Int) -> Unit) {
    val dialogView = layoutInflater.inflate(R.layout.custom_dialog_box_addtag, null)
    val nameLayout = dialogView.findViewById<TextInputLayout>(R.id.tag_name_layout)
    val nameInput = dialogView.findViewById<EditText>(R.id.tag_name_input)
    val swatches = dialogView.findViewById<LinearLayout>(R.id.tag_select_color)
    nameInput.setText(tagName)

    var chosen = if (tagColor in palette) tagColor else palette[0]
    val ring = MaterialColors.getColor(dialogView, com.google.android.material.R.attr.colorOnSurface)
    val views = mutableListOf<View>()
    fun paint() = views.forEachIndexed { i, v ->
      val d = GradientDrawable()
      d.shape = GradientDrawable.OVAL
      d.setColor(palette[i])
      if (palette[i] == chosen) d.setStroke(dp(3), ring)
      v.background = d
    }
    var row: LinearLayout? = null
    palette.forEachIndexed { i, color ->
      if (i % 7 == 0) {
        row = LinearLayout(requireContext()); swatches.addView(row)
      }
      val v = View(requireContext())
      val lp = LinearLayout.LayoutParams(dp(34), dp(34)); lp.setMargins(dp(3), dp(3), dp(3), dp(3))
      v.layoutParams = lp
      v.contentDescription = "Colour ${i + 1}"
      v.setOnClickListener { chosen = color; paint() }
      views.add(v); row!!.addView(v)
    }
    paint()

    val dialog = MaterialAlertDialogBuilder(requireContext())
      .setTitle(title)
      .setView(dialogView)
      .setPositiveButton("Save", null)
      .setNegativeButton("Cancel", null)
      .create()
    dialog.setOnShowListener {
      dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        val name = nameInput.text.toString().trim()
        if (name.isEmpty()) { nameLayout.error = "Enter a name"; return@setOnClickListener }
        onSave(name, chosen)
        loadTagList()
        dialog.dismiss()
      }
    }
    dialog.show()
  }

  fun loadTagList() {
    linearLayout.removeAllViews()
    viewModel.tags.forEachIndexed { index, tag ->
      if (!tag.isActive) return@forEachIndexed
      val view: View = layoutInflater.inflate(R.layout.tag, linearLayout, false)
      view.findViewById<TextView>(R.id.tag_name).text = tag.name
      val dot = GradientDrawable(); dot.shape = GradientDrawable.OVAL; dot.setColor(tag.color)
      view.findViewById<View>(R.id.tag_color_dot).background = dot
      val editButton = view.findViewById<View>(R.id.tag_edit_button)
      val removeButton = view.findViewById<View>(R.id.tag_remove_button)

      // "Misc" (index 0) is the built-in default: it can't be edited or removed
      if (index == 0) {
        editButton.visibility = View.GONE
        removeButton.visibility = View.GONE
        view.findViewById<View>(R.id.tag_default_label).visibility = View.VISIBLE
      }
      editButton.setOnClickListener {
        showDialog(tag.name, tag.color, "Edit tag") { name, color -> viewModel.modify(index, Tag(name, color)) }
      }
      removeButton.setOnClickListener {
        MaterialAlertDialogBuilder(requireContext())
          .setTitle("Delete \"${tag.name}\"?")
          .setMessage("Events with this tag move to Misc.")
          .setPositiveButton("Delete") { _, _ -> viewModel.remove(index); loadTagList() }
          .setNegativeButton("Cancel", null)
          .show()
      }
      linearLayout.addView(view)
    }
  }
}
