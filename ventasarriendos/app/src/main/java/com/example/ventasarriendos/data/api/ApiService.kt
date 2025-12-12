package com.example.ventasarriendos.data.api

import com.example.ventasarriendos.data.api.models.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {


    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun registrarUsuario(@Body request: RegistroRequest): Response<AuthResponse>


    @GET("productos")
    suspend fun obtenerProductos(): Response<List<ProductoResponse>>

    @GET("productos/stock")
    suspend fun obtenerProductosConStock(): Response<List<ProductoResponse>>

    @GET("productos/{id}")
    suspend fun obtenerProducto(@Path("id") id: Int): Response<ProductoResponse>

    @POST("productos")
    suspend fun crearProducto(@Body producto: ProductoRequest): Response<ProductoResponse>

    @PUT("productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Int, @Body producto: ProductoRequest): Response<ProductoResponse>

    @DELETE("productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int): Response<Void>

    @POST("productos/{id}/reducir-stock")
    suspend fun reducirStock(@Path("id") id: Int): Response<Void>


    @GET("pedidos")
    suspend fun obtenerPedidos(): Response<List<PedidoResponse>>

    @GET("pedidos/usuario/{email}")
    suspend fun obtenerPedidosPorUsuario(@Path("email") email: String): Response<List<PedidoResponse>>

    @GET("pedidos/{id}")
    suspend fun obtenerPedido(@Path("id") id: Int): Response<PedidoResponse>

    @POST("pedidos")
    suspend fun crearPedido(@Body pedido: PedidoRequest): Response<PedidoResponse>

    @DELETE("pedidos/{id}")
    suspend fun eliminarPedido(@Path("id") id: Int): Response<Void>

    @GET("servicios")
    suspend fun obtenerServicios(): Response<List<ServicioResponse>>

    @GET("servicios/{id}")
    suspend fun obtenerServicio(@Path("id") id: Int): Response<ServicioResponse>

    @POST("servicios")
    suspend fun crearServicio(@Body servicio: ServicioRequest): Response<ServicioResponse>

    @PUT("servicios/{id}")
    suspend fun actualizarServicio(@Path("id") id: Int, @Body servicio: ServicioRequest): Response<ServicioResponse>

    @DELETE("servicios/{id}")
    suspend fun eliminarServicio(@Path("id") id: Int): Response<Void>

    @GET("arriendos")
    suspend fun obtenerArriendos(): Response<List<ArriendoResponse>>

    @GET("arriendos/{id}")
    suspend fun obtenerArriendo(@Path("id") id: Int): Response<ArriendoResponse>

    @POST("arriendos")
    suspend fun crearArriendo(@Body arriendo: ArriendoRequest): Response<ArriendoResponse>

    @PUT("arriendos/{id}")
    suspend fun actualizarArriendo(@Path("id") id: Int, @Body arriendo: ArriendoRequest): Response<ArriendoResponse>

    @DELETE("arriendos/{id}")
    suspend fun eliminarArriendo(@Path("id") id: Int): Response<Void>
    @GET("usuarios/{id}")
    suspend fun obtenerUsuario(@Path("id") id: Int): Response<UsuarioResponse>


}