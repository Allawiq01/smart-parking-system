package com.example.parckingclient.model

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket



/**
 * A simple TCP client for connecting, sending, and receiving messages over a socket.
 *
 * @param serverIp IP address of the server to connect to.
 * @param serverPort Port number of the server.
 * @param connectionTimeOutMs Socket timeout in milliseconds (default is 5000ms).
 *
 * @author Bilal Al Jandly
 */
class TcpClient(
    private val serverIp: String,
    private val serverPort: Int,
    private val connectionTimeOutMs: Int = 5000
) {

    private var socket: Socket? = null
    private var reader: BufferedReader? = null
    private var writer: PrintWriter? = null

    private val clientScope = CoroutineScope(Dispatchers.IO)
    private var keepAliveJob: Job? = null

    /**
     * Establishes a connection to the server.
     *
     * @return `true` if the connection is successful, `false` otherwise.
     * @author Bilal Al Jandly
     */
    suspend fun connect(): Boolean = withContext(Dispatchers.IO) {
        try {
            val connectedSocket = Socket(serverIp, serverPort)
            socket = connectedSocket

            reader = BufferedReader(InputStreamReader(connectedSocket.getInputStream()))
            writer = PrintWriter(connectedSocket.getOutputStream(), true)

            sendMessage("App")

            startKeepAlive()
            true
        } catch (e: Exception) {
            close()
            false
        }
    }

    /**
     * Closes the socket connection and associated streams.
     * @author Bilal Al Jandly
     */
    suspend fun close() = withContext(Dispatchers.IO) {
        try {
            keepAliveJob?.cancel()
            reader?.close()
            writer?.close()
            socket?.close()
        } catch (e: Exception) {
            // Silent fail
        } finally {
            socket = null
            reader = null
            writer = null
        }
    }

    /**
     * Sends a message to the server.
     *
     * @param message The message string to send.
     * @return `true` if the message was sent successfully, `false` otherwise.
     * @author Bilal Al Jandly
     */
    suspend fun sendMessage(message: String): Boolean = withContext(Dispatchers.IO) {
        try {
            if (socket?.isConnected == true && !socket?.isClosed!!) {
                writer?.println(message)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            close()
            false
        }
    }

    /**
     * Receives a message from the server.
     *
     * @return The received message as a `String`, or `null` if none was received.
     * @author Bilal Al Jandly
     */
    suspend fun receiveMessage(): String? = withContext(Dispatchers.IO) {
        try {
            if (socket?.isConnected == true && !socket?.isClosed!!) {
                reader?.readLine()
            } else {
                null
            }
        } catch (e: Exception) {
            close()
            null
        }
    }

    private fun startKeepAlive() {
        keepAliveJob?.cancel()
        keepAliveJob = clientScope.launch {
            while (true) {
                sendMessage("still alive!")
                delay(2000)
            }
        }
    }
}
