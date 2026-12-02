package View.Utils;

import View.Rotas;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Células prontas para as tabelas.
public final class Celula {
    private Celula() { }

    private static void ligar(JComponent c, String rota) {
        if (rota == null) return;
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { Rotas.ir(rota); }
        });
    }

    private static void ligar(JComponent c, Runnable acao) {
        if (acao == null) return;
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { acao.run(); }
        });
    }

    public static JComponent texto(String t) { return Tema.texto(t, 12, Font.PLAIN, Tema.TEXTO); }

    public static JComponent link(String t, String rota) {
        JLabel l = Tema.texto(t, 12, Font.BOLD, Tema.VERDE_TEXTO);
        ligar(l, rota);
        return l;
    }

    public static JComponent link(String t, Runnable acao) {
        JLabel l = Tema.texto(t, 12, Font.BOLD, Tema.VERDE_TEXTO);
        ligar(l, acao);
        return l;
    }

    public static JComponent acao(String t, String rota) {
        JLabel l = Tema.texto(t, 11.5f, Font.BOLD, Tema.VERDE_TEXTO);
        ligar(l, rota);
        return l;
    }

    public static JComponent acao(String t, Runnable acao) {
        JLabel l = Tema.texto(t, 11.5f, Font.BOLD, Tema.VERDE_TEXTO);
        ligar(l, acao);
        return l;
    }

    public static JComponent duplo(String principal, String secundario) {
        JPanel p = Tema.caixa(BoxLayout.Y_AXIS);
        p.add(Tema.texto(principal, 12, Font.PLAIN, Tema.TEXTO));
        p.add(Box.createVerticalStrut(2));
        p.add(Tema.texto(secundario, 10, Font.PLAIN, Tema.SUAVE));
        return p;
    }

    public static JComponent linkDuplo(String principal, String secundario, String rota) {
        JPanel p = Tema.caixa(BoxLayout.Y_AXIS);
        p.add(Tema.texto(principal, 12, Font.BOLD, Tema.VERDE_TEXTO));
        p.add(Box.createVerticalStrut(2));
        p.add(Tema.texto(secundario, 10, Font.PLAIN, Tema.SUAVE));
        ligar(p, rota);
        return p;
    }

    public static JComponent linkDuplo(String principal, String secundario, Runnable acao) {
        JPanel p = Tema.caixa(BoxLayout.Y_AXIS);
        p.add(Tema.texto(principal, 12, Font.BOLD, Tema.VERDE_TEXTO));
        p.add(Box.createVerticalStrut(2));
        p.add(Tema.texto(secundario, 10, Font.PLAIN, Tema.SUAVE));
        ligar(p, acao);
        return p;
    }
}