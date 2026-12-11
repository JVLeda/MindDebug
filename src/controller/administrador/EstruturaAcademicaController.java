package controller.administrador;

import controller.ControllerBase;
import dao.BancoDados;
import dao.CursoDao;
import dao.MateriaDao;
import dao.PeriodoDao;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Curso;
import model.Materia;
import model.NivelCurso;
import model.Periodo;
import model.Professor;
import model.Usuario;

import java.util.ArrayList;

public class EstruturaAcademicaController extends ControllerBase {
    private CursoDao cursoDao = new CursoDao();
    private PeriodoDao periodoDao = new PeriodoDao();
    private MateriaDao materiaDao = new MateriaDao();

    public EstruturaAcademicaController(BancoDados banco) {
        super(banco);
    }

    public ArrayList<Curso> listarCursos() {
        return banco.getCursos();
    }

    public ArrayList<Curso> listarCursosVisiveis(Usuario usuarioLogado) {
        return usuarioLogado.filtrarCursosVisiveis(banco.getCursos());
    }

    public Curso criarCurso(Usuario usuarioLogado, String nome, String sigla, String area, int cargaHoraria, String coordenador) {
        return criarCurso(usuarioLogado, nome, sigla, NivelCurso.GRADUACAO, area, cargaHoraria, coordenador);
    }

    public Curso criarCurso(Usuario usuarioLogado, String nome, String sigla, NivelCurso nivel, String area,
            int cargaHoraria, String coordenador) {
        exigirGestaoDaEstrutura(usuarioLogado, "criar curso");
        Curso curso = montarCurso(nome, sigla, nivel, area, cargaHoraria, coordenador);
        validarSiglaLivre(curso.getSigla(), null);
        cursoDao.inserir(curso);
        banco.adicionarCurso(curso);
        registrarAuditoria(usuarioLogado, "Cadastrar curso", curso.toString());
        return curso;
    }

    public void atualizarCurso(Usuario usuarioLogado, Curso curso, String nome, String sigla, NivelCurso nivel,
            String area, int cargaHoraria, String coordenador) {
        exigirGestaoDaEstrutura(usuarioLogado, "alterar curso");
        if (curso == null) {
            throw new DadoInvalidoException("Escolha um curso.");
        }
        Curso dados = montarCurso(nome, sigla, nivel, area, cargaHoraria, coordenador);
        validarSiglaLivre(dados.getSigla(), curso);
        dados.setId(curso.getId());
        cursoDao.atualizar(dados);
        curso.copiarDadosDe(dados);
        registrarAuditoria(usuarioLogado, "Alterar curso", curso.toString());
    }

    // Curso com materias ou alunos nao e excluido; periodos vazios saem junto.
    public void removerCurso(Usuario usuarioLogado, Curso curso) {
        exigirGestaoDaEstrutura(usuarioLogado, "remover curso");
        if (curso == null) {
            throw new DadoInvalidoException("Escolha um curso.");
        }
        for (Periodo periodo : curso.getPeriodos()) {
            if (!periodo.getMaterias().isEmpty()) {
                throw new RegraDeNegocioException("O curso tem disciplinas cadastradas e nao pode ser removido.");
            }
        }
        cursoDao.remover(curso);
        banco.removerCurso(curso);
        registrarAuditoria(usuarioLogado, "Remover curso", curso.toString());
    }

    public Periodo criarPeriodo(Usuario usuarioLogado, Curso curso, int numero, String nome) {
        exigirGestaoDaEstrutura(usuarioLogado, "criar periodo");
        exigirCurso(curso);
        validador.positivo(numero, "Numero do periodo");
        Periodo periodo = new Periodo(numero, validador.texto(nome, "Nome do periodo"));
        return gravarPeriodoNovo(usuarioLogado, curso, periodo);
    }

    public Periodo criarPeriodoLetivo(Usuario usuarioLogado, Curso curso, int numero, String nome, int ano,
            int semestre, String dataInicio, String dataFim, boolean ativo) {
        exigirGestaoDaEstrutura(usuarioLogado, "criar periodo");
        exigirCurso(curso);
        Periodo periodo = montarPeriodo(numero, nome, ano, semestre, dataInicio, dataFim, ativo);
        return gravarPeriodoNovo(usuarioLogado, curso, periodo);
    }

