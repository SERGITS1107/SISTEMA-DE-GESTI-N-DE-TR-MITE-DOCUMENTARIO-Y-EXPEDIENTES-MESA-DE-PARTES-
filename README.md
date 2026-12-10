# Sistema de Mesa de Partes

Aplicación de escritorio Java con Swing para registrar, consultar y tramitar expedientes.
Los expedientes y su historial se conservan en memoria durante la ejecución.
Cada sesión empieza vacía. El selector de rol simula permisos para las pruebas.

## Ejecutar en Apache NetBeans

1. Configura un JDK 17 o posterior en NetBeans.
2. En **Archivo → Abrir proyecto**, selecciona la carpeta que contiene `pom.xml`.
3. Pulsa **F6**. El formulario se abrirá en una ventana independiente de NetBeans.

Desde una terminal con Maven y Java también puedes ejecutar:

```sh
mvn clean package
java -jar target/mesa-de-partes-1.0.0.jar
```

## Probar el flujo

1. Selecciona **Administrador** y registra dos expedientes, primero con prioridad
   **Baja** y luego con prioridad **Alta**. Anota sus códigos.
2. Toma el siguiente pendiente de **Mesa de Partes**. Debe aparecer el expediente
   de prioridad **Alta** en estado `EN_ATENCION`.
3. Deriva ese expediente a **Administración** y tómalo desde esa bandeja.
4. Escribe una observación y pulsa **Observar**. Luego pulsa **Atender** y **Archivar**.
5. Pulsa **Consultar** con el código del expediente. La ficha muestra el área
   actual y el estado `ARCHIVADO`. La tabla presenta los movimientos en orden de registro.

## Arquitectura y reglas

- **Modelo**. `ServicioMesaPartes` valida permisos y estados. `ArbolAVL` indexa
  por código y rechaza duplicados. Cada área tiene tres colas enlazadas FIFO
  atendidas en orden Alta, Media y Baja. `HistorialExpediente` recorre una lista
  enlazada desde el movimiento inicial hasta el más reciente.
- **Vista**. `MenuMesaPartes` muestra los formularios, los botones y la tabla de historial.
- **Controlador**. `ControladorMesaPartes` conecta los botones con el servicio y actualiza
  la vista según los permisos y el resultado de cada operación.

| Rol | Operaciones |
| --- | --- |
| Administrador | Todas |
| Mesa de Partes | Registrar, tomar pendientes, derivar y consultar |
| Operador de área | Tomar pendientes, derivar, observar, atender, archivar y consultar |
| Consulta | Consultar |

Los catálogos iniciales de áreas y tipos de trámite están en `Catalogos.java`.
El registro ingresa a Mesa de Partes. La derivación exige que el expediente esté
en atención y cambia su área y su estado a `DERIVADO`. La bandeja de destino lo
incorpora con la misma prioridad. Un expediente en atención puede observarse,
atenderse o derivarse. Uno observado puede marcarse como atendido y uno atendido
puede archivarse.

## Historial de expedientes

Pulsa **Historial de expedientes** en la parte superior de la ventana.
El filtro **Estado actual** permite ver todos los expedientes o solo los que
están en un estado determinado. Selecciona una fila para revisar sus movimientos.
Vuelve a abrir la ventana después de tramitar un expediente para ver su nuevo estado.

La lista se ordena por prioridad Alta, Media y Baja. El selector **Bandeja de
pendientes** muestra el siguiente expediente de esa bandeja, aunque el filtro de
estado lo oculte. Si dos pendientes tienen la misma prioridad, la bandeja
atiende primero el que ingresó antes en esa área.

## Editar las pantallas en NetBeans

En **Source Packages → mesapartes.vista**, abre `MenuMesaPartes.java` o
`VistaHistorial.java` y selecciona la pestaña **Diseño (Design)**. Selecciona
un componente para editarlo en **Propiedades** o arrástralo en el formulario.
Conserva cada archivo `.form` junto con su archivo `.java`.
