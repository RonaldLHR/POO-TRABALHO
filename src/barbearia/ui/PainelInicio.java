package barbearia.ui;

import barbearia.modelo.Agendamento;
import barbearia.modelo.StatusAgendamento;
import barbearia.servico.BarbeariaService;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;

public class PainelInicio extends JPanel implements Atualizavel {

    private static final long serialVersionUID = 1L;

    private static final String[] FRASES = {
        "\"Cabelo bem cortado abre mais portas que chave mestra.\"",
        "\"Aqui o papo é de graça, o corte é que se paga.\"",
        "\"Navalha afiada, toalha quente e café passado na hora.\"",
        "\"Topete alto, moral mais alta ainda.\"",
        "\"Barba feita, vida ajeitada.\"",
        "\"Desde 1958 tirando o excesso e deixando o estilo.\"",
    };

    private final BarbeariaService servico;
    private final CartaoNumero cartaoAtendimentos = new CartaoNumero("Atendimentos hoje", Tema.AZUL);
    private final CartaoNumero cartaoFaturado = new CartaoNumero("Faturado hoje", Tema.VERDE);
    private final CartaoNumero cartaoClientes = new CartaoNumero("Freguesia", Tema.MARROM_MEDIO);
    private final CartaoNumero cartaoProximo = new CartaoNumero("Próximo da cadeira", Tema.VERMELHO);
    private final Componentes.ModeloTabela<Agendamento> modelo;
    private final JTextArea frase = new JTextArea();
    private final Letreiro letreiro;

    public PainelInicio(BarbeariaService servico, Runnable aoAgendar, Runnable aoRestaurar) {
        super(new BorderLayout(0, 14));
        this.servico = servico;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        letreiro = new Letreiro("Barbearia Retrô", "Corte  •  Barba  •  Bigode  •  Bom papo");

        JPanel cartoes = new JPanel(new GridLayout(1, 4, 12, 0));
        cartoes.setOpaque(false);
        cartoes.add(cartaoAtendimentos);
        cartoes.add(cartaoFaturado);
        cartoes.add(cartaoClientes);
        cartoes.add(cartaoProximo);

        JPanel topo = new JPanel(new BorderLayout(0, 14));
        topo.setOpaque(false);
        topo.add(letreiro, BorderLayout.NORTH);
        topo.add(cartoes, BorderLayout.CENTER);

        modelo = new Componentes.ModeloTabela<Agendamento>(
                new String[]{"Horário", "Cliente", "Barbeiro", "Serviço", "Situação"},
                a -> new Object[]{a.getHora().format(Tema.HORA), a.getCliente().getNome(),
                        a.getBarbeiro().getNome(), a.getServico().getNome(), a.getStatus()});
        JTable tabela = Componentes.tabela(modelo);
        int[] larguras = {70, 170, 140, 200, 120};
        for (int i = 0; i < larguras.length; i++) {
            tabela.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
        tabela.getColumnModel().getColumn(0).setMaxWidth(90);

        JPanel agenda = new JPanel(new BorderLayout(0, 6));
        agenda.setOpaque(false);
        agenda.add(Componentes.rotulo("Agenda de hoje", 20, Tema.MARROM), BorderLayout.NORTH);
        agenda.add(Componentes.rolagem(tabela), BorderLayout.CENTER);

        // quadro lateral com a frase do dia
        frase.setEditable(false);
        frase.setLineWrap(true);
        frase.setWrapStyleWord(true);
        frase.setOpaque(false);
        frase.setFont(Tema.titulo(18).deriveFont(java.awt.Font.ITALIC));
        frase.setForeground(Tema.MARROM);
        JPanel quadro = new JPanel(new BorderLayout(0, 10));
        quadro.setBackground(Tema.PAPEL);
        quadro.setBorder(Componentes.bordaCartao());
        JLabel tituloFrase = Componentes.rotulo("Dito do dia", 16, Tema.VERMELHO);
        quadro.add(tituloFrase, BorderLayout.NORTH);
        quadro.add(frase, BorderLayout.CENTER);
        PosteBarbeiro poste = new PosteBarbeiro(36, 120);
        JPanel posteWrap = new JPanel();
        posteWrap.setOpaque(false);
        posteWrap.add(poste);
        quadro.add(posteWrap, BorderLayout.SOUTH);
        quadro.setPreferredSize(new java.awt.Dimension(260, 10));

        JPanel meio = new JPanel(new BorderLayout(14, 0));
        meio.setOpaque(false);
        meio.add(agenda, BorderLayout.CENTER);
        meio.add(quadro, BorderLayout.EAST);

        BotaoRetro agendar = new BotaoRetro("+ Novo agendamento", Tema.VERDE);
        agendar.addActionListener(e -> aoAgendar.run());
        BotaoRetro restaurar = new BotaoRetro("Restaurar dados de exemplo", Tema.MARROM_CLARO);
        restaurar.addActionListener(e -> {
            if (Componentes.confirmar(this, "Apagar tudo e voltar aos dados de exemplo?")) {
                aoRestaurar.run();
            }
        });
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setOpaque(false);
        rodape.add(Componentes.barraBotoes(agendar), BorderLayout.WEST);
        rodape.add(Componentes.barraBotoes(restaurar), BorderLayout.EAST);

        add(topo, BorderLayout.NORTH);
        add(meio, BorderLayout.CENTER);
        add(rodape, BorderLayout.SOUTH);
    }

    @Override
    public void atualizar() {
        LocalDate hoje = LocalDate.now();
        List<Agendamento> agendaHoje = servico.agendaDoDia(hoje);
        modelo.setLinhas(agendaHoje);

        int concluidos = 0;
        int pendentes = 0;
        for (Agendamento a : agendaHoje) {
            if (a.getStatus() == StatusAgendamento.CONCLUIDO) concluidos++;
            if (a.getStatus() == StatusAgendamento.AGENDADO) pendentes++;
        }
        cartaoAtendimentos.setValor(String.valueOf(concluidos), pendentes + " ainda na fila");
        cartaoFaturado.setValor(Tema.moeda(BarbeariaService.soma(servico.concluidosNoPeriodo(hoje, hoje))),
                "só atendimentos concluídos");
        cartaoClientes.setValor(String.valueOf(servico.listarClientes().size()), "clientes cadastrados");

        Agendamento prox = servico.proximoAtendimento();
        if (prox == null) {
            cartaoProximo.setValor("--:--", "ninguém na fila");
        } else {
            String quando = prox.getData().equals(hoje) ? "" : prox.getData().format(Tema.DATA) + " ";
            cartaoProximo.setValor(prox.getHora().format(Tema.HORA),
                    quando + prox.getCliente().getNome());
        }
        frase.setText(FRASES[hoje.getDayOfYear() % FRASES.length]);
        letreiro.repaint();
    }
}