    public void atualizarPeriodo(Usuario usuarioLogado, Curso curso, Periodo periodo, int numero, String nome, int ano,
            int semestre, String dataInicio, String dataFim, boolean ativo) {
        exigirGestaoDaEstrutura(usuarioLogado, "alterar periodo");
        exigirPeriodoDoCurso(curso, periodo);
        Periodo dados = montarPeriodo(numero, nome, ano, semestre, dataInicio, dataFim, ativo);
        Periodo mesmoNumero = buscarPeriodo(curso, numero);
        if (mesmoNumero != null && mesmoNumero != periodo) {
            throw new RegraDeNegocioException("Este curso ja tem o periodo " + numero + ".");
        }
        dados.setId(periodo.getId());
        periodoDao.atualizar(curso, dados);
        periodo.copiarDadosDe(dados);
        registrarAuditoria(usuarioLogado, "Alterar periodo", curso.getSigla() + " - " + descreverPeriodo(periodo));
    }

    public void removerPeriodo(Usuario usuarioLogado, Curso curso, Periodo periodo) {
        exigirGestaoDaEstrutura(usuarioLogado, "remover periodo");
        exigirPeriodoDoCurso(curso, periodo);
        if (!periodo.getMaterias().isEmpty()) {
            throw new RegraDeNegocioException("O periodo tem disciplinas cadastradas e nao pode ser removido.");
        }
        periodoDao.remover(periodo);
        curso.removerPeriodo(periodo);
        registrarAuditoria(usuarioLogado, "Remover periodo", curso.getSigla() + " - " + descreverPeriodo(periodo));
    }

    public Materia criarMateria(Usuario usuarioLogado, Periodo periodo, String nome, Professor professor) {
        exigirGestaoDaEstrutura(usuarioLogado, "criar disciplina");
        return gravarMateriaNova(usuarioLogado, periodo, nome, "", 0, professor);
    }

    public Materia criarMateria(Usuario usuarioLogado, Periodo periodo, String nome, String codigo, int cargaHoraria,
            Professor professor) {
        exigirGestaoDaEstrutura(usuarioLogado, "criar disciplina");
        return gravarMateriaNova(usuarioLogado, periodo, nome, validador.texto(codigo, "Codigo"),
                validador.positivo(cargaHoraria, "Carga horaria"), professor);
    }

    public void atualizarMateria(Usuario usuarioLogado, Periodo periodo, Materia materia, String nome, String codigo,
            int cargaHoraria) {
        exigirGestaoDaEstrutura(usuarioLogado, "alterar disciplina");
        if (periodo == null || materia == null || !periodo.getMaterias().contains(materia)) {
            throw new DadoInvalidoException("Escolha uma disciplina do periodo.");
        }
        String nomeValidado = validador.texto(nome, "Nome da disciplina");
        Materia mesmoNome = buscarMateria(periodo, nomeValidado);
        if (mesmoNome != null && mesmoNome != materia) {
            throw new RegraDeNegocioException("Este periodo ja tem uma disciplina com este nome.");
        }
        Materia dados = new Materia(nomeValidado, null);
        dados.setCodigo(validador.texto(codigo, "Codigo"));
        dados.setCargaHoraria(validador.positivo(cargaHoraria, "Carga horaria"));
        dados.setId(materia.getId());
        materiaDao.atualizar(periodo, dados);
        materia.copiarDadosDe(dados);
        registrarAuditoria(usuarioLogado, "Alterar disciplina", materia.getCodigo() + " - " + materia.getNome());
    }

    public void removerMateria(Usuario usuarioLogado, Periodo periodo, Materia materia) {
        exigirGestaoDaEstrutura(usuarioLogado, "remover disciplina");
        if (periodo == null || materia == null || !periodo.getMaterias().contains(materia)) {
            throw new DadoInvalidoException("Escolha uma disciplina.");
        }
        materiaDao.remover(materia);
        periodo.removerMateria(materia);
        registrarAuditoria(usuarioLogado, "Remover disciplina", materia.getNome());
    }

    public void designarProfessorNaMateria(Usuario usuarioLogado, Materia materia, Professor professor) {
        exigirGestaoDaEstrutura(usuarioLogado, "designar professor");
        if (materia == null) {
            throw new DadoInvalidoException("Escolha uma disciplina.");
        }
        if (professor == null) {
            throw new DadoInvalidoException("Escolha um professor.");
        }
        materiaDao.definirProfessor(materia, professor);
        registrarAuditoria(usuarioLogado, "Designar professor", materia.getNome() + ": " + professor.getNome());
    }

