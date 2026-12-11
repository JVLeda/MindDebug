package dao;

import controller.SistemaMindDebug;
import excecao.RegraDeNegocioException;
import model.Administrador;
import model.AlternativaItem;
import model.Aula;
import model.CompetenciaEnade;
import model.ComponenteEnade;
import model.CriterioRubrica;
import model.Curso;
import model.Dificuldade;
import model.Estudante;
import model.FinalidadeSimulado;
import model.GrupoEstudo;
import model.IndicadorDesempenho;
import model.ItemAvaliacao;
import model.Materia;
import model.Monitor;
import model.ObjetoConhecimento;
import model.Participacao;
import model.Periodo;
import model.PlanoReforco;
import model.Professor;
import model.QuestaoDiscursiva;
import model.QuestaoObjetiva;
import model.RespostaDiscursiva;
import model.Simulado;
import model.SituacaoSimulado;
import model.Usuario;

import java.util.ArrayList;
import java.util.HashMap;

public class SimuladoEPlanoReforcoIntegracaoTest {
    private static final String SIGLA = "TESTE16";
    private static final String[] LOGINS = {"TESTE16_aluno", "TESTE16_monitor", "TESTE16_prof", "TESTE16_admin"};

    public static void main(String[] args) {
        limpar();
        try {
            criarContas();
            BancoDados banco = new BancoDao().carregar();
            SistemaMindDebug sistema = new SistemaMindDebug(banco);
            Usuario admin = banco.buscarUsuarioPorLogin("TESTE16_admin");
            Usuario professor = banco.buscarUsuarioPorLogin("TESTE16_prof");
            Usuario monitor = banco.buscarUsuarioPorLogin("TESTE16_monitor");
            Usuario aluno = banco.buscarUsuarioPorLogin("TESTE16_aluno");

            Curso curso = sistema.getEstrutura().criarCurso(admin, "Curso de Aceite 5", SIGLA, "Engenharia de Computacao", 3000, "Coordenacao");
            Periodo periodo = sistema.getEstrutura().criarPeriodo(admin, curso, 1, "Periodo de teste");
            Materia materia = sistema.getEstrutura().criarMateria(admin, periodo, "Disciplina da fase 5",
                    professorDeTeste(sistema));
            sistema.getEnturmacao().enturmar(admin, materia, aluno);
            sistema.getEnturmacao().enturmar(admin, materia, monitor);

            ArrayList<CompetenciaEnade> competencias = sistema.getBancoDeQuestoes()
                    .listarCompetencias(materia, ComponenteEnade.ESPECIFICO);
            ArrayList<ObjetoConhecimento> objetos = sistema.getBancoDeQuestoes()
                    .listarObjetos(materia, ComponenteEnade.ESPECIFICO);
            CompetenciaEnade competencia = competencias.get(0);
            ObjetoConhecimento objeto = objetos.get(0);
            competencias.addAll(sistema.getBancoDeQuestoes().listarCompetencias(materia, ComponenteEnade.FORMACAO_GERAL));
            objetos.addAll(sistema.getBancoDeQuestoes().listarObjetos(materia, ComponenteEnade.FORMACAO_GERAL));
            verificar(objetos.size() == 32 && competencias.size() == 8,
                    "matriz ENADE de Engenharia de Computacao e Formacao Geral carregada do banco");

            Aula aula = sistema.getAulas().criarAula(professor, materia, "Revisao de modelagem", "10/03/2026", "Modelo ER", 7);
            sistema.getAulas().vincularObjeto(professor, materia, aula, objeto);
            GrupoEstudo grupo = sistema.getGrupos().criarGrupoEstudo(professor, materia, "Grupo de reforco", aula, null);

            QuestaoObjetiva objetiva = sistema.getBancoDeQuestoes().cadastrarObjetiva(professor, materia, competencia, objeto,
                    Dificuldade.MEDIO, "Um sistema guarda pedidos e clientes.", "Qual restricao liga o pedido ao cliente?",
                    "Questao autoral", textos("Alternativa"), textos("Justificativa"), 2);
            QuestaoDiscursiva discursiva = sistema.getBancoDeQuestoes().cadastrarDiscursiva(professor, materia, competencia,
                    objeto, Dificuldade.DIFICIL, "", "Explique quando usar chave estrangeira e por que.", "Questao autoral");
            QuestaoDiscursiva descartada = sistema.getBancoDeQuestoes().cadastrarDiscursiva(professor, materia, competencia,
                    objeto, Dificuldade.FACIL, "", "Questao que sera removida do banco.", "");
            sistema.getBancoDeQuestoes().remover(professor, materia, descartada);
            sistema.getBancoDeQuestoes().aprovar(professor, materia, objetiva);
            sistema.getBancoDeQuestoes().aprovar(professor, materia, discursiva);

            Simulado diagnostico = sistema.getSimulados().criarSimulado(professor, materia, "Diagnostico de BD",
                    FinalidadeSimulado.DIAGNOSTICO);
            sistema.getSimulados().adicionarQuestao(professor, materia, diagnostico, objetiva);
            sistema.getSimulados().adicionarQuestao(professor, materia, diagnostico, discursiva);
            sistema.getSimulados().publicar(professor, materia, diagnostico);
            verificar(recusaRemoverQuestao(sistema, professor, materia, objetiva), "questao usada em simulado nao e excluida");

            Participacao participacao = sistema.getSimuladosDoAluno().iniciar(aluno, materia, diagnostico);
            conferirEncerramentoEmOutraJanela(sistema, aluno, participacao, objetiva, discursiva);
            sistema.getSimuladosDoAluno().responderObjetiva(aluno, participacao, objetiva, objetiva.getAlternativas().get(0));
            sistema.getSimuladosDoAluno().responderObjetiva(aluno, participacao, objetiva, objetiva.getAlternativas().get(1));
            sistema.getSimuladosDoAluno().responderDiscursiva(aluno, participacao, discursiva, "Primeira versao");
            sistema.getSimuladosDoAluno().responderDiscursiva(aluno, participacao, discursiva, "Para garantir a integridade");
            sistema.getSimuladosDoAluno().finalizar(aluno, participacao);
            sistema.getSimuladosDoAluno().enviarPercepcao(aluno, participacao, 4, false, 2, "Faltou tempo");

            RespostaDiscursiva resposta = participacao.buscarRespostaDiscursiva(discursiva);
            sistema.getSimulados().corrigirDiscursiva(professor, materia, diagnostico, resposta, notas(8, 6, 6, 8), "Bom inicio");

            conferirPainel(sistema, monitor, materia, diagnostico, objetiva, objetos);
            verificar(sistema.getPlanosReforco().listarObjetosAbaixoDaMeta(diagnostico).contains(objeto),
                    "objeto com 0% de acertos e sugerido para reforco");
            PlanoReforco plano = sistema.getPlanosReforco().abrirPlano(professor, materia, diagnostico, objeto, aula, grupo,
                    "Revisao de chaves com o monitor");

            Simulado reavaliacao = sistema.getSimulados().criarSimulado(professor, materia, "Reavaliacao de BD",
                    FinalidadeSimulado.REAVALIACAO);
            sistema.getSimulados().adicionarQuestao(professor, materia, reavaliacao, objetiva);
            sistema.getSimulados().publicar(professor, materia, reavaliacao);
            Participacao segunda = sistema.getSimuladosDoAluno().iniciar(aluno, materia, reavaliacao);
            sistema.getSimuladosDoAluno().responderObjetiva(aluno, segunda, objetiva, objetiva.getAlternativas().get(2));
            sistema.getSimuladosDoAluno().finalizar(aluno, segunda);
            sistema.getPlanosReforco().concluirPlano(professor, materia, plano, reavaliacao);
            sistema.getSimulados().encerrar(professor, materia, diagnostico);
            verificar(plano.calcularGanho() == 100, "antes 0%, depois 100%");

            conferirDepoisDeReabrir();
        } finally {
            limpar();
        }
        verificar(new CursoDao().buscarPorSigla(SIGLA) == null, "dados de teste apagados no fim");
    }

