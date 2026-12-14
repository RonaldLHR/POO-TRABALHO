package barbearia.ui;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Título de cada tela, desenhado como uma placa de madeira com faixa e ornamentos. */
public class Letreiro extends JComponent {

    private static final long serialVersionUID = 1L;

    private final String titulo;
    private final String subtitulo;

    public Letreiro(String titulo, String subtitulo) {
        this.titulo = titulo.toUpperCase(Tema.BRASIL);
        this.subtitulo = subtitulo;
        setPreferredSize(new Dimension(600, 92));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        // placa de madeira
        g.setPaint(new GradientPaint(0, 0, Tema.MARROM_MEDIO, 0, h, Tema.MARROM));
        g.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
        // veios da madeira
        g.setColor(new Color(0, 0, 0, 25));
        for (int y = 8; y < h; y += 7) {
            g.drawLine(10, y, w - 10, y + ((y / 7) % 3) - 1);
        }
        g.setStroke(new BasicStroke(3f));
        g.setColor(Tema.DOURADO);
        g.drawRoundRect(4, 4, w - 9, h - 9, 12, 12);
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(9, 9, w - 19, h - 19, 8, 8);

        // título com sombra
        Font f = Tema.titulo(34);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int larguraTitulo = fm.stringWidth(titulo);
        int tx = (w - larguraTitulo) / 2;
        int ty = 46;
        g.setColor(Color.BLACK);
        g.drawString(titulo, tx + 2, ty + 2);
        g.setColor(Tema.CREME);
        g.drawString(titulo, tx, ty);

        // ornamentos laterais
        g.setColor(Tema.DOURADO);
        int meio = ty - fm.getAscent() / 3;
        desenharOrnamento(g, tx - 20, meio, -1);
        desenharOrnamento(g, tx + larguraTitulo + 20, meio, 1);

        // subtítulo
        g.setFont(Tema.texto(14).deriveFont(Font.ITALIC));
        fm = g.getFontMetrics();
        g.setColor(Tema.DOURADO);
        g.drawString(subtitulo, (w - fm.stringWidth(subtitulo)) / 2, 72);
        g.dispose();
    }

    private void desenharOrnamento(Graphics2D g, int x, int y, int direcao) {
        int comprimento = 70;
        g.setStroke(new BasicStroke(2f));
        g.drawLine(x, y, x + direcao * comprimento, y);
        g.fillOval(x - 4, y - 4, 8, 8);
        int[] xs = {x + direcao * comprimento, x + direcao * (comprimento + 8), x + direcao * comprimento};
        int[] ys = {y - 5, y, y + 5};
        g.fillPolygon(xs, ys, 3);
    }
}
