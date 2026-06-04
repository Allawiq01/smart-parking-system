package com.example.parckingclient.modelView

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.parckingclient.model.ParkingSpot
import com.example.parckingclient.model.TcpClient
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel responsible for managing TCP client interactions and UI state.
 *
 * Manages connection to a TCP server, sending and receiving messages,
 * and updates related UI states such as connection status and parking spot data.
 *
 * @author Bilal Al Jandly
 * @author Ali Akartei
 */
class TcpViewModel : ViewModel() {
    private companion object {
        const val LOG_TAG = "TcpViewModel"
        const val EXPECTED_PARKING_SPOTS = 4
    }

    private var tcpClient: TcpClient? = null

    private val _moving = mutableStateOf(false)
    val moving: State<Boolean> get() = _moving

    fun setMoving(isMoving: Boolean) {
        _moving.value = isMoving
    }

    /** IP address of the TCP server. */
    var serverIp by mutableStateOf("192.168.152.218")

    /** Port number of the TCP server. */
    var serverPort by mutableStateOf("8887")

    /** Message content to send to the server. */
    var messageToSend by mutableStateOf("")

    /** Current connection status message. */
    var connectionStatus by mutableStateOf("Disconnected")

    /** Server response or error message to display. */
    var responseText by mutableStateOf("")

    /** Boolean flag indicating whether the client is connected. */
    var isConnected by mutableStateOf(false)

    /** The total number of parking spots expected from the server. */
    val numberOfParkingSpots: Int = EXPECTED_PARKING_SPOTS

    /** Live-updated list of parking spot data received from the server. */
    var _spots = mutableStateOf<List<ParkingSpot>>(emptyList())

    // **Steg 4: Lägg till vertikal och horisontell rörelse**
    private var _vertical = mutableStateOf(0)
    private var _horizontal = mutableStateOf(0)

    // Exponera dessa värden som oföränderliga
    val vertical: State<Int> get() = _vertical
    val horizontal: State<Int> get() = _horizontal

    /**
     * Attempts to establish a connection to the TCP server.
     *
     * On success, updates connection state and begins listening for incoming messages.
     */
    fun connect() {
        viewModelScope.launch {
            val portNumber = serverPort.toIntOrNull() ?: return@launch

            tcpClient = TcpClient(serverIp, portNumber)
            if (tcpClient?.connect() == true) {
                connectionStatus = "Connected to $serverIp:$serverPort"
                isConnected = true
                Log.d(LOG_TAG, "connected")
                receiveMessage()
            } else {
                connectionStatus = "Connection failed"
                isConnected = false
                Log.d(LOG_TAG, "disconnected")
            }
        }
    }

    /**
     * Closes the TCP connection and resets connection state.
     */
    fun disconnect() {
        viewModelScope.launch {
            tcpClient?.close()
            connectionStatus = "Disconnected"
            isConnected = false
        }
    }

    /**
     * Sends the current message to the server.
     *
     * If the send fails, updates the UI state to reflect the error.
     */
    fun sendMessage(message: String) {
        if (message.isNotEmpty()) {
            viewModelScope.launch {
                val response = tcpClient?.sendMessage(message)
                if (response == true) {
                    // Message sent successfully, but no immediate feedback
                } else {
                    responseText = "No response or connection lost"
                    isConnected = false
                    connectionStatus = "Connection lost"
                }
            }
        }
    }

    /**
     * Continuously receives parking spot data from the server.
     *
     * Parses each received JSON message into a [ParkingSpot] object
     * and updates the spot list.
     */
    fun receiveMessage() {
        viewModelScope.launch {
            Log.d(LOG_TAG, "start receiving messages")

            while (isConnected) {
                try {
                    val parkingSpots = mutableListOf<ParkingSpot>()

                    for (i in 1..numberOfParkingSpots) {
                        val json = tcpClient?.receiveMessage()
                        Log.d(LOG_TAG, json ?: "null json received")

                        if (json != null) {
                            try {
                                val spot = Gson().fromJson(json, ParkingSpot::class.java)
                                parkingSpots.add(spot)
                            } catch (e: Exception) {
                                Log.e(LOG_TAG, "JSON parse failed: ${e.message}")
                            }
                        } else {
                            throw Exception("Received null from server")
                        }
                    }

                    if (parkingSpots.size == numberOfParkingSpots) {
                        _spots.value = parkingSpots

                        val sent = tcpClient?.sendMessage("ok") ?: false
                        if (!sent) throw Exception("Failed to send OK to server")
                    }

                    delay(500) // avoid tight loop
                } catch (e: Exception) {
                    Log.e(LOG_TAG, "Error in receiveMessage loop: ${e.message}")
                    connectionStatus = "Connection lost"
                    isConnected = false
                    responseText = "Disconnected: ${e.message}"
                    tcpClient?.close()
                    break
                }
            }
        }
    }

    // **Ny funktion för att uppdatera riktningarna**
    fun updateDirection(vertical: Int, horizontal: Int) {
        _vertical.value = vertical
        _horizontal.value = horizontal

        // Skicka meddelande med de uppdaterade värdena
        sendMessage("Car;{\"ver\":${_vertical.value},\"hor\":${_horizontal.value}}")
        _vertical.value = 0
        _horizontal.value = 0

    }
}
