package controller.professor;

import controller.ControllerBase;
import dao.AulaDao;
import dao.BancoDados;
import dao.MatrizEnadeDao;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Aula;
import model.Materia;
import model.ObjetoConhecimento;
import model.Usuario;

public class AulaController extends ControllerBase {
    private AulaDao aulaDao = new AulaDao();
    private MatrizEnadeDao matrizEnadeDao = new MatrizEnadeDao();

    public AulaController(BancoDados banco) {
        super(banco);
    }

    public Aula criarAula(Usuario usuarioLogado, Materia materia, String titulo, String data) {
        exigirProfessorDaMateria(usuarioLogado, materia, "criar aula");
        Aula aula = new Aula(validador.texto(titulo, "Titulo da aula"), validador.textoDeData(data, "Data da aula"), "");
        aulaDao.inserir(materia, aula);
        materia.adicionarAula(aula);
        return aula;
    }

    public Aula criarAula(Usuario usuarioLogado, Materia materia, String titulo, String data, String descricao,
            double mediaEsperada) {
        exigirProfessorDaMateria(usuarioLogado, materia, "criar aula");
        Aula aula = montarAula(titulo, data, descricao, mediaEsperada);
        aulaDao.inserir(materia, aula);
        materia.adicionarAula(aula);
        return aula;
    }

    // A memoria so recebe os novos dados depois de a copia ser gravada no banco.
    public void atualizarAula(Usuario usuarioLogado, Materia materia, Aula aula, String titulo, String data,
            String descricao, double mediaEsperada) {
        exigirProfessorDaMateria(usuarioLogado, materia, "alterar aula");
        validarAulaDaMateria(materia, aula);
        Aula dados = montarAula(titulo, data, descricao, mediaEsperada);
        dados.setId(aula.getId());
        aulaDao.atualizar(dados);
        aula.copiarDadosDe(dados);
    }

    public void removerAula(Usuario usuarioLogado, Materia materia, Aula aula) {
        exigirProfessorDaMateria(usuarioLogado, materia, "remover aula");
        validarAulaDaMateria(materia, aula);
        aulaDao.remover(aula);
        materia.getAulas().remove(aula);
    }

    public void vincularObjeto(Usuario usuarioLogado, Materia materia, Aula aula, ObjetoConhecimento objeto) {
        exigirProfessorDaMateria(usuarioLogado, materia, "vincular objeto a aula");
        validarAulaDaMateria(materia, aula);
        if (objeto == null) {
            throw new DadoInvalidoException("Escolha um objeto de conhecimento da matriz.");
        }
        if (!new BancoDeQuestoesController(banco).listarObjetos(materia, objeto.getComponente()).contains(objeto)) {
            throw new RegraDeNegocioException("O objeto deve ser de Formacao Geral ou da area do curso.");
        }
        if (aula.getObjetos().contains(objeto)) {
            throw new RegraDeNegocioException("A aula ja esta ligada a este objeto.");
        }
        matrizEnadeDao.vincularObjeto(aula, objeto);
        aula.getObjetos().add(objeto);
    }

    public void desvincularObjeto(Usuario usuarioLogado, Materia materia, Aula aula, ObjetoConhecimento objeto) {
        exigirProfessorDaMateria(usuarioLogado, materia, "desvincular objeto da aula");
        validarAulaDaMateria(materia, aula);
        if (objeto == null || !aula.getObjetos().contains(objeto)) {
            throw new DadoInvalidoException("Escolha um objeto ligado a aula.");
        }
        matrizEnadeDao.desvincularObjeto(aula, objeto);
        aula.getObjetos().remove(objeto);
    }

    private Aula montarAula(String titulo, String data, String descricao, double mediaEsperada) {
        String texto = "";
        if (descricao != null) {
            texto = descricao.trim();
        }
        Aula aula = new Aula(validador.texto(titulo, "Titulo da aula"), validador.textoDeData(data, "Data da aula"), texto);
        aula.setMediaEsperada(validador.mediaEsperada(mediaEsperada));
        return aula;
    }
}
