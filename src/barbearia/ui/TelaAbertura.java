package barbearia.ui;

import javax.swing.JComponent;
import javax.swing.JWindow;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Tela de abertura com poste animado e barra de carregamento. */
public class TelaAbertura extends JWindow {

    private static final long serialVersionUID = 1L;

    private float progresso = 0f;

    public TelaAbertura(Runnable aoTerminar) {
        setSize(620, 360);
        setLocationRelativeTo(null);

        JComponent fundo = new JComponent() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g0) {
                pintar((Graphics2D) g0);
            }
        };
        fundo.setLayout(null);
        PosteBarbeiro esquerda = new PosteBarbeiro(44, 200);
        PosteBarbeiro direita = new PosteBarbeiro(44, 200);
        esquerda.setBounds(40, 70, 44, 200);
        direita.setBounds(620 - 84, 70, 44, 200);
        fundo.add(esquerda);
        fundo.add(direita);
        getContentPane().add(fundo, BorderLayout.CENTER);

        Timer t = new Timer(25, null);
        t.addActionListener(e -> {
            progresso += 0.012f;
            fundo.repaint();
            if (progresso >= 1f) {
                t.stop();
                dispose();
                aoTerminar.run();
            }
        });
        t.start();
    }

    private void pintar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g.setPaint(new GradientPaint(0, 0, Tema.MARROM_MEDIO, 0, h, Tema.TINTA));
        g.fillRect(0, 0, w, h);
        g.setColor(Tema.DOURADO);
        g.setStroke(new BasicStroke(4f));
        g.drawRect(8, 8, w - 17, h - 17);
        g.setStroke(new BasicStroke(1f));
        g.drawRect(16, 16, w - 33, h - 33);

        centralizado(g, "~ DESDE 1958 ~", Tema.texto(15), Tema.DOURADO, 70);
        centralizado(g, "BARBEARIA", Tema.titulo(52), Tema.CREME, 135);
        centralizado(g, "RETRÔ", Tema.titulo(64), Tema.VERMELHO.brighter(), 205);
        centralizado(g, "Corte  •  Barba  •  Bigode  •  Bom papo", Tema.texto(14), Tema.PAPEL, 240);

        int bx = 140;
        int bw = w - 280;
        int by = 285;
        g.setColor(Tema.TINTA);
        g.fillRoundRect(bx, by, bw, 14, 8, 8);
        g.setColor(Tema.DOURADO);
        g.fillRoundRect(bx + 2, by + 2, (int) ((bw - 4) * Math.min(1f, progresso)), 10, 6, 6);
        g.drawRoundRect(bx, by, bw, 14, 8, 8);
        String[] mensagens = {"Afiando as navalhas...", "Esquentando as toalhas...",
                "Passando o café...", "Abrindo as portas!"};
        String msg = mensagens[Math.min(mensagens.length - 1, (int) (progresso * mensagens.length))];
        centralizado(g, msg, Tema.texto(13), Tema.PAPEL, 322);
    }

    private void centralizado(Graphics2D g, String s, java.awt.Font f, Color cor, int y) {
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(s)) / 2;
        g.setColor(new Color(0, 0, 0, 120));
        g.drawString(s, x + 2, y + 2);
        g.setColor(cor);
        g.drawString(s, x, y);
    }
}
