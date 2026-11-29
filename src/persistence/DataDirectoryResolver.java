package persistence;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Utilidad para resolver el directorio de datos de la aplicación.
 * Prioridad:
 * 1. Variable de entorno SALUDVIDA_DATA_DIR
 * 2. Directorio donde se encuentra el JAR ejecutable + /datos
 * 3. Directorio de trabajo actual + /datos (desarrollo)
 */
public final class DataDirectoryResolver {

    private static final String ENV_VAR = "SALUDVIDA_DATA_DIR";
    private static final String DATA_FOLDER = "datos";
    private static Path cachedDirectory;

    private DataDirectoryResolver() {}

    /**
     * Obtiene el directorio de datos resolviendo la ruta apropiada.
     *
     * @return directorio de datos (se crea si no existe)
     * @throws IOException si no se puede crear el directorio
     */
    public static Path getDataDirectory() throws IOException {
        if (cachedDirectory != null) {
            return cachedDirectory;
        }

        // 1. Variable de entorno
        String envDir = System.getenv(ENV_VAR);
        if (envDir != null && !envDir.isBlank()) {
            Path p = Paths.get(envDir).toAbsolutePath().normalize();
            Files.createDirectories(p);
            cachedDirectory = p;
            return p;
        }

        // 2. Raíz del proyecto (busca pom.xml o src hacia arriba desde el working dir)
        Path projectRoot = findProjectRoot(Paths.get("").toAbsolutePath());
        if (projectRoot != null) {
            Path p = projectRoot.resolve(DATA_FOLDER).toAbsolutePath().normalize();
            Files.createDirectories(p);
            cachedDirectory = p;
            return p;
        }

        // 3. Directorio del JAR
        Path jarDir = getJarDirectory();
        if (jarDir != null) {
            Path p = jarDir.resolve(DATA_FOLDER).toAbsolutePath().normalize();
            Files.createDirectories(p);
            cachedDirectory = p;
            return p;
        }

        // 4. Directorio de trabajo (fallback para desarrollo)
        Path p = Paths.get("").toAbsolutePath().resolve(DATA_FOLDER).normalize();
        Files.createDirectories(p);
        cachedDirectory = p;
        return p;
    }

    private static Path findProjectRoot(Path start) {
        Path current = start.toAbsolutePath().normalize();
        while (current != null) {
            if (Files.exists(current.resolve("pom.xml")) || Files.exists(current.resolve("src"))) {
                return current;
            }
            current = current.getParent();
        }
        return null;
    }

    /**
     * Obtiene el directorio donde se encuentra el JAR ejecutable.
     * Funciona tanto para JAR externo como para clases sueltas (desarrollo).
     *
     * @return directorio del JAR o null si no se puede determinar
     */
    private static Path getJarDirectory() {
        try {
            // Obtener la ubicación de esta clase
            URI uri = DataDirectoryResolver.class.getProtectionDomain().getCodeSource().getLocation().toURI();

            // Si es un archivo JAR
            if (uri.getScheme().equals("file") && uri.getPath().endsWith(".jar")) {
                Path jarPath = Paths.get(uri);
                return jarPath.getParent();
            }

            // Si es un directorio de clases (desarrollo con Maven/IDE)
            if (uri.getScheme().equals("file")) {
                Path classPath = Paths.get(uri);
                // Subir hasta encontrar target/classes o src
                Path current = classPath;
                while (current != null) {
                    if (current.endsWith("target") || current.endsWith("classes") || Files.exists(current.resolve("src"))) {
                        return current.getParent(); // Directorio del proyecto
                    }
                    current = current.getParent();
                }
                return classPath.getParent();
            }

            // Si estamos en un FileSystem personalizado (ej. JAR con shade)
            if (uri.getScheme().equals("jar")) {
                // jar:file:/ruta/al/jar!/persistence/DataDirectoryResolver.class
                String path = uri.getPath();
                int idx = path.indexOf("!/");
                if (idx > 0) {
                    String jarPathStr = path.substring(0, idx);
                    if (jarPathStr.startsWith("file:")) {
                        jarPathStr = jarPathStr.substring(5);
                    }
                    Path jarPath = Paths.get(new URI(jarPathStr));
                    return jarPath.getParent();
                }
            }
        } catch (URISyntaxException e) {
            // Ignorar y usar fallback
        }
        return null;
    }

    /**
     * Resuelve la ruta completa para un archivo de datos específico.
     *
     * @param nombreArchivo nombre del archivo (ej. "medicamentos.txt")
     * @return ruta completa al archivo de datos
     * @throws IOException si no se puede crear el directorio
     */
    public static Path resolve(String nombreArchivo) throws IOException {
        return getDataDirectory().resolve(nombreArchivo);
    }

    /**
     * Fuerza la recalculación del directorio (útil para tests).
     */
    public static void reset() {
        cachedDirectory = null;
    }
}