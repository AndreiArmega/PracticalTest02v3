package ro.pub.cs.systems.pdsd.practicaltest02v3

import android.util.Log

import org.json.JSONObject
import org.json.JSONArray
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket
import java.net.URL

class CommunicationThread(
    private val serverThread: ServerThread,
    private val socket: Socket
) : Thread() {

    override fun run() {
        try {
            val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
            val writer = PrintWriter(socket.getOutputStream(), true)

            val word_new = reader.readLine()

            if (word_new == null ) {
                socket.close()
                return
            }

            // 1. Verificăm cache-ul
            var weatherModel = serverThread.getData()[word_new]

            if (weatherModel == null) {
                Log.i("PracticalTest02", "[COMM] Fetching from API for $word_new")
                // 2. HTTP Call
                val urlString = "https://api.dictionaryapi.dev/api/v2/entries/en/$word_new"
                val response = URL(urlString).readText()
                Log.i(response, "this is the response")
                // 3. Parsare JSON
                // 1. The root is an ARRAY, not an object
                val rootArray = JSONArray(response)

                val firstEntry = rootArray.getJSONObject(0)

                val meanings = firstEntry.getJSONArray("meanings")

                val firstMeaning = meanings.getJSONObject(0)

                val definitions = firstMeaning.getJSONArray("definitions")

                val firstDefinitionObj = definitions.getJSONObject(0)

                val definitionText = firstDefinitionObj.getString("definition")

                weatherModel = WeatherForecastModel(
                    definition = definitionText

                )


                serverThread.setData(word_new, weatherModel)
            }

            val result = weatherModel.definition

            writer.println(result)
            socket.close()

        } catch (e: Exception) {
            Log.e("CommThread", "Eroare: ${e.message}")
            socket.close()
        }
    }
}