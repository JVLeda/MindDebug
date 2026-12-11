package controller;

import dao.BancoDados;
import model.Aula;
import model.Curso;
import model.Materia;
import model.Monitor;
import model.Periodo;
import model.StatusAula;
import model.Usuario;

import java.util.ArrayList;

public class DadosIniciaisTest {
    public static void main(String[] args) {
        BancoDados banco = new BancoDados();
        new DadosIniciais().montar(banco);

        verificar(banco.getUsuarios().size() == 9, "administrador, professor, monitor e seis alunos");
        String[] logins = {"admin", "prof", "monitor", "2026001", "2026006"};
        for (String login : logins) {
            verificar(banco.buscarUsuarioPorLogin(login) != null, "usuario " + login);
        }
        verificar(banco.getCursos().size() == 1, "um curso");

        Curso curso = banco.getCursos().get(0);
        verificar("Engenharia de Computacao".equals(curso.getArea()), "area especifica do Enade de EC");
        verificar("EC".equals(curso.getSigla()), "curso de Engenharia da Computacao");
        verificar(curso.getPeriodos().size() == 10, "dez periodos");
        for (int i = 0; i < curso.getPeriodos().size(); i++) {
            verificar(curso.getPeriodos().get(i).getNumero() == i + 1, "periodos em ordem");
        }

        int materias = 0;
        for (Periodo periodo : curso.getPeriodos()) {
            materias += periodo.getMaterias().size();
        }
        verificar(materias == 56, "56 materias na grade, sem repetir as de demonstracao: " + materias);

        Materia algoritmos = conferirAlgoritmos(curso);
        Materia bancoDeDados = curso.getPeriodos().get(3).getMaterias().get(0);
        Materia engenharia = curso.getPeriodos().get(3).getMaterias().get(1);
        verificar(bancoDeDados.getNome().equals("Banco de Dados") && engenharia.getNome().equals("Engenharia de Software"),
                "duas disciplinas de demonstracao no quarto periodo");
        int criticas = 0;
        for (Materia materia : new Materia[] {algoritmos, bancoDeDados, engenharia}) {
            for (Aula aula : materia.getAulas()) {
                if (aula.getStatusAula() == StatusAula.CRITICO) {
                    criticas++;
                }
            }
        }
        Aula chaves = bancoDeDados.getAulas().get(1);
        verificar(criticas == 1 && chaves.getStatusAula() == StatusAula.CRITICO && chaves.precisaAcaoDeReforco(),
                "uma aula critica: Chaves e restricoes");
        verificar(bancoDeDados.getGrupos().size() == 1 && bancoDeDados.getGrupos().get(0).getEstudantes().size() == 2,
                "grupo de estudo com dois alunos");
        Monitor monitor = bancoDeDados.getMonitores().get(0);
        verificar(monitor.getHorariosDa(bancoDeDados).size() == 1, "horario do monitor em Banco de Dados");
        verificar(engenharia.getEstudantes().size() == 3, "tres alunos em Engenharia de Software");

        new DadosIniciais().gravarSimuladoDeDemonstracao(banco);
        verificar(bancoDeDados.getSimulados().isEmpty() && bancoDeDados.getItens().isEmpty(),
                "sem a matriz ENADE do banco, o simulado de demonstracao nao e montado");

        conferirIds(banco);
    }

    private static Materia conferirAlgoritmos(Curso curso) {
        Materia algoritmos = curso.getPeriodos().get(0).getMaterias().get(0);
        verificar(algoritmos.getNome().equals("Algoritmos e Programacao"), "primeira disciplina do primeiro periodo");
        verificar(algoritmos.getAulas().size() == 3 && algoritmos.getAulas().get(0).getFeedbacks().size() == 6
                && algoritmos.getAulas().get(1).getFeedbacks().size() == 6, "tres aulas, duas com feedback dos seis alunos");
        verificar(algoritmos.getMateriais().size() == 2, "dois materiais");
        verificar(algoritmos.getChatGeral().getMensagens().size() == 1
                && algoritmos.getChatEquipe().getMensagens().size() == 1, "uma mensagem em cada chat");
        verificar(algoritmos.getEstudantes().size() == 6 && algoritmos.getMonitores().size() == 1,
                "seis alunos e um monitor na disciplina");

        return algoritmos;
    }

    private static void conferirIds(BancoDados banco) {
        ArrayList<Integer> ids = new ArrayList<>();
        for (Usuario usuario : banco.getUsuarios()) {
            verificar(usuario.getId() > 0 && !ids.contains(usuario.getId()), "id unico para " + usuario.getLogin());
            ids.add(usuario.getId());
        }
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + descricao);
        }
    }
}
