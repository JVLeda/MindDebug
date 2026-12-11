package dao;

import controller.SistemaMindDebug;
import excecao.RegraDeNegocioException;
import model.Administrador;
import model.Atividade;
import model.Aula;
import model.CandidaturaMonitoria;
import model.Curso;
import model.DiaSemana;
import model.EntregaAtividade;
import model.Estudante;
import model.GrupoEstudo;
import model.HorarioMonitor;
import model.Materia;
import model.Monitor;
import model.Periodo;
import model.Professor;
import model.Usuario;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ProfessorAlunoMonitorIntegracaoTest {
    private static final String SIGLA = "TESTE15";
    private static final String[] LOGINS = {"TESTE15_aluno", "TESTE15_monitor", "TESTE15_prof", "TESTE15_admin"};

    public static void main(String[] args) {
        limpar();
        try {
            criarContas();
            BancoDados banco = new BancoDao().carregar();
            SistemaMindDebug sistema = new SistemaMindDebug(banco);
            Usuario admin = banco.buscarUsuarioPorLogin("TESTE15_admin");
            Usuario professor = banco.buscarUsuarioPorLogin("TESTE15_prof");
            Usuario monitor = banco.buscarUsuarioPorLogin("TESTE15_monitor");
            Usuario aluno = banco.buscarUsuarioPorLogin("TESTE15_aluno");

            Curso curso = sistema.getEstrutura().criarCurso(admin, "Curso de Aceite 4", SIGLA, "Teste", 3000, "Coordenacao");
            Periodo periodo = sistema.getEstrutura().criarPeriodo(admin, curso, 1, "Periodo de teste");
            Materia materia = sistema.getEstrutura().criarMateria(admin, periodo, "Disciplina da fase 4",
                    professorDeTeste(sistema));
            sistema.getEnturmacao().enturmar(admin, materia, aluno);
            sistema.getEnturmacao().enturmar(admin, materia, monitor);
            Monitor oMonitor = materia.getMonitores().get(0);
            Estudante oAluno = materia.getEstudantes().get(0);

            Aula aula = sistema.getAulas().criarAula(professor, materia, "Listas encadeadas", "10/03/2026", "Ponteiros e nos", 8);
            sistema.getAulas().atualizarAula(professor, materia, aula, "Listas encadeadas", "10/03/2026",
                    "Ponteiros, nos e remocao", 6.5);
            sistema.getFeedbacks().registrarFeedback(aluno, aula, 5, "Fiquei com duvida");

            sistema.getHorarios().designar(professor, materia, oMonitor, DiaSemana.SEGUNDA, "14:00", "16:00");
            verificar(recusaHorarioSobreposto(sistema, professor, materia, oMonitor), "horario sobreposto e recusado");

            GrupoEstudo grupo = sistema.getGrupos().criarGrupoEstudo(professor, materia, "Reforco de listas", aula, null);
            sistema.getGrupos().adicionarAlunoAoGrupo(professor, materia, grupo, oAluno);
            sistema.getGrupos().entrarNoGrupoComoMonitor(monitor, materia, grupo);
            sistema.getChats().enviarMensagem(grupo.getChat(), aluno, "Alguem explica a remocao?");
            sistema.getChats().enviarMensagem(grupo.getChat(), monitor, "Explico na segunda as 14h.");

            Atividade atividade = sistema.getAtividades().atribuir(professor, materia, grupo, "Lista 1",
                    "Implementar a remocao", daquiA(7));
            sistema.getEntregas().entregar(aluno, materia, grupo, atividade, "Primeira versao");
            sistema.getEntregas().entregar(aluno, materia, grupo, atividade, "Versao corrigida");
            EntregaAtividade entrega = atividade.buscarEntregaDe(aluno);
            sistema.getAtividades().avaliar(professor, materia, atividade, entrega, 9, "Muito bom");
            verificar(recusaNovaEntrega(sistema, aluno, materia, grupo, atividade), "entrega avaliada nao muda");
            verificar(recusaExcluirGrupo(sistema, professor, materia, grupo), "grupo com atividade nao e excluido");

            CandidaturaMonitoria candidatura = sistema.getCandidaturas().candidatar(aluno, materia, "Gosto de estruturas de dados");
            sistema.getCandidaturas().avaliar(professor, materia, candidatura, true);

            conferirDepoisDeReabrir();
        } finally {
            limpar();
        }
        verificar(new CursoDao().buscarPorSigla(SIGLA) == null, "dados de teste apagados no fim");
    }

    private static void conferirDepoisDeReabrir() {
        BancoDados banco = new BancoDao().carregar();
        Materia materia = materiaDeTeste(banco);
        Usuario aluno = banco.buscarUsuarioPorLogin("TESTE15_aluno");

        Aula aula = materia.getAulas().get(0);
        verificar(aula.getDescricao().equals("Ponteiros, nos e remocao") && aula.getMediaEsperada() == 6.5,
                "descricao e media esperada da aula gravadas");
        verificar(aula.precisaAcaoDeReforco(), "aula com media 5 e esperada 6,5 entra no alerta (RF3A)");
        verificar(aula.buscarFeedbackDe(aluno).getNota() == 5, "o aluno ve a propria nota");

        Monitor monitor = materia.getMonitores().get(0);
        HorarioMonitor horario = monitor.getHorariosDa(materia).get(0);
        verificar(monitor.getHorariosDa(materia).size() == 1 && horario.getDia() == DiaSemana.SEGUNDA
                && horario.getHoraInicio().equals("14:00"), "horario designado gravado");

        GrupoEstudo grupo = materia.getGrupos().get(0);
        verificar(grupo.temIntegrante(aluno) && grupo.temIntegrante(monitor), "aluno e monitor no grupo");
        verificar(grupo.getChat().getMensagens().size() == 2
                && grupo.getChat().getMensagens().get(1).getAutor().ehOMesmoUsuario(monitor),
                "conversa do grupo gravada na ordem");

        Atividade atividade = grupo.getAtividades().get(0);
        EntregaAtividade entrega = atividade.buscarEntregaDe(aluno);
        verificar(entrega.getResposta().equals("Versao corrigida") && entrega.isAvaliada() && entrega.getNota() == 9
                && entrega.getComentario().equals("Muito bom"), "entrega trocada e depois avaliada");

        CandidaturaMonitoria candidatura = materia.getCandidaturas().get(0);
        verificar(candidatura.getStatus().equals(CandidaturaMonitoria.APROVADA), "candidatura aprovada gravada");
    }

    private static boolean recusaHorarioSobreposto(SistemaMindDebug sistema, Usuario professor, Materia materia,
            Monitor monitor) {
        try {
            sistema.getHorarios().designar(professor, materia, monitor, DiaSemana.SEGUNDA, "15:00", "17:00");
            return false;
        } catch (RegraDeNegocioException esperado) {
            return true;
        }
    }

    private static boolean recusaNovaEntrega(SistemaMindDebug sistema, Usuario aluno, Materia materia,
            GrupoEstudo grupo, Atividade atividade) {
        try {
            sistema.getEntregas().entregar(aluno, materia, grupo, atividade, "Depois da nota");
            return false;
        } catch (RegraDeNegocioException esperado) {
            return true;
        }
    }

    private static boolean recusaExcluirGrupo(SistemaMindDebug sistema, Usuario professor, Materia materia,
            GrupoEstudo grupo) {
        try {
            sistema.getGrupos().removerGrupoEstudo(professor, materia, grupo);
            return false;
        } catch (RegraDeNegocioException esperado) {
            return materia.getGrupos().contains(grupo);
        }
    }

    private static void criarContas() {
        UsuarioDao usuarioDao = new UsuarioDao();
        usuarioDao.inserir(new Administrador("Administrador de Teste", "TESTE15_admin", "teste15_admin@teste.local", "1234"));
        usuarioDao.inserir(new Professor("Professor de Teste", "TESTE15_prof", "teste15_prof@teste.local", "1234"));
        usuarioDao.inserir(new Monitor("Monitor de Teste", "TESTE15_monitor", "teste15_monitor@teste.local", "1234", "Bolsista"));
        usuarioDao.inserir(new Estudante("Aluno de Teste", "teste15_aluno@teste.local", "TESTE15_aluno", "1234", null));
    }

    private static Professor professorDeTeste(SistemaMindDebug sistema) {
        for (Professor professor : sistema.getUsuarios().listarProfessores()) {
            if (professor.getLogin().equals("TESTE15_prof")) {
                return professor;
            }
        }
        throw new AssertionError("FALHOU: professor de teste nao foi carregado");
    }

    private static Materia materiaDeTeste(BancoDados banco) {
        for (Curso curso : banco.getCursos()) {
            if (curso.getSigla().equals(SIGLA)) {
                return curso.getPeriodos().get(0).getMaterias().get(0);
            }
        }
        throw new AssertionError("FALHOU: curso de teste nao foi carregado");
    }

    private static String daquiA(int dias) {
        long milissegundos = System.currentTimeMillis() + dias * 24L * 60 * 60 * 1000;
        return new SimpleDateFormat("dd/MM/yyyy").format(new Date(milissegundos));
    }

    private static void limpar() {
        CursoDao cursoDao = new CursoDao();
        UsuarioDao usuarioDao = new UsuarioDao();
        Curso curso = cursoDao.buscarPorSigla(SIGLA);
        Usuario monitor = usuarioDao.buscarPorLogin("TESTE15_monitor");
        if (monitor != null) {
            Monitor oMonitor = usuarioDao.monitoresPorId().get(monitor.getId());
            for (HorarioMonitor horario : new HorarioMonitorDao().listarDoMonitor(oMonitor)) {
                new HorarioMonitorDao().remover(horario);
            }
        }
        if (curso != null) {
            for (Periodo periodo : new PeriodoDao().listarDoCurso(curso)) {
                for (Materia materia : new MateriaDao().listarDoPeriodo(periodo)) {
                    limparMateria(materia);
                }
            }
        }
        for (String login : LOGINS) {
            Usuario usuario = usuarioDao.buscarPorLogin(login);
            if (usuario != null) {
                new LogAuditoriaDao().removerDoUsuario(usuario);
                usuarioDao.remover(usuario);
            }
        }
        if (curso != null) {
            cursoDao.remover(curso);
        }
    }

    private static void limparMateria(Materia materia) {
        GrupoEstudoDao grupoDao = new GrupoEstudoDao();
        for (GrupoEstudo grupo : grupoDao.listarDaMateria(materia)) {
            new AtividadeDao().removerDoGrupo(grupo);
            grupoDao.remover(grupo);
        }
        new CandidaturaDao().removerDaMateria(materia);
        AulaDao aulaDao = new AulaDao();
        for (Aula aula : aulaDao.listarDaMateria(materia)) {
            new FeedbackDao().removerDaAula(aula);
            aulaDao.remover(aula);
        }
        new MateriaDao().remover(materia);
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + descricao);
        }
    }
}
