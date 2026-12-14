package barbearia.servico;

import barbearia.dados.Repositorio;
import barbearia.modelo.Agendamento;
import barbearia.modelo.Barbeiro;
import barbearia.modelo.Cliente;
import barbearia.modelo.Pessoa;
import barbearia.modelo.Servico;
import barbearia.modelo.StatusAgendamento;
import barbearia.modelo.ValidacaoException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Camada de regras de negócio. A interface gráfica só conversa com esta classe,
 * nunca mexe direto nas listas — assim as regras ficam num lugar só.
 */
public class BarbeariaService {

    public static final LocalTime ABERTURA = LocalTime.of(8, 0);
    public static final LocalTime FECHAMENTO = LocalTime.of(20, 0);

    private final Repositorio repo = Repositorio.get();

    // ---------------------------------------------------------------- clientes

    public List<Cliente> listarClientes() {
        return repo.getClientes();
    }

    public Cliente cadastrarCliente(String nome, String telefone, String obs) {
        Cliente c = new Cliente(repo.novoId(), nome, telefone, obs);
        repo.getClientes().add(c);
        repo.salvar();
        return c;
    }

    public void editarCliente(Cliente c, String nome, String telefone, String obs) {
        c.setNome(nome);
        c.setTelefone(telefone);
        c.setObservacoes(obs);
        repo.salvar();
    }

    public void excluirCliente(Cliente c) {
        for (Agendamento a : repo.getAgendamentos()) {
            if (a.getCliente() == c) {
                throw new ValidacaoException("Este cliente tem atendimentos no histórico e não pode ser excluído.");
            }
        }
        repo.getClientes().remove(c);
        repo.salvar();
    }

    // ---------------------------------------------------------------- barbeiros

    public List<Barbeiro> listarBarbeiros() {
        return repo.getBarbeiros();
    }

    public Barbeiro cadastrarBarbeiro(String nome, String telefone, String especialidade, double comissao) {
        Barbeiro b = new Barbeiro(repo.novoId(), nome, telefone, especialidade, comissao);
        repo.getBarbeiros().add(b);
        repo.salvar();
        return b;
    }

    public void editarBarbeiro(Barbeiro b, String nome, String telefone, String especialidade, double comissao) {
        b.setNome(nome);
        b.setTelefone(telefone);
        b.setEspecialidade(especialidade);
        b.setComissao(comissao);
        repo.salvar();
    }

    public void excluirBarbeiro(Barbeiro b) {
        for (Agendamento a : repo.getAgendamentos()) {
            if (a.getBarbeiro() == b) {
                throw new ValidacaoException("Este barbeiro tem atendimentos no histórico e não pode ser excluído.");
            }
        }
        repo.getBarbeiros().remove(b);
        repo.salvar();
    }

    // ---------------------------------------------------------------- serviços

    public List<Servico> listarServicos() {
        return repo.getServicos();
    }

    public Servico cadastrarServico(String nome, double preco, int duracao) {
        Servico s = new Servico(repo.novoId(), nome, preco, duracao);
        repo.getServicos().add(s);
        repo.salvar();
        return s;
    }

    public void editarServico(Servico s, String nome, double preco, int duracao) {
        s.setNome(nome);
        s.setPreco(preco);
        s.setDuracaoMinutos(duracao);
        repo.salvar();
    }

    public void excluirServico(Servico s) {
        for (Agendamento a : repo.getAgendamentos()) {
            if (a.getServico() == s) {
                throw new ValidacaoException("Este serviço já foi usado em atendimentos e não pode ser excluído.");
            }
        }
        repo.getServicos().remove(s);
        repo.salvar();
    }

    // ---------------------------------------------------------------- agenda

