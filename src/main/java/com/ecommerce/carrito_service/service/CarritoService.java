package com.ecommerce.carrito_service.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ecommerce.carrito_service.client.ProductoClient;
import com.ecommerce.carrito_service.dto.ProductoResponse;
import com.ecommerce.carrito_service.model.Carrito;
import com.ecommerce.carrito_service.model.ItemCarrito;
import com.ecommerce.carrito_service.repository.CarritoRepository;

@Service
public class CarritoService {

    @Autowired
    private CarritoRepository carritoRepository;

    @Autowired
    private ProductoClient productoClient;

    public Carrito obtenerOCrearCarrito(String usuarioEmail) {
        return carritoRepository.findByUsuarioEmail(usuarioEmail)
                .orElseGet(() -> {
                    Carrito nuevo = new Carrito();
                    nuevo.setUsuarioEmail(usuarioEmail);
                    nuevo.setTotal(0.0);
                    return carritoRepository.save(nuevo);
                });
    }

    public Carrito agregarItem(String usuarioEmail, Integer productoId, Integer cantidad) {
        Carrito carrito = obtenerOCrearCarrito(usuarioEmail);

        for (ItemCarrito item : carrito.getItems()) {
            if (item.getProductoId().equals(productoId)) {
                item.setCantidad(item.getCantidad() + cantidad);
                recalcularTotal(carrito);
                return carritoRepository.save(carrito);
            }
        }

        ProductoResponse producto = productoClient.obtenerProductoPorId(productoId);
        if (producto == null || !Boolean.TRUE.equals(producto.getActivo())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Producto con id " + productoId + " no encontrado o no disponible");
        }

        ItemCarrito nuevoItem = new ItemCarrito();
        nuevoItem.setCarrito(carrito);
        nuevoItem.setProductoId(productoId);
        nuevoItem.setNombreProducto(producto.getNombre());
        nuevoItem.setPrecioUnitario(producto.getPrecio());
        nuevoItem.setCantidad(cantidad);

        carrito.getItems().add(nuevoItem);
        recalcularTotal(carrito);
        return carritoRepository.save(carrito);
    }

    public Carrito actualizarCantidad(String usuarioEmail, Integer itemId, Integer nuevaCantidad) {
        Carrito carrito = obtenerOCrearCarrito(usuarioEmail);

        ItemCarrito itemEncontrado = carrito.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Item con id " + itemId + " no encontrado en el carrito"));

        if (nuevaCantidad <= 0) {
            carrito.getItems().remove(itemEncontrado);
        } else {
            itemEncontrado.setCantidad(nuevaCantidad);
        }

        recalcularTotal(carrito);
        return carritoRepository.save(carrito);
    }

    public Carrito eliminarItem(String usuarioEmail, Integer itemId) {
        Carrito carrito = obtenerOCrearCarrito(usuarioEmail);

        boolean eliminado = carrito.getItems().removeIf(item -> item.getId().equals(itemId));
        if (!eliminado) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Item con id " + itemId + " no encontrado en el carrito");
        }

        recalcularTotal(carrito);
        return carritoRepository.save(carrito);
    }

    public Carrito vaciarCarrito(String usuarioEmail) {
        Carrito carrito = obtenerOCrearCarrito(usuarioEmail);
        carrito.getItems().clear();
        carrito.setTotal(0.0);
        return carritoRepository.save(carrito);
    }

    public List<Carrito> listarTodos() {
        return carritoRepository.findAll();
    }

    private void recalcularTotal(Carrito carrito) {
        double total = carrito.getItems().stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();
        carrito.setTotal(total);
    }

}