    public void removerProfessorDaMateria(Usuario usuarioLogado, Materia materia) {
        exigirGestaoDaEstrutura(usuarioLogado, "retirar professor");
        if (materia == null) {
            throw new DadoInvalidoException("Escolha uma disciplina.");
        }
        materiaDao.definirProfessor(materia, null);
        registrarAuditoria(usuarioLogado, "Retirar professor", materia.getNome());
    }

    private Curso montarCurso(String nome, String sigla, NivelCurso nivel, String area, int cargaHoraria,
            String coordenador) {
        if (nivel == null) {
            throw new DadoInvalidoException("Escolha o nivel do curso.");
        }
        Curso curso = new Curso(
                validador.texto(nome, "Nome"),
                validador.texto(sigla, "Sigla"),
                validador.texto(area, "Area"),
                validador.positivo(cargaHoraria, "Carga horaria"),
                validador.texto(coordenador, "Coordenador")
        );
        curso.setNivel(nivel);
        return curso;
    }

    private Periodo montarPeriodo(int numero, String nome, int ano, int semestre, String dataInicio, String dataFim,
            boolean ativo) {
        validador.positivo(numero, "Numero do periodo");
        Periodo periodo = new Periodo(numero, validador.texto(nome, "Nome do periodo"));
        periodo.setAno(validador.positivo(ano, "Ano"));
        periodo.setSemestre(validador.semestre(semestre));
        periodo.definirDatas(validador.data(dataInicio, "Data de inicio"), validador.data(dataFim, "Data de termino"));
        periodo.setAtivo(ativo);
        return periodo;
    }

    private Periodo gravarPeriodoNovo(Usuario usuarioLogado, Curso curso, Periodo periodo) {
        if (buscarPeriodo(curso, periodo.getNumero()) != null) {
            throw new RegraDeNegocioException("Este curso ja tem o periodo " + periodo.getNumero() + ".");
        }
        periodoDao.inserir(curso, periodo);
        curso.adicionarPeriodo(periodo);
        registrarAuditoria(usuarioLogado, "Cadastrar periodo", curso.getSigla() + " - " + descreverPeriodo(periodo));
        return periodo;
    }

    private Materia gravarMateriaNova(Usuario usuarioLogado, Periodo periodo, String nome, String codigo,
            int cargaHoraria, Professor professor) {
        if (periodo == null) {
            throw new DadoInvalidoException("Escolha um periodo.");
        }
        if (professor == null) {
            throw new DadoInvalidoException("Escolha um professor.");
        }
        String nomeValidado = validador.texto(nome, "Nome da disciplina");
        if (buscarMateria(periodo, nomeValidado) != null) {
            throw new RegraDeNegocioException("Este periodo ja tem uma disciplina com este nome.");
        }
        Materia materia = new Materia(nomeValidado, professor);
        materia.setCodigo(codigo);
        materia.setCargaHoraria(cargaHoraria);
        materiaDao.inserir(periodo, materia);
        periodo.adicionarMateria(materia);
        registrarAuditoria(usuarioLogado, "Cadastrar disciplina", materia.getNome() + " (" + professor.getNome() + ")");
        return materia;
    }

    private String descreverPeriodo(Periodo periodo) {
        String texto = periodo.getNumero() + "o periodo, " + periodo.getNome();
        if (periodo.getAno() > 0) {
            texto = texto + ", " + periodo.getAnoSemestre();
        }
        return texto;
    }

    private void exigirCurso(Curso curso) {
        if (curso == null) {
            throw new DadoInvalidoException("Escolha um curso.");
        }
    }

    private void exigirPeriodoDoCurso(Curso curso, Periodo periodo) {
        if (curso == null || periodo == null || !curso.getPeriodos().contains(periodo)) {
            throw new DadoInvalidoException("Escolha um periodo do curso.");
        }
    }

    private void validarSiglaLivre(String sigla, Curso emEdicao) {
        for (Curso curso : banco.getCursos()) {
            if (curso != emEdicao && curso.getSigla().equalsIgnoreCase(sigla)) {
                throw new RegraDeNegocioException("Ja existe um curso com esta sigla.");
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

    private Materia buscarMateria(Periodo periodo, String nomeMateria) {
        for (Materia materia : periodo.getMaterias()) {
            if (materia.getNome().equalsIgnoreCase(nomeMateria)) {
                return materia;
            }
        }
        return null;
    }
}
