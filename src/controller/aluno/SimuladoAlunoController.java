package controller.aluno;

import controller.ControllerBase;
import dao.BancoDados;
import dao.SimuladoDao;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.AlternativaItem;
import model.Estudante;
import model.ItemAvaliacao;
import model.Materia;
import model.Participacao;
import model.PercepcaoSimulado;
import model.Permissao;
import model.RespostaDiscursiva;
import model.Simulado;
import model.SituacaoSimulado;
import model.Usuario;

import java.util.ArrayList;
import java.util.Date;

public class SimuladoAlunoController extends ControllerBase {
    private SimuladoDao simuladoDao = new SimuladoDao();

    public SimuladoAlunoController(BancoDados banco) {
        super(banco);
    }

    public ArrayList<Simulado> listarSimulados(Usuario usuarioLogado, Materia materia) {
        exigirAlunoDaMateria(usuarioLogado, materia);
        ArrayList<Simulado> lista = new ArrayList<>();
        for (Simulado simulado : materia.getSimulados()) {
            if (simulado.isAberto() || (!simulado.isRascunho() && simulado.buscarParticipacaoDe(usuarioLogado) != null)) {
                lista.add(simulado);
            }
        }
        return lista;
    }

    public Participacao iniciar(Usuario usuarioLogado, Materia materia, Simulado simulado) {
        exigirAlunoDaMateria(usuarioLogado, materia);
        if (simulado == null || !materia.getSimulados().contains(simulado)) {
            throw new DadoInvalidoException("Escolha um simulado da disciplina.");
        }
        Participacao existente = simulado.buscarParticipacaoDe(usuarioLogado);
        if (existente != null) {
            return existente;
        }
        if (!simulado.isAberto()) {
            throw new RegraDeNegocioException("Este simulado nao esta aberto para respostas.");
        }
        Participacao participacao = usuarioLogado.criarParticipacao(simulado, new Date());
        simuladoDao.iniciarParticipacao(participacao);
        simulado.adicionarParticipacao(participacao);
        return participacao;
    }

    public void responderObjetiva(Usuario usuarioLogado, Participacao participacao, ItemAvaliacao item,
            AlternativaItem alternativa) {
        exigirParticipacaoAberta(usuarioLogado, participacao, item);
        if (alternativa == null || !item.getAlternativas().contains(alternativa)) {
            throw new DadoInvalidoException("Escolha uma das alternativas da questao.");
        }
        exigirSimuladoPublicado(participacao.getSimulado());
        simuladoDao.registrarRespostaObjetiva(participacao, item, alternativa);
        participacao.responderObjetiva(item, alternativa);
    }

    public void responderDiscursiva(Usuario usuarioLogado, Participacao participacao, ItemAvaliacao item, String texto) {
        exigirParticipacaoAberta(usuarioLogado, participacao, item);
        if (item.isObjetiva()) {
            throw new DadoInvalidoException("Esta questao e objetiva: escolha uma alternativa.");
        }
        String textoValidado = validador.texto(texto, "Resposta");
        RespostaDiscursiva anterior = participacao.buscarRespostaDiscursiva(item);
        RespostaDiscursiva gravada = new RespostaDiscursiva(item, textoValidado);
        if (anterior != null) {
            gravada.setId(anterior.getId());
        }
        exigirSimuladoPublicado(participacao.getSimulado());
        simuladoDao.registrarRespostaDiscursiva(participacao, gravada);
        RespostaDiscursiva resposta = participacao.responderDiscursiva(item, textoValidado);
        resposta.setId(gravada.getId());
    }

    // Depois de finalizar, as respostas nao mudam e o relatorio e privado.
    public void finalizar(Usuario usuarioLogado, Participacao participacao) {
        exigirDono(usuarioLogado, participacao);
        if (participacao.isFinalizada()) {
            throw new RegraDeNegocioException("O simulado ja foi finalizado.");
        }
        if (!participacao.getSimulado().isAberto()) {
            throw new RegraDeNegocioException("O simulado foi encerrado pelo professor.");
        }
        exigirSimuladoPublicado(participacao.getSimulado());
        simuladoDao.finalizar(participacao);
        participacao.finalizar();
    }

    public void enviarPercepcao(Usuario usuarioLogado, Participacao participacao, int dificuldade, boolean tempoSuficiente,
            int preparo, String comentario) {
        exigirDono(usuarioLogado, participacao);
        if (!participacao.isFinalizada()) {
            throw new RegraDeNegocioException("Finalize o simulado antes de enviar a percepcao.");
        }
        if (participacao.isPercepcaoEnviada()) {
            throw new RegraDeNegocioException("Voce ja enviou a percepcao deste simulado.");
        }
        validador.escala(dificuldade, "Dificuldade");
        validador.escala(preparo, "Preparo");
        String texto = "";
        if (comentario != null) {
            texto = comentario.trim();
        }
        PercepcaoSimulado percepcao = new PercepcaoSimulado(dificuldade, tempoSuficiente, preparo, texto);
        simuladoDao.registrarPercepcao(participacao, percepcao);
        participacao.marcarPercepcaoEnviada();
        participacao.getSimulado().adicionarPercepcao(percepcao);
    }

    // O relatorio exige finalizacao e so pode ser visto pelo proprio aluno.
    public Participacao buscarRelatorio(Usuario usuarioLogado, Simulado simulado) {
        if (simulado == null) {
            throw new DadoInvalidoException("Escolha um simulado.");
        }
        Participacao participacao = simulado.buscarParticipacaoDe(usuarioLogado);
        if (participacao == null || !participacao.isFinalizada()) {
            throw new RegraDeNegocioException("Finalize o simulado para ver o relatorio.");
        }
        return participacao;
    }

    private void exigirAlunoDaMateria(Usuario usuarioLogado, Materia materia) {
        if (usuarioLogado == null || materia == null) {
            throw new DadoInvalidoException("Dados invalidos.");
        }
        if (!usuarioLogado.podeResponderSimulado() || !matrizPermite(usuarioLogado, Permissao.RESPONDER_SIMULADO)) {
            throw new AcessoNegadoException("Somente aluno responde simulado.");
        }
        boolean matriculado = false;
        for (Estudante estudante : materia.getEstudantes()) {
            if (estudante.ehOMesmoUsuario(usuarioLogado)) {
                matriculado = true;
            }
        }
        if (!matriculado) {
            throw new AcessoNegadoException("Voce nao esta matriculado nesta disciplina.");
        }
    }

    private void exigirDono(Usuario usuarioLogado, Participacao participacao) {
        if (usuarioLogado == null || participacao == null || !participacao.getEstudante().ehOMesmoUsuario(usuarioLogado)) {
            throw new AcessoNegadoException("Esta participacao nao e sua.");
        }
    }

    private void exigirParticipacaoAberta(Usuario usuarioLogado, Participacao participacao, ItemAvaliacao item) {
        exigirDono(usuarioLogado, participacao);
        if (participacao.isFinalizada()) {
            throw new RegraDeNegocioException("O simulado ja foi finalizado; as respostas nao mudam mais.");
        }
        if (!participacao.getSimulado().isAberto()) {
            throw new RegraDeNegocioException("O simulado foi encerrado pelo professor.");
        }
        if (item == null || !participacao.getSimulado().getItens().contains(item)) {
            throw new DadoInvalidoException("Escolha uma questao do simulado.");
        }
    }

    private void exigirSimuladoPublicado(Simulado simulado) {
        if (simuladoDao.buscarSituacao(simulado) != SituacaoSimulado.PUBLICADO) {
            throw new RegraDeNegocioException("O simulado nao esta publicado para respostas.");
        }
    }
}
