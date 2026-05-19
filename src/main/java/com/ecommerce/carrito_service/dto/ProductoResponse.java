package com.ecommerce.carrito_service.dto;

import lombok.Data;

@Data
public class ProductoResponse {
    private String codigo;
    private String nombre;
    private String descripcion;
    private Double precio;
    private String categoria;
    private Integer stock;
    private Boolean activo;
}
