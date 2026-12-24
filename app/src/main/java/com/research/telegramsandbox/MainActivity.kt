package com.research.telegramsandbox

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val token = findViewById<EditText>(R.id.tokenInput)
        val chatId = findViewById<EditText>(R.id.chatIdInput)
        val message = findViewById<EditText>(R.id.messageInput)
        val send = findViewById<Button>(R.id.sendButton)
        val status = findViewById<TextView>(R.id.statusText)

        send.setOnClickListener {
            val botToken = token.text.toString().trim()
            val destination = chatId.text.toString().trim()
            val text = message.text.toString()

            if (botToken.isBlank() || destination.isBlank() || text.isBlank()) {
                status.text = "Enter the bot token, chat ID, and a test message."
                return@setOnClickListener
            }

            send.isEnabled = false
            status.text = "Sending..."
            executor.execute {
                val result = sendMessage(botToken, destination, text)
                runOnUiThread {
                    status.text = result
                    send.isEnabled = true
                }
            }
        }
    }

    private fun sendMessage(token: String, chatId: String, text: String): String {
        var connection: HttpURLConnection? = null
        return try {
            val endpoint = URL("https://api.telegram.org/bot$token/sendMessage")
            connection = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
            val payload = JSONObject()
                .put("chat_id", chatId)
                .put("text", text)
                .toString()
            connection.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream.bufferedReader().use { it.readText() }
            val ok = JSONObject(response).optBoolean("ok", false)
            if (code in 200..299 && ok) "Sent successfully."
            else "Telegram rejected the request (HTTP $code). Check your bot token and chat ID."
        } catch (e: Exception) {
            "Send failed: ${e.javaClass.simpleName}. Check internet and bot details."
        } finally {
            connection?.disconnect()
        }
    }

    override fun onDestroy() {
        executor.shutdownNow()
        super.onDestroy()
    }
}