    private static void conferirEncerramentoEmOutraJanela(SistemaMindDebug sistema, Usuario aluno,
            Participacao participacao, QuestaoObjetiva objetiva, QuestaoDiscursiva discursiva) {
        Simulado copia = new Simulado("Outra janela", FinalidadeSimulado.DIAGNOSTICO, new java.util.Date());
        copia.setId(participacao.getSimulado().getId());
        SituacaoSimulado[] situacoes = {SituacaoSimulado.ENCERRADO, SituacaoSimulado.RASCUNHO};
        try {
            for (SituacaoSimulado situacao : situacoes) {
                new SimuladoDao().atualizarSituacao(copia, situacao);
                verificar(participacao.getSimulado().isAberto(), "janela do aluno ainda tem copia publicada");
                boolean objetivaRecusada = false;
                boolean discursivaRecusada = false;
                boolean finalizacaoRecusada = false;
                try {
                    sistema.getSimuladosDoAluno().responderObjetiva(aluno, participacao, objetiva,
                            objetiva.getAlternativas().get(0));
                } catch (RegraDeNegocioException esperado) {
                    objetivaRecusada = true;
                }
                try {
                    sistema.getSimuladosDoAluno().responderDiscursiva(aluno, participacao, discursiva, "Resposta tardia");
                } catch (RegraDeNegocioException esperado) {
                    discursivaRecusada = true;
                }
                try {
                    sistema.getSimuladosDoAluno().finalizar(aluno, participacao);
                } catch (RegraDeNegocioException esperado) {
                    finalizacaoRecusada = true;
                }
                verificar(objetivaRecusada && discursivaRecusada && finalizacaoRecusada,
                        "banco recusa objetiva, discursiva e finalizacao com situacao " + situacao);
                Participacao gravada = materiaDeTeste(new BancoDao().carregar()).getSimulados().get(0)
                        .buscarParticipacaoDe(aluno);
                verificar(!gravada.isFinalizada() && gravada.getRespostasDiscursivas().isEmpty()
                        && gravada.getRespostasObjetivas().isEmpty(), "recusa nao grava respostas nem finalizacao");
                verificar(!participacao.isFinalizada() && participacao.getRespostasObjetivas().isEmpty()
                        && participacao.buscarRespostaDiscursiva(discursiva) == null, "recusa preserva a copia local");
            }
        } finally {
            new SimuladoDao().atualizarSituacao(copia, SituacaoSimulado.PUBLICADO);
        }
    }

