package service;

import exception.AcessoNegadoException;
import exception.ClinicaException;
import exception.PersistenciaException;
import java.util.List;
import model.Conta;
import model.Paciente;
import model.SituacaoConta;
import model.Usuario;
import repository.ContaRepositorio;

public class ContaService {
    private final ContaRepositorio contas = new ContaRepositorio();

    public List<Conta> contasDoPaciente(Paciente paciente, SituacaoConta filtro) throws PersistenciaException {
        return contas.porPaciente(paciente.getId(), filtro);
    }

    public List<Conta> pendentesDoPaciente(Paciente paciente) throws PersistenciaException {
        return contas.porPaciente(paciente.getId(), SituacaoConta.PENDENTE);
    }

    public List<Conta> pagasDoPaciente(Paciente paciente) throws PersistenciaException {
        return contas.porPaciente(paciente.getId(), SituacaoConta.PAGA);
    }

    public void pagar(int contaId, Usuario pagador) throws ClinicaException {
        Conta conta = contas.buscarPorId(contaId)
                .orElseThrow(() -> new ClinicaException("Conta não encontrada."));

        if (pagador == null || conta.getPaciente().getId() != pagador.getId()) {
            throw new AcessoNegadoException("Você só pode pagar suas próprias contas.");
        }

        conta.pagar(); // Lança PagamentoDuplicadoException se já estiver PAGA
        contas.atualizar(conta);
    }
}
