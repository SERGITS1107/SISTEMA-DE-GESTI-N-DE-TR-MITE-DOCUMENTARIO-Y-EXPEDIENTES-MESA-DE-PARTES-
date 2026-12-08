# Sistema de Mesa de Partes

Aplicación Java de consola para registrar, consultar y tramitar expedientes.
Los expedientes y su historial se conservan en memoria durante la ejecución.
Cada sesión empieza vacía. El selector de rol simula permisos para las pruebas.

## Ejecutar en Apache NetBeans

1. Configura un JDK 17 o posterior en NetBeans.
2. En **Archivo → Abrir proyecto**, selecciona la carpeta que contiene `pom.xml`.
3. Pulsa **F6** para ejecutar. Escribe las respuestas en la ventana **Salida**.
4. Usa `0` en el menú principal para terminar.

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
4. Registra una observación, marca el expediente como atendido y archívalo.
5. Consulta su código. Verás el área actual, el estado `ARCHIVADO` y los
   movimientos en orden de registro.

## Arquitectura y reglas

- **Modelo**. `ServicioMesaPartes` valida permisos y estados. `ArbolAVL` indexa
  por código y rechaza duplicados. Cada área tiene tres colas enlazadas FIFO
  atendidas en orden Alta, Media y Baja. `HistorialExpediente` recorre una lista
  enlazada desde el movimiento inicial hasta el más reciente.
- **Vista**. `MenuMesaPartes` solicita datos y presenta resultados.
- **Controlador**. `ControladorMesaPartes` recibe las opciones del menú y
  coordina la vista y el servicio.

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
