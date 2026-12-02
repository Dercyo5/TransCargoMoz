package View.Utils;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.*;

// Ícones desenhados em vectores (grelha 24x24), sem ficheiros externos.
public final class Icone implements Icon {

    public enum Tipo {
        PAINEL, PROPRIETARIOS, VEICULOS, CLIENTES, CARREGAMENTOS, UTILIZADOR, DEFINICOES, PESQUISA,
        SINO, MAIS, SETA_ESQ, SETA_DIR, SETA_CIMA_DIR, CHECK, CHECK_CIRCULO, AJUDA, PIN, LINK, OLHO,
        OLHO_RISCADO, CADEADO, EMAIL, CHAVE, ESCUDO, CHEVRON, ENTRAR, INFO, MONITOR, EDITAR
    }

    private final Tipo tipo;
    private final int tam;
    private final Color cor;

    public Icone(Tipo tipo, int tam, Color cor) {
        this.tipo = tipo;
        this.tam = tam;
        this.cor = cor;
    }

    @Override public int getIconWidth() { 
        return tam;
    }

    @Override public int getIconHeight() { 
        return tam; 
    }

    @Override
    public void paintIcon(Component c, Graphics g0, int x, int y) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        double s = tam / 24.0;
        g.scale(s, s);
        g.setColor(cor);
        g.setStroke(new BasicStroke(tam <= 14 ? 2.3f : 1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        desenhar(g);
        g.dispose();
    }

    private static void l(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private static void poli(Graphics2D g, double... p) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2){
            path.lineTo(p[i], p[i + 1]);
        }
        g.draw(path);
    }

    private static void circ(Graphics2D g, double cx, double cy, double r) {
        g.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
    }

    private static void caixa(Graphics2D g, double x, double y, double w, double h, double r) {
        g.draw(new RoundRectangle2D.Double(x, y, w, h, r, r));
    }

