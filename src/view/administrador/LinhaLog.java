package view.administrador;

import model.LogAuditoria;
import view.Formato;

public class LinhaLog {
    private LogAuditoria log;

    public LinhaLog(LogAuditoria log) {
        this.log = log;
    }

    public String getQuando() {
        return Formato.data(log.getData()) + " " + log.getHora();
    }

    public String getUsuario() {
        if (log.getUsuario() == null) {
            return "";
        }
        return log.getUsuario().getNome();
    }

    public String getAcao() {
        return log.getAcao();
    }

    public String getDetalhes() {
        return log.getDetalhes();
    }

    @Override
    public String toString() {
        return getQuando() + " " + getUsuario() + " " + getAcao() + " " + getDetalhes();
    }
}
