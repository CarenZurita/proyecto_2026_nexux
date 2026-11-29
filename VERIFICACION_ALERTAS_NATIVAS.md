# VERIFICACION_ALERTAS_NATIVAS

## Resultado de pruebas automatizadas
- Comando: `mvn test`
- Resultado: BUILD SUCCESS
- Tests ejecutados: 208
- Fallas: 0
- Errores: 0
- Omitidos: 0

## Verificación técnica de la restauración
- `CustomDialog.mostrar`, `mostrarInfo`, `mostrarExito`, `mostrarComponente` delegan en `JOptionPane`.
- Los helpers de `LoginView` conservan su API y llaman a `CustomDialog`.
- La compilación y la suite completa de pruebas pasaron.

## Casos pendientes de comprobación manual (UI)
1. Confirmación de eliminación de medicamentos.
2. Confirmación de eliminación/cambio de estado de usuarios.
3. Confirmación de cierre de sesión.
4. Error de autenticación.
5. Alerta de cuenta en uso.
6. Mensajes de registro exitoso.
7. Mensajes de actualización.
8. Mensajes de validación.
9. Alertas de vencimientos.
10. Confirmaciones de operaciones (venta, vaciar carrito, etc.).

Verificar manualmente:
- Mensajes completos.
- Botones ejecutan la acción original.
- Cancelar no realiza operaciones.
- Cerrar con X no confirma acciones.
- Nombres dinámicos correctos.
- Comportamiento modal preservado.