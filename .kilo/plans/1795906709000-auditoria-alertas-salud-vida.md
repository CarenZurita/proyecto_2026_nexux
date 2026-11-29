# Plan de auditoría y corrección visual de alertas — Salud Vida

**Estado:** solo lectura (diagnóstico). Ningún archivo fuente modificado aún. Se espera autorización para implementar.

## Resumen de arquitectura actual

Existe un componente reutilizador central: `src/view/CustomDialog.java` con el enum `TipoModal` (AVISO, ADVERTENCIA, ELIMINACION, EXITO, ERROR, AVISO_PRECAUCION, CONFIRMACION) y los métodos `mostrar`, `mostrarInfo`, `mostrarExito`, `mostrarConfirmacion`. Las vistas lo invocan a través de los helpers estáticos de `LoginView.java` (`mostrarAlerta`, `mostrarConfirmacion`, `mostrarExito`, `mostrarAlertaError`).

No se duplica el componente de alerta; el problema está en **CustomDialog.java**, que impone un tamaño fijo al diálogo y a la descripción, provocando cortes y desalineaciones. Además, `VentaView.java` usa `JOptionPane` nativo en 4 puntos, rompiendo la coherencia visual.

## 1. Informe de auditoría (tabla)

| ID | Archivo | Alerta | Problema visual | Causa probable | Solución propuesta |
|---|---|---|---|---|---|
| A-01 | `src/view/CustomDialog.java` | Todas (eliminación medicamento/usuario, cierre sesión, stock, vencidos, errores, éxitos) | Ancho fijo del diálogo (360/420 px) que no crece con el contenido; mensajes largos pueden cortarse o desbordar | `configurarYMostrar` fuerza `dialog.setSize(ancho, ...)`; `anchoTexto = ancho - 100` fijo en el `<div>` de la descripción | Calcular ancho mínimo a partir del texto medido con `FontMetrics`; dejar que el diálogo crezca en ancho y altura según el contenido, con tope máximo relativo a la pantalla |
| A-02 | `src/view/CustomDialog.java` | Texto dinámico largo (nombre de medicamento/usuario) | Texto sin saltos puede overflow horizontal; descripción puede quedar cortada | `<div>` con `width` fijo y sin ajuste de palabras; `setMaximumSize` limita la descripción | Usar `<html>` con `word-wrap: break-word` / `white-space: normal`; medir el texto y establecer `preferredSize`/`maximumSize` coherente sin forzar máximo artificial |
| A-03 | `src/view/CustomDialog.java` | Icono / título / descripción | Desajuste de alineación y eje central entre icono (100 px confirmación vs 84 px resto) y texto | Diferentes tamaños de ícono sobre contenedor de ancho fijo | Unificar contenedor centrado; medir el ícono y centrar todos los elementos sobre el mismo eje; espaciado uniforme (16 px título, 12 px descripción) |
| A-04 | `src/view/CustomDialog.java` | Mensajes de varias líneas (errores, stock, vencidos) | Contenido alto puede desbordar verticalmente sin scroll | No hay `JScrollPane` ni límite de altura relativo a pantalla | Limitar altura máxima a un % de la pantalla y agregar `JScrollPane` cuando exceda |
| A-05 | `src/view/CustomDialog.java` | Botones Cancelar / Eliminar / Cerrar sesión | Panel de acciones con tamaño fijo (340x46) puede desalinearse | `GridLayout` y `preferredSize` fijo en `acciones` | Usar tamaño preferido dinámico y layout centrado; botones del mismo estilo y tamaño |
| A-06 | `src/view/VentaView.java` | "Venta registrada correctamente" / "Historial de ventas" | Estilo distinto a Salud Vida (JOptionPane nativo) | Llamadas directas a `JOptionPane.showOptionDialog` / `showMessageDialog` | Migrar a `CustomDialog` (mantener solo si requiere componente custom como JTable/JTextArea dentro del aviso) |
| A-07 | `src/view/VentaView.java` | Selección de medicamento / nueva cantidad | `JOptionPane.showInputDialog` nativo | Llamadas directas | Evaluar migración a diálogo consistente o mantener si es entrada de texto |

**Qué NO es problema (no tocar):** cerrar con la "X" y "Cancelar" solo llaman `dialog.dispose()` (no ejecutan operación destructiva) — ya correcto. Los tildes y caracteres especiales se renderizan dentro de `<html>` sin escape destructivo. La lógica de negocio, controladores, repositorios, archivos TXT y permisos no se modifican.

## 2. Plan de corrección (ordenado por prioridad)

### Fase 1 — Alta: estandarizar CustomDialog.java (único componente de alertas)
1. Eliminar el ancho fijo `dialog.setSize(ancho, ...)`; calcular el ancho requerido del contenido (título + descripción + ícono) con `FontMetrics`, con ancho mínimo y máximo razonables.
2. Hacer que la descripción se ajuste por líneas (`word-wrap: break-word`) y que el diálogo crezca en altura según el contenido, con `JScrollPane` si supera el tope de pantalla.
3. Centrar ícono, título y descripción sobre el mismo eje central; espaciado uniforme entre ellos; ícono de tamaño unificado o escalado proporcional.
4. Botones de acción con alineación y tamaño consistentes, sin solaparse con el texto.
5. Conservar `TipoModal`, paleta de Salud Vida (#1E293B, #2563EB, #F1F5F9, #10B981, #EF4444, naranja #D97706) y comportamiento modal.

### Fase 2 — Media: unificar VentaView.java
6. Reemplazar los `JOptionPane` nativos de "Venta registrada correctamente" y "Historial de ventas" por `CustomDialog` (o adaptar CustomDialog para aceptar componente custom si es necesario).
7. Evaluar los dos `showInputDialog` (selección medicamento, nueva cantidad).

### Fase 3 — Baja: validación de comportamientos
8. Confirmar que "X" y "Cancelar" no ejecuten eliminación ni cierre de sesión (ya correcto: solo `dispose`); no cambiar reglas de negocio ni permisos de Administrador/Encargado.

## 3. Pruebas visuales previstas (10 escenarios)
1. Mensaje corto.
2. Mensaje de longitud media.
3. Mensaje largo de varias líneas.
4. Nombre de medicamento largo.
5. Nombre de usuario largo.
6. Mensaje con caracteres especiales y tildes.
7. Mensaje de error.
8. Mensaje de éxito.
9. Confirmación de eliminación.
10. Confirmación de cierre de sesión.

Criterio de aceptación: ninguna descripción cortada; ícono/título/mensaje/botones alineados en el mismo eje central; sin desbordamiento horizontal ni vertical; ventana centrada; "X" y "Cancelar" no ejecutan la operación.

## 4. Entregables esperados tras autorización
- Archivo modificado principal: `src/view/CustomDialog.java`.
- Posible modificación secundaria: `src/view/VentaView.java` (migración de JOptionPane nativos).
- Componente reutilizado/creado: `CustomDialog` (se mejora, no se duplica).
- Pruebas: los 10 escenarios ejecutados manualmente sobre la aplicación en ejecución.

## 5. Pendiente
- Autorización del usuario para iniciar la implementación (Fase 1).
