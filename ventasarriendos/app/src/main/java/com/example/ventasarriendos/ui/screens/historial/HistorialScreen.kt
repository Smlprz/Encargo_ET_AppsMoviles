package com.example.ventasarriendos.ui.screens.historial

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
import com.example.ventasarriendos.data.model.Pedido
import com.example.ventasarriendos.data.repository.UsuarioRepository
import com.example.ventasarriendos.ui.viewmodels.HistorialViewModel
import com.example.ventasarriendos.ui.viewmodels.HistorialViewModelFactory
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialScreen(navController: NavController) {
    val context = LocalContext.current
    val historialViewModel: HistorialViewModel = viewModel(
        factory = HistorialViewModelFactory(context)
    )

    val pedidos by historialViewModel.pedidos.collectAsState(initial = emptyList())
    val cargando by historialViewModel.cargando.collectAsState()
    val error by historialViewModel.error.collectAsState()

    // Cargar pedidos al iniciar
    LaunchedEffect(Unit) {
        historialViewModel.cargarPedidos()
    }

    if (error != null) {
        LaunchedEffect(error) {
            // Mostrar snackbar con error
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Historial de Pedidos")
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        if (cargando) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (pedidos.isEmpty()) {
            Box(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No hay pedidos registrados")
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(pedidos) { pedido ->
                    PedidoItem(pedido = pedido)
                }
            }
        }
    }
}

@Composable
fun PedidoItem(pedido: Pedido) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Pedido #${pedido.id}", style = MaterialTheme.typography.titleMedium)
            Text("Fecha: ${pedido.fecha ?: "No disponible"}", style = MaterialTheme.typography.bodySmall)
            Text("Cliente: ${pedido.usuarioEmail}", style = MaterialTheme.typography.bodySmall)
            Text("Total: ${formatToCLP(pedido.total)}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary)
        }
    }
}

fun formatToCLP(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
    return format.format(value)
}