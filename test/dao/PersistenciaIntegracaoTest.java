package dao;

import controller.SistemaMindDebug;
import excecao.RegraDeNegocioException;
import model.Administrador;
import model.Aula;
import model.Curso;
import model.Estudante;
import model.GrupoEstudo;
import model.Materia;
import model.Material;
import model.Mensagem;
import model.Monitor;
import model.PedidoMonitoria;
import model.Periodo;
import model.Professor;
import model.Usuario;

import java.util.ArrayList;

public class PersistenciaIntegracaoTest {
    private static final String SIGLA = "TESTE11";
    private static final String[] LOGINS = {"TESTE11_aluno", "TESTE11_monitor", "TESTE11_admin", "TESTE11_prof"};

    public static void main(String[] args) {
        limpar();
        try {
            criarAdministradorEProfessorDeTeste();
            BancoDados banco = new BancoDao().carregar();
            SistemaMindDebug sistema = new SistemaMindDebug(banco);
            Usuario admin = banco.buscarUsuarioPorLogin("TESTE11_admin");
            Professor professor = professorDeTeste(sistema);

            Curso curso = sistema.getEstrutura().criarCurso(admin, "Curso de Persistencia", SIGLA, "Teste", 3000, "Coordenacao");
            Periodo periodo = sistema.getEstrutura().criarPeriodo(admin, curso, 1, "Periodo de teste");
            Materia materia = sistema.getEstrutura().criarMateria(admin, periodo, "Materia Principal", professor);
            Materia semProfessor = sistema.getEstrutura().criarMateria(admin, periodo, "Materia Sem Professor", professor);
            Materia removida = sistema.getEstrutura().criarMateria(admin, periodo, "Materia Removida", professor);
            sistema.getEstrutura().removerProfessorDaMateria(admin, semProfessor);
            sistema.getEstrutura().removerMateria(admin, periodo, removida);

            Estudante aluno = sistema.getUsuarios().cadastrarEstudante("Aluno de Teste", "teste11_aluno@teste.local",
                    "TESTE11_aluno", "1234", curso);
            Monitor monitor = sistema.getUsuarios().cadastrarMonitor(professor, "Monitor de Teste", "TESTE11_monitor",
                    "teste11_monitor@teste.local", "1234", "Bolsista");
            sistema.getMonitoresDaMateria().adicionarMonitorNaMateria(professor, materia, monitor);
            sistema.getMatriculas().entrarNaMateria(aluno, materia);
            sistema.getAutenticacao().alterarMinhaSenha(aluno, "4321");

            Aula aula = sistema.getAulas().criarAula(professor, materia, "Aula Gravada", "10/03/2026");
            Aula aulaRemovida = sistema.getAulas().criarAula(professor, materia, "Aula Removida", "11/03/2026");
            sistema.getAulas().removerAula(professor, materia, aulaRemovida);
            sistema.getFeedbacks().registrarFeedback(aluno, aula, 7, "Bom");
            sistema.getFeedbacks().registrarFeedback(aluno, aula, 9, "Revisei e melhorou");

            sistema.getMateriais().adicionarMaterial(materia, professor, "Slides", "Link", "https://exemplo.local/slides");
            sistema.getChats().enviarMensagem(materia.getChatGeral(), aluno, "Mensagem no chat geral");
            sistema.getChats().enviarMensagem(aula.getChat(), aluno, "Mensagem no chat da aula");
            sistema.getChats().enviarMensagem(materia.getChatEquipe(), professor, "Mensagem que sera apagada");
            Mensagem apagada = materia.getChatEquipe().getMensagens().get(0);
            sistema.getChats().apagarMensagem(materia.getChatEquipe(), professor, apagada);

            GrupoEstudo grupo = sistema.getGrupos().criarGrupoEstudo(professor, materia, "Grupo Gravado", aula, monitor);
            sistema.getGrupos().adicionarAlunoAoGrupo(professor, materia, grupo, aluno);
            PedidoMonitoria pedido = sistema.getSolicitacoes().solicitarMonitoria(aluno, materia, aula, monitor, "Duvida gravada",
                    "12/03/2026", "15:30");
            sistema.getSolicitacoes().aceitarMonitoria(monitor, pedido, null);

            recusasNaoMudamAMemoria(sistema, admin, periodo, materia, aluno, banco);
            conferirDepoisDeRecarregar(aula, aluno, monitor, professor);
        } finally {
            limpar();
        }
        verificar(new CursoDao().buscarPorSigla(SIGLA) == null, "dados de teste apagados no fim");
    }

    private static void recusasNaoMudamAMemoria(SistemaMindDebug sistema, Usuario admin, Periodo periodo,
            Materia materia, Estudante aluno, BancoDados banco) {
        boolean recusou = false;
        try {
            sistema.getEstrutura().removerMateria(admin, periodo, materia);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou && periodo.getMaterias().contains(materia), "materia com aulas nao sai do banco nem da memoria");

        recusou = false;
        try {
            sistema.getUsuarios().removerUsuario(admin, aluno);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou && banco.getUsuarios().contains(aluno), "aluno com registros nao sai do banco nem da memoria");
    }

