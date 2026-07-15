package com.example.myapplication


import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import org.json.JSONObject

import java.net.HttpURLConnection
import java.net.URL


class MainActivity : AppCompatActivity() {

    private lateinit var userField: EditText
    private lateinit var mainBtn: Button
    private lateinit var resultInfo: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContentView(R.layout.activity_main)
        userField = findViewById(R.id.user_field)
        mainBtn = findViewById(R.id.main_btn)
        resultInfo = findViewById(R.id.result_info)

        mainBtn.setOnClickListener {

            if(userField.text.toString().trim().isEmpty()){

                Toast.makeText(this, R.string.no_user_input, Toast.LENGTH_LONG).show()

            } else {

                val city = userField.text.toString()
                val key = getString(R.string.weather_api_key)

                val url = "https://api.openweathermap.org/data/2.5/weather?q=$city&appid=$key&units=metric&lang=ru"


                lifecycleScope.launch {
                    try {
                        val temp = withContext(Dispatchers.IO) {
                            val apiUrl = URL(url)
                            val connection = apiUrl.openConnection() as HttpURLConnection
                            connection.requestMethod = "GET"
                            val response = connection.inputStream
                                .bufferedReader()
                                .readText()
                            val json = JSONObject(response)
                            val main = json.getJSONObject("main")
                            val temp = main.getDouble("temp")
                            temp
                        }
                            resultInfo.text = "$temp °C"
                    }catch (e: Exception){
                    resultInfo.text = "Город не найден"
                }

            }
        }



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }



}}