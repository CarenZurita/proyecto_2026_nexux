# Plan de Limpieza - Salud Vida

Basado en la auditoría estática completada. Solo cambios seguros y validados.

## Objetivo
Eliminar código muerto confirmado, imports innecesarios y mejorar mantenibilidad sin afectar funcionalidad.

---

## Fase 1: Limpieza Segura (Código Muerto Confirmado)

### Tarea 1.1: Eliminar imports no usados en `app/Main.java`
- **Archivo**: `src/app/Main.java`
- **Líneas**: 4-6
- **Acción**: Eliminar `import java.util.List;`, `import java.util.Locale;`, `import java.util.Scanner;`
- **Justificación**: Solo usados por 5 métodos privados que nunca se invocan
- **Verificación**: `mvn compile` debe pasar sin warnings

### Tarea 1.2: Eliminar 5 métodos muertos en `app/Main.java`
- **Archivo**: `src/app/Main.java`
- **Líneas**: 54-129 (métodos `permitirSesion`, `permitirAdministrador`, `registrarVenta`, `consultarHistorialVentas`, `leerCantidad`)
- **Acción**: Eliminar bloque completo (líneas 54-129)
- **Justificación**: Código de consola legacy; la UI usa Swing (`VentaView`, `ReporteVentasView`)
- **Verificación**: `mvn test` (206 tests), `mvn package`, ejecución manual GUI

### Tarea 1.3: Eliminar import duplicado en `MedicamentoFormDialog.java`
- **Archivo**: `src/view/MedicamentoFormDialog.java`
- **Línea**: 36 (segundo `import javax.swing.SwingUtilities;`)
- **Acción**: Eliminar línea 36 duplicada
- **Verificación**: `mvn compile`

---

## Fase 2: Validación Manual (Requiere Decisión Humana)

### Tarea 2.1: Revisar `Medicamento.mostrarDatos()` (líneas 111-122)
- **Pregunta**: ¿Se usa en logging, debug, APIs externas, scripts?
- **Acción si NO**: Anotar `@Deprecated` o eliminar
- **Acción si SÍ**: Documentar uso, mantener

### Tarea 2.2: Revisar `Medicamento.getDescripcion()` (líneas 278-280)
- **Pregunta**: ¿Usado en serialización, reportes, UI no encontrada?
- **Acción si NO**: Eliminar (retorna `categoria` duplicado)
- **Acción si SÍ**: Mantener

### Tarea 2.3: Revisar `Venta.tieneImportesRegistrados()` (líneas 219-221)
- **Hallazgo**: Usado internamente en `desdeLineaAnterior()` línea 310
- **Decisión**: **MANTENER** - compatibilidad formato V1/V2 confirmada

### Tarea 2.4: Renombrar/dividir test confuso
- **Archivo**: `test/model/UsuarioServicesRepositoryTest.java`
- **Acción**: Dividir en `UsuarioServiceTest.java` + `UsuarioRepositoryTest.java`
- **Verificación**: `mvn test` pasa, nombres claros

---

## Fase 3: Opcional (Mejoras Organizativas)

### Tarea 3.1: Estandarizar paquete Main
- **Actual**: `app.Main`
- **Propuesta**: `com.saludvida.Main` o `main.Main`
- **Impacto**: Cambiar `pom.xml` `<mainClass>`, imports internos
- **Riesgo**: Bajo, solo reorganización

### Tarea 3.2: Separar CLI legacy (si se requiere futuro)
- Crear módulo `cli/` con `MainCli.java` si se necesita interfaz de consola
- Mantener `Main.java` puro para Swing GUI

---

## Validación Completa (Después de Cada Fase)

```bash
# Compilación limpia
mvn clean compile -q

# Tests completos (206 tests)
mvn test -q

# Package JAR ejecutable
mvn package -DskipTests -q

# Ejecución manual GUI
java -jar target/SaludVida.jar

# Verificar distribución
cd distribucion && java -jar SaludVida.jar
```

---

## Riesgos y Rollback

| Riesgo | Probabilidad | Mitigación |
|--------|--------------|------------|
| Eliminar método usado por reflexión | Muy baja | `grep -r "permitirSesion\|registrarVenta\|consultarHistorialVentas" .` antes de eliminar |
| Test falla por renombrado | Baja | Ejecutar `mvn test` inmediatamente después |
| JAR no arranca | Muy baja | Verificar `Main-Class` en MANIFEST.MF |

**Rollback**: `git checkout -- src/app/Main.java src/view/MedicamentoFormDialog.java`

---

## Archivos Afectados

```
src/app/Main.java                    # FASE 1: Eliminar 3 imports + 5 métodos
src/view/MedicamentoFormDialog.java  # FASE 1: Eliminar 1 import duplicado
src/model/Medicamento.java           # FASE 2: Revisar 2 métodos (decisión manual)
src/model/Venta.java                 # FASE 2: Confirmar mantener 1 método
test/model/UsuarioServicesRepositoryTest.java  # FASE 2: Renombrar/dividir
pom.xml                              # FASE 3 (opcional): Si cambia paquete Main
```

---

## Criterios de Finalización

- [ ] `mvn clean compile -q` → 0 warnings
- [ ] `mvn test -q` → 206 tests pasan
- [ ] `mvn package -q` → JAR generado
- [ ] `java -jar target/SaludVida.jar` → GUI abre correctamente
- [ ] Login admin/encargado funciona
- [ ] CRUD Medicamentos funciona
- [ ] Registro ventas funciona
- [ ] Persistencia sobrevive reinicio
- [ ] Distribución `distribucion/` funcional en máquina limpia