package Persistencia;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Dercio C Custodio
 */

public class Persistencia {

    // Grava a lista inteira num ficheiro de objectos (substitui o conteúdo anterior)
    public static <T extends Serializable> void guardar(String caminho, List<T> lista) {
        ArrayList<T> copia = new ArrayList<>(lista);   // garante um tipo serializável
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(caminho))) {
            out.writeObject(copia);
        } catch (IOException e) {
            System.out.println("Erro ao gravar " + caminho + ": " + e.getMessage());
        }
    }

    // Lê a lista do ficheiro. Se o ficheiro não existir, devolve lista vazia.
    @SuppressWarnings("unchecked")
    public static <T extends Serializable> List<T> carregar(String caminho) {
        File ficheiro = new File(caminho);
        if (!ficheiro.exists() || ficheiro.length() == 0)
            return new ArrayList<>();

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(ficheiro))) {
            return (List<T>) in.readObject();
        } catch (EOFException e) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Erro ao ler " + caminho + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