    private void desenhar(Graphics2D g) {
        switch (tipo) {
            case PAINEL:
                caixa(g, 3.5, 3.5, 7, 7, 2); caixa(g, 13.5, 3.5, 7, 7, 2);
                caixa(g, 3.5, 13.5, 7, 7, 2); caixa(g, 13.5, 13.5, 7, 7, 2);
                break;
            case PROPRIETARIOS:
            case UTILIZADOR: {
                circ(g, 12, 7.5, 4);
                Path2D.Double p = new Path2D.Double();
                p.moveTo(4.5, 21); p.curveTo(4.5, 16.5, 8, 14.5, 12, 14.5); p.curveTo(16, 14.5, 19.5, 16.5, 19.5, 21);
                g.draw(p);
                break;
            }
            case VEICULOS:
                caixa(g, 2, 6, 12, 10, 2);
                poli(g, 14, 9.5, 18, 9.5, 21.5, 13, 21.5, 16, 14, 16);
                circ(g, 7, 18, 2); circ(g, 17.5, 18, 2);
                break;
            case CLIENTES:
                caixa(g, 5, 3, 14, 18, 2);
                l(g, 9, 8, 15, 8); l(g, 9, 12, 15, 12);
                poli(g, 10, 21, 10, 17, 14, 17, 14, 21);
                break;
            case CARREGAMENTOS: {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(12, 2.5); p.lineTo(20.5, 7.2); p.lineTo(20.5, 16.8); p.lineTo(12, 21.5);
                p.lineTo(3.5, 16.8); p.lineTo(3.5, 7.2); p.closePath();
                g.draw(p);
                poli(g, 3.5, 7.2, 12, 12, 20.5, 7.2); l(g, 12, 12, 12, 21.5);
                break;
            }
            case DEFINICOES:
                circ(g, 12, 12, 3); circ(g, 12, 12, 7);
                for (int k = 0; k < 8; k++) {
                    double a = Math.PI / 4 * k;
                    l(g, 12 + 8.6 * Math.cos(a), 12 + 8.6 * Math.sin(a), 12 + 10.6 * Math.cos(a), 12 + 10.6 * Math.sin(a));
                }
                break;
            case PESQUISA:
                circ(g, 10.5, 10.5, 6.5); l(g, 15.5, 15.5, 20.5, 20.5);
                break;
            case SINO: {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(5.5, 17); p.curveTo(5.5, 12, 6.5, 5.5, 12, 5.5); p.curveTo(17.5, 5.5, 18.5, 12, 18.5, 17); p.closePath();
                g.draw(p);
                l(g, 12, 3, 12, 5.5);
                g.draw(new Arc2D.Double(9.5, 17.5, 5, 4, 180, 180, Arc2D.OPEN));
                break;
            }
            case MAIS:
                l(g, 12, 5, 12, 19); l(g, 5, 12, 19, 12);
                break;
            case SETA_ESQ:
                l(g, 19, 12, 5, 12); poli(g, 11, 6, 5, 12, 11, 18);
                break;
            case SETA_DIR:
                l(g, 5, 12, 19, 12); poli(g, 13, 6, 19, 12, 13, 18);
                break;
            case SETA_CIMA_DIR:
                l(g, 6.5, 17.5, 17.5, 6.5); poli(g, 8, 6.5, 17.5, 6.5, 17.5, 16);
                break;
            case CHECK:
                poli(g, 5, 12.5, 10, 17.5, 19, 7);
                break;
            case CHECK_CIRCULO:
                circ(g, 12, 12, 9); poli(g, 8, 12.3, 11, 15.3, 16, 9.3);
                break;
            case AJUDA: {
                circ(g, 12, 12, 9);
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                FontMetrics fm = g.getFontMetrics();
                g.drawString("?", 12f - fm.stringWidth("?") / 2f, 16.6f);
                break;
            }
            case PIN: {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(12, 21.5); p.curveTo(6.5, 15, 5, 12, 5, 9); p.curveTo(5, 5, 8, 2.5, 12, 2.5);
                p.curveTo(16, 2.5, 19, 5, 19, 9); p.curveTo(19, 12, 17.5, 15, 12, 21.5);
                g.draw(p); circ(g, 12, 9, 2.6);
                break;
            }
            case LINK: {
                AffineTransform antigo = g.getTransform();
                g.rotate(-Math.PI / 4, 12, 12);
                caixa(g, 1.5, 8.5, 12, 7, 7); caixa(g, 10.5, 8.5, 12, 7, 7);
                g.setTransform(antigo);
                break;
            }
            case OLHO:
            case OLHO_RISCADO: {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(2, 12); p.curveTo(5, 6.5, 9, 5.5, 12, 5.5); p.curveTo(15, 5.5, 19, 6.5, 22, 12);
                p.curveTo(19, 17.5, 15, 18.5, 12, 18.5); p.curveTo(9, 18.5, 5, 17.5, 2, 12); p.closePath();
                g.draw(p); circ(g, 12, 12, 3);
                if (tipo == Tipo.OLHO_RISCADO) l(g, 4, 20, 20, 4);
                break;
            }
            case CADEADO: {
                caixa(g, 5, 11, 14, 10, 2.5);
                Path2D.Double p = new Path2D.Double();
                p.moveTo(8, 11); p.lineTo(8, 8); p.curveTo(8, 2.5, 16, 2.5, 16, 8); p.lineTo(16, 11);
                g.draw(p);
                break;
            }
            case EMAIL:
                caixa(g, 3, 5, 18, 14, 3); poli(g, 3.5, 7, 12, 13, 20.5, 7);
                break;
            case CHAVE:
                circ(g, 8, 16, 4.5); l(g, 11.5, 12.5, 20, 4); l(g, 17, 7, 19, 9); l(g, 14.5, 9.5, 16.5, 11.5);
                break;
            case ESCUDO: {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(12, 3); p.lineTo(20, 6); p.lineTo(20, 12); p.curveTo(20, 17, 16.5, 20, 12, 22);
                p.curveTo(7.5, 20, 4, 17, 4, 12); p.lineTo(4, 6); p.closePath();
                g.draw(p);
                break;
            }
            case CHEVRON:
                poli(g, 6, 9, 12, 15, 18, 9);
                break;
            case ENTRAR:
                poli(g, 14, 4, 19, 4, 19, 20, 14, 20); l(g, 4, 12, 15, 12); poli(g, 10.5, 7.5, 15, 12, 10.5, 16.5);
                break;
            case INFO:
                circ(g, 12, 12, 9); l(g, 12, 11, 12, 16.5);
                g.fill(new Ellipse2D.Double(11.0, 6.5, 2, 2));
                break;
            case MONITOR:
                caixa(g, 3, 4, 18, 12, 2); l(g, 8, 20, 16, 20); l(g, 12, 16, 12, 20);
                break;
            case EDITAR: {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(4, 20); p.lineTo(5.2, 14.8); p.lineTo(16, 4); p.lineTo(20, 8); p.lineTo(9.2, 18.8); p.closePath();
                g.draw(p); l(g, 13.5, 6.5, 17.5, 10.5);
                break;
            }
            default:
                break;
        }
    }
}
