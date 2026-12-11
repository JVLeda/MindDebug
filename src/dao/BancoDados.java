package dao;

import model.Curso;
import model.MatrizEnade;
import model.MatrizPermissoes;
import model.Usuario;

import java.util.ArrayList;

public class BancoDados {
    private ArrayList<Usuario> usuarios = new ArrayList<>();
    private ArrayList<Curso> cursos = new ArrayList<>();
    private int proximoId = 1;
    private MatrizPermissoes matriz = new MatrizPermissoes();
    private MatrizEnade matrizEnade = new MatrizEnade();

    public int gerarId() {
        return proximoId++;
    }

    public ArrayList<Usuario> getUsuarios() {
        return usuarios;
    }

    // Operacoes so em memoria. Quem grava no banco e o controller, pelos DAOs, antes de chamar estes metodos.

    public void adicionarUsuario(Usuario usuario) {
        if (usuario.getId() == 0) {
            usuario.setId(gerarId());
        }
        usuarios.add(usuario);
    }

    public Usuario buscarUsuarioPorLogin(String login) {
        for (Usuario usuario : usuarios) {
            if (usuario.getLogin().equalsIgnoreCase(login)) {
                return usuario;
            }
        }
        return null;
    }

    public void removerUsuario(Usuario usuario) {
        usuarios.remove(usuario);
    }

    public void removerCurso(Curso curso) {
        cursos.remove(curso);
    }

    public void adicionarCurso(Curso curso) {
        if (curso.getId() == 0) {
            curso.setId(gerarId());
        }
        cursos.add(curso);
    }

    public ArrayList<Curso> getCursos() {
        return cursos;
    }

    public MatrizPermissoes getMatriz() {
        return matriz;
    }

    public void setMatriz(MatrizPermissoes matriz) {
        this.matriz = matriz;
    }

    public MatrizEnade getMatrizEnade() {
        return matrizEnade;
    }

    public void setMatrizEnade(MatrizEnade matrizEnade) {
        this.matrizEnade = matrizEnade;
    }
}
