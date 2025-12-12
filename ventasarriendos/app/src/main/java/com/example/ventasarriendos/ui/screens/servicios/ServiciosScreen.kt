package com.example.ventasarriendos.ui.screens.servicios

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ventasarriendos.data.model.Servicio
import com.example.ventasarriendos.data.repository.ServicioRepository
import com.example.ventasarriendos.data.repository.UsuarioRepository
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiciosScreen(navController: NavController) {
    val context = LocalContext.current
    val servicioRepository = remember { ServicioRepository.getInstance(context) }
    val usuarioRepository = remember { UsuarioRepository.getInstance(context) }
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var servicios by remember { mutableStateOf<List<Servicio>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showDialog by remember { mutableStateOf(false) }
    var editingServicio by remember { mutableStateOf<Servicio?>(null) }
    var esAdmin by remember { mutableStateOf(false) }

    // Cargar datos al iniciar
    LaunchedEffect(Unit) {
        try {
            esAdmin = usuarioRepository.esAdministrador()
            servicios = servicioRepository.obtenerServicios()
        } catch (e: Exception) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Error al cargar servicios: ${e.message}")
            }
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Servicios") },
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
                        editingServicio = null
                        showDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar servicio", tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (servicios.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No hay servicios disponibles",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(servicios) { servicio ->
                        TarjetaServicio(
                            servicio = servicio,
                            esAdmin = esAdmin,
                            onEdit = {
                                editingServicio = servicio
                                showDialog = true
                            },
                            onDelete = {
                                coroutineScope.launch {
                                    val deleted = servicioRepository.eliminarServicio(servicio.id)
                                    if (deleted) {
                                        servicios = servicios.filter { it.id != servicio.id }
                                        snackbarHostState.showSnackbar("🗑️ ${servicio.nombre} eliminado")
                                    } else {
                                        snackbarHostState.showSnackbar("❌ Error al eliminar ${servicio.nombre}")
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        // Diálogo para crear/editar servicio
        if (showDialog) {
            DialogoServicio(
                servicio = editingServicio,
                onDismiss = { showDialog = false },
                onConfirm = { nombre, precio, descripcion, duracion ->
                    coroutineScope.launch {
                        try {
                            val esNuevo = editingServicio == null
                            
                            // Generar ID si es necesario (simple lógica local, idealmente el backend lo hace)
                            val id = if (esNuevo) {
                                (servicios.maxOfOrNull { it.id } ?: 0) + 1
                            } else {
                                editingServicio!!.id
                            }

                            val servicioGestionado = Servicio(
                                id = id,
                                nombre = nombre,
                                precio = precio,
                                descripcion = descripcion,
                                duracion = duracion
                            )

                            val success = if (esNuevo) {
                                servicioRepository.crearServicio(servicioGestionado)
                            } else {
                                servicioRepository.actualizarServicio(servicioGestionado)
                            }

                            if (success) {
                                if (esNuevo) {
                                    servicios = servicios + servicioGestionado
                                } else {
                                    servicios = servicios.map { if (it.id == servicioGestionado.id) servicioGestionado else it }
                                }
                                snackbarHostState.showSnackbar(
                                    if (esNuevo) "✅ ${servicioGestionado.nombre} agregado" else "✏️ ${servicioGestionado.nombre} actualizado"
                                )
                                showDialog = false
                            } else {
                                snackbarHostState.showSnackbar("❌ Error al guardar servicio")
                            }
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("Error: ${e.message}")
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun TarjetaServicio(
    servicio: Servicio,
    esAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    servicio.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "$${String.format("%.0f", servicio.precio)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                "⏱️ ${servicio.duracion}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Text(
                servicio.descripcion ?: "Sin descripción",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            if (esAdmin) {
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Filled.Edit, "Editar", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, "Eliminar", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
fun DialogoServicio(
    servicio: Servicio?,
    onDismiss: () -> Unit,
    onConfirm: (nombre: String, precio: Double, descripcion: String, duracion: String) -> Unit
) {
    var nombre by remember { mutableStateOf(servicio?.nombre ?: "") }
    var precio by remember { mutableStateOf(servicio?.precio?.toString() ?: "") }
    var descripcion by remember { mutableStateOf(servicio?.descripcion ?: "") }
    var duracion by remember { mutableStateOf(servicio?.duracion ?: "") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (servicio == null) "Nuevo Servicio" else "Editar Servicio") },
        text = {
            Column {
                if (error.isNotEmpty()) {
                    Text(
                        error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; error = "" },
                    label = { Text("Nombre") },
                    isError = error.isNotEmpty() && nombre.isEmpty(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it; error = "" },
                    label = { Text("Precio") },
                    isError = error.isNotEmpty() && (precio.isEmpty() || precio.toDoubleOrNull() == null),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = duracion,
                    onValueChange = { duracion = it; error = "" },
                    label = { Text("Duración (ej. 1 hora)") },
                    isError = error.isNotEmpty() && duracion.isEmpty(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it; error = "" },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val precioDouble = precio.toDoubleOrNull()
                when {
                    nombre.isBlank() -> error = "Nombre requerido"
                    precio.isBlank() || precioDouble == null -> error = "Precio inválido"
                    duracion.isBlank() -> error = "Duración requerida"
                    else -> {
                        onConfirm(nombre, precioDouble, descripcion, duracion)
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
