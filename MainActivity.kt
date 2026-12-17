package com.example.rentacar

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.TextView
import android.widget.Button
import android.widget.Toast
import android.widget.EditText
import androidx.core.widget.doAfterTextChanged
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.Switch
import androidx.appcompat.app.AppCompatDelegate
import android.widget.ImageView


class MainActivity : AppCompatActivity() {


    // Stores the available cars that users can rent
    private val cars = mutableListOf(
        Car("Toyota", "Camry", 2022, 4, 10000, 100),
        Car("Subaru", "BRZ", 2024, 5, 10000, 50),
        Car("Mazda", "3", 2021, 5, 10000, 100),
        Car("Mazda", "6", 2021, 3, 12500, 100),
        Car("Hyundai", "I30N", 2026, 5, 10000, 100)
    )

    // Keeps track of the selected car and the user's credits
    private var currentCarIndex = 0
    private var displayedCarIndex = 0
    private var credits = 500


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }




        val txtBalance = findViewById<TextView>(R.id.txtBalance)
        val btnRent = findViewById<Button>(R.id.btnRent)
        val edtSearch = findViewById<EditText>(R.id.edtSearch)
        val txtCarName = findViewById<TextView>(R.id.txtCarName)
        val txtCarDetails = findViewById<TextView>(R.id.txtCarDetails)
        val txtCarCost = findViewById<TextView>(R.id.txtCarCost)
        val btnNext = findViewById<Button>(R.id.btnNext)
        val btnFavourite = findViewById<Button>(R.id.btnFavourite)
        val spnSort = findViewById<Spinner>(R.id.spnSort)
        val sortOptions = arrayOf(
            "Sort by Rating",
            "Newest Year",
            "Lowest Cost"
        )
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            sortOptions
        )
        val switchDarkMode = findViewById<Switch>(R.id.switchDarkMode)
        val imgCar = findViewById<ImageView>(R.id.imgCar)




        txtBalance.text = "Available Credit: $credits"

        // Displays the selected car's details and image
        fun displayCar() {
            if (cars.isEmpty()) {
                txtCarName.text = "No cars available"
                txtCarDetails.text = ""
                txtCarCost.text = ""
                btnRent.isEnabled = false
                btnNext.isEnabled = false
            } else {
                val car = cars[currentCarIndex]

                // Changes the car image depending on the brand

                when (car.brand) {
                    "Toyota" -> imgCar.setImageResource(R.drawable.toyota)
                    "Subaru" -> imgCar.setImageResource(R.drawable.subaru)
                    "Mazda" -> imgCar.setImageResource(R.drawable.mazda)
                    "Hyundai" -> imgCar.setImageResource(R.drawable.hyundai)
                }

                txtCarName.text = "${car.brand} ${car.model}"
                txtCarDetails.text =
                    "Year: ${car.year} | Rating: ${car.rating}/5 | Kilometres: ${car.kms}"
                txtCarCost.text = "Daily Cost: ${car.dc} credits"
            }

        }

        displayCar()

        imgCar.setImageResource(R.drawable.toyota)

        // Allows users to search for cars by brand or model

        edtSearch.doAfterTextChanged { text ->
            val searchText = text.toString().trim().lowercase()

            val matchingCars = cars.filter {
                it.brand.lowercase().contains(searchText) ||
                        it.model.lowercase().contains(searchText)
            }

            if (matchingCars.isNotEmpty()) {
                txtCarName.text = "${matchingCars[0].brand} ${matchingCars[0].model}"

                displayedCarIndex = cars.indexOf(matchingCars[0])

                txtCarDetails.text =
                    "Year: ${matchingCars[0].year} | Rating: ${matchingCars[0].rating}/5"
                txtCarCost.text = "Daily Cost: ${matchingCars[0].dc} credits"
            } else {
                txtCarName.text = "No cars found"
                txtCarDetails.text = ""
                txtCarCost.text = ""
            }
        }

        // Allows users to switch between light and dark mode

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_YES
                )
            } else {
                AppCompatDelegate.setDefaultNightMode(
                    AppCompatDelegate.MODE_NIGHT_NO
                )
            }
        }

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spnSort.adapter = adapter


        btnRent.setOnClickListener {
            val selectedCar = cars[displayedCarIndex]

            if (selectedCar.dc <= credits) {
                credits -= selectedCar.dc
                cars.removeAt(displayedCarIndex)

                txtBalance.text = "Avaliable Credits: $credits"

                Toast.makeText(
                    this,
                    "Car rented successfully!",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this,
                    "Not enough credits!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }



       btnNext.setOnClickListener {
            currentCarIndex = (currentCarIndex + 1) % cars.size
            displayCar()
            }
    }
}
