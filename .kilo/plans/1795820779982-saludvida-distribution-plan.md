# Plan de Distribución: Gestor de Farmacia Salud Vida

## 1. Auditoría del Proyecto

### 1.1 Información General
- **Proyecto**: Gestor de Farmacia Salud Vida
- **Tipo**: Aplicación de escritorio Java Swing (MVC)
- **Build Tool**: Maven
- **Clase Principal**: `Main` (paquete default)
- **Nombre JAR configurado**: `SaludVida.jar`

### 1.2 Configuración Maven (pom.xml)
```xml
<properties>
    <maven.compiler.release>25</maven.compiler.release>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <junit.version>5.11.4</junit.version>
</properties>
<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>${junit.version}</version>
        <scope>test</scope>
    </dependency>
</dependencies>
<build>
    <sourceDirectory>src</sourceDirectory>
    <testSourceDirectory>test</testSourceDirectory>
    <finalName>SaludVida</finalName>
    <plugins>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.13.0</version>
        </plugin>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.5.2</version>
        </plugin>
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-jar-plugin</artifactId>
            <version>3.4.2</version>
            <configuration>
                <archive>
                    <manifest>
                        <mainClass>Main</mainClass>
                    </manifest>
                </archive>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### 1.3 Dependencias
| Dependencia | Scope | Propósito |
|-------------|-------|-----------|
| JUnit Jupiter 5.11.4 | test | Pruebas unitarias |

**No hay dependencias de runtime externas** - Solo JDK estándar (Swing, NIO, etc.)

### 1.4 Persistencia de Datos
- **Ubicación**: Carpeta `datos/` relativa al directorio de trabajo
- **Archivos**:
  - `datos/medicamentos.txt` - Inventario de medicamentos
  - `datos/usuarios.txt` - Cuentas de usuario (admin/encargado)
  - `datos/ventas.txt` - Historial de ventas
- **Mecanismo**: Repositorios crean directorio automáticamente si no existe
- **Formato**: Texto plano UTF-8, delimitado por `;`

### 1.5 Estructura de Directorios Actual
```
proyecto/
├── pom.xml
├── src/              (código fuente - no estándar Maven)
├── test/             (pruebas)
├── datos/            (archivos TXT de persistencia)
│   ├── medicamentos.txt
│   ├── usuarios.txt
│   ├── ventas.txt
│   └── usuarios.antes-recuperacion.bak
└── target/           (generado por Maven)
```

---

## 2. Problemas Identificados

### 🔴 Críticos
1. **Java 25 configurado** - Versión futura no disponible en la mayoría de sistemas. Usuarios típicos tienen Java 17/21 LTS.
2. **No hay maven-shade-plugin** - El JAR actual no incluye dependencias (aunque solo hay JUnit en test, no afecta runtime).
3. **Clase principal en paquete default** - `Main` sin paquete puede causar problemas en algunos classloaders.
4. **Rutas relativas hardcoded** - `Paths.get("datos", "archivo.txt")` depende del directorio de trabajo.

### 🟡 Medianos
5. **Estructura de fuentes no estándar** - `src/` en lugar de `src/main/java`
6. **No hay script de inicio** - Requiere terminal para ejecutar `java -jar`
7. **Java 25 no ampliamente disponible** - Necesita compatibilidad con Java 17+

### 🟢 Menores
8. **Archivos backup en datos/** - `.bak` files que no deben distribuirse
9. **No hay documentación de usuario** - Falta LEEME.txt

---

## 3. Archivos a Modificar

| Archivo | Cambio Requerido |
|---------|------------------|
| `pom.xml` | Cambiar Java 25 → 17/21, agregar maven-shade-plugin |
| `src/Main.java` | Mover a paquete (ej. `app.Main`) |
| Repositorios | Hacer ruta de datos configurable (variable de entorno/sistema) |

---

## 4. Estrategia de Empaquetado Recomendada

### Opción A: Maven Shade Plugin (Recomendada)
- Genera uber-JAR con todas las dependencias
- Configura Main-Class automáticamente
- Maneja recursos correctamente

### Opción B: Maven Assembly Plugin
- Alternativa, más configuración manual

### Configuración Shade Plugin:
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-shade-plugin</artifactId>
    <version>3.5.1</version>
    <executions>
        <execution>
            <phase>package</phase>
            <goals><goal>shade</goal></goals>
            <configuration>
                <transformers>
                    <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                        <mainClass>Main</mainClass>  <!-- o app.Main -->
                    </transformer>
                </transformers>
            </configuration>
        </execution>
    </executions>
</plugin>
```

