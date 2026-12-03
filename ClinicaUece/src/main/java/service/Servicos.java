package service;

public final class Servicos {
    public static final AutenticacaoService autenticacao = new AutenticacaoService();
    public static final MedicoService medicos = new MedicoService();
    public static final AgendamentoService agendamento = new AgendamentoService();
    public static final ConsultaService consultas = new ConsultaService();
    public static final ContaService contas = new ContaService();
    public static final AvaliacaoService avaliacoes = new AvaliacaoService();
    public static final EstatisticaService estatisticas = new EstatisticaService();
    public static final NotificacaoService notificacoes = new NotificacaoService();

    private Servicos() {}
}
