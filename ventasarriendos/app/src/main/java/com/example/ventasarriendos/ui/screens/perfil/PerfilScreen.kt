package com.example.ventasarriendos.ui.screens.perfil

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ventasarriendos.data.repository.UsuarioRepository
import com.example.ventasarriendos.data.repository.PedidoRepository
import com.example.ventasarriendos.data.repository.ProductoRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(navController: NavController) {
    val context = LocalContext.current
    val usuarioRepository = remember { UsuarioRepository.getInstance(context) }
    val pedidoRepository = remember { PedidoRepository.getInstance(context) }
    val productoRepository = remember { ProductoRepository.getInstance(context) }
    val coroutineScope = rememberCoroutineScope()

    var usuario by remember { mutableStateOf<com.example.ventasarriendos.data.model.Usuario?>(null) }
    var esAdmin by remember { mutableStateOf(false) }
    var pedidos by remember { mutableStateOf<List<com.example.ventasarriendos.data.model.Pedido>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var totalCompras by remember { mutableStateOf(0.0) }
    var itemsEnCarrito by remember { mutableStateOf(0) }

    // Cargar datos al iniciar
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                // Obtener usuario actual
                usuario = usuarioRepository.getUsuarioActual()

                // Verificar si es administrador
                esAdmin = usuarioRepository.esAdministrador()

                // Cargar pedidos del usuario si existe
                if (usuario != null) {
                    pedidos = pedidoRepository.obtenerPedidosPorUsuario(usuario!!.email)
                    totalCompras = pedidos.sumOf { it.total }
                }

                // Obtener items en carrito
                itemsEnCarrito = productoRepository.getCarrito().size
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mi Perfil") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                navigationIcon = {
                    IconButton(
                        onClick = { navController.popBackStack() }
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Tarjeta de información personal
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                "Información Personal",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            InfoRowPersonal(
                                icon = Icons.Default.Person,
                                label = "Nombre",
                                value = usuario?.nombre ?: "No disponible"
                            )

                            InfoRowPersonal(
                                icon = Icons.Default.Email,
                                label = "Email",
                                value = usuario?.email ?: "No disponible"
                            )

                            InfoRowPersonal(
                                icon = Icons.Default.Badge,
                                label = "Rol",
                                value = if (esAdmin) "Administrador" else "Cliente"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tarjeta de estadísticas
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                "Mis Estadísticas",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StatCard(
                                    title = "Pedidos",
                                    value = pedidos.size.toString(),
                                    modifier = Modifier.weight(1f)
                                )

                                StatCard(
                                    title = "Total Gastado",
                                    value = "$${String.format("%.0f", totalCompras)}",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StatCard(
                                    title = "En Carrito",
                                    value = itemsEnCarrito.toString(),
                                    modifier = Modifier.weight(1f)
                                )

                                StatCard(
                                    title = "Estado",
                                    value = if (esAdmin) "Admin" else "Activo",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tarjeta de acciones rápidas
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                "Acciones Rápidas",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            ActionButton(
                                text = "Ver Historial de Compras",
                                onClick = { navController.navigate("historial") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (!esAdmin) {
                                ActionButton(
                                    text = if (itemsEnCarrito > 0) "Ir al Carrito ($itemsEnCarrito)" else "Ver Carrito",
                                    onClick = { navController.navigate("carrito") },
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = MaterialTheme.colorScheme.secondary
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            ActionButton(
                                text = "Explorar Productos",
                                onClick = { navController.navigate("productos") },
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = MaterialTheme.colorScheme.tertiary
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = {
                                    // Para futura implementación: editar perfil
                                },
                                modifier = Modifier.fillMaxWidth(),
                                border = ButtonDefaults.outlinedButtonBorder
                            ) {
                                Text("Editar Información Personal")
                            }
                        }
                    }

                    // Panel para administradores
                    if (esAdmin) {
                        Spacer(modifier = Modifier.height(16.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    "🔧 Panel Administrador",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    "Tienes acceso completo para gestionar productos, servicios y ver todos los pedidos.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedButton(
                                        onClick = { navController.navigate("productos") },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Productos")
                                    }

                                    OutlinedButton(
                                        onClick = { navController.navigate("servicios") },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Servicios")
                                    }

                                    OutlinedButton(
                                        onClick = { navController.navigate("arriendos") },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Arriendos")
                                    }
                                }
                            }
                        }
                    }

                    // Espacio final
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun ActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor
        ),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun InfoRowPersonal(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }

    Divider(
        modifier = Modifier.padding(vertical = 4.dp),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    )
}

@Composable
fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )
        }
    }
}