package com.example.ventasarriendos_backend.dto;

import java.util.List;

public class PedidoRequest {
    private String usuarioEmail;
    private List<Integer> productoIds;
    private Double total;

    public PedidoRequest() {}

    public PedidoRequest(String usuarioEmail, List<Integer> productoIds, Double total) {
        this.usuarioEmail = usuarioEmail;
        this.productoIds = productoIds;
        this.total = total;
    }

    public String getUsuarioEmail() { return usuarioEmail; }
    public void setUsuarioEmail(String usuarioEmail) { this.usuarioEmail = usuarioEmail; }
    public List<Integer> getProductoIds() { return productoIds; }
    public void setProductoIds(List<Integer> productoIds) { this.productoIds = productoIds; }
    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }
}