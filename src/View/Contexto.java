package View;

//Contexto de navegação: registo actualmente seleccionado
//(detalhe / edição). Definido antes de chamar Rotas.ir(...).
public final class Contexto {
    private Contexto() { }

    public static Integer idCliente;
    public static String documentoProprietario;
    public static String matriculaVeiculo;
    public static Integer idCarregamento;

    public static void limpar() {
        idCliente = null;
        documentoProprietario = null;
        matriculaVeiculo = null;
        idCarregamento = null;
    }
}
