# Puntos de enganche para Pol

Todo está marcado con comentarios `TODO` en el código (búscalos con Ctrl+Shift+F → `TODO`).

## 1. Catálogo → API de productos
- **Archivo:** `ui/fragments/CatalogoFragment.java`, método `cargarProductos()`.
- **Qué cambiar:** sustituir `mostrarProductos(DatosPrueba.obtenerProductos());` por la llamada
  `ApiClient.getService().getProductos(null, null).enqueue(...)` (el código está escrito en el comentario).
  - En `onResponse`: si `isSuccessful()` y `body() != null` → `mostrarProductos(response.body().getProductos())`.
  - Si no, o en `onFailure` → `mostrarError(getString(R.string.error_servidor))`.
- Después, **borrar** `ui/fragments/DatosPrueba.java`.

## 2. Carrito → PedidoHelper
- **Archivo:** `ui/fragments/CarritoFragment.java`, método `confirmarPedido()`.
- **Firma acordada:**
  `PedidoHelper.confirmarPedido(Context, List<ItemCarrito>, double total, OnPedidoListener)`
  con `onPedidoCreado(int pedidoId)` y `onError(String)`.
- **Qué cambiar:** sustituir el `Toast` provisional por la llamada (está escrita en el comentario).
  En `onPedidoCreado` → `carritoDao.vaciarCarrito()` + `cargarCarrito()` (refresca lista, resumen y badge).
- El `total` que se pasa ya incluye el IVA del 10 % (los precios de `Producto` son sin IVA).

## 3. Historial de pedidos
- **Archivos:** `ui/fragments/PedidosFragment.java` y `res/layout/fragment_pedidos.xml` (solo tienen el título).

## Cambio en `model`
- `Producto` tiene ahora un constructor vacío y otro con todos los campos (lo usan los datos de prueba,
  favoritos y el "Deshacer" del carrito). No cambia los campos ni el JSON.
