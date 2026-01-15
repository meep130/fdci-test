package com.example.fortydegreecelsiustest

import androidx.lifecycle.ViewModel
import com.example.countryapp.CountryRepository
import io.reactivex.disposables.CompositeDisposable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow


class CountryViewModel : ViewModel() {
    private val repository = CountryRepository()
    private val compositeDisposable = CompositeDisposable()


    // State variables
    private val _state = MutableStateFlow(CountryState())
    val state: StateFlow<CountryState> = _state

    fun getCountries() {
        val disposable = repository.getCountries()
            .subscribe(
                { response ->
                    val regionsList = response.map { it.region }
                        .distinct()
                        .sortedBy { it }
//                    val countriesList = response.map { it.name.common }
//                        .distinct()
//                        .sortedBy { it }
                    _state.value = _state.value.copy(countryReponse = response,
                        regions = regionsList)

                },
                { _ ->
//                    _state.value = _state.value.copy(isSubmitting = false)
                }
            )
        compositeDisposable.add(disposable)
    }

    fun validateForm(name: String, country: String, region: String): Boolean {
        var isValid = true

        if (country.isBlank()) {
            isValid = false
            _state.value = _state.value.copy(countryError = "You must select a country")
        } else {
            _state.value = _state.value.copy(countryError = null)
        }

        if (name.isBlank()) {
            isValid = false
            _state.value = _state.value.copy(nameError = "You must enter a name")
        } else if (name.any { !it.isLetter()}){
            isValid = false
            _state.value = _state.value.copy(nameError = "Cannot contain alphanumeric characters")
        } else {
            _state.value = _state.value.copy(nameError = null, selectName = name)
        }

        if (region.isBlank()) {
            isValid = false
            _state.value = _state.value.copy(regionError = "You must select a region")
        } else {
            _state.value = _state.value.copy(regionError = null)
        }

        if (isValid){
            filterForSelectedCountryResponse(country, region)

        }

        return isValid
    }

    fun filterForSelectedCountryResponse(country: String, region: String) {
        val selectedCountry = _state.value.countryReponse
            .find {
                it.region.equals(region, ignoreCase = true) &&
                        it.name.common.contains(country, ignoreCase = true)
            }
        _state.value = _state.value.copy(selectedCountry = selectedCountry)
    }

    fun filterCountries(query: String, region: String) {
        if (region == ""){
            _state.value = _state.value.copy(countryError = "You must select a region first")
        } else {
            val filtered = if (query.isBlank()) {
                emptyList()
            } else {
                _state.value.countryReponse
                    .filter {
                        it.region.equals(region, ignoreCase = true) &&
                                (it.name.common.contains(query, ignoreCase = true) ||
                                        it.name.official.contains(query, ignoreCase = true))
                    }
                    .take(10)
                    .sortedBy { it.name.common }
                    .map { country ->
                        country.name.common
                    }
            }
            _state.value = _state.value.copy(filteredCountries = filtered)
        }

    }


    data class CountryState(
        val countryReponse: List<CountryResponse> = emptyList(),
        val filteredCountries: List<String> = emptyList(),
        val regions: List<String> = emptyList(),
        val selectedCountry : CountryResponse?= null,
        val selectName: String? = null,
        val isLoading: Boolean = false,
        val nameError: String? = null,
        val countryError: String? = null,
        val regionError: String? = null,
        val error: String? = null
    )
}