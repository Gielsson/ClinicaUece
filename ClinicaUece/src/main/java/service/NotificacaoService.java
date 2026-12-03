package service;

import exception.ClinicaException;
import exception.PersistenciaException;
import java.util.List;
import model.Notificacao;
import model.Paciente;
import repository.NotificacaoRepositorio;

public class NotificacaoService {
    private final NotificacaoRepositorio notificacoes = new NotificacaoRepositorio();

    public List<Notificacao> doPaciente(Paciente paciente) throws PersistenciaException {
        return notificacoes.porPaciente(paciente.getId());
    }

    public List<Notificacao> naoLidas(Paciente paciente) throws PersistenciaException {
        return notificacoes.naoLidas(paciente.getId());
    }

    public int contarNaoLidas(Paciente paciente) throws PersistenciaException {
        return notificacoes.naoLidas(paciente.getId()).size();
    }

    public void marcarComoLida(int notificacaoId) throws ClinicaException {
        Notificacao n = notificacoes.buscarPorId(notificacaoId)
                .orElseThrow(() -> new ClinicaException("Notificação não encontrada."));
        if (!n.isLida()) {
            n.marcarComoLida();
            notificacoes.atualizar(n);
        }
    }

    public void marcarTodasComoLidas(Paciente paciente) throws PersistenciaException {
        for (Notificacao n : notificacoes.naoLidas(paciente.getId())) {
            n.marcarComoLida();
            notificacoes.atualizar(n);
        }
    }
}
