package com.example.ventasarriendos.ui.screens.carrito

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ventasarriendos.data.model.Producto
import com.example.ventasarriendos.data.repository.ProductoRepository
import com.example.ventasarriendos.data.repository.PedidoRepository
import com.example.ventasarriendos.data.repository.UsuarioRepository
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(navController: NavController) {
    val context = LocalContext.current
    val productoRepository = remember { ProductoRepository.getInstance(context) }
    val pedidoRepository = remember { PedidoRepository.getInstance(context) }
    val usuarioRepository = remember { UsuarioRepository.getInstance(context) }
    val coroutineScope = rememberCoroutineScope()

    var carrito by remember { mutableStateOf(productoRepository.getCarrito()) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var showSuccessSnackbar by remember { mutableStateOf(false) }
    var showErrorSnackbar by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf("") }

    // Obtener usuario actual para el email
    var usuarioEmail by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val usuario = usuarioRepository.getUsuarioActual()
        usuarioEmail = usuario?.email ?: "cliente@tienda.com"
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Carrito de Compras") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        snackbarHost = {
            if (showSuccessSnackbar) {
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(
                            onClick = { showSuccessSnackbar = false }
                        ) {
                            Text("OK")
                        }
                    }
                ) {
                    Text(snackbarMessage)
                }
            }
            if (showErrorSnackbar) {
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(
                            onClick = { showErrorSnackbar = false }
                        ) {
                            Text("OK")
                        }
                    }
                ) {
                    Text(snackbarMessage, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (carrito.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "El carrito está vacío",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(carrito) { producto ->
                        CarritoItem(
                            producto = producto,
                            onRemove = {
                                productoRepository.removeFromCarrito(producto)
                                carrito = productoRepository.getCarrito()
                            }
                        )
                    }
                }

                Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Total: ${formatToCLP(productoRepository.getTotalCarrito())}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val productosSinStock = carrito.any { it.stock <= 0 }
                                if (productosSinStock) {
                                    snackbarMessage = "Algunos productos no tienen stock disponible"
                                    showErrorSnackbar = true
                                } else {
                                    showConfirmDialog = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = carrito.isNotEmpty()
                        ) {
                            Text("Confirmar Pedido")
                        }
                    }
                }
            }
        }

        if (showConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDialog = false },
                title = { Text("Confirmar Pedido") },
                text = {
                    Column {
                        Text("¿Estás seguro de confirmar el pedido?")
                        Spacer(Modifier.height(8.dp))
                        Text("Total: ${formatToCLP(productoRepository.getTotalCarrito())}")
                        Spacer(Modifier.height(8.dp))
                        Text("Productos: ${carrito.size}")
                        Text("Cliente: $usuarioEmail")
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                try {
                                    // Obtener IDs de productos y total
                                    val productoIds = carrito.map { it.id }
                                    val total = productoRepository.getTotalCarrito()

                                    // Crear pedido
                                    val pedido = pedidoRepository.crearPedido(
                                        usuarioEmail = usuarioEmail,
                                        productoIds = productoIds,
                                        total = total
                                    )

                                    if (pedido != null) {
                                        // Reducir stock para cada producto
                                        carrito.forEach { producto ->
                                            productoRepository.reducirStock(producto.id)
                                        }

                                        // Limpiar carrito
                                        productoRepository.clearCarrito()
                                        carrito = productoRepository.getCarrito()

                                        snackbarMessage = "✅ Pedido #${pedido.id} confirmado exitosamente"
                                        showSuccessSnackbar = true
                                    } else {
                                        snackbarMessage = "❌ Error al crear el pedido"
                                        showErrorSnackbar = true
                                    }

                                    showConfirmDialog = false
                                } catch (e: Exception) {
                                    snackbarMessage = "❌ Error: ${e.message}"
                                    showErrorSnackbar = true
                                    showConfirmDialog = false
                                }
                            }
                        }
                    ) {
                        Text("Confirmar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun CarritoItem(
    producto: Producto,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                Text("${formatToCLP(producto.precio)}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Stock: ${producto.stock}",
                    color = if (producto.stock == 0) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Button(
                onClick = onRemove,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Eliminar")
            }
        }
    }
}

fun formatToCLP(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
    return format.format(value)
}