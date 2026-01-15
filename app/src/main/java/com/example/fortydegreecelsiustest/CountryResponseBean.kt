package com.example.fortydegreecelsiustest


data class CountryResponse(
    val name: Name,
    val capital: List<String>,
    val region: String
)

data class Name(
    val common: String,
    val official: String,
    val nativeName: Map<String, NativeNameEntry>?
)

data class NativeNameEntry(
    val official: String?,
    val common: String?
)
