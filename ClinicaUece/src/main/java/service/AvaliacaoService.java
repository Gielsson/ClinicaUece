package service;

import exception.*;
import java.util.List;
import model.*;
import repository.AvaliacaoRepositorio;
import repository.ConsultaRepositorio;

public class AvaliacaoService {
    private final AvaliacaoRepositorio avaliacoes = new AvaliacaoRepositorio();
    private final ConsultaRepositorio consultas = new ConsultaRepositorio();

    public Avaliacao avaliar(int consultaId, Paciente autor, int nota, String texto) throws ClinicaException {
        Consulta consulta = consultas.buscarPorId(consultaId)
                .orElseThrow(() -> new ConsultaInexistenteException("Consulta não encontrada."));

        if (autor == null || consulta.getPaciente().getId() != autor.getId()) {
            throw new AcessoNegadoException("Apenas o paciente atendido pode avaliar esta consulta.");
        }
        if (consulta.getEstado() != EstadoConsulta.REALIZADA) {
            throw new AvaliacaoInvalidaException("Somente consultas REALIZADAS podem ser avaliadas.");
        }
        if (avaliacoes.existePorConsulta(consultaId)) {
            throw new AvaliacaoInvalidaException("Esta consulta já foi avaliada.");
        }
        if (nota < 1 || nota > 5) {
            throw new AvaliacaoInvalidaException("A nota deve estar entre 1 e 5 estrelas.");
        }

        Avaliacao nova = new Avaliacao(consulta, texto, nota);
        avaliacoes.salvar(nova);
        consulta.getMedico().adicionarAvaliacao(nova);
        return nova;
    }

    public boolean jaAvaliada(int consultaId) throws PersistenciaException {
        return avaliacoes.existePorConsulta(consultaId);
    }

    public List<Avaliacao> recentesDoMedico(int medicoId, int limite) throws PersistenciaException {
        return avaliacoes.recentesDoMedico(medicoId, limite);
    }

    public double mediaDoMedico(int medicoId) throws PersistenciaException {
        return avaliacoes.doMedico(medicoId).stream()
                .mapToInt(Avaliacao::getNota)
                .average()
                .orElse(0.0);
    }
}
