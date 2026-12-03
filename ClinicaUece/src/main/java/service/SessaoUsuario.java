package service;

import model.Medico;
import model.Paciente;
import model.Usuario;

public final class SessaoUsuario {
    private static Usuario usuarioLogado;

    private SessaoUsuario() {}

    public static void iniciar(Usuario usuario) {
        usuarioLogado = usuario;
    }

    public static void encerrar() {
        usuarioLogado = null;
    }

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static boolean isLogado() {
        return usuarioLogado != null;
    }

    public static boolean isMedico() {
        return usuarioLogado instanceof Medico;
    }

    public static boolean isPaciente() {
        return usuarioLogado instanceof Paciente;
    }

    public static Medico getMedicoLogado() {
        return (usuarioLogado instanceof Medico m) ? m : null;
    }

    public static Paciente getPacienteLogado() {
        return (usuarioLogado instanceof Paciente p) ? p : null;
    }
}
