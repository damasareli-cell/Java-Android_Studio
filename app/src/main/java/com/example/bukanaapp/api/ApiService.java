package com.example.bukanaapp.api;

import com.example.bukanaapp.model.Categoria;
import com.example.bukanaapp.model.ConfiguracionAcceso;
import com.example.bukanaapp.model.Factura;
import com.example.bukanaapp.model.LoginRequest;
import com.example.bukanaapp.model.LoginResponse;
import com.example.bukanaapp.model.Pedido;
import com.example.bukanaapp.model.PedidoSolicitud;
import com.example.bukanaapp.model.Producto;
import com.example.bukanaapp.model.RegistroClienteRespuesta;
import com.example.bukanaapp.model.RegistroClienteSolicitud;
import com.example.bukanaapp.model.RegistroPersonalSolicitud;
import com.example.bukanaapp.model.Repartidor;
import com.example.bukanaapp.model.ReservaSolicitud;
import com.example.bukanaapp.model.StripeIntentRespuesta;
import com.example.bukanaapp.model.UsuarioAdmin;
import com.example.bukanaapp.model.UsuarioPerfil;

import java.util.List;
import java.util.Map;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Part;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @POST("login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("registro")
    Call<RegistroClienteRespuesta> registrarCliente(@Body RegistroClienteSolicitud registroClienteSolicitud);

    @POST("registrar-personal")
    Call<RegistroClienteRespuesta> registrarPersonal(@Body RegistroPersonalSolicitud registroPersonalSolicitud);

    @GET("perfil/{dni}")
    Call<UsuarioPerfil> obtenerPerfil(@Path("dni") String dni);

    @POST("password/enviar-token")
    Call<RegistroClienteRespuesta> enviarTokenRecuperacion(@Body Map<String, String> body);

    @GET("usuarios")
    Call<List<UsuarioAdmin>> obtenerUsuariosPorRol(@Query("rol") String rol);

    @DELETE("usuarios/{dni}")
    Call<RegistroClienteRespuesta> eliminarUsuario(@Path("dni") String dni);

    @FormUrlEncoded
    @POST("soporte")
    Call<RegistroClienteRespuesta> enviarSoporte(@Field("identificador") String identificador);

    @GET("pedidos/pendientes")
    Call<List<Pedido>> getPedidosPendientes();

    @POST("reservas")
    Call<RegistroClienteRespuesta> realizarReserva(@Body ReservaSolicitud reservaSolicitud);

    @GET("repartidores/disponibles")
    Call<List<Repartidor>> getRepartidoresDisponibles();

    @FormUrlEncoded
    @POST("pedidos/asignar")
    Call<RegistroClienteRespuesta> asignarPedido(
            @Field("pedido_id") int pedidoId,
            @Field("repartidor_id") int repartidorId
    );

    @FormUrlEncoded
    @POST("pedidos/actualizar-estado")
    Call<RegistroClienteRespuesta> actualizarEstadoPedido(
            @Field("pedido_id") int pedidoId,
            @Field("estado") String estado
    );

    @GET("repartidor/{dni}/pedidos-asignados")
    Call<List<Pedido>> getPedidosAsignados(@Path("dni") String dni);

    @GET("repartidor/{dni}/historial-entregas")
    Call<List<Pedido>> getHistorialEntregas(@Path("dni") String dni);

    @FormUrlEncoded
    @POST("pedidos/entregado")
    Call<RegistroClienteRespuesta> marcarComoEntregado(@Field("pedido_id") int pedidoId);

    @POST("pedidos")
    Call<RegistroClienteRespuesta> realizarPedido(@Body PedidoSolicitud pedidoSolicitud);

    // NUEVO ENDPOINT PARA STRIPE
    @FormUrlEncoded
    @POST("pagos/stripe/intent")
    Call<StripeIntentRespuesta> crearPaymentIntent(@Field("total") double total);

    @GET("categorias")
    Call<List<Categoria>> getCategorias();

    @GET("productos")
    Call<List<Producto>> getProductos(@Query("solo_disponibles") String soloDisponibles);

    @Multipart
    @POST("productos")
    Call<RegistroClienteRespuesta> crearProductoConImagen(
            @Part("nombre") RequestBody nombre,
            @Part("descripcion") RequestBody descripcion,
            @Part("precio") RequestBody precio,
            @Part("stock") RequestBody stock,
            @Part("categoria_id") RequestBody categoriaId,
            @Part MultipartBody.Part foto,
            @Part("extras_ids") RequestBody extrasIds
    );

    @FormUrlEncoded
    @PUT("productos/{id}")
    Call<RegistroClienteRespuesta> actualizarProducto(
            @Path("id") int id,
            @Field("nombre") String nombre,
            @Field("descripcion") String descripcion,
            @Field("precio") String precio,
            @Field("stock") String stock,
            @Field("categoria_id") int idCategoria,
            @Field("extras_ids") String extrasIds
    );

    @DELETE("productos/{id}")
    Call<RegistroClienteRespuesta> eliminarProducto(@Path("id") int id);

    @POST("categorias")
    Call<RegistroClienteRespuesta> crearCategoria(@Body Categoria categoria);

    // Crear categoría con imagen (multipart)
    @Multipart
    @POST("categorias/con-imagen")
    Call<RegistroClienteRespuesta> crearCategoriaConImagen(
            @Part("nombre") RequestBody nombre,
            @Part("descripcion") RequestBody descripcion,
            @Part MultipartBody.Part foto
    );

    @PUT("categorias/{id}")
    Call<RegistroClienteRespuesta> actualizarCategoria(@Path("id") int id, @Body Categoria categoria);

    // Actualizar categoría con nueva imagen (multipart)
    @Multipart
    @POST("categorias/{id}/actualizar")
    Call<RegistroClienteRespuesta> actualizarCategoriaConImagen(
            @Path("id") int id,
            @Part("nombre") RequestBody nombre,
            @Part("descripcion") RequestBody descripcion,
            @Part MultipartBody.Part foto
    );

    @DELETE("categorias/{id}")
    Call<RegistroClienteRespuesta> eliminarCategoria(@Path("id") int id);


    @GET("cliente/{dni}/facturas")
    Call<List<Factura>> getHistorialFacturas(@Path("dni") String dni);

    @GET("factura/{id}")
    Call<Factura> getDetalleFactura(@Path("id") int id);

    @POST("password/enviar-otp")
    Call<RegistroClienteRespuesta> enviarOtp(@Body Map<String, String> body);

    @POST("password/validar-otp")
    Call<RegistroClienteRespuesta> validarOtp(@Body Map<String, String> body);

    @POST("password/reset-con-otp")
    Call<RegistroClienteRespuesta> resetConOtp(@Body Map<String, String> body);

    // Módulo de Control de Acceso Global con Modelo
    @GET("admin/configuracion-acceso")
    Call<ConfiguracionAcceso> obtenerConfiguracionAcceso();

    @POST("admin/actualizar-acceso")
    Call<RegistroClienteRespuesta> actualizarAcceso(@Body ConfiguracionAcceso body);

    @GET("cliente/{dni}/notificaciones")
    Call<List<com.example.bukanaapp.model.Notificacion>> getNotificaciones(@Path("dni") String dni);

    @FormUrlEncoded
    @POST("notificaciones/marcar-leida")
    Call<RegistroClienteRespuesta> marcarNotificacionLeida(@Field("id") int notificacionId);

    // --- MÓDULO DE COMPLEMENTOS (EXTRAS) ---
    @GET("complementos")
    Call<List<com.example.bukanaapp.model.Complemento>> getComplementos(
            @Query("categoria_id") Integer categoriaId,
            @Query("producto_id") Integer productoId
    );

    @Multipart
    @POST("complementos")
    Call<RegistroClienteRespuesta> crearComplemento(
            @Part("nombre") RequestBody nombre,
            @Part("precio") RequestBody precio,
            @Part MultipartBody.Part foto
    );

    @FormUrlEncoded
    @POST("complementos/{id}/actualizar")
    Call<RegistroClienteRespuesta> actualizarComplemento(
            @Path("id") int id,
            @Field("nombre") String nombre,
            @Field("precio") String precio
    );

    // Actualizar complemento incluyendo nueva imagen
    @Multipart
    @POST("complementos/{id}/actualizar")
    Call<RegistroClienteRespuesta> actualizarComplementoConImagen(
            @Path("id") int id,
            @Part("nombre") RequestBody nombre,
            @Part("precio") RequestBody precio,
            @Part MultipartBody.Part foto
    );

    @DELETE("complementos/{id}")
    Call<RegistroClienteRespuesta> eliminarComplemento(@Path("id") int id);


    @FormUrlEncoded
    @POST("categorias/asignar-extras")
    Call<RegistroClienteRespuesta> asignarExtrasACategoria(
            @Field("categoria_id") int categoriaId,
            @Field("extras_ids") String extrasIdsJson // Enviamos un JSON con los IDs
    );

    @FormUrlEncoded
    @POST("productos/asignar-extras")
    Call<RegistroClienteRespuesta> asignarExtrasAProducto(
            @Field("producto_id") int productoId,
            @Field("extras_ids") String extrasIdsJson
    );

    // --- REPORTES ADMIN ---
    @GET("admin/reporte-ventas-dia")
    Call<com.example.bukanaapp.model.ReporteVentasResponse> getReporteVentasDia(@Query("fecha") String fecha);

    @GET("admin/pedidos")
    Call<List<Pedido>> getTodosLosPedidos(@Query("fecha") String fecha);

    @GET("admin/best-sellers")
    Call<List<Map<String, Object>>> getBestSellers();

    @GET("admin/stock-bajo")
    Call<List<Producto>> getStockBajo();
}