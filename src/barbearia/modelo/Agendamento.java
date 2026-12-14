package barbearia.modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class Agendamento implements Serializable, Comparable<Agendamento> {

    private static final long serialVersionUID = 1L;

    private final int id;
    private final Cliente cliente;
    private final Barbeiro barbeiro;
    private final Servico servico;
    private final LocalDate data;
    private final LocalTime hora;
    /** Preço "congelado" no momento do agendamento (se o serviço mudar de preço depois, não afeta). */
    private final double valor;
    private StatusAgendamento status;

    public Agendamento(int id, Cliente cliente, Barbeiro barbeiro, Servico servico,
                       LocalDate data, LocalTime hora) {
        if (cliente == null || barbeiro == null || servico == null) {
            throw new ValidacaoException("Escolha cliente, barbeiro e serviço.");
        }
        if (data == null || hora == null) {
            throw new ValidacaoException("Informe data e horário.");
        }
        this.id = id;
        this.cliente = cliente;
        this.barbeiro = barbeiro;
        this.servico = servico;
        this.data = data;
        this.hora = hora;
        this.valor = servico.getPreco();
        this.status = StatusAgendamento.AGENDADO;
    }

    public LocalTime getHoraFim() {
        return hora.plusMinutes(servico.getDuracaoMinutos());
    }

    /** Verifica se este horário se sobrepõe a outro do mesmo barbeiro. */
    public boolean conflitaCom(Agendamento outro) {
        if (outro == this || outro.status == StatusAgendamento.CANCELADO
                || status == StatusAgendamento.CANCELADO) {
            return false;
        }
        if (outro.barbeiro.getId() != barbeiro.getId() || !outro.data.equals(data)) {
            return false;
        }
        return hora.isBefore(outro.getHoraFim()) && outro.hora.isBefore(getHoraFim());
    }

    public void concluir() {
        if (status != StatusAgendamento.AGENDADO) {
            throw new ValidacaoException("Só é possível concluir um atendimento que está agendado.");
        }
        status = StatusAgendamento.CONCLUIDO;
    }

    public void cancelar() {
        if (status != StatusAgendamento.AGENDADO) {
            throw new ValidacaoException("Só é possível cancelar um atendimento que está agendado.");
        }
        status = StatusAgendamento.CANCELADO;
    }

    @Override
    public int compareTo(Agendamento o) {
        int c = data.compareTo(o.data);
        return c != 0 ? c : hora.compareTo(o.hora);
    }

    public int getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Barbeiro getBarbeiro() { return barbeiro; }
    public Servico getServico() { return servico; }
    public LocalDate getData() { return data; }
    public LocalTime getHora() { return hora; }
    public double getValor() { return valor; }
    public StatusAgendamento getStatus() { return status; }
}
