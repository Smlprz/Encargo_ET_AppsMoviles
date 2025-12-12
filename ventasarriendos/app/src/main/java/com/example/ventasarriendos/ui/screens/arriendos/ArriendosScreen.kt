package com.example.ventasarriendos.ui.screens.arriendos

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.ventasarriendos.data.model.Arriendo
import com.example.ventasarriendos.data.repository.UsuarioRepository
import com.example.ventasarriendos.ui.viewmodels.ArriendoViewModel
import com.example.ventasarriendos.ui.viewmodels.ArriendoViewModelFactory
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArriendosScreen(navController: NavController) {
    val context = LocalContext.current
    val arriendoViewModel: ArriendoViewModel = viewModel(
        factory = ArriendoViewModelFactory(context)
    )
    val usuarioRepository = remember { UsuarioRepository.getInstance(context) }
    val coroutineScope = rememberCoroutineScope()

    val arriendos by arriendoViewModel.arriendos.collectAsState(initial = emptyList())
    val error by arriendoViewModel.error.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var editingArriendo by remember { mutableStateOf<Arriendo?>(null) }
    var esAdmin by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        esAdmin = usuarioRepository.esAdministrador()
    }

    if (error != null) {
        LaunchedEffect(error) {
            // Mostrar snackbar o manejar error
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Ítems en Arriendo") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            if (esAdmin) {
                FloatingActionButton(
                    onClick = {
                        editingArriendo = null
                        showDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Text("+")
                }
            }
        }
    ) { padding ->
        if (arriendos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay ítems en arriendo disponibles")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(arriendos) { arriendo ->
                    TarjetaArriendo(
                        arriendo = arriendo,
                        esAdmin = esAdmin,
                        onEdit = {
                            editingArriendo = arriendo
                            showDialog = true
                        },
                        onDelete = {
                            coroutineScope.launch {
                                arriendoViewModel.eliminarArriendo(arriendo.id)
                            }
                        }
                    )
                }
            }
        }

        if (showDialog) {
            DialogoArriendo(
                arriendo = editingArriendo,
                onDismiss = { showDialog = false },
                onConfirm = { arriendo ->
                    coroutineScope.launch {
                        if (editingArriendo == null) {
                            arriendoViewModel.agregarArriendo(arriendo)
                        } else {
                            arriendoViewModel.actualizarArriendo(arriendo)
                        }
                    }
                    showDialog = false
                }
            )
        }
    }
}

@Composable
fun TarjetaArriendo(
    arriendo: Arriendo,
    esAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(arriendo.nombre, style = MaterialTheme.typography.titleMedium)
            Text("${formatToCLP(arriendo.precioPorDia)} por día", style = MaterialTheme.typography.bodyMedium)
            Text(arriendo.descripcion ?: "", style = MaterialTheme.typography.bodySmall)

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (arriendo.disponible) "Disponible" else "No disponible",
                    color = if (arriendo.disponible) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(8.dp))

            if (esAdmin) {
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onEdit) {
                        Text("Editar")
                    }
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Eliminar")
                    }
                }
            }
        }
    }
}

@Composable
fun DialogoArriendo(
    arriendo: Arriendo?,
    onDismiss: () -> Unit,
    onConfirm: (Arriendo) -> Unit
) {
    var nombre by remember { mutableStateOf(arriendo?.nombre ?: "") }
    var precio by remember { mutableStateOf(arriendo?.precioPorDia?.toString() ?: "") }
    var descripcion by remember { mutableStateOf(arriendo?.descripcion ?: "") }
    var disponible by remember { mutableStateOf(arriendo?.disponible ?: true) }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (arriendo == null) "Nuevo Ítem" else "Editar Ítem") },
        text = {
            Column {
                if (error.isNotEmpty()) {
                    Text(error, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                }

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; error = "" },
                    label = { Text("Nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it; error = "" },
                    label = { Text("Precio por día") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it; error = "" },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = disponible,
                        onCheckedChange = { disponible = it }
                    )
                    Text("Disponible")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    nombre.isBlank() -> error = "Nombre requerido"
                    precio.isBlank() -> error = "Precio requerido"
                    precio.toDoubleOrNull() == null -> error = "Precio debe ser número"
                    else -> {
                        val newArriendo = Arriendo(
                            id = arriendo?.id ?: 0,
                            nombre = nombre,
                            precioPorDia = precio.toDouble(),
                            descripcion = descripcion,
                            disponible = disponible
                        )
                        onConfirm(newArriendo)
                    }
                }
            }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

fun formatToCLP(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
    return format.format(value)
}