---

## 5. Estrategia de Persistencia para Distribución

### Estructura de Distribución Final
```
SaludVida/
├── SaludVida.jar
├── datos/
│   ├── medicamentos.txt
│   ├── usuarios.txt
│   └── ventas.txt
├── iniciar.bat
└── LEEME.txt
```

### Mecanismo de Rutas
1. **Detección automática**: Usar `System.getProperty("user.dir")` + `/datos`
2. **Fallback**: Si no existe, crear carpeta y archivos iniciales desde recursos embebidos
3. **Variable de entorno opcional**: `SALUDVIDA_DATA_DIR` para override

---

## 6. Plan de Implementación por Etapas

### Etapa 1: Preparación y Corrección de Java Version
- [ ] Cambiar `maven.compiler.release` de 25 a 17 (LTS)
- [ ] Verificar compatibilidad del código con Java 17
- [ ] Agregar maven-shade-plugin al pom.xml
- [ ] Mover `Main.java` a paquete `app` (opcional pero recomendado)

### Etapa 2: Configuración de Persistencia Externa
- [ ] Modificar repositorios para aceptar ruta configurable
- [ ] Implementar detección de directorio de datos relativo al JAR
- [ ] Crear mecanismo de inicialización de archivos si no existen

### Etapa 3: Generación del JAR Ejecutable
- [ ] Ejecutar `mvn clean package`
- [ ] Verificar que `SaludVida.jar` se genera en `target/`
- [ ] Verificar `Main-Class` en MANIFEST.MF
- [ ] Probar `java -jar target/SaludVida.jar`

### Etapa 4: Script de Inicio (iniciar.bat)
- [ ] Crear `iniciar.bat` con:
  - Detección de Java (java -version)
  - Verificación versión mínima (17+)
  - Ejecución del JAR desde directorio correcto
  - Manejo de errores visible

### Etapa 5: Carpeta de Distribución
- [ ] Crear estructura `distribucion/`
- [ ] Copiar JAR, crear carpeta `datos/` con archivos iniciales
- [ ] Copiar `iniciar.bat`
- [ ] Crear `LEEME.txt` con instrucciones

### Etapa 6: Pruebas de Validación
- [ ] Compilar: `mvn clean compile`
- [ ] Tests: `mvn test`
- [ ] Package: `mvn package`
- [ ] Ejecutar JAR: `java -jar target/SaludVida.jar`
- [ ] Verificar login (admin/encargado)
- [ ] Verificar CRUD medicamentos
- [ ] Verificar ventas e inventario
- [ ] Verificar persistencia tras reinicio
- [ ] Probar en carpeta `distribucion/` aislada

---

## 7. Riesgos y Mitigaciones

| Riesgo | Probabilidad | Impacto | Mitigación |
|--------|--------------|---------|------------|
| Java 25 no disponible | Alta | Bloqueante | Cambiar a Java 17 LTS |
| Rutas relativas fallan | Media | Alto | Usar rutas relativas al JAR |
| Permisos escritura datos | Media | Medio | Verificar permisos en iniciar.bat |
| Archivos datos corruptos | Baja | Alto | Backup automático antes de escribir |
| Incompatibilidad Swing | Baja | Medio | Probar en Java 17/21 |

---

## 8. Preguntas para Confirmación

1. **Versión Java objetivo**: ¿Java 17 LTS (recomendado) o Java 21 LTS?
2. **Paquete para Main**: ¿Mover `Main` a `app.Main` o mantener en default?
3. **Archivos datos iniciales**: ¿Usar los actuales de `datos/` como plantilla o crear vacíos?
4. **Variable de entorno**: ¿Agregar `SALUDVIDA_DATA_DIR` para flexibilidad?
5. **Backup automático**: ¿Mantener mecanismo `.bak` actual en distribución?

---

## 9. Entregables Finales

1. ✅ `SaludVida.jar` - JAR ejecutable con dependencias
2. ✅ `distribucion/` - Carpeta completa de distribución
3. ✅ `iniciar.bat` - Script de inicio para Windows
4. ✅ `LEEME.txt` - Documentación de usuario
5. ✅ Informe de cambios realizados
6. ✅ Resultados de pruebas
7. ✅ Guía de compartición/ejecución

---

**Estado**: Plan listo para revisión. Esperando autorización para proceder con la implementación.