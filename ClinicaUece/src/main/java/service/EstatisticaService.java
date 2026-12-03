package service;

import exception.PersistenciaException;
import java.util.*;
import java.util.stream.Collectors;
import model.*;
import repository.*;

public class EstatisticaService {
    private final MedicoRepositorio medicos = new MedicoRepositorio();
    private final ConsultaRepositorio consultas = new ConsultaRepositorio();
    private final AvaliacaoRepositorio avaliacoes = new AvaliacaoRepositorio();

    public Optional<Medico> medicoMaisBemAvaliado() throws PersistenciaException {
        return medicos.listarTodos().stream()
                .filter(m -> !m.getAvaliacoes().isEmpty())
                .max(Comparator.comparingDouble(Medico::mediaEstrelas));
    }

    public Optional<String> especialidadeMaisProcurada() throws PersistenciaException {
        Map<String, Long> contagem = consultas.listarTodos().stream()
                .filter(c -> c.getEstado() != EstadoConsulta.CANCELADA)
                .collect(Collectors.groupingBy(
                        c -> c.getMedico().getEspecialidade().getNome(),
                        Collectors.counting()
                ));

        return contagem.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }

    public long totalConsultasRealizadas() throws PersistenciaException {
        return consultas.listarTodos().stream()
                .filter(c -> c.getEstado() == EstadoConsulta.REALIZADA)
                .count();
    }

    public double mediaGeralAvaliacoes() throws PersistenciaException {
        return avaliacoes.listarTodos().stream()
                .mapToInt(Avaliacao::getNota)
                .average()
                .orElse(0.0);
    }

    public Map<String, Long> consultasRealizadasPorMedico() throws PersistenciaException {
        Map<String, Long> mapa = new LinkedHashMap<>();
        List<Consulta> todas = consultas.listarTodos();

        for (Medico m : medicos.listarTodos()) {
            long qtd = todas.stream()
                    .filter(c -> c.getMedico().getId() == m.getId())
                    .filter(c -> c.getEstado() == EstadoConsulta.REALIZADA)
                    .count();
            mapa.put(m.getNome() + " (" + m.getEspecialidade().getNome() + ")", qtd);
        }
        return mapa;
    }
}
