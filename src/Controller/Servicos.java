package Controller;

/**
 *
 * @author Dercio C Custodio
 */
public final class Servicos {
    private Servicos() { }

    public static final ProprietarioController proprietarios = new ProprietarioController();
    public static final ClienteController clientes = new ClienteController();
    public static final VeiculoController veiculos = new VeiculoController(proprietarios);
    public static final CarregamentoController carregamentos = new CarregamentoController(clientes, veiculos, proprietarios);
    
}