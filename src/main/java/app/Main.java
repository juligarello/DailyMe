package app;

/**
 * Punto de entrada de la aplicación.
 *
 * Se mantiene separado de la clase que extiende Application
 * para evitar problemas de classpath/module-path que ocurren
 * cuando el lanzador (el .jar ejecutable) intenta detectar
 * JavaFX y la clase main ya hereda de Application.
 */
public class Main {

    public static void main(String[] args) {
        App.main(args);
    }
}
