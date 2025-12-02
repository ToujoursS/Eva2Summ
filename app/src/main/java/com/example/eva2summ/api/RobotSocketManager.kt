package com.example.eva2summ.api

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket

object RobotSocketManager {
    private const val TAG = "RobotSocketManager"
    private const val SOCKET_PORT = 8080

    private var socket: Socket? = null
    private var writer: PrintWriter? = null
    private var reader: BufferedReader? = null

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()

    private val _distance = MutableStateFlow(-1) // -1 indica que no hay datos
    val distance = _distance.asStateFlow()

    fun connect(ip: String) {
        scope.launch {
            try {
                if (socket?.isConnected == true) {
                    disconnect()
                }
                Log.d(TAG, "Conectando a $ip:$SOCKET_PORT...")
                val newSocket = Socket(ip, SOCKET_PORT)
                socket = newSocket
                // Usamos autoFlush = true para que PrintWriter envíe los datos inmediatamente
                writer = PrintWriter(newSocket.getOutputStream(), true)
                reader = BufferedReader(InputStreamReader(newSocket.getInputStream()))

                _isConnected.value = true
                Log.d(TAG, "Conectado.")

                listenForData()

            } catch (e: Exception) {
                Log.e(TAG, "Error al conectar: ${e.message}")
                _isConnected.value = false
            }
        }
    }

    private fun listenForData() {
        scope.launch {
            Log.d(TAG, "Empezando a escuchar datos del robot...")
            while (_isConnected.value) {
                try {
                    val line = reader?.readLine()
                    if (line == null) {
                        Log.d(TAG, "El robot cerró la conexión.")
                        disconnect()
                        break
                    }

                    Log.d(TAG, "Línea recibida: '$line'")

                    if (line.startsWith("D:")) {
                        val distValue = line.substring(2).trim().toIntOrNull()
                        if (distValue != null) {
                            _distance.value = distValue
                        } else {
                            Log.w(TAG, "No se pudo parsear el número desde la línea: '$line'")
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error al leer datos: ${e.message}")
                    disconnect()
                }
            }
            Log.d(TAG, "Se detuvo la escucha de datos.")
        }
    }
    
    private fun send(data: String) {
        scope.launch {
            if (_isConnected.value && writer != null) {
                try {
                    writer?.println(data) // Usamos println para enviar una línea completa
                } catch (e: Exception) {
                    Log.e(TAG, "Error al enviar datos '$data': ${e.message}")
                }
            } else {
                Log.w(TAG, "No se puede enviar, no hay conexión.")
            }
        }
    }

    fun sendCommand(command: Char) {
        send(command.toString())
    }

    fun sendMessage(message: String) {
        // El formato M:[texto] como se especificó en el protocolo
        val commandString = "M:$message"
        send(commandString)
    }

    fun disconnect() {
        if (!_isConnected.value && socket == null) return

        _isConnected.value = false
        try {
            socket?.close()
            writer?.close()
            reader?.close()
            socket = null
            writer = null
            reader = null
            _distance.value = -1
            Log.d(TAG, "Desconectado.")
        } catch (e: Exception) {
            Log.e(TAG, "Error al desconectar: ${e.message}")
        }
    }
}
