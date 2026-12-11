package controller;

import controller.administrador.EnturmacaoController;
import controller.administrador.EstruturaAcademicaController;
import controller.administrador.PainelAdministradorController;
import controller.administrador.PermissaoController;
import controller.administrador.UsuarioController;
import controller.aluno.CandidaturaController;
import controller.aluno.EntregaController;
import controller.aluno.FeedbackController;
import controller.aluno.MatriculaController;
import controller.aluno.SimuladoAlunoController;
import controller.comum.AutenticacaoController;
import controller.comum.ChatController;
import controller.comum.MaterialController;
import controller.comum.ResultadosSimuladoController;
import controller.monitor.HorarioMonitorController;
import controller.monitor.SolicitacaoController;
import controller.professor.AtividadeController;
import controller.professor.AulaController;
import controller.professor.BancoDeQuestoesController;
import controller.professor.GrupoEstudoController;
import controller.professor.MonitoresDaMateriaController;
import controller.professor.PlanoReforcoController;
import controller.professor.SimuladoController;
import dao.BancoDados;

public class SistemaMindDebug {
    private AutenticacaoController autenticacao;
    private UsuarioController usuarios;
    private EstruturaAcademicaController estrutura;
    private AulaController aulas;
    private MonitoresDaMateriaController monitoresDaMateria;
    private GrupoEstudoController grupos;
    private FeedbackController feedbacks;
    private MatriculaController matriculas;
    private SolicitacaoController solicitacoes;
    private ChatController chats;
    private MaterialController materiais;
    private PermissaoController permissoes;
    private EnturmacaoController enturmacao;
    private PainelAdministradorController painelAdministrador;
    private HorarioMonitorController horarios;
    private AtividadeController atividades;
    private EntregaController entregas;
    private CandidaturaController candidaturas;
    private BancoDeQuestoesController bancoDeQuestoes;
    private SimuladoController simulados;
    private SimuladoAlunoController simuladosDoAluno;
    private ResultadosSimuladoController resultadosSimulados;
    private PlanoReforcoController planosReforco;

    public SistemaMindDebug(BancoDados banco) {
        new DadosIniciais().gravarSeVazio(banco);
        autenticacao = new AutenticacaoController(banco);
        usuarios = new UsuarioController(banco);
        estrutura = new EstruturaAcademicaController(banco);
        aulas = new AulaController(banco);
        monitoresDaMateria = new MonitoresDaMateriaController(banco);
        grupos = new GrupoEstudoController(banco);
        feedbacks = new FeedbackController(banco);
        matriculas = new MatriculaController(banco);
        solicitacoes = new SolicitacaoController(banco);
        chats = new ChatController(banco);
        materiais = new MaterialController(banco);
        permissoes = new PermissaoController(banco);
        enturmacao = new EnturmacaoController(banco);
        painelAdministrador = new PainelAdministradorController(banco);
        horarios = new HorarioMonitorController(banco);
        atividades = new AtividadeController(banco);
        entregas = new EntregaController(banco);
        candidaturas = new CandidaturaController(banco);
        bancoDeQuestoes = new BancoDeQuestoesController(banco);
        simulados = new SimuladoController(banco);
        simuladosDoAluno = new SimuladoAlunoController(banco);
        resultadosSimulados = new ResultadosSimuladoController(banco);
        planosReforco = new PlanoReforcoController(banco);
    }

    public AutenticacaoController getAutenticacao() {
        return autenticacao;
    }

    public UsuarioController getUsuarios() {
        return usuarios;
    }

    public EstruturaAcademicaController getEstrutura() {
        return estrutura;
    }

    public AulaController getAulas() {
        return aulas;
    }

    public MonitoresDaMateriaController getMonitoresDaMateria() {
        return monitoresDaMateria;
    }

    public GrupoEstudoController getGrupos() {
        return grupos;
    }

    public FeedbackController getFeedbacks() {
        return feedbacks;
    }

    public MatriculaController getMatriculas() {
        return matriculas;
    }

    public SolicitacaoController getSolicitacoes() {
        return solicitacoes;
    }

    public ChatController getChats() {
        return chats;
    }

    public MaterialController getMateriais() {
        return materiais;
    }

    public PermissaoController getPermissoes() {
        return permissoes;
    }

    public EnturmacaoController getEnturmacao() {
        return enturmacao;
    }

    public PainelAdministradorController getPainelAdministrador() {
        return painelAdministrador;
    }

    public HorarioMonitorController getHorarios() {
        return horarios;
    }

    public AtividadeController getAtividades() {
        return atividades;
    }

    public EntregaController getEntregas() {
        return entregas;
    }

    public CandidaturaController getCandidaturas() {
        return candidaturas;
    }

    public BancoDeQuestoesController getBancoDeQuestoes() {
        return bancoDeQuestoes;
    }

    public SimuladoController getSimulados() {
        return simulados;
    }

    public SimuladoAlunoController getSimuladosDoAluno() {
        return simuladosDoAluno;
    }

    public ResultadosSimuladoController getResultadosSimulados() {
        return resultadosSimulados;
    }

    public PlanoReforcoController getPlanosReforco() {
        return planosReforco;
    }
}
