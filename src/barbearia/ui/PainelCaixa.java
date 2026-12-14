package barbearia.ui;

import barbearia.modelo.Agendamento;
import barbearia.modelo.Barbeiro;
import barbearia.modelo.Servico;
import barbearia.servico.BarbeariaService;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Caixa: faturamento, comissões e serviços mais pedidos no período escolhido. */
public class PainelCaixa extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private static final String[] PERIODOS = {"Hoje", "Últimos 7 dias", "Este mês", "Todo o histórico"};

    private final BarbeariaService servico;
    private final JComboBox<String> periodo = new JComboBox<String>(PERIODOS);
    private final CartaoNumero cartaoTotal = new CartaoNumero("Faturamento", Tema.VERDE);
    private final CartaoNumero cartaoQtd = new CartaoNumero("Atendimentos", Tema.AZUL);
    private final CartaoNumero cartaoTicket = new CartaoNumero("Ticket médio", Tema.MARROM_MEDIO);
    private final CartaoNumero cartaoComissao = new CartaoNumero("Comissões a pagar", Tema.VERMELHO);
    private final GraficoBarras grafico = new GraficoBarras("Faturamento por barbeiro");
    private final Componentes.ModeloTabela<Object[]> modeloBarbeiros;
    private final Componentes.ModeloTabela<Object[]> modeloServicos;

    public PainelCaixa(BarbeariaService servico) {
        super(new BorderLayout(0, 12));
        this.servico = servico;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        periodo.setPreferredSize(new Dimension(220, 32));
        periodo.addActionListener(e -> atualizar());
        JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filtro.setOpaque(false);
        filtro.add(Componentes.rotulo("Período:", 16, Tema.MARROM));
        filtro.add(periodo);

        JPanel cartoes = new JPanel(new GridLayout(1, 4, 12, 0));
        cartoes.setOpaque(false);
        cartoes.add(cartaoTotal);
        cartoes.add(cartaoQtd);
        cartoes.add(cartaoTicket);
        cartoes.add(cartaoComissao);

        JPanel topo = new JPanel(new BorderLayout(0, 10));
        topo.setOpaque(false);
        topo.add(new Letreiro("Livro Caixa", "o dinheiro da gaveta, tudo anotado"), BorderLayout.NORTH);
        topo.add(filtro, BorderLayout.CENTER);
        topo.add(cartoes, BorderLayout.SOUTH);

        // Tabelas trabalham com Object[] já formatado (a linha é o próprio array)
        modeloBarbeiros = new Componentes.ModeloTabela<Object[]>(
                new String[]{"Barbeiro", "Qtd", "Faturado", "Comissão", "Casa"}, l -> l);
        modeloServicos = new Componentes.ModeloTabela<Object[]>(
                new String[]{"#", "Serviço", "Vezes", "Total"}, l -> l);
        JTable tBarbeiros = Componentes.tabela(modeloBarbeiros);
        JTable tServicos = Componentes.tabela(modeloServicos);
        tServicos.getColumnModel().getColumn(0).setMaxWidth(50);
        int[] larg = {170, 50, 105, 105, 105};
        for (int i = 0; i < larg.length; i++) {
            tBarbeiros.getColumnModel().getColumn(i).setPreferredWidth(larg[i]);
        }
        tBarbeiros.getColumnModel().getColumn(1).setMaxWidth(60);

        JPanel tabelas = new JPanel(new GridLayout(2, 1, 0, 10));
        tabelas.setOpaque(false);
        tabelas.add(comTitulo("Acerto com os barbeiros", Componentes.rolagem(tBarbeiros)));
        tabelas.add(comTitulo("Serviços mais pedidos", Componentes.rolagem(tServicos)));

        JPanel meio = new JPanel(new BorderLayout(14, 0));
        meio.setOpaque(false);
        grafico.setPreferredSize(new Dimension(400, 300));
        meio.add(grafico, BorderLayout.WEST);
        meio.add(tabelas, BorderLayout.CENTER);

        add(topo, BorderLayout.NORTH);
        add(meio, BorderLayout.CENTER);
    }

    private static JPanel comTitulo(String titulo, java.awt.Component c) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        p.add(Componentes.rotulo(titulo, 16, Tema.MARROM), BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    @Override
    public void atualizar() {
        LocalDate hoje = LocalDate.now();
        LocalDate inicio;
        switch (periodo.getSelectedIndex()) {
            case 0: inicio = hoje; break;
            case 1: inicio = hoje.minusDays(6); break;
            case 2: inicio = hoje.withDayOfMonth(1); break;
            default: inicio = LocalDate.of(1958, 1, 1);
        }
        List<Agendamento> lista = servico.concluidosNoPeriodo(inicio, hoje);
        double total = BarbeariaService.soma(lista);

        // por barbeiro
        Map<Barbeiro, Double> porBarbeiro = servico.faturamentoPorBarbeiro(lista);
        Map<String, Double> grafValores = new LinkedHashMap<String, Double>();
        List<Object[]> linhasB = new ArrayList<Object[]>();
        double comissoes = 0;
        for (Map.Entry<Barbeiro, Double> e : porBarbeiro.entrySet()) {
            Barbeiro b = e.getKey();
            double fat = e.getValue();
            double com = b.calcularComissao(fat);
            comissoes += com;
            int qtd = 0;
            for (Agendamento a : lista) {
                if (a.getBarbeiro() == b) qtd++;
            }
            grafValores.put(primeiroNome(b.getNome()), fat);
            linhasB.add(new Object[]{b.getNome(), qtd, Tema.moeda(fat),
                    Tema.moeda(com), Tema.moeda(fat - com)});
        }
        modeloBarbeiros.setLinhas(linhasB);
        grafico.setValores(grafValores);

        // ranking de serviços
        Map<Servico, Integer> ranking = servico.rankingServicos(lista);
        List<Map.Entry<Servico, Integer>> ordenado = new ArrayList<Map.Entry<Servico, Integer>>(ranking.entrySet());
        Collections.sort(ordenado, (a, b) -> b.getValue() - a.getValue());
        List<Object[]> linhasS = new ArrayList<Object[]>();
        int pos = 1;
        for (Map.Entry<Servico, Integer> e : ordenado) {
            double soma = 0;
            for (Agendamento a : lista) {
                if (a.getServico() == e.getKey()) soma += a.getValor();
            }
            linhasS.add(new Object[]{pos++ + "º", e.getKey().getNome(), e.getValue(), Tema.moeda(soma)});
        }
        modeloServicos.setLinhas(linhasS);

        String faixa = inicio.equals(hoje) ? hoje.format(Tema.DATA)
                : periodo.getSelectedIndex() == 3 ? "desde o início" : inicio.format(Tema.DATA) + " a " + hoje.format(Tema.DATA);
        cartaoTotal.setValor(Tema.moeda(total), faixa);
        cartaoQtd.setValor(String.valueOf(lista.size()), "concluídos");
        cartaoTicket.setValor(Tema.moeda(lista.isEmpty() ? 0 : total / lista.size()), "por cliente");
        cartaoComissao.setValor(Tema.moeda(comissoes), "casa fica com " + Tema.moeda(total - comissoes));
    }

    private static String primeiroNome(String nome) {
        String[] partes = nome.split(" ");
        // "Seu Zé Navalha" -> "Zé Navalha" fica melhor que só "Seu"
        if (partes.length >= 3 && (partes[0].equalsIgnoreCase("Seu") || partes[0].equalsIgnoreCase("Dona"))) {
            return partes[1] + " " + partes[2];
        }
        return partes.length >= 2 ? partes[0] + " " + partes[1] : nome;
    }
}
