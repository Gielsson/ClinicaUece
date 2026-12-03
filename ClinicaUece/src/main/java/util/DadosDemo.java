package util;

import especialidade.EspecialidadeFactory;
import exception.ClinicaException;
import java.time.LocalDate;
import java.util.Set;
import model.*;
import repository.*;
import service.Servicos;

public final class DadosDemo {
    private DadosDemo() {}

    public static void popularSeVazio() throws ClinicaException {
        MedicoRepositorio medicoRepo = new MedicoRepositorio();
        if (!medicoRepo.listarTodos().isEmpty()) {
            return; // Banco já populado
        }

        BancoDados.transacao(() -> {
            // 1. Médicos (cobre polimorfismo das especialidades)
            Medico drJoao = new Medico("Dr. João Silva", "joao", Seguranca.hash("123"),
                    EspecialidadeFactory.de("Cardiologia"),
                    Set.of(PlanoSaude.UNIMED, PlanoSaude.BRADESCO), 300.0);
            medicoRepo.salvar(drJoao);

            Medico draAna = new Medico("Dra. Ana Costa", "ana", Seguranca.hash("123"),
                    EspecialidadeFactory.de("Pediatria"),
                    Set.of(PlanoSaude.UNIMED, PlanoSaude.AMIL, PlanoSaude.HAPVIDA), 220.0);
            medicoRepo.salvar(draAna);

            Medico drLucas = new Medico("Dr. Lucas Mendes", "lucas", Seguranca.hash("123"),
                    EspecialidadeFactory.de("Dermatologia"),
                    Set.of(PlanoSaude.UNIMED, PlanoSaude.BRADESCO, PlanoSaude.AMIL), 250.0);
            medicoRepo.salvar(drLucas);

            Medico draCarla = new Medico("Dra. Carla Souza", "carla", Seguranca.hash("123"),
                    EspecialidadeFactory.de("Clínica Geral"),
                    Set.of(PlanoSaude.UNIMED, PlanoSaude.BRADESCO, PlanoSaude.AMIL, PlanoSaude.HAPVIDA), 180.0);
            medicoRepo.salvar(draCarla);

            // 2. Pacientes (com plano e sem plano)
            Paciente pacComPlano = Servicos.autenticacao.cadastrarPaciente(
                    "Maria Oliveira", "maria", "123", 32, PlanoSaude.UNIMED);
            Paciente pacSemPlano = Servicos.autenticacao.cadastrarPaciente(
                    "Carlos Pereira", "carlos", "123", 45, PlanoSaude.NENHUM);

            // 3. Consultas de exemplo (realizada com plano, realizada sem plano + avaliação, e futura agendada)
            ConsultaRepositorio consultaRepo = new ConsultaRepositorio();

            Consulta c1 = new Consulta(drJoao, pacComPlano, LocalDate.now().minusDays(5));
            consultaRepo.salvar(c1);
            Servicos.consultas.realizar(c1.getId(), drJoao,
                    new DadosAtendimento("Dor no peito leve", "Estresse", "Repouso", "Nenhum", "ECG", "Retorno em 30 dias"));
            Servicos.avaliacoes.avaliar(c1.getId(), pacComPlano, 5, "Excelente atendimento e muito atencioso.");

            Consulta c2 = new Consulta(drJoao, pacSemPlano, LocalDate.now().minusDays(2));
            consultaRepo.salvar(c2);
            Servicos.consultas.realizar(c2.getId(), drJoao,
                    new DadosAtendimento("Cansaço", "Hipertensão leve", "Dieta e exercício", "Losartana", "Hemograma", "Acompanhar pressão"));
            Servicos.avaliacoes.avaliar(c2.getId(), pacSemPlano, 4, "Ótimo médico, explicou tudo com clareza.");

            Consulta c3 = new Consulta(draAna, pacComPlano, LocalDate.now().plusDays(2));
            consultaRepo.salvar(c3);

            return null;
        });
    }
}
