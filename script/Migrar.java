import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.flywaydb.core.api.output.MigrateResult;

/**
 * Aplica las migraciones de Flyway sin arrancar la aplicación Spring Boot.
 * Lo ejecuta script/db.sh con el classpath del backend; no forma parte del backend.
 *
 * Usa la misma carpeta de migraciones y la misma tabla de historial (flyway_schema_history)
 * que Flyway dentro de Spring Boot, así que da lo mismo migrar con este programa o al iniciar el backend.
 *
 * Argumentos: url usuario contraseña carpeta_de_migraciones
 */
public class Migrar {
    /**
     * @param args [0] URL JDBC de la base, [1] usuario, [2] contraseña, [3] carpeta con los .sql.
     *             Código de salida: 0 = ok, 1 = falló una migración, 2 = argumentos incorrectos.
     */
    public static void main(String[] args) {
        if (args.length != 4) {
            System.err.println("Uso: Migrar <jdbc-url> <usuario> <contraseña> <carpeta-migraciones>");
            System.exit(2);
        }
        // flyway: configurado para conectarse a la base y leer los scripts desde el disco ("filesystem:").
        Flyway flyway = Flyway.configure()
                .dataSource(args[0], args[1], args[2])
                .locations("filesystem:" + args[3])
                .load();

        // resultado: qué migraciones se ejecutaron y en qué versión quedó la base.
        MigrateResult resultado;
        try {
            resultado = flyway.migrate(); // aplica en orden los scripts que todavía no están en flyway_schema_history
        } catch (FlywayException e) {
            // Solo el mensaje, sin el stack trace completo.
            System.err.println("ERROR: " + e.getMessage());
            System.exit(1);
            return; // no se llega nunca (exit corta antes), pero el compilador lo exige para saber que resultado está asignado
        }

        if (resultado.migrationsExecuted == 0) {
            System.out.println("   La base ya estaba al día (versión " + resultado.initialSchemaVersion + "). No hubo scripts nuevos ni modificados.");
        } else {
            resultado.migrations.forEach(m -> System.out.println("   Aplicado "
                    + (m.version == null || m.version.isEmpty() ? "R" : "V" + m.version)
                    + " - " + m.description + " (" + m.filepath.replaceAll(".*/", "") + ", " + m.executionTime + " ms)"));
            System.out.println("   Versión actual: " + resultado.targetSchemaVersion);
        }
    }
}
