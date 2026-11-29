# Plan — Corregir el corte horizontal de las alertas (Salud Vida)

## 1. Causa técnica (diagnóstico)

Todas las alertas de la app pasan por un único componente: `src/view/CustomDialog.java`.
Las vistas solo aportan texto:
- A. Eliminación medicamento → `MedicamentoView.confirmarEliminacion` → `LoginView.mostrarConfirmacion(DESTRUCTIVO)` → `CustomDialog` (ELIMINACION).
- B. Cerrar sesión → `MenuAdministradorView` / `MenuEncargadoView` → `LoginView.mostrarConfirmacion` → `CustomDialog` (CONFIRMACION/ADVERTENCIA).
- C. Cuenta en uso → `UsuarioController.cambiarEstado` → `LoginView.mostrarAlertaError("Cuenta en uso")` → `CustomDialog` (AVISO).

Responsable del corte: `CustomDialog.crearContenido(...)` + `anchoTexto(...)` + `anchoNaturalDescripcion(...)` + `configurarYMostrar(...)`.

Motivos, en orden de probabilidad:
1. **Artefacto en ejecución desactualizado (principal).** El corte afecta incluso a mensajes cortos (~266 px, "No puedes desactivar tu propia cuenta.") que el ancho mínimo nuevo (292 px) sí mostraría completos. Eso encaja con el build viejo (ancho fijo 360/420 ⇒ `anchoTexto = ancho-100` = 260/320, sin wrap). Hay que reconstruir limpio y confirmar que se ejecuta el jar/clases nuevos.
2. **Medición frágil del ancho de la descripción.** `anchoNaturalDescripcion` mide el `preferredSize` de un `JLabel` HTML sin restricción de ancho; ese valor puede quedar unos px por debajo del ancho real renderizado y, con `setMaximumSize(anchoTexto, altoTexto)` fijando ancho/alto, el texto se recorta en lugar de ajustarse por líneas.
3. **`setMaximumSize` de la descripción** fija alto=`altoTexto`; si el layout asigna un ancho algo menor, el alto real necesario crece pero el máximo lo impide ⇒ recorte vertical/horizontal.

No es un problema de negocio, permisos, repositorios ni persistencia; es puramente de dimensionamiento del `JLabel` de descripción y del artefacto ejecutado.

## 2. Decisión de diseño

- Mantener **HTML en `JLabel`** para la descripción (es la vía que permite texto **centrado** multilínea en Swing). Se descarta `JTextArea` porque no centra el texto.
- Conservar identidad visual y estructura actuales (icono 84 px centrado, título centrado, descripción centrada, botones alineados). No tocar colores, iconos ni botones.
- Ancho del diálogo **acotado** (min 340, máx `min(640, 70% pantalla)`); la descripción se ajusta por palabras dentro de ese ancho y el alto crece según el contenido; `JScrollPane` solo si supera el tope de alto de pantalla.

## 3. Cambios a implementar (solo `src/view/CustomDialog.java`)

1. **Medición determinista del ancho de descripción** (reemplazar `anchoNaturalDescripcion`):
   - Dividir el mensaje en líneas por `\n`.
   - Medir cada línea con `FontMetrics` de la fuente real (SansSerif 14) y tomar el máximo.
   - `anchoDeseado = clamp(max(icono, título, anchoMedido) + PADDING, ANCHO_MINIMO, anchoMaximo())`.
   - Devolver `anchoTexto = anchoDeseado - PADDING`.
2. **Construcción robusta de la descripción**:
   - HTML `<div style='text-align:center; width:{anchoTexto}px; word-wrap:break-word; white-space:normal; ...'>`.
   - Tras crear el `JLabel`, fijar `setPreferredSize(anchoTexto, getPreferredSize().height)`.
   - **No** fijar `setMaximumSize` con alto fijo; usar `setMaximumSize(anchoTexto, Integer.MAX_VALUE)` (o quitar el máximo) para permitir que el alto crezca al envolver.
   - Volver a medir el alto después de fijar el ancho preferido.
3. **`configurarYMostrar`**:
   - `pack()` y luego **acotar solo si excede** `anchoMaximo()/altoMaximo()` (no recortar por debajo del preferido del contenido).
   - Mantener `setLocationRelativeTo(padre)` y `setResizable(false)`, `setUndecorated(true)`, `APPLICATION_MODAL`, `DISPOSE_ON_CLOSE`.
4. **`crearContenidoComponente`** (cuerpo custom de VentaView): mantener el acotado de alto ya añadido; no afecta a las tres ventanas.
5. No duplicar componentes ni cambiar la API pública (`mostrar`, `mostrarInfo`, `mostrarExito`, `mostrarComponente`, helpers de `LoginView`).

## 4. Auditoría de alertas (todas usan CustomDialog)

- Medicamentos: eliminación (nombre dinámico), validaciones, errores (`MedicamentoView`, `MedicamentoFormDialog`).
- Ventas: confirmación de venta (multilínea `\n`), stock insuficiente, efectivo, comprobante e historial (`mostrarComponente`), `showInputDialog` de texto (se dejan).
- Usuarios: cambio de estado (`\n` + nombre), cuenta en uso, errores (`UsuarioController`, `UsuarioView`, `UsuarioFormDialog`).
- Reportes / Vencimientos / Configuración: avisos y errores.
- Login / Recuperación: error de autenticación multilínea, éxito, diálogos de recuperación.
- Cierre de sesión: confirmación.

Criterio: todos los mensajes dinámicos/largos deben mostrarse completos; validar los 6 textos de prueba del enunciado.

## 5. Validación (obligatoria, tras autorización)

1. Reconstruir limpio: `mvn clean package -DskipTests` y ejecutar el jar nuevo (evitar build viejo en `target/classes`).
2. Probar los 6 textos (eliminación Paracetamol, cerrar sesión, cuenta en uso, error multilínea, nombre de medicamento largo, éxito extenso).
3. Repetir con ventana principal maximizada y en tamaño reducido; verificar que ningún mensaje se corta y que icono/título/descripción/botones quedan alineados y centrados.
4. Confirmar que "X" y "Cancelar" no ejecutan la operación (solo `dispose`).

## 6. Restricciones

Sin cambios en lógica de negocio, eliminación, cierre de sesión, permisos, repositorios ni TXT. Sin duplicar componentes ni nueva arquitectura. Solo `CustomDialog.java` (y, si hiciera falta, ajustes mínimos de dimensiones en VentaView ya migrado).

## 7. Nota de ejecución

Este plan requiere editar código y ejecutar la app; debe aplicarlo un agente con permisos de implementación (el agente de plan no modifica archivos).