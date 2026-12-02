package View;

import java.util.function.Consumer;

// Ponto único de navegação entre ecrãs (apenas interface, sem lógica de negócio). 
public final class Rotas {
    private static Consumer<String> destino = r -> { };

    private Rotas() { }

    public static void definir(Consumer<String> d) { destino = d; }

    public static void ir(String rota) { destino.accept(rota); }
}
