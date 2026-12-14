package barbearia.ui;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;

/** Cartãozinho de estatística: título pequeno em cima, número grande embaixo. */
public class CartaoNumero extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel valor;
    private final JLabel detalhe;

    public CartaoNumero(String titulo, Color corValor) {
        super(new BorderLayout(0, 2));
        setBackground(Tema.CREME);
        setBorder(Componentes.bordaCartao());

        JLabel t = new JLabel(titulo.toUpperCase(Tema.BRASIL));
        t.setFont(Tema.textoNegrito(12));
        t.setForeground(Tema.MARROM_CLARO);

        valor = new JLabel("-");
        valor.setFont(Tema.titulo(30));
        valor.setForeground(corValor);

        detalhe = new JLabel(" ");
        detalhe.setFont(Tema.texto(12));
        detalhe.setForeground(Tema.MARROM_MEDIO);

        add(t, BorderLayout.NORTH);
        add(valor, BorderLayout.CENTER);
        add(detalhe, BorderLayout.SOUTH);
    }

    public void setValor(String v, String d) {
        valor.setText(v);
        detalhe.setText(d == null || d.isEmpty() ? " " : d);
    }
}
