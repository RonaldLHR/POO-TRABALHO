package barbearia.ui;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Botão desenhado à mão no estilo placa esmaltada, com borda dupla dourada. */
public class BotaoRetro extends JButton {

    private static final long serialVersionUID = 1L;

    private Color cor;
    private boolean marcado;

    public BotaoRetro(String texto, Color cor) {
        super(texto.toUpperCase(Tema.BRASIL));
        this.cor = cor;
        setFont(Tema.titulo(15));
        setForeground(Tema.CREME);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        FontMetrics fm = getFontMetrics(getFont());
        setPreferredSize(new Dimension(fm.stringWidth(getText()) + 40, 40));
        getModel().addChangeListener(e -> repaint());
    }

    public BotaoRetro(String texto) {
        this(texto, Tema.MARROM_MEDIO);
    }

    /** Usado no menu lateral para destacar a tela atual. */
    public void setMarcado(boolean marcado) {
        this.marcado = marcado;
        repaint();
    }

    public void setCor(Color cor) {
        this.cor = cor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        Color fundo = marcado ? Tema.VERMELHO : cor;
        if (!isEnabled()) {
            fundo = Tema.MARROM_CLARO;
        } else if (getModel().isPressed()) {
            fundo = fundo.darker();
        } else if (getModel().isRollover()) {
            fundo = fundo.brighter();
        }

        int afundado = getModel().isPressed() ? 2 : 0;
        // sombra
        g.setColor(new Color(0, 0, 0, 70));
        g.fillRoundRect(3, 4, w - 4, h - 4, 10, 10);
        // corpo
        g.setColor(fundo);
        g.fillRoundRect(afundado, afundado, w - 4, h - 4, 10, 10);
        // borda dupla
        g.setStroke(new BasicStroke(2f));
        g.setColor(Tema.DOURADO);
        g.drawRoundRect(afundado + 1, afundado + 1, w - 6, h - 6, 10, 10);
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(afundado + 4, afundado + 4, w - 12, h - 12, 6, 6);

        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        int tx = (w - 4 - fm.stringWidth(getText())) / 2 + afundado;
        int ty = (h - 4 - fm.getHeight()) / 2 + fm.getAscent() + afundado;
        g.setColor(new Color(0, 0, 0, 90));
        g.drawString(getText(), tx + 1, ty + 1);
        g.setColor(isEnabled() ? (marcado ? Tema.CREME : getForeground()) : Tema.PAPEL);
        g.drawString(getText(), tx, ty);
        g.dispose();
    }
}
