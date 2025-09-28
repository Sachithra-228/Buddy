package com.example.wellnessapp.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.wellnessapp.R
import com.example.wellnessapp.data.PrefsManager
import com.example.wellnessapp.data.SensorRepository
import com.google.android.material.card.MaterialCardView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class ProfileFragment : Fragment() {

    private lateinit var prefs: PrefsManager
    private lateinit var sensors: SensorRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = PrefsManager(requireContext())
        sensors = SensorRepository(prefs)

        updateProfile(view)

        view.findViewById<View>(R.id.edit_profile_btn)?.setOnClickListener {
            showEditNameDialog(view)
        }

        view.findViewById<View>(R.id.edit_goal_btn)?.setOnClickListener {
            showEditGoalDialog(view)
        }
    }

    private fun updateProfile(root: View) {
        val name = prefs.getString("user_name", "Your name")
        val stepGoal = sensors.getStepGoal()
        val today = sensors.getTodaySensorData().dailySteps
        val last7 = sensors.getSensorDataForLastDays(7)
        val weekTotal = last7.sumOf { it.dailySteps }
        val weekAvg = if (last7.isNotEmpty()) weekTotal / last7.size else 0

        root.findViewById<TextView>(R.id.profile_name)?.text = name
        root.findViewById<TextView>(R.id.profile_goal_value)?.text = String.format("%,d", stepGoal)
        root.findViewById<TextView>(R.id.profile_today_steps_value)?.text = String.format("%,d", today)
        root.findViewById<TextView>(R.id.profile_week_total)?.text = String.format("%,d", weekTotal)
        root.findViewById<TextView>(R.id.profile_week_avg)?.text = String.format("%,d", weekAvg)
    }

    private fun showEditNameDialog(root: View) {
        val input = android.widget.EditText(requireContext())
        input.hint = "Enter your name"
        input.setText(prefs.getString("user_name", ""))

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.edit_profile))
            .setView(input)
            .setPositiveButton("Save") { dialog, _ ->
                val value = input.text.toString().trim()
                if (value.isNotEmpty()) {
                    prefs.setString("user_name", value)
                    Snackbar.make(root, "Profile updated", Snackbar.LENGTH_SHORT).show()
                    updateProfile(root)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun showEditGoalDialog(root: View) {
        val input = android.widget.EditText(requireContext())
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        input.hint = "Enter daily step goal"
        input.setText(sensors.getStepGoal().toString())

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.step_goal))
            .setView(input)
            .setPositiveButton("Save") { dialog, _ ->
                val value = input.text.toString().toIntOrNull()
                if (value != null && value > 0) {
                    sensors.setStepGoal(value)
                    Snackbar.make(root, "Step goal updated", Snackbar.LENGTH_SHORT).show()
                    updateProfile(root)
                } else {
                    Snackbar.make(root, "Please enter a valid number", Snackbar.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}


