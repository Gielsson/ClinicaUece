package service;

import exception.PersistenciaException;
import java.util.List;
import java.util.stream.Collectors;
import model.Medico;
import model.Paciente;
import model.PlanoSaude;
import repository.MedicoRepositorio;

public class MedicoService {
    private final MedicoRepositorio medicos = new MedicoRepositorio();

    public List<Medico> listarTodos() throws PersistenciaException {
        return medicos.listarTodos();
    }

    public List<Medico> pesquisar(String termo, Paciente paciente) throws PersistenciaException {
        List<Medico> encontrados = medicos.buscarPorNomeOuEspecialidade(termo);

        // Regra da Seção 4: Para pacientes com plano, mostrar apenas médicos que atendam ao plano.
        // Para pacientes sem plano (NENHUM), exibir todos os médicos.
        if (paciente != null && paciente.getPlano() != null && paciente.getPlano() != PlanoSaude.NENHUM) {
            PlanoSaude planoPaciente = paciente.getPlano();
            return encontrados.stream()
                    .filter(m -> m.atende(planoPaciente))
                    .collect(Collectors.toList());
        }

        return encontrados;
    }
}
