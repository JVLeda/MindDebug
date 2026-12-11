package controller;

import controller.aluno.SimuladoAlunoController;
import controller.professor.AulaController;
import controller.professor.BancoDeQuestoesController;
import controller.professor.SimuladoController;
import dao.BancoDao;
import dao.BancoDados;
import model.Administrador;
import model.Aula;
import model.CompetenciaEnade;
import model.ComponenteEnade;
import model.CriterioRubrica;
import model.Curso;
import model.DiaSemana;
import model.Dificuldade;
import model.Estudante;
import model.Feedback;
import model.FinalidadeSimulado;
import model.GrupoEstudo;
import model.HorarioMonitor;
import model.ItemAvaliacao;
import model.Materia;
import model.Material;
import model.Mensagem;
import model.Monitor;
import model.ObjetoConhecimento;
import model.Participacao;
import model.Periodo;
import model.Professor;
import model.QuestaoDiscursiva;
import model.Simulado;
import model.Usuario;

import java.util.ArrayList;
import java.util.HashMap;

public class DadosIniciais {
    public static final String SENHA_DEMONSTRACAO = "1234";

    // Linhas representam alunos; colunas representam questoes do diagnostico.
    private static final int[][] RESPOSTAS_DO_DIAGNOSTICO = {
        {2, 1, 0, 0, 2},
        {0, 1, 0, 0, 2},
        {3, 4, 1, 0, 2},
        {0, 0, 0, 1, 2},
        {2, 4, 2, 0, 2},
        {1, 1, 0, 0, 0}
    };
    private static final String[] RESPOSTAS_DISCURSIVAS = {
        "A chave primaria identifica cada linha. A estrangeira, em pedidos.cliente_id, aponta para clientes.id.",
        "A primaria nao repete. A estrangeira liga uma tabela com outra.",
        "Chave primaria e o id. Chave estrangeira e um id de outra tabela.",
        "Uma e principal e a outra e secundaria.",
        "A estrangeira garante que o pedido tem um cliente que existe.",
        "Nao lembro a diferenca."
    };
    // Colunas: dificuldade (1 a 5), tempo suficiente (1 = sim) e preparo (1 a 5).
    private static final int[][] PERCEPCOES = {
        {3, 1, 4}, {4, 1, 3}, {4, 0, 2}, {5, 0, 1}, {3, 1, 3}, {4, 1, 2}
    };

    public boolean gravarSeVazio(BancoDados banco) {
        if (!banco.getUsuarios().isEmpty()) {
            return false;
        }
        System.out.println("Primeira abertura: gravando a base de demonstracao (cerca de 1 minuto, so desta vez)...");
        montar(banco);
        new BancoDao().gravarDadosIniciais(banco);
        gravarSimuladoDeDemonstracao(banco);
        new dao.DadosDemonstracaoDao().carregar();
        BancoDados carregado = new BancoDao().carregar();
        banco.getCursos().clear();
        banco.getCursos().addAll(carregado.getCursos());
        banco.getUsuarios().clear();
        banco.getUsuarios().addAll(carregado.getUsuarios());
        banco.setMatrizEnade(carregado.getMatrizEnade());
        return true;
    }

    public void montar(BancoDados banco) {
        Administrador administrador = new Administrador("Administrador do Sistema", "admin", "admin@minddebug.edu.br",
                SENHA_DEMONSTRACAO);
        Professor professor = new Professor("Professor 1", "prof", "prof@minddebug.edu.br", SENHA_DEMONSTRACAO);
        Monitor monitor = new Monitor("Monitor 1", "monitor", "monitor@minddebug.edu.br", SENHA_DEMONSTRACAO, "Monitor");
        banco.adicionarUsuario(administrador);
        banco.adicionarUsuario(professor);
        banco.adicionarUsuario(monitor);

        Curso curso = new Curso("Engenharia da Computacao", "EC", "Engenharia de Computacao", 3600, "Coordenador 1");
        banco.adicionarCurso(curso);

        ArrayList<Estudante> alunos = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            Estudante aluno = new Estudante("Aluno " + i, "aluno" + i + "@aluno.edu.br", "202600" + i, SENHA_DEMONSTRACAO, curso);
            banco.adicionarUsuario(aluno);
            alunos.add(aluno);
        }

