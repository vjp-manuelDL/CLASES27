package com.example.gbfd

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.example.gbfd.ui.theme.GbfdTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GbfdTheme {
                ActionCall()

            }
        }

    }


}

fun realizarLlamada(context: Context) {
    val intentarllamar = Intent(Intent.ACTION_CALL).apply {
        data = "tel:646861657".toUri()
    }
    context.startActivity(intentarllamar)
}

@Composable
fun ActionCall() {
    val context = LocalContext.current

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    )
    { permisoConcedido ->
        if (permisoConcedido) {
            realizarLlamada(context)
        } else {
            Toast.makeText(
                context,
                "No se ha concedido permiso",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            onClick = {
                if (ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CALL_PHONE
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    realizarLlamada(context)
                } else {
                    permisoLauncher.launch(Manifest.permission.CALL_PHONE)
                }
            }
        ) {
            Text(text = "LLAMAR")
        }
    }
}

