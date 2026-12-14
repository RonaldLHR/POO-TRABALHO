package barbearia.ui;

import barbearia.modelo.Agendamento;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import java.awt.Component;
import java.time.LocalDateTime;

/** Monta e mostra um cupom no estilo impressora matricial. */
public final class Recibo {

    private static final int LARGURA = 36;

    private Recibo() {
    }

    public static String montar(Agendamento a) {
        StringBuilder sb = new StringBuilder();
        String duplo = repetir('=', LARGURA);
        String simples = repetir('-', LARGURA);
        sb.append(duplo).append('\n');
        sb.append(centro("BARBEARIA RETRÔ")).append('\n');
        sb.append(centro("desde 1958")).append('\n');
        sb.append(duplo).append('\n');
        sb.append(String.format("CUPOM Nº %06d", a.getId())).append('\n');
        sb.append("Data: ").append(a.getData().format(Tema.DATA))
          .append("   Hora: ").append(a.getHora().format(Tema.HORA)).append('\n');
        sb.append(simples).append('\n');
        sb.append(linha("Cliente :", a.getCliente().getNome())).append('\n');
        sb.append(linha("Barbeiro:", a.getBarbeiro().getNome())).append('\n');
        sb.append(simples).append('\n');
        sb.append(linha(a.getServico().getNome(), Tema.moeda(a.getValor()))).append('\n');
        sb.append(simples).append('\n');
        sb.append(linha("TOTAL", Tema.moeda(a.getValor()))).append('\n');
        sb.append(duplo).append('\n');
        sb.append(centro("Obrigado e volte sempre!")).append('\n');
        sb.append(centro("Emitido " + LocalDateTime.now().format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM HH:mm")))).append('\n');
        sb.append(repetir('~', LARGURA));
        return sb.toString();
    }

    public static void mostrar(Component pai, Agendamento a) {
        JTextArea area = new JTextArea(montar(a));
        area.setEditable(false);
        area.setFont(Tema.texto(14));
        area.setBackground(new java.awt.Color(0xFFFDF5));
        area.setForeground(Tema.TINTA);
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createDashedBorder(Tema.MARROM_CLARO, 4, 3),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JOptionPane.showMessageDialog(pai, area, "Atendimento concluído - cupom", JOptionPane.PLAIN_MESSAGE);
    }

    private static String linha(String esquerda, String direita) {
        int espacos = LARGURA - direita.length();
        if (esquerda.length() > espacos - 1) {
            esquerda = esquerda.substring(0, Math.max(0, espacos - 1));
        }
        return String.format("%-" + espacos + "s%s", esquerda, direita);
    }

    private static String centro(String s) {
        int esquerda = Math.max(0, (LARGURA - s.length()) / 2);
        return repetir(' ', esquerda) + s;
    }

    private static String repetir(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
