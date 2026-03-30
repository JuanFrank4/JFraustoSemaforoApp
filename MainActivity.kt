package com.example.semaforoapp

import android.R
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothSocket
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.DefaultShadowColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.semaforoapp.ui.theme.SemaforoAppTheme
import java.io.IOException
import java.util.UUID

class MainActivity : ComponentActivity() {
    private val myUUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")    // Creamos valor para UUID
    private var btSocket : BluetoothSocket? = null  // creamos objeto bluetooth socket
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SemaforoAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    semaforo(
                        onConnect = { connectBT("Rick") },
                        onSend = {dato -> sendData(dato)},
                        offConnect = { DestroyAll("Rick") }
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun connectBT(deviceName: String): Boolean {
        val btManager = getSystemService(BluetoothManager::class.java)
        val btAdapter: BluetoothAdapter? = btManager?.adapter
        if (btAdapter == null) {
            Toast.makeText(this, "Bluetooth no disponible", Toast.LENGTH_SHORT).show()
            return false
        }
        val device = btAdapter.bondedDevices.firstOrNull { it.name == deviceName }
        if (device == null) {
            Toast.makeText(this, "Dispositivo '$deviceName' no encontrado. Vincúlalo primero.", Toast.LENGTH_LONG).show()
            return false
        }
        return try {
            btSocket = device.createRfcommSocketToServiceRecord(myUUID)
            btSocket?.connect()
            Toast.makeText(this, "Conectado a $deviceName", Toast.LENGTH_SHORT).show()
            true
        } catch (e: IOException) {
            Toast.makeText(this, "Error al conectar: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }

    private fun sendData(value:String){
        btSocket?.outputStream?.write(value.toByteArray())
    }

    override fun onDestroy() {
        super.onDestroy()
        btSocket?.close()
        btSocket = null
    }
    private fun DestroyAll(deviceName: String) : Boolean {
        onDestroy()
        Toast.makeText(this, "$deviceName desconectado", Toast.LENGTH_SHORT).show()
        return false
    }
}

@Composable
fun semaforo(
    onConnect : () -> Boolean,
    onSend : (String) -> Unit,
    offConnect : () -> Boolean
) {
    var isConnected by remember {
        mutableStateOf(false)
    }
    val sem_size : Dp = 120.dp

    var greenState by remember {
        mutableStateOf(false)
    }
    var yellowState by remember {
        mutableStateOf(false)
    }
    var redState by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(all = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "SemaforApp",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(top = 20.dp)
        )
        Text(
            modifier = Modifier.padding(top = 10.dp),
            text = if(isConnected) "Modulo Rick conectado" else "Modulo Rick desconectado",
            color = if(isConnected) Color.Blue else Color.Red
        )
        if(!isConnected){
            Button(
                onClick = {
                    isConnected = onConnect()
                },
                modifier = Modifier
                    .padding(top = 10.dp),
                colors = ButtonDefaults.buttonColors(Color.Cyan)
            ) {
                Text(
                    text = "Conectar",
                    color = Color.Black
                )
            }
        } else {
            OutlinedButton(
                onClick = {
                    onSend("0")
                    greenState = false
                    yellowState = false
                    redState = false
                    isConnected = offConnect()
                },
                modifier = Modifier
                    .padding(top = 10.dp)
            ) {
                Text("Desconectar")
            }
        }

        Box(
            modifier = Modifier
                .padding(top = 10.dp, bottom = 20.dp)
                .padding(horizontal = 20.dp)
                .fillMaxSize()
                .background(Color.DarkGray)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center

            ) {
                Box( // Green light
                    modifier = Modifier
                        .size(sem_size)
                        .clip(CircleShape)
                        .background(if(greenState) Color.Green else Color.Gray)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            onSend("1")
                            greenState = true
                        },
                        modifier = Modifier
                            .padding(vertical = 10.dp, horizontal = 5.dp),
                        colors = ButtonDefaults.buttonColors(Color.Green)
                    ) {
                        Text(
                            text = "ON",
                            color = Color.White
                        )
                    }
                    Button(
                        onClick = {
                            onSend("2")
                            greenState = false
                        },
                        modifier = Modifier
                            .padding(vertical = 10.dp, horizontal = 5.dp),
                        colors = ButtonDefaults.buttonColors(Color.Red)
                    ) {
                        Text("OFF")
                    }
                }
                Box( // Yellow light
                    modifier = Modifier
                        .size(sem_size)
                        .clip(CircleShape)
                        .background(if (yellowState) Color.Yellow else Color.Gray)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            onSend("3")
                            yellowState = true
                        },
                        modifier = Modifier
                            .padding(vertical = 10.dp, horizontal = 5.dp),
                        colors = ButtonDefaults.buttonColors(Color.Green)
                    ) {
                        Text(
                            text = "ON",
                            color = Color.White
                        )
                    }
                    Button(
                        onClick = {
                            onSend("4")
                            yellowState = false
                        },
                        modifier = Modifier
                            .padding(vertical = 10.dp, horizontal = 5.dp),
                        colors = ButtonDefaults.buttonColors(Color.Red)
                    ) {
                        Text("OFF")
                    }
                }
                Box( // Red light
                    modifier = Modifier
                        .size(sem_size)
                        .clip(CircleShape)
                        .background(if(redState) Color.Red else Color.Gray)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = {
                            onSend("5")
                            redState = true
                        },
                        modifier = Modifier
                            .padding(vertical = 10.dp, horizontal = 5.dp),
                        colors = ButtonDefaults.buttonColors(Color.Green)
                    ) {
                        Text(
                            text = "ON",
                            color = Color.White
                        )
                    }
                    Button(
                        onClick = {
                            onSend("6")
                            redState = false
                        },
                        modifier = Modifier
                            .padding(vertical = 10.dp, horizontal = 5.dp),
                        colors = ButtonDefaults.buttonColors(Color.Red)
                    ) {
                        Text("OFF")
                    }
                }
            }

        }

    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)

@Composable
fun semaforoPreview(){

}