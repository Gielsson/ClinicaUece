package service;

import exception.*;
import model.*;
import repository.*;
import util.Seguranca;

public class AutenticacaoService {
    private final UsuarioRepositorio usuarios = new UsuarioRepositorio();
    private final PacienteRepositorio pacientes = new PacienteRepositorio();
    private final MedicoRepositorio medicos = new MedicoRepositorio();

    public Usuario login(String login, String senha) throws ClinicaException {
        if (login == null || login.isBlank() || senha == null || senha.isBlank()) {
            throw new LoginInvalidoException("Informe login e senha.");
        }

        Usuario usuario = usuarios.buscarPorLogin(login.trim())
                .orElseThrow(() -> new LoginInvalidoException("Login ou senha inválidos."));

        if (!usuario.autenticar(Seguranca.hash(senha))) {
            throw new LoginInvalidoException("Login ou senha inválidos.");
        }

        SessaoUsuario.iniciar(usuario);
        return usuario;
    }

    public void logout() {
        SessaoUsuario.encerrar();
    }

    public Paciente cadastrarPaciente(String nome, String login, String senha, int idade, PlanoSaude plano)
            throws ClinicaException {
        if (nome == null || nome.isBlank()) {
            throw new ClinicaException("O nome do paciente é obrigatório.");
        }
        if (login == null || login.isBlank()) {
            throw new ClinicaException("O login é obrigatório.");
        }
        if (senha == null || senha.length() < 3) {
            throw new ClinicaException("A senha deve ter pelo menos 3 caracteres.");
        }
        if (idade < 0 || idade > 130) {
            throw new ClinicaException("Idade inválida.");
        }
        if (usuarios.buscarPorLogin(login.trim()).isPresent()) {
            throw new LoginDuplicadoException("Este login já está em uso.");
        }

        PlanoSaude planoFinal = (plano == null) ? PlanoSaude.NENHUM : plano;
        Paciente novo = new Paciente(nome.trim(), login.trim(), Seguranca.hash(senha), idade, planoFinal);
        pacientes.salvar(novo);
        return novo;
    }

    public void atualizarDadosPaciente(Paciente alvo, String novoNome, String novaSenha, int novaIdade, PlanoSaude novoPlano)
            throws ClinicaException {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        if (logado == null || logado.getId() != alvo.getId()) {
            throw new AcessoNegadoException("Você só pode alterar seus próprios dados.");
        }
        if (novoNome == null || novoNome.isBlank()) {
            throw new ClinicaException("O nome não pode ficar em branco.");
        }
        if (novaIdade < 0 || novaIdade > 130) {
            throw new ClinicaException("Idade inválida.");
        }

        alvo.setNome(novoNome.trim());
        if (novaSenha != null && !novaSenha.isBlank()) {
            alvo.setSenhaHash(Seguranca.hash(novaSenha));
        }
        alvo.setIdade(novaIdade);
        if (novoPlano != null) {
            alvo.setPlano(novoPlano);
        }
        pacientes.atualizar(alvo);
    }

    public void atualizarDadosMedico(Medico alvo, String novoNome, String novaSenha) throws ClinicaException {
        Usuario logado = SessaoUsuario.getUsuarioLogado();
        if (logado == null || logado.getId() != alvo.getId()) {
            throw new AcessoNegadoException("Você só pode alterar seus próprios dados.");
        }
        if (novoNome == null || novoNome.isBlank()) {
            throw new ClinicaException("O nome não pode ficar em branco.");
        }

        alvo.setNome(novoNome.trim());
        if (novaSenha != null && !novaSenha.isBlank()) {
            alvo.setSenhaHash(Seguranca.hash(novaSenha));
        }
        medicos.atualizar(alvo);
    }
}
