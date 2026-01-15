package com.example.fortydegreecelsiustest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CountryApp()
        }
    }
}

@Composable
fun CountryApp() {
    val viewModel = remember { CountryViewModel() }
    val state = viewModel.state.collectAsState().value
    val currentScreen = remember { mutableStateOf(1) }
    viewModel.getCountries()
    MaterialTheme {
        when (currentScreen.value) {
            1 -> Screen1(viewModel, state) {
                currentScreen.value = 2

            }

            2 -> Screen2(state) {
                currentScreen.value = 1
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Screen1(
    viewModel: CountryViewModel,
    state: CountryViewModel.CountryState,
    onSubmit: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var countryInput by remember { mutableStateOf("") }
    var regionInput by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var countryQuery by remember { mutableStateOf("") }

    LaunchedEffect(regionInput) {
        if (countryInput.isNotEmpty() || countryQuery.isNotEmpty()) {
            countryInput = ""
            countryQuery = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Screen 1",
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

//      Name input field
        Column {
            Text(text = "Name")
            TextField(
                value = nameInput,
                onValueChange = {
                    nameInput = it
                },
                isError = state.nameError != null,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter your name") }
            )
            if (state.nameError != null) {
                Text(
                    text = state.nameError,
                    color = Color.Red,
                )
            }
        }

//      Region dropdown
        Column {
            Text(text = "Region")
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                TextField(
                    readOnly = true,
                    value = regionInput,
                    onValueChange = {
                        regionInput = it
                    },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    isError = state.regionError != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    placeholder = { Text("Select your state") }
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    if (state.regions.isEmpty()) {
                        viewModel.getCountries()
                        DropdownMenuItem(
                            text = { Text(text = "Loading...") },
                            onClick = {  }
                        )
                    } else {
                        state.regions.forEach { region ->
                            DropdownMenuItem(
                                text = { Text(text = region) },
                                onClick = {
                                    regionInput = region
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            if (state.regionError != null) {
                Text(
                    text = state.regionError,
                    color = Color.Red,
                )
            }
        }

//      Country
        Column {
            Text(text = "Country")
            TextField(
                value = if (countryQuery == "") countryInput else countryQuery,
                onValueChange = {
                    countryQuery = it
                    viewModel.filterCountries(it, regionInput)
                },
                isError = state.countryError != null,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search") }
            )

            // Show filtered countries as dropdown
            if (countryQuery.isNotEmpty()) {
                if (state.filteredCountries.isNotEmpty()){
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                    ) {
                        LazyColumn {
                            items(state.filteredCountries.size) { index ->
                                val country = state.filteredCountries[index]
                                Text(
                                    text = country,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            countryInput = country
                                            countryQuery = ""
                                        }
                                        .padding(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.countryError != null) {
            Text(
                text = state.countryError,
                color = Color.Red,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(
                onClick = {
                    if (viewModel.validateForm(nameInput, countryInput, regionInput)) {
                        onSubmit()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("SUBMIT")
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    nameInput = ""
                    countryInput = ""
                    regionInput = ""
                    expanded = false
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("CLEAR")
            }
        }
    }
}

@Composable
fun Screen2( state: CountryViewModel.CountryState, onBack: () -> Unit) {
    if (state.selectedCountry != null && state.selectName != null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Screen 2",
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Hi ${state.selectName}",
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "You are from ${state.selectedCountry.region}, ${state.selectedCountry.name.common}",
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Your Capital City is: ${state.selectedCountry.capital.first()}",
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))


        }
        Button(onClick = onBack) {
            Text("BACK TO FORM")
        }
    }

}