    public Agendamento agendar(Cliente cliente, Barbeiro barbeiro, Servico servico,
                               LocalDate data, LocalTime hora) {
        Agendamento novo = new Agendamento(repo.novoId(), cliente, barbeiro, servico, data, hora);

        if (data.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new ValidacaoException("Aos domingos a barbearia fica fechada.");
        }
        if (hora.isBefore(ABERTURA) || novo.getHoraFim().isAfter(FECHAMENTO)) {
            throw new ValidacaoException("O atendimento precisa caber entre "
                    + ABERTURA + " e " + FECHAMENTO + ".");
        }
        if (data.isBefore(LocalDate.now())) {
            throw new ValidacaoException("Não dá para agendar em uma data que já passou.");
        }
        for (Agendamento a : repo.getAgendamentos()) {
            if (novo.conflitaCom(a)) {
                throw new ValidacaoException(barbeiro.getNome() + " já está ocupado das "
                        + a.getHora() + " às " + a.getHoraFim() + " com " + a.getCliente().getNome() + ".");
            }
        }
        repo.getAgendamentos().add(novo);
        repo.salvar();
        return novo;
    }

    public void concluir(Agendamento a) {
        a.concluir();
        repo.salvar();
    }

    public void cancelar(Agendamento a) {
        a.cancelar();
        repo.salvar();
    }

    public void excluir(Agendamento a) {
        repo.getAgendamentos().remove(a);
        repo.salvar();
    }

    /** Agendamentos de um dia, ordenados por horário. Se data == null, devolve todos. */
    public List<Agendamento> agendaDoDia(LocalDate data) {
        List<Agendamento> lista = new ArrayList<Agendamento>();
        for (Agendamento a : repo.getAgendamentos()) {
            if (data == null || a.getData().equals(data)) {
                lista.add(a);
            }
        }
        Collections.sort(lista);
        return lista;
    }

    public Agendamento proximoAtendimento() {
        LocalDate hoje = LocalDate.now();
        LocalTime agora = LocalTime.now();
        Agendamento proximo = null;
        for (Agendamento a : repo.getAgendamentos()) {
            if (a.getStatus() != StatusAgendamento.AGENDADO) continue;
            boolean futuro = a.getData().isAfter(hoje)
                    || (a.getData().equals(hoje) && !a.getHora().isBefore(agora));
            if (futuro && (proximo == null || a.compareTo(proximo) < 0)) {
                proximo = a;
            }
        }
        return proximo;
    }

    // ---------------------------------------------------------------- caixa

    /** Atendimentos concluídos no período [inicio, fim]. */
    public List<Agendamento> concluidosNoPeriodo(LocalDate inicio, LocalDate fim) {
        List<Agendamento> lista = new ArrayList<Agendamento>();
        for (Agendamento a : repo.getAgendamentos()) {
            if (a.getStatus() == StatusAgendamento.CONCLUIDO
                    && !a.getData().isBefore(inicio) && !a.getData().isAfter(fim)) {
                lista.add(a);
            }
        }
        Collections.sort(lista);
        return lista;
    }

    public static double soma(List<Agendamento> lista) {
        double total = 0;
        for (Agendamento a : lista) {
            total += a.getValor();
        }
        return total;
    }

    /** Faturamento por barbeiro (mantém a ordem de cadastro). */
    public Map<Barbeiro, Double> faturamentoPorBarbeiro(List<Agendamento> lista) {
        Map<Barbeiro, Double> mapa = new LinkedHashMap<Barbeiro, Double>();
        for (Barbeiro b : repo.getBarbeiros()) {
            mapa.put(b, 0.0);
        }
        for (Agendamento a : lista) {
            Double atual = mapa.get(a.getBarbeiro());
            mapa.put(a.getBarbeiro(), (atual == null ? 0 : atual) + a.getValor());
        }
        return mapa;
    }

    /** Quantidade de atendimentos por serviço. */
    public Map<Servico, Integer> rankingServicos(List<Agendamento> lista) {
        Map<Servico, Integer> mapa = new LinkedHashMap<Servico, Integer>();
        for (Agendamento a : lista) {
            Integer atual = mapa.get(a.getServico());
            mapa.put(a.getServico(), (atual == null ? 0 : atual) + 1);
        }
        return mapa;
    }

    /** Quantos atendimentos concluídos um cliente ou barbeiro tem no histórico. */
    public int atendimentosConcluidos(Pessoa p) {
        int total = 0;
        for (Agendamento a : repo.getAgendamentos()) {
            if (a.getStatus() == StatusAgendamento.CONCLUIDO
                    && (a.getCliente() == p || a.getBarbeiro() == p)) {
                total++;
            }
        }
        return total;
    }

    public void restaurarExemplo() {
        repo.restaurarExemplo();
    }
}
