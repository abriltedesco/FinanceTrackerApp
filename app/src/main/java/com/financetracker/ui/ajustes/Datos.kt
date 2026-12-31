package com.financetracker.ui.ajustes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.financetracker.R
import java.time.LocalDate

/** Abre el selector de archivos para elegir dónde guardar la exportación. */
@Composable
fun elegirExportacion(datos: DatosViewModel): () -> Unit {
    val resolver = LocalContext.current.contentResolver
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri -> if (uri != null) datos.export { resolver.openOutputStream(uri, "wt") } }
    return { launcher.launch("financetracker-${LocalDate.now()}.json") }
}

@Composable
fun elegirImportacion(datos: DatosViewModel): () -> Unit {
    val resolver = LocalContext.current.contentResolver
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) datos.import { resolver.openInputStream(uri) }
    }
    // No todos los administradores de archivos reconocen el tipo de un .json.
    return { launcher.launch(arrayOf("*/*")) }
}

@Composable
fun DialogoErrorDatos(datos: DatosViewModel) {
    val error = datos.error ?: return
    val title = if (error == ErrorDatos.EXPORTAR) R.string.error_exportar_titulo else R.string.error_importar_titulo
    val text = when (error) {
        ErrorDatos.EXPORTAR -> R.string.error_exportar
        ErrorDatos.LEER -> R.string.error_leer
        ErrorDatos.NO_ES_COPIA -> R.string.error_no_es_copia
        ErrorDatos.VERSION -> R.string.error_version
        ErrorDatos.INVALIDO -> R.string.error_archivo_invalido
    }
    AlertDialog(
        onDismissRequest = datos::errorShown,
        title = { Text(stringResource(title), style = MaterialTheme.typography.titleLarge) },
        text = { Text(stringResource(text)) },
        confirmButton = { TextButton(onClick = datos::errorShown) { Text(stringResource(R.string.entendido)) } },
    )
}
