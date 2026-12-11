package controller;

import controller.aluno.CandidaturaController;
import controller.aluno.EntregaController;
import controller.comum.ChatController;
import controller.monitor.HorarioMonitorController;
import controller.professor.AtividadeController;
import controller.professor.AulaController;
import controller.professor.GrupoEstudoController;
import dao.BancoDados;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Atividade;
import model.Aula;
import model.CandidaturaMonitoria;
import model.DiaSemana;
import model.EntregaAtividade;
import model.Estudante;
import model.GrupoEstudo;
import model.HorarioMonitor;
import model.Materia;
import model.Monitor;
import model.Professor;
import model.Usuario;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ProfessorAlunoMonitorSemBancoTest {
    private static final long UM_DIA = 24L * 60 * 60 * 1000;

    private static BancoDados banco;
    private static Usuario admin;
    private static Professor professor;
    private static Monitor monitor;
    private static Estudante aluno;
    private static Materia materia;

    public static void main(String[] args) {
        banco = DadosDeTesteEmMemoria.montar();
        admin = banco.buscarUsuarioPorLogin("admin");
        materia = banco.getCursos().get(0).getPeriodos().get(0).getMaterias().get(0);
        professor = materia.getProfessor();
        monitor = materia.getMonitores().get(0);
        aluno = materia.getEstudantes().get(0);

        testarAulas();
        testarHorarios();
        testarAtividades();
        testarEntregas();
        testarCandidaturas();
        testarGruposEChat();
    }

    private static void testarAulas() {
        AulaController aulas = new AulaController(banco);
        boolean negou = false;
        try {
            aulas.criarAula(admin, materia, "Aula", "01/04/2026", "", 7);
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "administrador nao planeja aula (RN01J)");

        boolean invalido = false;
        try {
            aulas.criarAula(professor, materia, "Aula", "01/04/2026", "", 11);
        } catch (DadoInvalidoException esperado) {
            invalido = true;
        }
        verificar(invalido, "media esperada acima de 10 e recusada");

        boolean recusou = false;
        try {
            aulas.atualizarAula(professor, materia, new Aula("Fora", "01/04/2026", ""), "Nova", "01/04/2026", "", 7);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "aula de outra disciplina nao e editada");

        Aula aula = materia.getAulas().get(0);
        verificar(aula.buscarFeedbackDe(aluno) != null && aula.buscarFeedbackDe(professor) == null,
                "o aluno encontra o proprio feedback; quem nao avaliou nao tem feedback");
    }

    private static void testarHorarios() {
        HorarioMonitorController horarios = new HorarioMonitorController(banco);
        boolean negou = false;
        try {
            horarios.designar(aluno, materia, monitor, DiaSemana.SEGUNDA, "14:00", "16:00");
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "aluno nao designa horario");

        boolean recusou = false;
        try {
            Monitor deFora = new Monitor("Monitor de fora", "fora", "fora@teste.edu", "1234", "Bolsista");
            horarios.designar(professor, materia, deFora, DiaSemana.SEGUNDA, "14:00", "16:00");
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "monitor que nao atende a disciplina nao recebe horario");

        boolean invalido = false;
        try {
            horarios.designar(professor, materia, monitor, DiaSemana.SEGUNDA, "16:00", "14:00");
        } catch (DadoInvalidoException esperado) {
            invalido = true;
        }
        verificar(invalido, "horario que termina antes de comecar e recusado");

        int horariosDoMonitor = horarios.listarMeusHorarios(monitor).size();
        HorarioMonitor existente = new HorarioMonitor(materia, DiaSemana.TERCA, "08:00", "10:00");
        monitor.adicionarHorario(existente);
        recusou = false;
        try {
            horarios.designar(professor, materia, monitor, DiaSemana.TERCA, "09:00", "11:00");
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "horario que se sobrepoe a outro do mesmo monitor e recusado");
        verificar(horarios.listarDaMateria(materia).size() == 1 && horarios.listarMeusHorarios(monitor).size() == horariosDoMonitor + 1,
                "o horario aparece na disciplina e para o proprio monitor");
        monitor.removerHorario(existente);
    }

    private static void testarAtividades() {
        AtividadeController atividades = new AtividadeController(banco);
        GrupoEstudo grupo = novoGrupoComOAluno();
        String amanha = new SimpleDateFormat("dd/MM/yyyy").format(new Date(System.currentTimeMillis() + UM_DIA));

        boolean negou = false;
        try {
            atividades.atribuir(monitor, materia, grupo, "Lista", "", amanha);
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "monitor nao atribui atividade");

        boolean recusou = false;
        try {
            atividades.atribuir(professor, materia, grupo, "Lista", "", "01/01/2020");
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "prazo no passado e recusado");

        boolean invalido = false;
        try {
            atividades.atribuir(professor, materia, new GrupoEstudo("Outro", null, null), "Lista", "", amanha);
        } catch (DadoInvalidoException esperado) {
            invalido = true;
        }
        verificar(invalido, "grupo de outra disciplina nao recebe atividade");
        verificar(grupo.getAtividades().isEmpty(), "nenhuma atividade foi criada pelas tentativas recusadas");
        materia.getGrupos().remove(grupo);
    }

    private static void testarEntregas() {
        EntregaController entregas = new EntregaController(banco);
        GrupoEstudo grupo = novoGrupoComOAluno();

        Atividade encerrada = new Atividade("Encerrada", "", new Date(System.currentTimeMillis() - 2 * UM_DIA));
        grupo.adicionarAtividade(encerrada);
        verificar(encerrada.prazoEncerrado(new Date()) && !encerrada.prazoEncerrado(encerrada.getPrazo()),
                "o prazo vale ate o fim do proprio dia");
        boolean recusou = false;
        try {
            entregas.entregar(aluno, materia, grupo, encerrada, "Resposta");
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "entrega depois do prazo e recusada");

        Atividade avaliada = new Atividade("Avaliada", "", new Date(System.currentTimeMillis() + UM_DIA));
        EntregaAtividade entrega = new EntregaAtividade(aluno, "Primeira", new Date());
        entrega.avaliar(8, "Bom");
        avaliada.adicionarEntrega(entrega);
        grupo.adicionarAtividade(avaliada);
        recusou = false;
        try {
            entregas.entregar(aluno, materia, grupo, avaliada, "Segunda");
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou && entrega.getResposta().equals("Primeira"), "entrega avaliada nao muda");

        boolean negou = false;
        try {
            entregas.entregar(monitor, materia, grupo, avaliada, "Do monitor");
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "so aluno do grupo entrega atividade");
        verificar(entregas.listarMeusGrupos(aluno, materia).contains(grupo)
                && !entregas.listarMeusGrupos(monitor, materia).contains(grupo),
                "o aluno ve as atividades dos grupos de que participa");
        materia.getGrupos().remove(grupo);
    }

    private static void testarCandidaturas() {
        CandidaturaController candidaturas = new CandidaturaController(banco);
        boolean negou = false;
        try {
            candidaturas.candidatar(professor, materia, "Quero ajudar");
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "professor nao se candidata a monitor");

        CandidaturaMonitoria pendente = new CandidaturaMonitoria(aluno, materia, "Gosto da disciplina", new Date());
        materia.adicionarCandidatura(pendente);
        boolean recusou = false;
        try {
            candidaturas.candidatar(aluno, materia, "De novo");
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "uma candidatura pendente por vez");

        negou = false;
        try {
            candidaturas.avaliar(aluno, materia, pendente, true);
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "aluno nao aprova candidatura");

        pendente.definirStatus(CandidaturaMonitoria.RECUSADA);
        recusou = false;
        try {
            candidaturas.avaliar(professor, materia, pendente, true);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou && pendente.getStatus().equals(CandidaturaMonitoria.RECUSADA), "candidatura ja respondida nao muda");
        verificar(candidaturas.listarMinhas(aluno, materia).size() == 1 && candidaturas.listarMinhas(monitor, materia).isEmpty(),
                "cada aluno ve so as proprias candidaturas");
        materia.getCandidaturas().remove(pendente);
    }

    private static void testarGruposEChat() {
        GrupoEstudoController grupos = new GrupoEstudoController(banco);
        GrupoEstudo doAluno = novoGrupoComOAluno();
        GrupoEstudo semOAluno = new GrupoEstudo("Grupo sem o aluno", null, null);
        semOAluno.adicionarMonitor(monitor);
        materia.adicionarGrupo(semOAluno);

        verificar(grupos.listarGruposVisiveis(aluno, materia).contains(doAluno)
                && !grupos.listarGruposVisiveis(aluno, materia).contains(semOAluno), "aluno ve so os grupos dele");
        verificar(grupos.listarGruposVisiveis(monitor, materia).size() == 2
                && grupos.listarGruposVisiveis(professor, materia).size() == 2, "monitor e professor veem todos os grupos");

        boolean negou = false;
        try {
            grupos.entrarNoGrupoComoMonitor(aluno, materia, doAluno);
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou, "aluno nao entra no grupo como monitor");

        boolean recusou = false;
        try {
            grupos.entrarNoGrupoComoMonitor(monitor, materia, semOAluno);
        } catch (RegraDeNegocioException esperado) {
            recusou = true;
        }
        verificar(recusou, "monitor que ja esta no grupo nao entra de novo");

        negou = false;
        try {
            new ChatController(banco).enviarMensagem(semOAluno.getChat(), aluno, "Posso entrar?");
        } catch (AcessoNegadoException esperado) {
            negou = true;
        }
        verificar(negou && semOAluno.getChat().getMensagens().isEmpty(), "quem nao e do grupo nao conversa no chat dele");
        materia.getGrupos().remove(doAluno);
        materia.getGrupos().remove(semOAluno);
    }

    private static GrupoEstudo novoGrupoComOAluno() {
        GrupoEstudo grupo = new GrupoEstudo("Grupo de teste", null, null);
        grupo.adicionarEstudante(aluno);
        materia.adicionarGrupo(grupo);
        return grupo;
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + descricao);
        }
    }
}
