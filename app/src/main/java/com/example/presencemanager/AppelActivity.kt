package com.example.presencemanager

import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.presencemanager.databinding.ActivityAppelBinding

class AppelActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppelBinding
    private lateinit var adapter: AppelAdapter
    private val stagiaires: List<Stagiaire> by lazy {
        (1..24).map { id ->
            Stagiaire(id = id, nom = getString(R.string.student_name_format, id))
        }
    }
    private val statuses = mutableMapOf<Int, StatutPresence>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        restoreStatuses(savedInstanceState)
        setupHeaderActions()
        setupRecyclerView()
        updateUiState()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        val ids = IntArray(stagiaires.size) { index -> stagiaires[index].id }
        val statusOrdinals = IntArray(stagiaires.size) { index ->
            (statuses[stagiaires[index].id] ?: StatutPresence.NON_MARQUE).ordinal
        }
        outState.putIntArray(KEY_IDS, ids)
        outState.putIntArray(KEY_STATUSES, statusOrdinals)
    }

    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootAppel) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(insets.left, insets.top, insets.right, insets.bottom)
            windowInsets
        }
    }

    private fun restoreStatuses(savedInstanceState: Bundle?) {
        stagiaires.forEach { statuses[it.id] = StatutPresence.NON_MARQUE }
        if (savedInstanceState == null) return

        val ids = savedInstanceState.getIntArray(KEY_IDS) ?: return
        val statusOrdinals = savedInstanceState.getIntArray(KEY_STATUSES) ?: return
        val values = StatutPresence.entries
        val count = minOf(ids.size, statusOrdinals.size)
        for (i in 0 until count) {
            val ordinal = statusOrdinals[i]
            if (ordinal in values.indices) {
                statuses[ids[i]] = values[ordinal]
            }
        }
    }

    private fun setupHeaderActions() {
        binding.btnHomeAppel.setOnClickListener {
            finish()
        }
        binding.btnToutPresent.setOnClickListener {
            stagiaires.forEach { statuses[it.id] = StatutPresence.PRESENT }
            adapter.notifyItemRangeChanged(0, stagiaires.size)
            updateSummary()
        }
        binding.btnValider.setOnClickListener {
            val (presents, absents, nonMarques) = countStatuses()
            if (nonMarques > 0) {
                AlertDialog.Builder(this)
                    .setTitle(R.string.attendance_confirm_title)
                    .setMessage(
                        getString(
                            R.string.attendance_incomplete_message,
                            nonMarques,
                            presents,
                            absents
                        )
                    )
                    .setNegativeButton(R.string.action_cancel, null)
                    .setPositiveButton(R.string.action_validate) { _, _ ->
                        showValidationResult(presents, absents, nonMarques)
                    }
                    .show()
            } else {
                showValidationResult(presents, absents, 0)
            }
        }
    }

    private fun setupRecyclerView() {
        adapter = AppelAdapter(
            stagiaires = stagiaires,
            statuses = statuses,
            onStatusChanged = { stagiaireId, statut ->
                statuses[stagiaireId] = statut
                updateSummary()
            }
        )

        val dividerDecoration = DividerItemDecoration(this, DividerItemDecoration.VERTICAL).apply {
            val dividerDrawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setSize(0, resources.getDimensionPixelSize(R.dimen.divider_height))
                setColor(ContextCompat.getColor(this@AppelActivity, R.color.divider))
            }
            setDrawable(dividerDrawable)
        }

        binding.rvStagiaires.apply {
            layoutManager = LinearLayoutManager(this@AppelActivity)
            this.adapter = this@AppelActivity.adapter
            addItemDecoration(dividerDecoration)
            setHasFixedSize(false)
        }
    }

    private fun updateUiState() {
        val isEmpty = stagiaires.isEmpty()
        binding.rvStagiaires.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.txtEmptyAppel.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.btnToutPresent.isEnabled = !isEmpty
        binding.btnValider.isEnabled = !isEmpty
        updateSummary()
    }

    private fun updateSummary() {
        val (presents, absents, nonMarques) = countStatuses()
        binding.txtResumeAppel.text = getString(
            R.string.attendance_summary_format,
            presents,
            absents,
            nonMarques
        )
    }

    private fun countStatuses(): Triple<Int, Int, Int> {
        var presents = 0
        var absents = 0
        var nonMarques = 0
        stagiaires.forEach { stagiaire ->
            when (statuses[stagiaire.id] ?: StatutPresence.NON_MARQUE) {
                StatutPresence.PRESENT -> presents++
                StatutPresence.ABSENT -> absents++
                StatutPresence.NON_MARQUE -> nonMarques++
            }
        }
        return Triple(presents, absents, nonMarques)
    }

    private fun showValidationResult(presents: Int, absents: Int, nonMarques: Int) {
        val message = if (nonMarques > 0) {
            getString(
                R.string.attendance_validated_with_unmarked_format,
                presents,
                absents,
                nonMarques
            )
        } else {
            getString(R.string.attendance_validated_format, presents, absents)
        }
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    companion object {
        private const val KEY_IDS = "appel_stagiaire_ids"
        private const val KEY_STATUSES = "appel_stagiaire_statuses"
    }
}
