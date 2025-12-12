package com.example.ventasarriendos.ui.screens.productos

import androidx.compose.foundation.clickable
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
import com.example.ventasarriendos.data.model.Producto
import com.example.ventasarriendos.data.repository.ProductoRepository
import com.example.ventasarriendos.data.repository.UsuarioRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosScreen(navController: NavController) {
    val context = LocalContext.current
    val productoRepository = remember { ProductoRepository.getInstance(context) }
    val usuarioRepository = remember { UsuarioRepository.getInstance(context) }
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var productos by remember { mutableStateOf<List<Producto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showDialog by remember { mutableStateOf(false) }
    var editingProducto by remember { mutableStateOf<Producto?>(null) }
    var esAdmin by remember { mutableStateOf(false) }

    // Cargar datos al iniciar
    LaunchedEffect(Unit) {
        try {
            esAdmin = usuarioRepository.esAdministrador()
            productos = productoRepository.getProductos()
        } catch (e: Exception) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Error al cargar productos: ${e.message}")
            }
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Productos") },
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
                        editingProducto = null
                        showDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar producto", tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (productos.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay productos disponibles", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    items(productos) { producto ->
                        TarjetaProducto(
                            producto = producto,
                            esAdmin = esAdmin,
                            onAddToCart = {
                                productoRepository.addToCarrito(producto)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("✅ ${producto.nombre} agregado al carrito")
                                }
                            },
                            onEdit = {
                                editingProducto = producto
                                showDialog = true
                            },
                            onDelete = {
                                coroutineScope.launch {
                                    if (productoRepository.removeProducto(producto)) {
                                        productos = productos.filter { it.id != producto.id }
                                        snackbarHostState.showSnackbar("🗑️ ${producto.nombre} eliminado")
                                    } else {
                                        snackbarHostState.showSnackbar("❌ Error al eliminar ${producto.nombre}")
                                    }
                                }
                            },
                            navController = navController
                        )
                    }
                }
            }
        }

        if (showDialog) {
            DialogoProducto(
                producto = editingProducto,
                onDismiss = { showDialog = false },
                onConfirm = { nombre, precio, stock, descripcion ->
                    coroutineScope.launch {
                        try {
                            val esNuevo = editingProducto == null
                            val productoGestionado = if (esNuevo) {
                                val newId = productoRepository.getNextId()
                                Producto(newId, nombre, precio, descripcion, stock)
                            } else {
                                editingProducto!!.copy(nombre = nombre, precio = precio, stock = stock, descripcion = descripcion)
                            }

                            val success = if (esNuevo) {
                                productoRepository.addProducto(productoGestionado)
                            } else {
                                productoRepository.updateProducto(productoGestionado)
                            }

                            if (success) {
                                if(esNuevo) {
                                    productos = productos + productoGestionado
                                } else {
                                    productos = productos.map { if(it.id == productoGestionado.id) productoGestionado else it }
                                }
                                snackbarHostState.showSnackbar(if (esNuevo) "✅ ${productoGestionado.nombre} agregado" else "✏️ ${productoGestionado.nombre} actualizado")
                                showDialog = false
                            } else {
                                snackbarHostState.showSnackbar("❌ Error al guardar producto")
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
fun TarjetaProducto(
    producto: Producto, esAdmin: Boolean, onAddToCart: () -> Unit,
    onEdit: () -> Unit, onDelete: () -> Unit, navController: NavController
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate("detalleProducto/${producto.id}") },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(producto.nombre, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text(
                    "$${String.format("%.0f", producto.precio)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                producto.descripcion, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp)
            )
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Stock: ${producto.stock}",
                    color = if (producto.stock == 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodySmall
                )
                Row {
                    Button(onClick = onAddToCart, enabled = producto.stock > 0) {
                        Text(if (producto.stock == 0) "Agotado" else "Agregar")
                    }
                    if (esAdmin) {
                        Spacer(modifier = Modifier.width(8.dp))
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
}

@Composable
fun DialogoProducto(
    producto: Producto?, onDismiss: () -> Unit,
    onConfirm: (nombre: String, precio: Double, stock: Int, descripcion: String) -> Unit
) {
    var nombre by remember { mutableStateOf(producto?.nombre ?: "") }
    var precio by remember { mutableStateOf(producto?.precio?.toString() ?: "") }
    var descripcion by remember { mutableStateOf(producto?.descripcion ?: "") }
    var stock by remember { mutableStateOf(producto?.stock?.toString() ?: "10") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (producto == null) "Nuevo Producto" else "Editar Producto") },
        text = {
            Column {
                if (error.isNotEmpty()) {
                    Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(bottom = 8.dp))
                }
                OutlinedTextField(
                    value = nombre, onValueChange = { nombre = it; error = "" },
                    label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = precio, onValueChange = { precio = it; error = "" },
                    label = { Text("Precio") }, modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = stock, onValueChange = { stock = it; error = "" },
                    label = { Text("Stock") }, modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = descripcion, onValueChange = { descripcion = it; error = "" },
                    label = { Text("Descripción") }, modifier = Modifier.fillMaxWidth(), maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val precioDouble = precio.toDoubleOrNull()
                val stockInt = stock.toIntOrNull()
                when {
                    nombre.isBlank() -> error = "Nombre requerido"
                    precio.isBlank() || precioDouble == null -> error = "Precio inválido"
                    stock.isBlank() || stockInt == null -> error = "Stock inválido"
                    descripcion.isBlank() -> error = "Descripción requerida"
                    else -> {
                        onConfirm(nombre, precioDouble, stockInt, descripcion)
                    }
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}