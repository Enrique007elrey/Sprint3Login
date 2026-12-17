# FreshMarket · Backend PHP + MySQL

## Instalación (XAMPP)

1. Arrancar **Apache** y **MySQL** en el panel de XAMPP.
2. Abrir `http://localhost/phpmyadmin` → pestaña **Importar** → elegir `freshmarket_db.sql` → **Continuar**.
   Crea la base de datos `freshmarket_db` con las tablas `productos`, `pedidos` y `lineas_pedido` y 18 productos de ejemplo.
3. Copiar los `.php` de esta carpeta a `C:\xampp\htdocs\freshmarket_api\` (o la ruta de `htdocs` de vuestra instalación).
4. Comprobar en el navegador: `http://localhost/freshmarket_api/productos.php`.

La conexión usa el usuario `root` sin contraseña (por defecto en XAMPP). Si es distinto, cambiarlo en `conexion.php`.

## Endpoints

| Archivo | Método | Parámetros | Respuesta |
| --- | --- | --- | --- |
| `productos.php` | GET | `?categoria=Lácteos`, `?q=leche` (opcionales) | `{"estado":"ok","productos":[...]}` (solo con `stock > 0`) |
| `crear_pedido.php` | POST | JSON `{"cliente_nombre","direccion","total","lineas":[{"producto_id","cantidad","precio_unitario"}]}` | `201 {"estado":"ok","pedido_id":7,"mensaje":"Pedido creado"}` |
| `historial_pedidos.php` | GET | `?cliente=Laura` (opcional) | `{"estado":"ok","pedidos":[{..., "lineas":[{"producto_id","nombre","cantidad","precio_unitario"}]}]}` |

- Todas las consultas usan **PDO con consultas preparadas** (`prepare` + `execute`).
- `crear_pedido.php` trabaja en una **transacción**: inserta el pedido y sus líneas y descuenta el stock
  (`UPDATE ... WHERE stock >= ?`). Si falta stock de algún producto hace `rollBack` y responde
  `409 {"estado":"error","mensaje":"No hay stock suficiente de ..."}`.
- Errores: `400` (datos incorrectos), `405` (método no permitido), `500` (fallo de la BBDD).

## Conexión desde la app

- Emulador: `http://10.0.2.2/freshmarket_api/` (es el `localhost` del PC). Ya está puesto en `ApiClient.BASE_URL`.
- Móvil físico por Wi-Fi: cambiar `BASE_URL` por la IP del PC, por ejemplo `http://192.168.1.X/freshmarket_api/`.
- En **Android 17 (API 37)** la app pide al arrancar el permiso de dispositivos cercanos / red local
  (`ACCESS_LOCAL_NETWORK`). Hay que pulsar **Permitir**; si no, Android bloquea las peticiones a XAMPP.
