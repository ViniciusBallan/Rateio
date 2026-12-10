package edu.utfpr.rateio.entity

// tabela despesas
data class Despesa(
    val id: Int,
    val valor: Double, // Double por causa dos centavos
    val compartilhada: Boolean, // no banco vira 1/0 (sqlite nao tem boolean)
    val quemPaga: String // nome da pessoa, "" se compartilhada
)
