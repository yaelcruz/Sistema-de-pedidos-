# Sistema de Pedidos (Java)

Aplicación de consola **interactiva** que gestiona pedidos con descuentos
intercambiables, creación de pedidos por tipo y notificaciones automáticas por
cambio de estado. Todo se ingresa por teclado desde un menú.

## Patrones de diseño
- **Strategy** (`estrategias/`): reglas de descuento intercambiables.
- **Factory Method** (`fabricas/`): creación de pedidos locales o a domicilio.
- **Observer** (`observadores/`): reacciones al cambio de estado (email, inventario).

## Requisitos
JDK 17 o superior (gratuito, por ejemplo Eclipse Temurin; sirve en Windows, macOS y Linux).

## Ejecutar
Los comandos son los mismos en Windows (PowerShell o CMD), macOS y Linux:
```bash
cd src
javac Main.java
java Main
```
`javac` encuentra solo el resto de las clases. Para ver una demostracion con valores fijos:
```bash
java Main demo
```
El codigo fuente usa solo caracteres ASCII, asi que no depende de la codificacion de la consola.

## Uso del menú
1. **Ver catálogo e inventario** y **agregar productos** nuevos (nombre, precio, stock).
2. **Crear pedido** (cliente, correo, local o domicilio).
3. **Agregar productos** al pedido y **elegir descuento** (ninguno, porcentaje o por volumen).
4. **Avanzar estado** (PAGADO, ENVIADO, ENTREGADO o CANCELADO): se disparan el correo simulado
   y el descuento de inventario. Las transiciones inválidas se rechazan.
5. **Ver pedidos** con subtotal, descuento y total. El costo de envío es configurable.

## Estructura
```
src/
  modelo/        Pedido, PedidoLocal, PedidoDomicilio, Producto, Cliente, Estado, Inventario
  estrategias/   DescuentoStrategy, SinDescuento, DescuentoPorcentaje, DescuentoPorVolumen
  fabricas/      PedidoFactory, PedidoLocalFactory, PedidoDomicilioFactory
  observadores/  PedidoObserver, NotificadorCliente, InventarioListener
  Main.java      menú interactivo por consola
  Demo.java      demostración con valores fijos (opción 9 o argumento `demo`)
```

## Cómo extenderlo
- Nuevo descuento: implementar `DescuentoStrategy`. No se toca `Pedido`.
- Nuevo tipo de pedido: subclase de `Pedido` + su `PedidoFactory`.
- Nueva reacción a un estado: implementar `PedidoObserver` y suscribirlo.
