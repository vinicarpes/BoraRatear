package br.edu.utfpr.boraratear.model

data class Despesa(
    val valor: Double,
    val compartilhada: Boolean,
    val pessoaPagadora: String?
)