    private static void conferirPainel(SistemaMindDebug sistema, Usuario monitor, Materia materia, Simulado simulado,
            QuestaoObjetiva objetiva, ArrayList<ObjetoConhecimento> objetosDaArea) {
        ArrayList<IndicadorDesempenho> porObjeto = sistema.getResultadosSimulados().acertosPorObjeto(monitor, materia, simulado);
        verificar(porObjeto.size() == 1 && porObjeto.get(0).getRespostas() == 1 && porObjeto.get(0).getAcertos() == 0,
                "painel: uma resposta objetiva errada no objeto (COUNT e SUM com GROUP BY)");
        ArrayList<IndicadorDesempenho> porCompetencia = sistema.getResultadosSimulados().acertosPorCompetencia(monitor,
                materia, simulado);
        verificar(porCompetencia.size() == 1 && porCompetencia.get(0).getPercentual() == 0, "painel por competencia");
        ArrayList<IndicadorDesempenho> escolhas = sistema.getResultadosSimulados().distribuicaoDasAlternativas(monitor,
                materia, simulado, objetiva);
        verificar(escolhas.size() == 5 && escolhas.get(0).getRespostas() == 0 && escolhas.get(1).getRespostas() == 1
                && escolhas.get(2).getAcertos() == 1, "distribuicao: B escolhida, C correta, A com zero (LEFT JOIN)");
        ArrayList<IndicadorDesempenho> cobertura = sistema.getResultadosSimulados().coberturaDaMatriz(monitor, materia);
        ArrayList<String> descricoesDaArea = new ArrayList<>();
        for (ObjetoConhecimento objeto : objetosDaArea) {
            descricoesDaArea.add(objeto.toString());
        }
        int objetosDoRecorte = 0;
        int lacunas = 0;
        for (IndicadorDesempenho linha : cobertura) {
            if (descricoesDaArea.contains(linha.getDescricao())) {
                objetosDoRecorte++;
                if (linha.getRespostas() == 0) {
                    lacunas++;
                }
            }
        }
        verificar(objetosDoRecorte == 32 && lacunas == 31,
                "cobertura de EC e Formacao Geral: 32 objetos, so um com questoes aprovadas");
        verificar(sistema.getResultadosSimulados().calcularParticipacao(monitor, materia, simulado) == 100,
                "participacao da turma");
    }

