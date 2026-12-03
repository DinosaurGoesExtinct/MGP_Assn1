package com.nyp.scaffoldingapp.sleepData

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object SleepAPI {

    // Replace with your own endpoint later, e.g. one you made on mockapi.dog
    private const val ENDPOINT = "https://am1pdt.mockapi.dog"
    private const val TIMEOUT_MS = 10_000

    // Main-safe: switches to the IO thread itself, so it can be called from anywhere.
    suspend fun fetchSleepRecords(): List<SleepRecord> = withContext(Dispatchers.IO) {
        val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
        }
        try {
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parse(body)
        }
        finally {
            connection.disconnect()
        }
    }

    private fun parse(body: String): List<SleepRecord> {
        val json = JSONArray(body)
        val records = mutableListOf<SleepRecord>()

        for (i in 0 until json.length()) {
            val json = json.getJSONObject(i)

            records.add(
                SleepRecord(
                    date = json.getString("date"),
                    sleepTime = json.getString("sleepTime"),
                    wakeTime = json.getString("wakeTime"),
                    duration = json.getDouble("duration"),
                    quality = json.getInt("quality"),
                    sleepStages = SleepStages(
                        rem = json.getJSONObject("sleepStages").getDouble("REM"),
                        light = json.getJSONObject("sleepStages").getDouble("Light"),
                        deep = json.getJSONObject("sleepStages").getDouble("Deep")
                    )
                )
            )
        }

        return records
    }
}