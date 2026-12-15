package com.easyautomation.nexflow.ui.comp;

import com.easyautomation.nexflow.modelo.ErrorApp;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

// aqui ejecuto trabajos lentos (internet, base de datos) en segundo plano
// asi la ventana no se queda congelada mientras se espera a Firebase
public class Tarea {

    public static <T> void ejecutar(Callable<T> trabajo, Consumer<T> siVaBien, Consumer<String> siFalla) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return trabajo.call();
            }

            @Override
            protected void done() {
                try {
                    siVaBien.accept(get());
                } catch (ExecutionException e) {
                    // aqui si es un error mio enseno su mensaje, si no un mensaje generico
                    if (e.getCause() instanceof ErrorApp err) {
                        siFalla.accept(err.getMessage());
                    } else {
                        e.getCause().printStackTrace();
                        siFalla.accept("Ha ocurrido un error inesperado, vuelve a intentarlo");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }
}
