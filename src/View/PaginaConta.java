package View;

import View.Utils.PainelArredondado;
import View.Utils.Ui;
import View.Utils.Tema;
import View.Utils.Botao;
import View.Utils.CampoTexto;
import View.Utils.CampoSenha;
import View.Utils.Icone;
import javax.swing.*;
import java.awt.*;

// Ecrãs da conta: Meu perfil e Definições da conta e segurança.
public final class PaginaConta {
    private PaginaConta() { }

    public static JComponent perfil() {
        PainelArredondado f = Ui.cartaoForm("Dados do perfil", "Estes dados identificam a sua conta na plataforma.");
        Ui.empilhar(f, 0, Ui.campo("Nome de apresentação *", new CampoTexto("").valor("Operações"), null));
        Ui.empilhar(f, 16, Ui.linha2(
                Ui.campo("E-mail *", new CampoTexto("").valor("operacoes@transcarga.co.mz"), null),
                Ui.campo("Contacto *", new CampoTexto("").valor("+258 84 700 1234"), null)));
        Ui.empilhar(f, 16, Ui.campo("Organização", new CampoTexto("").valor("TransCarga Moçambique").suave(),
                "A organização é definida pelo administrador da plataforma."));
        Ui.empilhar(f, 16, Ui.rotulado("Função na plataforma", "Administrador"));
        Ui.rodapeForm(f, "Guardar alterações", "perfil");

        PainelArredondado conta = Ui.cartao();
        Ui.empilhar(conta, 0, Tema.texto("A sua conta", 14, Font.BOLD, Tema.TEXTO));
        JPanel av = Tema.transparente(new FlowLayout(FlowLayout.CENTER, 0, 0));
        PainelArredondado avatar = new PainelArredondado(80, Tema.VERDE_CLARO, null);
        avatar.setLayout(new GridBagLayout());
        avatar.setPreferredSize(new Dimension(64, 64));
        avatar.add(Tema.texto("OP", 17, Font.BOLD, Tema.VERDE_TEXTO));
        av.add(avatar);
        Ui.empilhar(conta, 14, av);
        JLabel nome = Tema.texto("Operações", 15, Font.BOLD, Tema.TEXTO);
        nome.setHorizontalAlignment(SwingConstants.CENTER);
        nome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        Ui.empilhar(conta, 10, nome);
        JPanel pil = Tema.transparente(new FlowLayout(FlowLayout.CENTER, 0, 0));
        pil.add(Ui.pilula("Administrador"));
        Ui.empilhar(conta, 6, pil);
        Ui.empilhar(conta, 14, Ui.rotulado("Organização", "TransCarga Moçambique"));

        JPanel lateral = Ui.pilha(16, conta,
                Ui.cartaoLateral("Segurança",
                        Ui.texto("A palavra-passe e as preferências da conta são geridas em Definições.", 250),
                        new Botao("Gerir segurança", Botao.Estilo.SECUNDARIO, Icone.Tipo.ESCUDO).para("definicoes")));

        return Ui.pilha(16,
                Ui.cabecalho("Meu perfil", "Consulte os dados da sua conta e mantenha os seus contactos actualizados.",
                        new Botao("Definições da conta", Botao.Estilo.SECUNDARIO, Icone.Tipo.DEFINICOES).para("definicoes")),
                Ui.duasColunas(f, lateral));
    }

    public static JComponent definicoes() {
        PainelArredondado pref = Ui.cartaoForm("Preferências da conta", "Configuração de apresentação da plataforma.");

        PainelArredondado pw = Ui.cartaoForm("Alterar palavra-passe", "Confirme a palavra-passe actual antes de definir uma nova.");
        Ui.empilhar(pw, 0, Ui.campo("Palavra-passe actual *", new CampoSenha("Introduza a palavra-passe actual"), null));
        Ui.empilhar(pw, 16, Ui.linha2(
                Ui.campo("Nova palavra-passe *", new CampoSenha("Mín. 8 caracteres"), null),
                Ui.campo("Confirmar nova palavra-passe *", new CampoSenha("Repita a nova palavra-passe"), null)));
        Ui.empilhar(pw, 8, Tema.texto("Combine letras maiúsculas, minúsculas, números e símbolos.", 10.5f, Font.PLAIN, Tema.SUAVE));
        Ui.empilhar(pw, 20, Ui.linha());
        JPanel r = Tema.transparente(new BorderLayout());
        r.add(Tema.texto("* Campos obrigatórios", 10.5f, Font.PLAIN, Tema.SUAVE), BorderLayout.WEST);
        JPanel bt = Tema.transparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bt.add(new Botao("Cancelar", Botao.Estilo.SECUNDARIO));
        bt.add(new Botao("Actualizar palavra-passe", Botao.Estilo.PRIMARIO, Icone.Tipo.CHECK));
        r.add(bt, BorderLayout.EAST);
        Ui.empilhar(pw, 14, r);

        PainelArredondado acesso = Ui.cartao();

        PainelArredondado sessao = Ui.cartao();
        Ui.empilhar(sessao, 0, Tema.texto("Sessão", 14, Font.BOLD, Tema.TEXTO));
        JPanel ln = Tema.transparente(new FlowLayout(FlowLayout.LEFT, 8, 0));
        ln.add(new JLabel(new Icone(Icone.Tipo.MONITOR, 14, Tema.SUAVE)));
        ln.add(Tema.texto("Área de gestão", 11.5f, Font.BOLD, Tema.TEXTO));
        Ui.empilhar(sessao, 12, ln);
        Ui.empilhar(sessao, 12, new Botao("Terminar sessão", Botao.Estilo.SECUNDARIO, Icone.Tipo.ENTRAR).para("login"));

        JPanel lateral = Ui.pilha(16, acesso,
                Ui.aviso(Icone.Tipo.ESCUDO, "Proteja as suas credenciais",
                        "Não partilhe a palavra-passe. Utilize uma combinação forte e evite reutilizar palavras-passe de outros serviços.", 220),
                sessao);

        return Ui.pilha(16,
                Ui.cabecalho("Definições da conta e segurança", "Defina as preferências da conta e proteja o acesso à plataforma.",
                        new Botao("Meu perfil", Botao.Estilo.SECUNDARIO, Icone.Tipo.UTILIZADOR).para("perfil")),
                Ui.duasColunas(Ui.pilha(16, pref, pw), lateral));
    }

    public static JComponent painel() {
        return Ui.pilha(16,
                Ui.cabecalho("Painel operacional", "Resumo da operação da TransCarga Moçambique."),
                Ui.aviso(Icone.Tipo.INFO, "===============================================",
                        "Pagina inicial."));
    }
}
