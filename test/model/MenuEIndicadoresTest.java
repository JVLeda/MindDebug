package model;

import java.util.ArrayList;

public class MenuEIndicadoresTest {
    public static void main(String[] args) {
        testarMenuDoAdministrador();
        testarMenuDoProfessor();
        testarMenuDoMonitor();
        testarMenuDoAluno();
        testarIndicadoresSemDados();
        testarIndicadoresComDados();
    }

    private static void testarMenuDoAdministrador() {
        Administrador admin = new Administrador("Admin", "admin", "admin@teste.edu", "1234");
        ArrayList<ItemMenu> gerais = admin.getItensDeMenu();
        verificar(gerais.contains(ItemMenu.USUARIOS) && gerais.contains(ItemMenu.CURSOS),
                "administrador ve a gestao de usuarios e cursos");
        ArrayList<ItemMenu> daMateria = admin.getItensDaMateria();
        verificar(daMateria.contains(ItemMenu.MONITORES), "administrador vincula monitores (enturmacao)");
        verificar(!daMateria.contains(ItemMenu.AULAS) && !daMateria.contains(ItemMenu.GRUPOS)
                && !daMateria.contains(ItemMenu.SIMULADOS) && !daMateria.contains(ItemMenu.BANCO_DE_QUESTOES),
                "RN01J: administrador nao ve aulas, grupos, questoes nem simulados");
        verificar(!daMateria.contains(ItemMenu.FEEDBACK), "administrador nao registra feedback");
    }

    private static void testarMenuDoProfessor() {
        Professor professor = new Professor("Prof", "prof", "prof@teste.edu", "1234");
        verificar(somenteAbrirDisciplina(professor), "professor nao ve itens de administracao");
        ArrayList<ItemMenu> daMateria = professor.getItensDaMateria();
        verificar(daMateria.get(0) == ItemMenu.DASHBOARD, "a disciplina do professor abre no dashboard");
        verificar(daMateria.contains(ItemMenu.AULAS) && daMateria.contains(ItemMenu.GRUPOS)
                && daMateria.contains(ItemMenu.SIMULADOS)
                && daMateria.contains(ItemMenu.PLANOS_REFORCO), "professor gerencia aulas, grupos, simulados e planos de reforco");
    }

    private static void testarMenuDoMonitor() {
        Monitor monitor = new Monitor("Monitor", "monitor", "monitor@teste.edu", "1234", "Bolsista");
        ArrayList<ItemMenu> geraisDoMonitor = monitor.getItensDeMenu();
        verificar(geraisDoMonitor.size() == 2 && geraisDoMonitor.contains(ItemMenu.ABRIR_DISCIPLINA)
                && geraisDoMonitor.contains(ItemMenu.MEUS_HORARIOS), "monitor ve so abrir disciplina e os proprios horarios");
        ArrayList<ItemMenu> daMateria = monitor.getItensDaMateria();
        verificar(daMateria.get(0) == ItemMenu.MONITORIA, "a disciplina do monitor abre nas solicitacoes");
        verificar(!daMateria.contains(ItemMenu.AULAS) && !daMateria.contains(ItemMenu.SIMULADOS),
                "monitor nao gerencia aulas nem simulados");
    }

    private static void testarMenuDoAluno() {
        Estudante aluno = new Estudante("Aluno", "aluno@teste.edu", "2026001", "1234", null);
        verificar(somenteAbrirDisciplina(aluno), "aluno nao ve itens de administracao");
        ArrayList<ItemMenu> daMateria = aluno.getItensDaMateria();
        verificar(daMateria.get(0) == ItemMenu.FEEDBACK, "a disciplina do aluno abre no feedback");
        verificar(daMateria.contains(ItemMenu.MEUS_SIMULADOS), "aluno responde os simulados");
        verificar(daMateria.contains(ItemMenu.MINHAS_AULAS) && daMateria.contains(ItemMenu.MINHAS_ATIVIDADES)
                && daMateria.contains(ItemMenu.CANDIDATURA), "aluno acompanha aulas, entrega atividades e se candidata");
        verificar(!daMateria.contains(ItemMenu.DASHBOARD) && !daMateria.contains(ItemMenu.CHAT_EQUIPE),
                "aluno nao ve o dashboard nem o chat da equipe");
    }

    private static boolean somenteAbrirDisciplina(Usuario usuario) {
        ArrayList<ItemMenu> gerais = usuario.getItensDeMenu();
        return gerais.size() == 1 && gerais.get(0) == ItemMenu.ABRIR_DISCIPLINA;
    }

    private static void testarIndicadoresSemDados() {
        Materia materia = new Materia("Banco de Dados", null);
        materia.adicionarAula(new Aula("Aula 1", "01/03/2026", ""));
        verificar(!materia.temAulaComFeedback() && materia.calcularMediaGeral() == 0, "sem feedback a media geral e zero");
        verificar(materia.contarAulasComStatus(StatusAula.SEM_DADOS) == 1, "aula sem feedback conta como sem dados");
        verificar(materia.contarAulasComReforco() == 0, "aula sem feedback nao pede reforco");
    }

    private static void testarIndicadoresComDados() {
        Materia materia = new Materia("Banco de Dados", null);
        Aula critica = new Aula("Normalizacao", "01/03/2026", "");
        Aula satisfatoria = new Aula("SQL basico", "08/03/2026", "");
        Aula semFeedback = new Aula("Indices", "15/03/2026", "");
        materia.adicionarAula(critica);
        materia.adicionarAula(satisfatoria);
        materia.adicionarAula(semFeedback);
        critica.registrarFeedback(new Feedback(aluno("2026001"), 2, ""));
        critica.registrarFeedback(new Feedback(aluno("2026002"), 4, ""));
        satisfatoria.registrarFeedback(new Feedback(aluno("2026001"), 9, ""));

        verificar(materia.temAulaComFeedback(), "ha aula com feedback");
        verificar(materia.calcularMediaGeral() == 6.0, "media geral e a media das aulas com feedback: (3 + 9) / 2");
        verificar(materia.contarAulasComStatus(StatusAula.CRITICO) == 1, "uma aula critica (media 3, esperado 7)");
        verificar(materia.contarAulasComStatus(StatusAula.SATISFATORIO) == 1, "uma aula satisfatoria");
        verificar(materia.contarAulasComStatus(StatusAula.SEM_DADOS) == 1, "uma aula sem dados");
        verificar(materia.contarAulasComReforco() == 1, "so a aula critica pede reforco");
    }

    private static Estudante aluno(String matricula) {
        return new Estudante("Aluno " + matricula, matricula + "@teste.edu", matricula, "1234", null);
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + descricao);
        }
    }
}
