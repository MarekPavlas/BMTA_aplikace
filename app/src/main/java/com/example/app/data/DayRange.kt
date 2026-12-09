package com.example.app.data

/**
 * Uzavřený interval dní (oba konce včetně) vyjádřený jako epoch day
 * – počet dní od 1. 1. 1970, viz LocalDate.toEpochDay().
 */
data class DayRange(val from: Long, val to: Long)
