package com.example.client

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.client.ui.theme.CalcuatorServiceClientTheme
import com.example.demo.ICalculator

class MainActivity : ComponentActivity() {
    private var calculatorService by mutableStateOf<ICalculator?>(null)
    private var isBound by mutableStateOf(false)

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            calculatorService = ICalculator.Stub.asInterface(service)
            isBound = true
            Toast.makeText(this@MainActivity, "Connected to Calculator Service", Toast.LENGTH_SHORT).show()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            calculatorService = null
            isBound = false
            Toast.makeText(this@MainActivity, "Disconnected from Calculator Service", Toast.LENGTH_SHORT).show()
        }
    }

    private inner class ServiceHandler(looper: Looper) : Handler(looper) {
        override fun handleMessage(msg: Message) {
            val taskName = msg.obj as? String ?: "Unknown Task"
            Log.d("MyBoundService", "Processing task: $taskName on thread: ${Thread.currentThread().name}")

            // Simulate long-running work
            try {
                Thread.sleep(2000)
            } catch (e: InterruptedException) {
                Log.e("MyBoundService", "Task interrupted", e)
            }

            Log.d("MyBoundService", "Task completed: $taskName")
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        bindCalculatorService()
        setContent {
            CalcuatorServiceClientTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorUI(
                        calculatorService = calculatorService,
                        isBound = isBound,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    private fun bindCalculatorService() {
        val intent = Intent("com.example.demo.ICalculator")
        intent.setPackage("com.example.demo")
        val success = bindService(intent, connection, Context.BIND_AUTO_CREATE)

        if (!success) {
            Toast.makeText(this, "Failed to bind to service", Toast.LENGTH_SHORT).show()
            Log.d("CalculatorDemo", "Bind Unsuccessful");
        }
        else
            Log.d("CalculatorDemo", "Bind Successful");
    }

    private inner class ServiceHandler(looper: Looper) : Handler(looper) {
        override fun handleMessage(msg: Message) {
            val taskName = msg.obj as? String ?: "Unknown Task"
            Log.d("MyBoundService", "Processing task: $taskName on thread: ${Thread.currentThread().name}")

            // Simulate long-running work
            try {
                Thread.sleep(2000)
            } catch (e: InterruptedException) {
                Log.e("MyBoundService", "Task interrupted", e)
            }

            Log.d("MyBoundService", "Task completed: $taskName")
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }
}

@Composable
fun CalculatorUI(calculatorService: ICalculator?, isBound: Boolean, modifier: Modifier = Modifier) {
    var num1 by remember { mutableStateOf("") }
    var num2 by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("Result: ") }
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = num1,
            onValueChange = { num1 = it },
            label = { Text("Number 1") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = num2,
            onValueChange = { num2 = it },
            label = { Text("Number 2") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    if (isBound && calculatorService != null) {
                        try {
                            val a = num1.toIntOrNull() ?: 0
                            val b = num2.toIntOrNull() ?: 0
                            result = "Result: ${calculatorService.add(a, b)}"
                            Log.d("CalculatorDemo", "Add Operation");
                        } catch (e: Exception) {
                            result = "Error: ${e.message}"
                        }
                    } else {
                        Toast.makeText(context, "Service not bound", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Add")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (isBound && calculatorService != null) {
                        try {
                            val a = num1.toIntOrNull() ?: 0
                            val b = num2.toIntOrNull() ?: 0
                            result = "Result: ${calculatorService.subtract(a, b)}"
                            Log.d("CalculatorDemo", "Subtract Operation");
                        } catch (e: Exception) {
                            result = "Error: ${e.message}"
                        }
                    } else {
                        Toast.makeText(context, "Service not bound", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Sub")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    if (isBound && calculatorService != null) {
                        try {
                            val a = num1.toIntOrNull() ?: 0
                            val b = num2.toIntOrNull() ?: 0
                            result = "Result: ${calculatorService.multiply(a, b)}"
                            Log.d("CalculatorDemo", "Multiply Operation");
                        } catch (e: Exception) {
                            result = "Error: ${e.message}"
                        }
                    } else {
                        Toast.makeText(context, "Service not bound", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Mul")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    if (isBound && calculatorService != null) {
                        try {
                            val a = num1.toIntOrNull() ?: 0
                            val b = num2.toIntOrNull() ?: 0
                            result = "Result: ${calculatorService.divide(a, b)}"
                            Log.d("CalculatorDemo", "Divide Operation");
                        } catch (e: Exception) {
                            result = "Error: ${e.message}"
                        }
                    } else {
                        Toast.makeText(context, "Service not bound", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Div")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(text = result)
    }
}
