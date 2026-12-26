package app.concurrent;

import javafx.application.Platform;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Ejecuta trabajo bloqueante (acceso a la base de datos) fuera del hilo de UI de JavaFX,
 * y entrega el resultado de vuelta en ese mismo hilo.
 *
 * Se usa un único hilo de fondo, en vez de uno nuevo por llamada, porque DatabaseConnection
 * no mantiene un pool de conexiones: cada consulta abre su propia conexión JDBC. Serializar
 * el trabajo evita que varios clicks rápidos disparen conexiones simultáneas contra la base,
 * y de paso garantiza que las actualizaciones de UI lleguen en el mismo orden en que se pidieron.
 */
public final class Background {

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(Background::newDaemonThread);

    private Background() {}

    public static <T> void supply(Supplier<T> work, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        EXECUTOR.submit(() -> {
            try {
                T result = work.get();
                Platform.runLater(() -> onSuccess.accept(result));
            } catch(Throwable e) {
                Platform.runLater(() -> onError.accept(e));
            }
        });
    }

    public static void run(Runnable work, Runnable onSuccess, Consumer<Throwable> onError) {
        supply(() -> { work.run(); return (Void) null; }, ignored -> onSuccess.run(), onError);
    }

    private static Thread newDaemonThread(Runnable r) {
        Thread thread = new Thread(r, "dailyme-background");
        thread.setDaemon(true);

        return thread;
    }
}
