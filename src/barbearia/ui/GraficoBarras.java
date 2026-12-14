package barbearia.ui;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/** Gráfico de barras simples desenhado com Java2D, no estilo cartaz antigo. */
public class GraficoBarras extends JComponent {

    private static final long serialVersionUID = 1L;

    private final String titulo;
    private Map<String, Double> valores = new LinkedHashMap<String, Double>();

    public GraficoBarras(String titulo) {
        this.titulo = titulo;
        setPreferredSize(new Dimension(380, 300));
    }

    public void setValores(Map<String, Double> valores) {
        this.valores = valores;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        g.setColor(Tema.CREME);
        g.fillRect(0, 0, w, h);
        g.setColor(Tema.MARROM);
        g.setStroke(new BasicStroke(2f));
        g.drawRect(1, 1, w - 3, h - 3);

        g.setFont(Tema.titulo(17));
        FontMetrics fm = g.getFontMetrics();
        String t = titulo.toUpperCase(Tema.BRASIL);
        g.drawString(t, (w - fm.stringWidth(t)) / 2, 28);

        int topo = 60;
        int base = h - 46;
        int esquerda = 20;
        int largura = w - 40;

        double max = 0;
        for (double v : valores.values()) {
            max = Math.max(max, v);
        }

        // linhas de grade
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{4f, 4f}, 0f));
        g.setColor(Tema.PAPEL.darker());
        for (int i = 0; i <= 4; i++) {
            int y = base - (base - topo) * i / 4;
            g.drawLine(esquerda, y, esquerda + largura, y);
        }
        g.setStroke(new BasicStroke(2f));
        g.setColor(Tema.MARROM);
        g.drawLine(esquerda, base, esquerda + largura, base);

        if (valores.isEmpty() || max <= 0) {
            g.setFont(Tema.texto(14));
            g.setColor(Tema.MARROM_CLARO);
            String vazio = "Nenhum atendimento no período";
            fm = g.getFontMetrics();
            g.drawString(vazio, (w - fm.stringWidth(vazio)) / 2, (topo + base) / 2);
            g.dispose();
            return;
        }

        int n = valores.size();
        int espaco = largura / n;
        int larguraBarra = Math.min(70, (int) (espaco * 0.6));
        Color[] cores = {Tema.VERMELHO, Tema.AZUL, Tema.VERDE, Tema.MARROM_MEDIO};
        int i = 0;
        for (Map.Entry<String, Double> e : valores.entrySet()) {
            int altura = (int) ((base - topo - 18) * (e.getValue() / max));
            int x = esquerda + i * espaco + (espaco - larguraBarra) / 2;
            int y = base - altura;

            g.setColor(new Color(0, 0, 0, 50));
            g.fillRect(x + 4, y + 4, larguraBarra, altura - 4);
            g.setColor(cores[i % cores.length]);
            g.fillRect(x, y, larguraBarra, altura);
            g.setColor(Tema.DOURADO);
            g.setStroke(new BasicStroke(2f));
            g.drawRect(x, y, larguraBarra, altura);

            g.setFont(Tema.textoNegrito(12));
            fm = g.getFontMetrics();
            String valor = Tema.moeda(e.getValue());
            g.setColor(Tema.TINTA);
            g.drawString(valor, x + (larguraBarra - fm.stringWidth(valor)) / 2, y - 6);

            g.setFont(Tema.texto(12));
            fm = g.getFontMetrics();
            String nome = e.getKey();
            while (fm.stringWidth(nome) > espaco - 4 && nome.length() > 3) {
                nome = nome.substring(0, nome.length() - 1);
            }
            g.drawString(nome, x + (larguraBarra - fm.stringWidth(nome)) / 2, base + 20);
            i++;
        }
        g.dispose();
    }
}
