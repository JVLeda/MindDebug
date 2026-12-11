package controller.professor;

import controller.ControllerBase;
import controller.administrador.UsuarioController;
import dao.BancoDados;
import dao.ParticipanteDao;
import excecao.DadoInvalidoException;
import model.Materia;
import model.Monitor;
import model.Usuario;

public class MonitoresDaMateriaController extends ControllerBase {
    private ParticipanteDao participanteDao = new ParticipanteDao();

    public MonitoresDaMateriaController(BancoDados banco) {
        super(banco);
    }

    public Monitor cadastrarEVincularMonitor(Usuario usuarioLogado, Materia materia, String nome,
            String login, String email, String senha, String tipo) {
        exigirProfessorDaMateriaOuAdministrador(usuarioLogado, materia, "adicionar monitor");
        Monitor monitor = new UsuarioController(banco).cadastrarMonitor(usuarioLogado, nome, login, email, senha, tipo);
        adicionarMonitorNaMateria(usuarioLogado, materia, monitor);
        return monitor;
    }

    public void adicionarMonitorNaMateria(Usuario usuarioLogado, Materia materia, Monitor monitor) {
        exigirProfessorDaMateriaOuAdministrador(usuarioLogado, materia, "adicionar monitor");
        if (monitor == null || materia.getMonitores().contains(monitor)) {
            return;
        }
        participanteDao.adicionar(materia, monitor);
        materia.adicionarParticipante(monitor);
        registrarAuditoria(usuarioLogado, "Vincular monitor", monitor.getNome() + " em " + materia.getNome());
    }

    public void removerMonitorDaMateria(Usuario usuarioLogado, Materia materia, Monitor monitor) {
        exigirProfessorDaMateriaOuAdministrador(usuarioLogado, materia, "retirar monitor");
        if (monitor == null) {
            throw new DadoInvalidoException("Escolha um monitor.");
        }
        participanteDao.remover(materia, monitor);
        materia.removerParticipante(monitor);
        registrarAuditoria(usuarioLogado, "Retirar monitor", monitor.getNome() + " de " + materia.getNome());
    }
}