        // Os quatro primeiros periodos sao criados em ordem; a grade completa os outros depois.
        Periodo primeiro = novoPeriodo(banco, curso, 1, "Primeiro Modulo");
        novoPeriodo(banco, curso, 2, "Segundo Modulo");
        novoPeriodo(banco, curso, 3, "Terceiro Modulo");
        Periodo quarto = novoPeriodo(banco, curso, 4, "Quarto Modulo");
        Materia algoritmos = novaMateria(banco, primeiro, "Algoritmos e Programacao", professor, monitor, alunos, 6);
        Materia bancoDeDados = novaMateria(banco, quarto, "Banco de Dados", professor, monitor, alunos, 6);
        Materia engenharia = novaMateria(banco, quarto, "Engenharia de Software", professor, monitor, alunos, 3);

        montarAlgoritmos(banco, professor, algoritmos, alunos);
        montarBancoDeDados(banco, professor, monitor, bancoDeDados, alunos);
        montarEngenharia(banco, engenharia, alunos);
        montarGrade(banco, curso, professor);
    }

    public void gravarSimuladoDeDemonstracao(BancoDados banco) {
        if (banco.getMatrizEnade().getObjetos().isEmpty()) {
            return;
        }
        Usuario professor = banco.buscarUsuarioPorLogin("prof");
        Materia materia = buscarMateria(banco, "Banco de Dados");
        CompetenciaEnade competenciaEspecifica = banco.getMatrizEnade().competenciasDo(ComponenteEnade.ESPECIFICO).get(0);
        CompetenciaEnade competenciaGeral = banco.getMatrizEnade().competenciasDo(ComponenteEnade.FORMACAO_GERAL).get(0);
        ObjetoConhecimento bancos = buscarObjeto(banco, ComponenteEnade.ESPECIFICO, 9);
        ObjetoConhecimento engenharia = buscarObjeto(banco, ComponenteEnade.ESPECIFICO, 7);
        ObjetoConhecimento algoritmos = buscarObjeto(banco, ComponenteEnade.ESPECIFICO, 5);
        ObjetoConhecimento etica = buscarObjeto(banco, ComponenteEnade.FORMACAO_GERAL, 1);

        AulaController aulas = new AulaController(banco);
        aulas.vincularObjeto(professor, materia, materia.getAulas().get(1), bancos);
        aulas.vincularObjeto(professor, materia, materia.getAulas().get(2), bancos);

        BancoDeQuestoesController questoes = new BancoDeQuestoesController(banco);
        ArrayList<ItemAvaliacao> objetivas = new ArrayList<>();
        cadastrarObjetivasDeBanco(questoes, professor, materia, competenciaEspecifica, bancos, objetivas);
        cadastrarOutrasObjetivas(questoes, professor, materia, competenciaEspecifica, competenciaGeral,
                engenharia, etica, objetivas);
        QuestaoDiscursiva discursiva = questoes.cadastrarDiscursiva(professor, materia, competenciaEspecifica, bancos,
                Dificuldade.DIFICIL, "", "Explique a diferenca entre chave primaria e chave estrangeira, com um exemplo de"
                        + " duas tabelas.", "Questao autoral");
        questoes.cadastrarDiscursiva(professor, materia, competenciaEspecifica, algoritmos, Dificuldade.MEDIO, "",
                "Descreva quando usar uma lista encadeada em vez de um vetor.", "Questao em revisao");
        for (ItemAvaliacao item : objetivas) {
            questoes.aprovar(professor, materia, item);
        }
        questoes.aprovar(professor, materia, discursiva);

        SimuladoController simulados = new SimuladoController(banco);
        Simulado diagnostico = simulados.criarSimulado(professor, materia, "Diagnostico de Banco de Dados",
                FinalidadeSimulado.DIAGNOSTICO);
        for (ItemAvaliacao item : objetivas) {
            simulados.adicionarQuestao(professor, materia, diagnostico, item);
        }
        simulados.adicionarQuestao(professor, materia, diagnostico, discursiva);
        simulados.publicar(professor, materia, diagnostico);

        responderDiagnostico(banco, materia, diagnostico, objetivas, discursiva);
        corrigirAsPrimeiras(banco, professor, materia, diagnostico, discursiva);
    }

    private Periodo novoPeriodo(BancoDados banco, Curso curso, int numero, String nome) {
        Periodo periodo = new Periodo(numero, nome);
        periodo.setId(banco.gerarId());
        curso.adicionarPeriodo(periodo);
        return periodo;
    }

    private Materia novaMateria(BancoDados banco, Periodo periodo, String nome, Professor professor, Monitor monitor,
            ArrayList<Estudante> alunos, int quantidadeDeAlunos) {
        Materia materia = new Materia(nome, professor);
        materia.setId(banco.gerarId());
        materia.adicionarParticipante(monitor);
        for (int i = 0; i < quantidadeDeAlunos; i++) {
            materia.adicionarParticipante(alunos.get(i));
        }
        periodo.adicionarMateria(materia);
        return materia;
    }

    private Aula novaAula(BancoDados banco, Materia materia, String titulo, String data, String descricao) {
        Aula aula = new Aula(titulo, data, descricao);
        aula.setId(banco.gerarId());
        materia.adicionarAula(aula);
        return aula;
    }

    private void registrarFeedbacks(Aula aula, ArrayList<Estudante> alunos, int[] notas, String comentario) {
        for (int i = 0; i < notas.length; i++) {
            String texto = "";
            if (i == 0) {
                texto = comentario;
            }
            aula.registrarFeedback(new Feedback(alunos.get(i), notas[i], texto));
        }
    }

    private void montarAlgoritmos(BancoDados banco, Professor professor, Materia materia, ArrayList<Estudante> alunos) {
        Aula aula1 = novaAula(banco, materia, "Aula 1", "16/03/2026", "Objetos e classes");
        Aula aula2 = novaAula(banco, materia, "Aula 2", "23/03/2026", "Heranca e polimorfismo");
        novaAula(banco, materia, "Aula 3", "30/03/2026", "Colecoes e excecoes");
        registrarFeedbacks(aula1, alunos, new int[] {8, 9, 7, 8, 9, 8}, "Entendi bem");
        registrarFeedbacks(aula2, alunos, new int[] {5, 6, 5, 4, 6, 5}, "Preciso revisar");

        Material material1 = new Material("Material1.pdf", "Arquivo", "Material1.pdf", professor);
        Material material2 = new Material("Video de apoio", "Link", "https://www.youtube.com/watch?v=dXZRgW-X2ls", professor);
        material1.setId(banco.gerarId());
        material2.setId(banco.gerarId());
        materia.adicionarMaterial(material1);
        materia.adicionarMaterial(material2);

        Mensagem mensagemGeral = materia.getChatGeral().enviar(professor, "Bem-vindos ao MindDebug.");
        Mensagem mensagemEquipe = materia.getChatEquipe().enviar(professor, "Monitores, acompanhem os feedbacks.");
        mensagemGeral.setId(banco.gerarId());
        mensagemEquipe.setId(banco.gerarId());
    }

    // A media 3,5, abaixo da esperada 7, permite demonstrar o reforco.
    private void montarBancoDeDados(BancoDados banco, Professor professor, Monitor monitor, Materia materia,
            ArrayList<Estudante> alunos) {
        Aula modelagem = novaAula(banco, materia, "Modelo entidade-relacionamento", "17/03/2026", "Entidades, atributos e relacionamentos");
        Aula chaves = novaAula(banco, materia, "Chaves e restricoes", "24/03/2026", "Chave primaria, chave estrangeira, UNIQUE e CHECK");
        novaAula(banco, materia, "Consultas com JOIN", "31/03/2026", "INNER JOIN, LEFT JOIN e agregacao");
        registrarFeedbacks(modelagem, alunos, new int[] {8, 7, 9, 8, 7, 8}, "Exemplos muito bons");
        registrarFeedbacks(chaves, alunos, new int[] {3, 4, 2, 5, 3, 4}, "Fiquei perdido na chave estrangeira");

        GrupoEstudo grupo = new GrupoEstudo("Revisao de chaves", chaves, monitor);
        grupo.setId(banco.gerarId());
        grupo.adicionarEstudante(alunos.get(1));
        grupo.adicionarEstudante(alunos.get(3));
        materia.adicionarGrupo(grupo);
        monitor.adicionarHorario(new HorarioMonitor(materia, DiaSemana.QUARTA, "14:00", "16:00"));

        Mensagem mensagem = materia.getChatGeral().enviar(professor, "O simulado diagnostico ENADE ja esta disponivel.");
        mensagem.setId(banco.gerarId());
    }

    private void montarEngenharia(BancoDados banco, Materia materia, ArrayList<Estudante> alunos) {
        Aula requisitos = novaAula(banco, materia, "Requisitos", "18/03/2026", "Requisitos funcionais e nao funcionais");
        novaAula(banco, materia, "Casos de uso", "25/03/2026", "Atores, casos de uso e cenarios");
        registrarFeedbacks(requisitos, alunos, new int[] {9, 8, 8}, "");
    }

    private void responderDiagnostico(BancoDados banco, Materia materia, Simulado diagnostico,
            ArrayList<ItemAvaliacao> objetivas, QuestaoDiscursiva discursiva) {
        SimuladoAlunoController respostas = new SimuladoAlunoController(banco);
        for (int i = 0; i < RESPOSTAS_DO_DIAGNOSTICO.length; i++) {
            Usuario aluno = banco.buscarUsuarioPorLogin("202600" + (i + 1));
            Participacao participacao = respostas.iniciar(aluno, materia, diagnostico);
            for (int j = 0; j < objetivas.size(); j++) {
                ItemAvaliacao item = objetivas.get(j);
                respostas.responderObjetiva(aluno, participacao, item, item.getAlternativas().get(RESPOSTAS_DO_DIAGNOSTICO[i][j]));
            }
            respostas.responderDiscursiva(aluno, participacao, discursiva, RESPOSTAS_DISCURSIVAS[i]);
            respostas.finalizar(aluno, participacao);
            respostas.enviarPercepcao(aluno, participacao, PERCEPCOES[i][0], PERCEPCOES[i][1] == 1, PERCEPCOES[i][2], "");
        }
    }

    private void corrigirAsPrimeiras(BancoDados banco, Usuario professor, Materia materia, Simulado diagnostico,
            QuestaoDiscursiva discursiva) {
        int[][] notas = {{9, 9, 8, 9}, {6, 5, 5, 7}, {5, 5, 4, 6}};
        String[] comentarios = {"Completa, com exemplo.", "Faltou o exemplo.", "Explique por que a ligacao importa."};
        SimuladoController simulados = new SimuladoController(banco);
        for (int i = 0; i < notas.length; i++) {
            Participacao participacao = diagnostico.getParticipacoes().get(i);
            HashMap<CriterioRubrica, Integer> porCriterio = new HashMap<>();
            CriterioRubrica[] criterios = CriterioRubrica.values();
            for (int j = 0; j < criterios.length; j++) {
                porCriterio.put(criterios[j], notas[i][j]);
            }
            simulados.corrigirDiscursiva(professor, materia, diagnostico, participacao.buscarRespostaDiscursiva(discursiva),
                    porCriterio, comentarios[i]);
        }
    }

    private Materia buscarMateria(BancoDados banco, String nome) {
        for (Curso curso : banco.getCursos()) {
            for (Periodo periodo : curso.getPeriodos()) {
                for (Materia materia : periodo.getMaterias()) {
                    if (materia.getNome().equals(nome)) {
                        return materia;
                    }
                }
            }
        }
        return null;
    }

    private ObjetoConhecimento buscarObjeto(BancoDados banco, ComponenteEnade componente, int numero) {
        for (ObjetoConhecimento objeto : banco.getMatrizEnade().objetosDo(componente)) {
            if (objeto.getNumero() == numero) {
                return objeto;
            }
        }
        return null;
    }

    private void montarGrade(BancoDados banco, Curso curso, Professor professor) {
        String[][] grade = {
                {"1", "Primeiro Modulo", "Matematica Basica", "Algoritmos e Programacao", "Arquitetura de Computadores", "Eletronica Digital", "Metodologia Cientifica", "Introducao a Ciencia do Ambiente"},
                {"2", "Segundo Modulo", "Calculo I", "Algebra Linear", "Algebra Vetorial e Geometria Analitica", "Programacao Estruturada e Estrutura de Dados I", "Estatistica", "Direito e Legislacao", "Administracao e Empreendedorismo"},
                {"3", "Terceiro Modulo", "Calculo II", "Equacoes Diferenciais Ordinarias", "Programacao Orientada a Objetos", "Fisica Geral I", "Eletricidade e Magnetismo", "Calculo Numerico"},
                {"4", "Quarto Modulo", "Matematica Discreta e Teoria dos Grafos", "Probabilidade e Processos Estocasticos", "Banco de Dados", "Engenharia de Software", "Fisica Geral II", "Circuitos Eletricos"},
                {"5", "Quinto Modulo", "Sinais e Sistemas", "Programacao Para Dispositivos Moveis", "Microcontroladores e Microprocessadores", "Interacao Humano Computador", "Sistemas Operacionais", "Eletronica Analogica"},
                {"6", "Sexto Modulo", "Sistemas de Controle", "Teoria das Comunicacoes", "Estrutura de Dados II", "Sistemas Embarcados", "Redes de Computadores", "Processamento Digital de Sinais"},
                {"7", "Setimo Modulo", "Otimizacao de Sistemas", "Linguagens Formais e Automatos", "Comunicacoes Digitais", "Sistemas Distribuidos", "Avaliacao de Desempenho de Sistemas", "Computacao Grafica"},
                {"8", "Oitavo Modulo", "Optativa I", "Optativa II", "Projeto em Engenharia", "Seguranca de Sistemas Computacionais", "Automacao Industrial", "Inteligencia Artificial"},
                {"9", "Nono Modulo", "Optativa III", "Optativa IV", "PFC I", "Estagio Supervisionado"},
                {"10", "Decimo Modulo", "Atividades de Extensao Universitaria", "Atividades Curriculares Complementares", "PFC II"}
        };

        for (String[] dadosPeriodo : grade) {
            int numero = Integer.parseInt(dadosPeriodo[0]);
            Periodo periodo = buscarPeriodo(curso, numero);
            if (periodo == null) {
                periodo = novoPeriodo(banco, curso, numero, dadosPeriodo[1]);
            }

            for (int i = 2; i < dadosPeriodo.length; i++) {
                if (!temMateria(periodo, dadosPeriodo[i])) {
                    Materia materia = new Materia(dadosPeriodo[i], professor);
                    materia.setId(banco.gerarId());
                    periodo.adicionarMateria(materia);
                }
            }
        }
    }

    private Periodo buscarPeriodo(Curso curso, int numero) {
        for (Periodo periodo : curso.getPeriodos()) {
            if (periodo.getNumero() == numero) {
                return periodo;
            }
        }
        return null;
    }

    private boolean temMateria(Periodo periodo, String nome) {
        for (Materia materia : periodo.getMaterias()) {
            if (materia.getNome().equalsIgnoreCase(nome)) {
                return true;
            }
        }
        return false;
    }

    private void cadastrarObjetivasDeBanco(BancoDeQuestoesController questoes, Usuario professor, Materia materia,
            CompetenciaEnade competenciaEspecifica, ObjetoConhecimento bancos, ArrayList<ItemAvaliacao> objetivas) {
        objetivas.add(questoes.cadastrarObjetiva(professor, materia, competenciaEspecifica, bancos, Dificuldade.MEDIO,
                "Um sistema de vendas guarda clientes e pedidos em duas tabelas.",
                "Qual restricao garante que todo pedido pertence a um cliente cadastrado?", "Questao autoral",
                new String[] {"PRIMARY KEY na tabela de pedidos", "UNIQUE no nome do cliente",
                    "FOREIGN KEY de pedidos.cliente_id para clientes.id", "CHECK no valor do pedido",
                    "DEFAULT na data do pedido"},
                new String[] {"A chave primaria identifica o pedido, mas nao liga ao cliente.",
                    "UNIQUE impede nomes repetidos, mas nao cria ligacao entre tabelas.",
                    "A chave estrangeira so aceita um cliente que existe.",
                    "CHECK restringe os valores da propria coluna.", "DEFAULT so preenche um valor ausente."}, 2));
        objetivas.add(questoes.cadastrarObjetiva(professor, materia, competenciaEspecifica, bancos, Dificuldade.FACIL, "",
                "Qual comando apaga linhas de uma tabela sem apagar a tabela?", "Questao autoral",
                new String[] {"DROP TABLE", "DELETE FROM", "ALTER TABLE", "CREATE TABLE", "UPDATE"},
                new String[] {"DROP TABLE apaga a tabela inteira.", "DELETE FROM remove as linhas escolhidas.",
                    "ALTER TABLE muda a estrutura da tabela.", "CREATE TABLE cria uma tabela nova.",
                    "UPDATE muda valores, nao remove linhas."}, 1));
        objetivas.add(questoes.cadastrarObjetiva(professor, materia, competenciaEspecifica, bancos, Dificuldade.DIFICIL, "",
                "Para listar cada curso com a quantidade de disciplinas, incluindo os cursos sem disciplina, usa-se:",
                "Questao autoral",
                new String[] {"INNER JOIN com COUNT(*)", "LEFT JOIN com COUNT(d.id) e GROUP BY",
                    "WHERE sem GROUP BY", "ORDER BY pela quantidade", "SELECT DISTINCT dos cursos"},
                new String[] {"O INNER JOIN deixa de fora os cursos sem disciplina.",
                    "O LEFT JOIN mantem todos os cursos e COUNT(d.id) conta zero para os vazios.",
                    "Sem GROUP BY nao ha contagem por curso.", "ORDER BY so ordena, nao conta.",
                    "DISTINCT tira repeticoes, mas nao conta."}, 1));
    }

    private void cadastrarOutrasObjetivas(BancoDeQuestoesController questoes, Usuario professor, Materia materia,
            CompetenciaEnade competenciaEspecifica, CompetenciaEnade competenciaGeral, ObjetoConhecimento engenharia,
            ObjetoConhecimento etica, ArrayList<ItemAvaliacao> objetivas) {
        objetivas.add(questoes.cadastrarObjetiva(professor, materia, competenciaEspecifica, engenharia, Dificuldade.MEDIO, "",
                "Qual artefato descreve o que o sistema deve fazer, sem dizer como sera feito?", "Questao autoral",
                new String[] {"Requisitos funcionais", "Diagrama de classes", "Codigo-fonte", "Caso de teste",
                    "Manual de instalacao"},
                new String[] {"O requisito funcional diz o que o sistema faz.",
                    "O diagrama de classes ja mostra como o sistema e organizado.", "O codigo e o como, nao o que.",
                    "O caso de teste verifica um requisito, nao o define.", "O manual explica a instalacao."}, 0));
        objetivas.add(questoes.cadastrarObjetiva(professor, materia, competenciaGeral, etica, Dificuldade.FACIL,
                "Uma equipe vai publicar os dados de uma pesquisa feita com estudantes.",
                "O que deve ser preservado na publicacao?", "Questao autoral",
                new String[] {"Apenas o lucro do projeto", "Apenas o prazo de entrega",
                    "A privacidade de quem participou da pesquisa", "A velocidade do sistema", "O custo do servidor"},
                new String[] {"O lucro nao justifica expor pessoas.", "O prazo nao justifica expor pessoas.",
                    "Os participantes nao podem ser identificados.", "Nao e uma questao etica.",
                    "Nao e uma questao etica."}, 2));
    }
}
