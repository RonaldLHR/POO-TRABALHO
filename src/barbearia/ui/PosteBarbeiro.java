package barbearia.ui;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;

/**
 * O clássico poste giratório de barbearia, desenhado e animado com Java2D.
 */
public class PosteBarbeiro extends JComponent {

    private static final long serialVersionUID = 1L;

    private int deslocamento = 0;
    private final Timer timer;

    public PosteBarbeiro(int largura, int altura) {
        setPreferredSize(new Dimension(largura, altura));
        setOpaque(false);
        timer = new Timer(40, e -> {
            deslocamento = (deslocamento + 1) % 1000;
            repaint();
        });
    }

    @Override
    public void addNotify() {
        super.addNotify();
        timer.start();
    }

    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int tampa = Math.max(10, h / 9);
        int larguraTubo = (int) (w * 0.62);
        int xTubo = (w - larguraTubo) / 2;
        int yTubo = tampa;
        int alturaTubo = h - 2 * tampa;

        // Listras diagonais dentro do tubo
        Shape tubo = new RoundRectangle2D.Float(xTubo, yTubo, larguraTubo, alturaTubo, 10, 10);
        Shape clipAntigo = g.getClip();
        g.clip(tubo);
        g.setColor(Color.WHITE);
        g.fill(tubo);

        int faixa = Math.max(8, larguraTubo / 2);
        Color[] cores = {Tema.VERMELHO, Color.WHITE, Tema.AZUL, Color.WHITE};
        int passo = faixa * cores.length;
        int inicio = -larguraTubo - passo + (deslocamento % passo);
        int idx = 0;
        for (int y = inicio; y < alturaTubo + larguraTubo + passo; y += faixa) {
            g.setColor(cores[idx % cores.length]);
            Polygon p = new Polygon();
            p.addPoint(xTubo, yTubo + y);
            p.addPoint(xTubo + larguraTubo, yTubo + y - larguraTubo / 2);
            p.addPoint(xTubo + larguraTubo, yTubo + y - larguraTubo / 2 + faixa);
            p.addPoint(xTubo, yTubo + y + faixa);
            g.fillPolygon(p);
            idx++;
        }

        // Brilho de vidro
        g.setPaint(new GradientPaint(xTubo, 0, new Color(255, 255, 255, 0),
                xTubo + larguraTubo * 0.35f, 0, new Color(255, 255, 255, 150), true));
        g.fillRect(xTubo, yTubo, larguraTubo, alturaTubo);
        g.setClip(clipAntigo);

        g.setColor(Tema.TINTA);
        g.setStroke(new BasicStroke(2f));
        g.draw(tubo);

        // Tampas douradas
        desenharTampa(g, 0, tampa, w);
        desenharTampa(g, h - tampa, tampa, w);
        g.dispose();
    }

    private void desenharTampa(Graphics2D g, int y, int altura, int w) {
        g.setPaint(new GradientPaint(0, y, Tema.DOURADO.brighter(), 0, y + altura, Tema.DOURADO.darker()));
        g.fillRoundRect(1, y, w - 2, altura, 8, 8);
        g.setColor(Tema.TINTA);
        g.drawRoundRect(1, y, w - 3, altura - 1, 8, 8);
    }
}
