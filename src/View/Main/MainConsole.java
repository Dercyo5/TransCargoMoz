package View.Main;

import Model.Carregamento;
import Model.Cliente;
import Model.Proprietario;
import Model.Veiculo;
import Controller.CarregamentoController;
import Controller.ClienteController;
import Controller.ProprietarioController;
import Controller.VeiculoController;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/**
 *
 * @author 
 */

public class MainConsole {

    private static final Scanner in = new Scanner(System.in);
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // A ordem de criação respeita as dependências
    private static final ProprietarioController proprietarios = new ProprietarioController();
    private static final VeiculoController veiculos = new VeiculoController(proprietarios);
    private static final ClienteController clientes = new ClienteController();
    private static final CarregamentoController carregamentos = new CarregamentoController(clientes, veiculos, proprietarios);

    public static void main(String[] args) {
        int op;
        do {
            System.out.println("\n===== TransCarga Mocambique =====");
            System.out.println("1  - Cadastrar proprietario           (a)");
            System.out.println("2  - Cadastrar veiculo                (b, c)");
            System.out.println("3  - Actualizar proprietario          (d)");
            System.out.println("4  - Actualizar veiculo               (d)");
            System.out.println("5  - Listar camioes por capacidade    (e)");
            System.out.println("6  - Listar carrinhas por capacidade  (f)");
            System.out.println("7  - Listar proprietarios");
            System.out.println("8  - Listar todos os veiculos");
            System.out.println("9  - Mostrar estrutura das arvores");
            System.out.println("10 - Cadastrar cliente                (g)");
            System.out.println("11 - Registar carregamento            (h, i)");
            System.out.println("12 - Listar carregamentos             (j)");
            System.out.println("13 - Carregamentos de um proprietario (k)");
            System.out.println("14 - Total arrecadado por veiculo     (l)");
            System.out.println("15 - Listar clientes");
            System.out.println("0  - Sair");
            op = lerInt("Opcao: ");

            try {
                switch (op) {
                    case 1: cadastrarProprietario(); 
                            break;
                    case 2: cadastrarVeiculo(); 
                            break;
                    case 3: actualizarProprietario(); 
                            break;
                    case 4: actualizarVeiculo(); 
                            break;
                    case 5: listarTitulo("Camioes (capacidade crescente)",
                                         veiculos.listarCamioesPorCapacidade());
                            break;
                    case 6: listarTitulo("Carrinhas de carga (capacidade crescente)",
                                         veiculos.listarCarrinhasPorCapacidade()); 
                            break;
                    case 7: listar(proprietarios.listar());  
                            break;
                    case 8: listar(veiculos.listar()); 
                            break;
                    case 9: mostrarEstruturas(); 
                            break;
                    case 10: cadastrarCliente(); 
                            break;
                    case 11: registarCarregamento(); 
                            break;
                    case 12: listar(carregamentos.listar()); 
                            break;
                    case 13: carregamentosDoProprietario(); 
                            break;
                    case 14: totalPorVeiculo(); 
                            break;
                    case 15: listar(clientes.listar());
                            break;
                    case 0: System.out.println("Ate logo!"); 
                            break;
                    default: System.out.println("Opcao invalida.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (op != 0);
    }

    // ---------- proprietários e veículos ----------

    private static void cadastrarProprietario() {
        String doc = lerTexto("Documento de identificacao: ");
        String nome = lerTexto("Nome: ");
        String contacto = lerTexto("Contacto: ");
        
        proprietarios.cadastrar(doc, nome, contacto);
        
        System.out.println("Proprietario cadastrado.");
    }

    private static void cadastrarVeiculo() {
        int tipo = lerInt("Tipo (1 = Camiao, 2 = Carrinha): ");
        String mat = lerTexto("Matricula: ");
        String marca = lerTexto("Marca: ");
        String modelo = lerTexto("Modelo: ");
        double cap = lerDouble("Capacidade (toneladas): ");
        String doc = lerTexto("Documento do proprietario: ");
        
        veiculos.cadastrar(tipo, mat, marca, modelo, cap, doc);
        
        System.out.println("Veiculo cadastrado.");
    }

    private static void actualizarProprietario() {
        String doc = lerTexto("Documento do proprietario: ");
        Proprietario p = proprietarios.pesquisar(doc);
        
        if (p == null) {
            System.out.println("Nao encontrado."); 
            return; 
        }
        
        System.out.println("Actual: " + p);
        System.out.println("(deixa em branco para manter)");
        String nome = lerTexto("Novo nome: ");
        String contacto = lerTexto("Novo contacto: ");
        
        proprietarios.actualizar(doc, nome, contacto);
        
        System.out.println("Proprietario actualizado.");
    }

    private static void actualizarVeiculo() {
        String mat = lerTexto("Matricula: ");
        Veiculo v = veiculos.pesquisar(mat);
        
        if (v == null) { 
            System.out.println("Nao encontrado."); 
            return; 
        }
        
        System.out.println("Actual: " + v);
        System.out.println("(deixa em branco para manter; capacidade 0 mantem)");
        String marca = lerTexto("Nova marca: ");
        String modelo = lerTexto("Novo modelo: ");
        double cap = lerDouble("Nova capacidade (0 = manter): ");
        String doc = lerTexto("Novo proprietario (documento): ");
        
        veiculos.actualizar(mat, marca, modelo, cap, doc);
        
        System.out.println("Veiculo actualizado.");
    }

    // ---------- clientes e carregamentos ----------

    private static void cadastrarCliente() {
        String nome = lerTexto("Nome: ");
        String contacto = lerTexto("Contacto: ");
        String local = lerTexto("Localizacao: ");
        
        Cliente c = clientes.cadastrar(nome, contacto, local);
        
        System.out.println("Cliente cadastrado com o id " + c.getId() + ".");
    }
    
    private static void registarCarregamento() {
        int idCliente = lerInt("Id do cliente: ");
        String mat = lerTexto("Matricula do veiculo: ");
        double qtd = lerDouble("Quantidade (toneladas): ");
        String origem = lerTexto("Local de origem: ");
        String destino = lerTexto("Destino: ");
        LocalDate data = lerData("Data (dd/MM/yyyy): ");
        double valor = lerDouble("Valor cobrado (MT): ");

        Carregamento g = carregamentos.registar(idCliente, mat, qtd, origem, destino, data, valor);
        
        System.out.println("Carregamento registado: " + g);
    }

    private static void carregamentosDoProprietario() {
        String doc = lerTexto("Documento do proprietario: ");
        listarTitulo("Transportes do proprietario " + doc, carregamentos.listarDoProprietario(doc));
    }

    private static void totalPorVeiculo() {
        String mat = lerTexto("Matricula do veiculo: ");
        
        double total = carregamentos.totalArrecadadoPorVeiculo(mat);
        
        System.out.println("Total arrecadado pelo veiculo " + mat.trim().toUpperCase()+ ": " + total + " MT");
    }

    private static void mostrarEstruturas() {
        System.out.println("=== Proprietarios ===");
        proprietarios.mostrarEstrutura();
        System.out.println("=== Veiculos ===");
        veiculos.mostrarEstrutura();
        System.out.println("=== Clientes ===");
        clientes.mostrarEstrutura();
        System.out.println("=== Carregamentos ===");
        carregamentos.mostrarEstrutura();
    }

    private static <T> void listarTitulo(String titulo, List<T> lista) {
        System.out.println("--- " + titulo + " ---");
        listar(lista);
    }

    private static <T> void listar(List<T> lista) {
        if (lista.isEmpty()) {
            System.out.println("(sem registos)"); 
            return; 
        }
        for (T t : lista){ 
            System.out.println(t);
        }
    }

    private static String lerTexto(String msg) {
        System.out.print(msg);
        return in.nextLine();
    }

    private static int lerInt(String msg) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(msg).trim());
            } catch (NumberFormatException e) {
                System.out.println("Numero inteiro invalido.");
            }
        }
    }

    private static double lerDouble(String msg) {
        while (true) {
            try {
                return Double.parseDouble(lerTexto(msg).trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Numero invalido.");
            }
        }
    }

    private static LocalDate lerData(String msg) {
        while (true) {
            try {
                return LocalDate.parse(lerTexto(msg).trim(), FORMATO);
            } catch (DateTimeParseException e) {
                System.out.println("Data invalida. Use o formato dd/MM/yyyy.");
            }
        }
    }
}