package com.example.presencemanager

enum class StatutPresence {
    NON_MARQUE,
    PRESENT,
    ABSENT
}

data class Stagiaire(
    val id: Int,
    val nom: String,
)
