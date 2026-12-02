package View.Utils;

import java.awt.*;

// Distribui os filhos em colunas com larguras proporcionais fixas (alinha cabeçalho e linhas da tabela).
final class LinhasColunas implements LayoutManager {
    private final double[] pesos;
    private final int margem;
    private final int espaco;

    LinhasColunas(double[] pesos, int margem, int espaco) {
        this.pesos = pesos;
        this.margem = margem;
        this.espaco = espaco;
    }

    @Override public void addLayoutComponent(String nome, Component c) { }

    @Override public void removeLayoutComponent(Component c) { }

    @Override
    public Dimension preferredLayoutSize(Container p) {
        int h = 0;
        for (Component c : p.getComponents()){
            h = Math.max(h, c.getPreferredSize().height);
        }
        return new Dimension(100, h);
    }

    @Override public Dimension minimumLayoutSize(Container p) { 
        return preferredLayoutSize(p);
    }

    @Override
    public void layoutContainer(Container p) {
        Component[] cs = p.getComponents();
        int n = Math.min(cs.length, pesos.length);
        double total = 0;
        for (int i = 0; i < n; i++) total += pesos[i];
        Insets in = p.getInsets();
        int livre = p.getWidth() - in.left - in.right - 2 * margem - (n - 1) * espaco;
        int alt = p.getHeight() - in.top - in.bottom;
        int x = in.left + margem;
        for (int i = 0; i < n; i++) {
            int w = (int) Math.round(livre * pesos[i] / total);
            int h = Math.min(cs[i].getPreferredSize().height, alt);
            cs[i].setBounds(x, in.top + (alt - h) / 2, w, h);
            x += w + espaco;
        }
    }
}
