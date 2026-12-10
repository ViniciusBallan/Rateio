package edu.utfpr.rateio.entity

// resultado calculado, nao vai pro banco (por isso sem id)
data class Rateio(
    val nome: String,
    val valor: Double
)