    private static void conferirDepoisDeRecarregar(Aula aulaOriginal, Estudante alunoOriginal, Monitor monitorOriginal,
            Professor professor) {
        BancoDados banco = new BancoDao().carregar();
        Curso curso = null;
        for (Curso candidato : banco.getCursos()) {
            if (SIGLA.equals(candidato.getSigla())) {
                curso = candidato;
            }
        }
        verificar(curso != null && curso.getPeriodos().size() == 1, "curso e periodo gravados");
        Periodo periodo = curso.getPeriodos().get(0);
        verificar(periodo.getMaterias().size() == 2, "duas materias; a removida nao volta: " + periodo.getMaterias().size());
        Materia materia = periodo.getMaterias().get(0);
        Materia semProfessor = periodo.getMaterias().get(1);
        verificar("Materia Principal".equals(materia.getNome()) && materia.getProfessor().getId() == professor.getId(),
                "materia com o professor");
        verificar(semProfessor.getProfessor() == null, "professor removido da outra materia");

        Usuario aluno = banco.buscarUsuarioPorLogin("TESTE11_aluno");
        verificar(aluno != null && aluno.getId() == alunoOriginal.getId(), "aluno gravado com o mesmo id");
        verificar(aluno.autenticar("TESTE11_aluno", "4321"), "senha nova gravada");
        verificar(materia.getEstudantes().size() == 1 && materia.getEstudantes().get(0).getId() == aluno.getId(),
                "aluno entrou na materia");
        verificar(materia.getMonitores().size() == 1 && materia.getMonitores().get(0).getId() == monitorOriginal.getId(),
                "monitor adicionado a materia");

        verificar(materia.getAulas().size() == 1, "a aula removida nao volta");
        Aula aula = materia.getAulas().get(0);
        verificar(aula.getId() == aulaOriginal.getId() && "10/03/2026".equals(aula.getData()), "aula gravada");
        verificar(aula.getFeedbacks().size() == 1 && aula.getFeedbacks().get(0).getNota() == 9,
                "um feedback do aluno, com a nota trocada");
        verificar(materia.getMateriais().size() == 1, "material gravado");
        verificar(materia.getChatGeral().getMensagens().size() == 1 && materia.getChatEquipe().getMensagens().isEmpty()
                && aula.getChat().getMensagens().size() == 1, "mensagens gravadas e a apagada fora");

        verificar(materia.getGrupos().size() == 1 && materia.getGrupos().get(0).getEstudantes().size() == 1
                && materia.getGrupos().get(0).getMonitores().size() == 1, "grupo com aluno e monitor");
        PedidoMonitoria pedido = materia.getPedidosMonitoria().get(0);
        verificar("Aceito".equals(pedido.getStatus()) && pedido.getMonitor().getId() == monitorOriginal.getId()
                && "15:30".equals(pedido.getHorario()), "pedido aceito pelo monitor");

    }

    private static void criarAdministradorEProfessorDeTeste() {
        UsuarioDao usuarioDao = new UsuarioDao();
        usuarioDao.inserir(new Administrador("Administrador de Teste", "TESTE11_admin", "teste11_admin@teste.local", "1234"));
        usuarioDao.inserir(new Professor("Professor de Teste", "TESTE11_prof", "teste11_prof@teste.local", "1234"));
    }

    private static Professor professorDeTeste(SistemaMindDebug sistema) {
        for (Professor professor : sistema.getUsuarios().listarProfessores()) {
            if (professor.getLogin().equals("TESTE11_prof")) {
                return professor;
            }
        }
        throw new AssertionError("FALHOU: professor de teste nao foi carregado");
    }

    private static void limpar() {
        CursoDao cursoDao = new CursoDao();
        UsuarioDao usuarioDao = new UsuarioDao();
        Curso curso = cursoDao.buscarPorSigla(SIGLA);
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
        PedidoMonitoriaDao pedidoDao = new PedidoMonitoriaDao();
        MaterialDao materialDao = new MaterialDao();
        ChatDao chatDao = new ChatDao();
        AulaDao aulaDao = new AulaDao();
        for (GrupoEstudo grupo : grupoDao.listarDaMateria(materia)) {
            grupoDao.remover(grupo);
        }
        for (PedidoMonitoria pedido : pedidoDao.listarDaMateria(materia)) {
            pedidoDao.remover(pedido);
        }
        for (Material material : materialDao.listarDaMateria(materia)) {
            materialDao.remover(material);
        }
        apagarMensagens(chatDao, chatDao.listarDoChatGeral(materia));
        apagarMensagens(chatDao, chatDao.listarDoChatEquipe(materia));
        for (Aula aula : aulaDao.listarDaMateria(materia)) {
            apagarMensagens(chatDao, chatDao.listarDoChatDaAula(aula));
            new FeedbackDao().removerDaAula(aula);
            aulaDao.remover(aula);
        }
        new MateriaDao().remover(materia);
    }

    private static void apagarMensagens(ChatDao chatDao, ArrayList<Mensagem> mensagens) {
        for (Mensagem mensagem : mensagens) {
            chatDao.removerMensagem(mensagem);
        }
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + descricao);
        }
    }
}
