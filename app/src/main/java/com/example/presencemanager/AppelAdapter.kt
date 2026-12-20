package com.example.presencemanager

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.presencemanager.databinding.ItemStagiaireBinding
import com.google.android.material.button.MaterialButton

class AppelAdapter(
    private val stagiaires: List<Stagiaire>,
    private val statuses: Map<Int, StatutPresence>,
    private val onStatusChanged: (stagiaireId: Int, statut: StatutPresence) -> Unit,
) : RecyclerView.Adapter<AppelAdapter.StagiaireViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StagiaireViewHolder {
        val binding = ItemStagiaireBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return StagiaireViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StagiaireViewHolder, position: Int) {
        val stagiaire = stagiaires[position]
        val statut = statuses[stagiaire.id] ?: StatutPresence.NON_MARQUE
        holder.bind(stagiaire, statut, onStatusChanged)
    }

    override fun getItemCount(): Int = stagiaires.size

    class StagiaireViewHolder(
        private val binding: ItemStagiaireBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(
            stagiaire: Stagiaire,
            statut: StatutPresence,
            onStatusChanged: (stagiaireId: Int, statut: StatutPresence) -> Unit
        ) {
            val context = binding.root.context
            binding.txtNomStagiaire.text = stagiaire.nom
            binding.toggleStatut.contentDescription =
                context.getString(R.string.attendance_status_description, stagiaire.nom)

            binding.toggleStatut.clearOnButtonCheckedListeners()
            when (statut) {
                StatutPresence.PRESENT -> binding.toggleStatut.check(R.id.btnPresentStagiaire)
                StatutPresence.ABSENT -> binding.toggleStatut.check(R.id.btnAbsentStagiaire)
                StatutPresence.NON_MARQUE -> binding.toggleStatut.clearChecked()
            }
            applyButtonStyles(statut)

            binding.toggleStatut.addOnButtonCheckedListener { group, checkedId, isChecked ->
                val newStatut = when {
                    isChecked && (checkedId == R.id.btnPresentStagiaire) -> StatutPresence.PRESENT
                    isChecked && (checkedId == R.id.btnAbsentStagiaire) -> StatutPresence.ABSENT
                    !isChecked && (group.checkedButtonId == View.NO_ID) -> StatutPresence.NON_MARQUE
                    else -> return@addOnButtonCheckedListener
                }
                applyButtonStyles(newStatut)
                onStatusChanged(stagiaire.id, newStatut)
            }
        }

        private fun applyButtonStyles(statut: StatutPresence) {
            val context = binding.root.context
            val white = ContextCompat.getColor(context, R.color.white)
            val textPrimary = ContextCompat.getColor(context, R.color.text_primary)
            val divider = ContextCompat.getColor(context, R.color.divider)
            val presentColor = ContextCompat.getColor(context, R.color.status_present)
            val absentColor = ContextCompat.getColor(context, R.color.status_absent)

            styleButton(
                button = binding.btnAbsentStagiaire,
                isSelected = statut == StatutPresence.ABSENT,
                selectedBg = absentColor,
                selectedText = white,
                unselectedText = textPrimary,
                unselectedStroke = divider
            )
            styleButton(
                button = binding.btnPresentStagiaire,
                isSelected = statut == StatutPresence.PRESENT,
                selectedBg = presentColor,
                selectedText = white,
                unselectedText = textPrimary,
                unselectedStroke = divider
            )
        }

        private fun styleButton(
            button: MaterialButton,
            isSelected: Boolean,
            selectedBg: Int,
            selectedText: Int,
            unselectedText: Int,
            unselectedStroke: Int
        ) {
            if (isSelected) {
                button.backgroundTintList = ColorStateList.valueOf(selectedBg)
                button.strokeColor = ColorStateList.valueOf(selectedBg)
                button.setTextColor(selectedText)
            } else {
                button.backgroundTintList = ColorStateList.valueOf(android.graphics.Color.TRANSPARENT)
                button.strokeColor = ColorStateList.valueOf(unselectedStroke)
                button.setTextColor(unselectedText)
            }
        }
    }
}
