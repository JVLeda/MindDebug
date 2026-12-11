package dao;

import model.IndicadorDesempenho;
import model.ItemAvaliacao;
import model.Materia;
import model.Simulado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// So contam participacoes finalizadas; SUM(correta) soma acertos porque correta e BOOLEAN.
public class PainelSimuladoDao extends AcessoBanco {
    private static final String RESPOSTAS_DO_SIMULADO = "FROM respostas_objetivas r "
            + "JOIN participacoes_simulado p ON p.id = r.participacao_id "
            + "JOIN itens_avaliacao i ON i.id = r.item_id "
            + "JOIN alternativas_item a ON a.id = r.alternativa_id ";

    public ArrayList<IndicadorDesempenho> acertosPorObjeto(Simulado simulado) {
        return consultar("SELECT o.componente, o.numero, o.descricao, COUNT(*) AS respostas, SUM(a.correta) AS acertos "
                + RESPOSTAS_DO_SIMULADO + "JOIN objetos_conhecimento o ON o.id = i.objeto_id "
                + "WHERE p.simulado_id = ? AND p.finalizada = TRUE "
                + "GROUP BY o.id, o.componente, o.numero, o.descricao ORDER BY o.id", simulado.getId(), true);
    }

    public ArrayList<IndicadorDesempenho> acertosPorCompetencia(Simulado simulado) {
        return consultar("SELECT c.codigo, c.descricao, COUNT(*) AS respostas, SUM(a.correta) AS acertos "
                + RESPOSTAS_DO_SIMULADO + "JOIN competencias_enade c ON c.id = i.competencia_id "
                + "WHERE p.simulado_id = ? AND p.finalizada = TRUE "
                + "GROUP BY c.id, c.codigo, c.descricao ORDER BY c.id", simulado.getId(), false);
    }

    public ArrayList<IndicadorDesempenho> distribuicaoDasAlternativas(Simulado simulado, ItemAvaliacao item) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement consulta = conexao.prepareStatement(
                    "SELECT a.letra, a.texto, a.correta, COUNT(p.id) AS escolhas FROM alternativas_item a "
                            + "LEFT JOIN respostas_objetivas r ON r.alternativa_id = a.id "
                            + "LEFT JOIN participacoes_simulado p ON p.id = r.participacao_id AND p.simulado_id = ? "
                            + "AND p.finalizada = TRUE "
                            + "WHERE a.item_id = ? GROUP BY a.id, a.letra, a.texto, a.correta ORDER BY a.letra");
            consulta.setInt(1, simulado.getId());
            consulta.setInt(2, item.getId());
            ResultSet resultado = consulta.executeQuery();
            ArrayList<IndicadorDesempenho> linhas = new ArrayList<>();
            while (resultado.next()) {
                int correta = 0;
                if (resultado.getBoolean("correta")) {
                    correta = 1;
                }
                linhas.add(new IndicadorDesempenho(resultado.getString("letra") + ") " + resultado.getString("texto"),
                        resultado.getInt("escolhas"), correta));
            }
            resultado.close();
            consulta.close();
            return linhas;
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao consultar as alternativas: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public ArrayList<IndicadorDesempenho> coberturaDaMatriz(Materia materia) {
        return consultar("SELECT o.componente, o.numero, o.descricao, COUNT(i.id) AS respostas, 0 AS acertos "
                + "FROM materias m JOIN periodos p ON p.id = m.periodo_id JOIN cursos c ON c.id = p.curso_id "
                + "JOIN fontes_normativas f ON f.area IS NULL OR f.area = c.area "
                + "JOIN objetos_conhecimento o ON o.fonte_id = f.id "
                + "LEFT JOIN itens_avaliacao i ON i.objeto_id = o.id AND i.materia_id = m.id AND i.aprovado = TRUE "
                + "WHERE m.id = ? AND ((f.area IS NULL AND o.componente = 'Formacao Geral') OR f.area = c.area) "
                + "GROUP BY o.id, o.componente, o.numero, o.descricao ORDER BY o.id",
                materia.getId(), true);
    }

    private ArrayList<IndicadorDesempenho> consultar(String sql, int id, boolean porObjeto) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement consulta = conexao.prepareStatement(sql);
            consulta.setInt(1, id);
            ResultSet resultado = consulta.executeQuery();
            ArrayList<IndicadorDesempenho> linhas = new ArrayList<>();
            while (resultado.next()) {
                String descricao;
                if (porObjeto) {
                    String sigla = "CE";
                    if ("Formacao Geral".equals(resultado.getString("componente"))) {
                        sigla = "FG";
                    }
                    descricao = sigla + " " + resultado.getInt("numero") + ". " + resultado.getString("descricao");
                } else {
                    descricao = resultado.getString("codigo") + " - " + resultado.getString("descricao");
                }
                linhas.add(new IndicadorDesempenho(descricao, resultado.getInt("respostas"), resultado.getInt("acertos")));
            }
            resultado.close();
            consulta.close();
            return linhas;
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao consultar o painel: ", erro);
        } finally {
            fechar(conexao);
        }
    }
}