    private static void conferirDepoisDeReabrir() {
        BancoDados banco = new BancoDao().carregar();
        Materia materia = materiaDeTeste(banco);
        Usuario aluno = banco.buscarUsuarioPorLogin("TESTE16_aluno");

        Aula aula = materia.getAulas().get(0);
        verificar(aula.getObjetos().size() == 1, "aula ligada ao objeto da matriz");

        verificar(materia.getItens().size() == 2, "duas questoes no banco (a descartada foi removida)");
        ItemAvaliacao objetiva = materia.getItens().get(0);
        verificar(objetiva.isObjetiva() && objetiva.isAprovado() && objetiva.getAlternativas().size() == 5
                && objetiva.getTextoBase().equals("Um sistema guarda pedidos e clientes."), "questao objetiva gravada");
        AlternativaItem correta = null;
        for (AlternativaItem alternativa : objetiva.getAlternativas()) {
            if (alternativa.isCorreta()) {
                correta = alternativa;
            }
        }
        verificar(correta != null && correta.getLetra() == 'C' && correta.getJustificativa().equals("Justificativa 2"),
                "alternativa correta e justificativa gravadas");

        verificar(materia.getSimulados().size() == 2, "dois simulados na disciplina");
        Simulado diagnostico = materia.getSimulados().get(0);
        Simulado reavaliacao = materia.getSimulados().get(1);
        verificar(diagnostico.getSituacao() == SituacaoSimulado.ENCERRADO && reavaliacao.isAberto()
                && diagnostico.getItens().size() == 2 && diagnostico.getItens().get(0) == objetiva,
                "situacao e questoes dos simulados na ordem");
        Participacao participacao = diagnostico.buscarParticipacaoDe(aluno);
        verificar(participacao.isFinalizada() && participacao.isPercepcaoEnviada()
                && participacao.buscarRespostaObjetiva(objetiva).getAlternativa().getLetra() == 'B',
                "resposta trocada e participacao finalizada");
        RespostaDiscursiva resposta = participacao.getRespostasDiscursivas().get(0);
        verificar(resposta.getTexto().equals("Para garantir a integridade") && resposta.isCorrigida()
                && resposta.calcularNota() == 7 && resposta.getComentario().equals("Bom inicio"), "discursiva corrigida");
        verificar(diagnostico.getPercepcoes().size() == 1 && !diagnostico.temPercepcoesSuficientes()
                && diagnostico.getPercepcoes().get(0).getDificuldade() == 4, "percepcao gravada sem o aluno");

        PlanoReforco plano = materia.getPlanos().get(0);
        verificar(plano.isConcluido() && plano.getAula() == aula && plano.getGrupo() == materia.getGrupos().get(0)
                && plano.getReavaliacao() == reavaliacao, "plano concluido com aula, grupo e reavaliacao");
        verificar(plano.percentualAntes() == 0 && plano.percentualDepois() == 100 && plano.calcularGanho() == 100,
                "antes x depois carregado do banco");
    }

    private static boolean recusaRemoverQuestao(SistemaMindDebug sistema, Usuario professor, Materia materia,
            ItemAvaliacao item) {
        try {
            sistema.getBancoDeQuestoes().remover(professor, materia, item);
            return false;
        } catch (RegraDeNegocioException esperado) {
            return materia.getItens().contains(item);
        }
    }

    private static String[] textos(String prefixo) {
        String[] textos = new String[5];
        for (int i = 0; i < 5; i++) {
            textos[i] = prefixo + " " + i;
        }
        return textos;
    }

    private static HashMap<CriterioRubrica, Integer> notas(int compreensao, int dominio, int argumentacao, int clareza) {
        HashMap<CriterioRubrica, Integer> notas = new HashMap<>();
        notas.put(CriterioRubrica.COMPREENSAO, compreensao);
        notas.put(CriterioRubrica.DOMINIO_TECNICO, dominio);
        notas.put(CriterioRubrica.ARGUMENTACAO, argumentacao);
        notas.put(CriterioRubrica.CLAREZA, clareza);
        return notas;
    }

    private static void criarContas() {
        UsuarioDao usuarioDao = new UsuarioDao();
        usuarioDao.inserir(new Administrador("Administrador de Teste", "TESTE16_admin", "teste16_admin@teste.local", "1234"));
        usuarioDao.inserir(new Professor("Professor de Teste", "TESTE16_prof", "teste16_prof@teste.local", "1234"));
        usuarioDao.inserir(new Monitor("Monitor de Teste", "TESTE16_monitor", "teste16_monitor@teste.local", "1234", "Bolsista"));
        usuarioDao.inserir(new Estudante("Aluno de Teste", "teste16_aluno@teste.local", "TESTE16_aluno", "1234", null));
    }

    private static Professor professorDeTeste(SistemaMindDebug sistema) {
        for (Professor professor : sistema.getUsuarios().listarProfessores()) {
            if (professor.getLogin().equals("TESTE16_prof")) {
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
        new PlanoReforcoDao().removerDaMateria(materia);
        new SimuladoDao().removerDaMateria(materia);
        GrupoEstudoDao grupoDao = new GrupoEstudoDao();
        for (GrupoEstudo grupo : grupoDao.listarDaMateria(materia)) {
            new AtividadeDao().removerDoGrupo(grupo);
            grupoDao.remover(grupo);
        }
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
