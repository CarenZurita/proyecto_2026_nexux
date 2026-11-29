# Plan — Rediseño de alertas CustomDialog (Salud Vida)

## Alcance
Modificar únicamente `src/view/CustomDialog.java`. Conservar API pública:
- `mostrar(Component, String, String, TipoModal): boolean`
- `mostrarInfo(Component, String, String): void`
- `mostrarExito(Component, String, String): void`
- `mostrarComponente(Component, String, JComponent, TipoModal, String[]): int`
- `enum TipoModal` con valores existentes.

## Referencias auditadas
- `LoginView` delega alertas/confirmaciones a `CustomDialog`.
- `MedicamentoView`, `MedicamentoFormDialog`, `UsuarioController`, `LoginController`, `MenuAdministradorView`, `MenuEncargadoView` usan helpers de `LoginView`.
- `VentaView` usa `CustomDialog.mostrarComponente` en dos puntos y espera índice o `-1`.
- `mostrarComponente` no debe convertirse en diálogo de texto.

## Implementación
1. Reescribir `CustomDialog` con diálogo modal undecorated:
   - Barra superior azul marino `#1E293B`, título a la izquierda, botón X a la derecha.
   - Cuerpo blanco centrado.
   - Icono circular vectorial Java2D, color según `TipoModal`.
   - Título centrado azul muy oscuro.
   - Mensaje en `JTextArea` no editable, `lineWrap=true`, `wrapStyleWord=true`, dentro de `JScrollPane`; sin HTML.
   - Botones redondeados consistentes.
2. Confirmaciones:
   - `ELIMINACION`: Cancelar + Eliminar rojo `#EF4444`.
   - cierre de sesión / confirmaciones normales: Cancelar + acción azul `#2563EB`.
   - acción derivada del título (`Eliminar`, `Desactivar`, `Activar`, `Cerrar sesión`, `Vaciar`, `Confirmar`, etc.).
   - En destructivas, botón predeterminado Cancelar o ninguno; nunca Eliminar.
   - X, ESC y Cancelar retornan `false`.
3. Informativas/éxito/error/aviso: botón Aceptar/Entendido, sin confirmación.
4. `mostrarComponente`: mostrar el `JComponent` recibido en el cuerpo, devolver índice seleccionado; X/ESC devuelve `-1`.
5. Dimensiones adaptativas a pantalla, sin alturas rígidas que oculten contenido.
6. Mantener modality, centrado respecto al padre, ESC.

## Validación
- `mvn clean package -DskipTests`
- `mvn test`
- Revisar referencias y compilación Java del pom.
- Pruebas manuales listadas en el prompt.