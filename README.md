# carrito-service

Microservicio de gestión de carrito de compras para el ecommerce Librería/Papelería.

## Endpoints disponibles

| Método | URL                    | Descripción                        |
|--------|------------------------|------------------------------------|
| GET    | /carrito/todos         | Listar todos los carritos (admin)  |
| GET    | /carrito               | Ver mi carrito (JWT)               |
| POST   | /carrito/items         | Agregar producto al carrito        |
| PUT    | /carrito/items/{itemId}| Actualizar cantidad de un item     |
| DELETE | /carrito/items/{itemId}| Eliminar un item del carrito       |
| DELETE | /carrito               | Vaciar el carrito completo         |

## Puertos del grupo

| Microservicio | Puerto |
|---------------|--------|
| Autenticación | 8080   |
| Usuario       | 8081   |
| Producto      | 8082   |
| Carrito       | 8083   |
| Orden         | 8084   |
| Pago          | 8085   |
