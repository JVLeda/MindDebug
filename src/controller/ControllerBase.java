package controller;

import dao.BancoDados;
import dao.LogAuditoriaDao;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Aula;
import model.Curso;
import model.Periodo;
import model.LogAuditoria;
import model.Materia;
import model.Permissao;
import model.Usuario;
import util.Validador;

// A permissao exige a regra do perfil e a matriz vigente.
public abstract class ControllerBase {
    protected BancoDados banco;
    protected Validador validador = new Validador();
    private LogAuditoriaDao logAuditoriaDao = new LogAuditoriaDao();

    protected ControllerBase(BancoDados banco) {
        this.banco = banco;
    }

    protected boolean matrizPermite(Usuario usuario, Permissao permissao) {
        return banco.getMatriz().permite(usuario.getPerfil(), permissao);
    }

    protected void exigirGestaoDaEstrutura(Usuario usuario, String acao) {
        if (usuario == null || !usuario.podeGerenciarEstrutura()
                || !matrizPermite(usuario, Permissao.GERENCIAR_ESTRUTURA)) {
            negarAcesso(acao);
        }
    }

    // RN01J: so o professor da materia gerencia o conteudo.
    protected void exigirProfessorDaMateria(Usuario usuario, Materia materia, String acao) {
        exigirDados(usuario, materia);
        if (!gerenciaAMateria(usuario, materia)) {
            negarAcesso(acao);
        }
    }

    // RF05J: professor da materia e administrador gerenciam os monitores.
    protected void exigirProfessorDaMateriaOuAdministrador(Usuario usuario, Materia materia, String acao) {
        exigirDados(usuario, materia);
        boolean administrador = usuario.podeGerenciarEstrutura() && matrizPermite(usuario, Permissao.GERENCIAR_ESTRUTURA);
        if (!gerenciaAMateria(usuario, materia) && !administrador) {
            negarAcesso(acao);
        }
    }

    // O autor apaga o proprio conteudo; apagar o de outro exige permissao de moderar.
    protected boolean podeApagar(Usuario usuario, Usuario autor) {
        if (usuario == null || !usuario.podeApagarConteudoDe(autor)) {
            return false;
        }
        return usuario.ehOMesmoUsuario(autor) || matrizPermite(usuario, Permissao.MODERAR_CONTEUDO);
    }

    protected boolean participaDaMateria(Usuario usuario, Materia materia) {
        if (usuario == null || materia == null) {
            return false;
        }
        for (Usuario participante : materia.getEstudantes()) {
            if (usuario.ehOMesmoUsuario(participante)) {
                return true;
            }
        }
        return atuaNaMateria(usuario, materia);
    }

    protected boolean atuaNaMateria(Usuario usuario, Materia materia) {
        if (usuario == null || materia == null) {
            return false;
        }
        if (usuario.ehOMesmoUsuario(materia.getProfessor())) {
            return true;
        }
        for (Usuario monitor : materia.getMonitores()) {
            if (usuario.ehOMesmoUsuario(monitor)) {
                return true;
            }
        }
        return false;
    }

    protected Materia buscarMateriaDaAula(Aula aula) {
        for (Curso curso : banco.getCursos()) {
            for (Periodo periodo : curso.getPeriodos()) {
                for (Materia materia : periodo.getMaterias()) {
                    if (materia.getAulas().contains(aula)) {
                        return materia;
                    }
                }
            }
        }
        return null;
    }

    protected boolean podeApagarNaMateria(Usuario usuario, Usuario autor, Materia materia) {
        return usuario != null && (usuario.ehOMesmoUsuario(autor)
                || (atuaNaMateria(usuario, materia) && podeApagar(usuario, autor)));
    }

    protected void negarAcesso(String acao) {
        throw new AcessoNegadoException("Sem permissao para " + acao + ".");
    }

    protected void validarAulaDaMateria(Materia materia, Aula aula) {
        if (materia == null || aula == null || !materia.getAulas().contains(aula)) {
            throw new RegraDeNegocioException("A aula nao pertence a esta disciplina.");
        }
    }

    // A auditoria so e gravada depois de confirmar a operacao.
    protected void registrarAuditoria(Usuario usuario, String acao, String detalhes) {
        logAuditoriaDao.registrar(new LogAuditoria(usuario, acao, detalhes));
    }

    private boolean gerenciaAMateria(Usuario usuario, Materia materia) {
        return usuario.podeGerenciarMateria(materia) && matrizPermite(usuario, Permissao.GERENCIAR_MATERIA);
    }

    private void exigirDados(Usuario usuario, Materia materia) {
        if (usuario == null || materia == null) {
            throw new DadoInvalidoException("Dados invalidos.");
        }
    }
}
