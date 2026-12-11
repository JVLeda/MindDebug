package dao;

import controller.DadosIniciais;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import util.Conexao;
import java.util.Date;
import java.text.SimpleDateFormat;

// ES 7: testes de integracao e valores-limite. BD 8: JOIN e subconsultas.
public class HistoricoDemonstracaoIntegracaoTest {
    public static void main(String[] args) throws SQLException {
        BancoDados banco = new BancoDao().carregar();
        new DadosIniciais().gravarSeVazio(banco);
        Connection conexao = Conexao.getConnection();
        try {
            for (String tabela : EsquemaBanco.nomesDasTabelas()) {
                if (contar(conexao, "SELECT COUNT(*) FROM " + tabela) == 0) {
                    throw new AssertionError("Tabela sem dados: " + tabela);
                }
            }
            if (contar(conexao, "SELECT COUNT(*) FROM usuarios WHERE email LIKE '%@minddebug.edu.br' "
                    + "AND matricula BETWEEN '2022300' AND '2026433'") < 340) {
                throw new AssertionError("Historico ausente: recrie apenas um banco de teste para validar a carga completa.");
            }
            semLinhas(conexao, "SELECT f.id FROM feedbacks f INNER JOIN aulas a ON a.id=f.aula_id "
                    + "WHERE a.data_aula>?", "Feedback em aula futura");
            semLinhas(conexao, "SELECT id FROM entregas_atividade WHERE data_entrega>?", "Entrega futura");
            semLinhas(conexao, "SELECT p.id FROM participacoes_simulado p WHERE p.data_inicio>? "
                    + "AND (EXISTS (SELECT item_id FROM respostas_objetivas WHERE participacao_id=p.id) "
                    + "OR EXISTS (SELECT id FROM respostas_discursivas WHERE participacao_id=p.id))", "Resposta futura");
            semLinhas(conexao, "SELECT f.id FROM feedbacks f INNER JOIN aulas a ON a.id=f.aula_id "
                    + "LEFT JOIN participantes p ON p.materia_id=a.materia_id AND p.usuario_id=f.estudante_id "
                    + "WHERE p.usuario_id IS NULL", "Feedback sem matricula na disciplina");
            semLinhas(conexao, "SELECT p.id FROM planos_reforco p INNER JOIN simulados s ON s.id=p.reavaliacao_id "
                    + "WHERE s.data_criacao<=p.data_abertura OR p.data_conclusao<p.data_abertura "
                    + "OR p.data_conclusao>?", "Cronologia do plano de reforco");
            semLinhas(conexao, "SELECT p.id FROM planos_reforco p INNER JOIN participacoes_simulado r "
                    + "ON r.simulado_id=p.reavaliacao_id WHERE r.data_inicio<=p.data_abertura", "Reavaliacao anterior a abertura");
            semLinhas(conexao, "SELECT e.id FROM entregas_atividade e INNER JOIN atividades a ON a.id=e.atividade_id "
                    + "INNER JOIN grupos_estudo g ON g.id=a.grupo_id INNER JOIN materias m ON m.id=g.materia_id "
                    + "INNER JOIN periodos p ON p.id=m.periodo_id INNER JOIN cursos c ON c.id=p.curso_id "
                    + "INNER JOIN log_auditoria l ON l.acao='Criar atividade' "
                    + "AND l.detalhes=CONCAT(c.sigla,'|',m.nome,'|',g.nome,'|',a.titulo) "
                    + "WHERE e.data_entrega<l.data_registro", "Entrega anterior a criacao registrada no log");
            semLinhas(conexao, "SELECT a.id FROM atividades a INNER JOIN grupos_estudo g ON g.id=a.grupo_id "
                    + "INNER JOIN materias m ON m.id=g.materia_id INNER JOIN periodos p ON p.id=m.periodo_id "
                    + "INNER JOIN cursos c ON c.id=p.curso_id WHERE g.nome LIKE 'Historico %' "
                    + "AND NOT EXISTS (SELECT l.id FROM log_auditoria l WHERE l.acao='Criar atividade' "
                    + "AND l.detalhes=CONCAT(c.sigla,'|',m.nome,'|',g.nome,'|',a.titulo))", "Atividade historica sem data de criacao no log");
            semLinhas(conexao, "SELECT id FROM feedbacks WHERE nota<0 OR nota>10", "Nota de feedback fora de 0 a 10");
            semLinhas(conexao, "SELECT id FROM entregas_atividade WHERE nota<0 OR nota>10", "Nota de entrega fora de 0 a 10");
            semLinhas(conexao, "SELECT resposta_id FROM notas_criterio WHERE nota<0 OR nota>10", "Nota de criterio fora de 0 a 10");
            semLinhas(conexao, "SELECT r.participacao_id FROM respostas_objetivas r "
                    + "INNER JOIN participacoes_simulado p ON p.id=r.participacao_id "
                    + "LEFT JOIN questoes_simulado q ON q.simulado_id=p.simulado_id AND q.item_id=r.item_id "
                    + "INNER JOIN alternativas_item a ON a.id=r.alternativa_id "
                    + "WHERE q.item_id IS NULL OR a.item_id<>r.item_id", "Resposta objetiva fora do simulado/item");
            semLinhas(conexao, "SELECT r.id FROM respostas_discursivas r INNER JOIN participacoes_simulado p "
                    + "ON p.id=r.participacao_id LEFT JOIN questoes_simulado q "
                    + "ON q.simulado_id=p.simulado_id AND q.item_id=r.item_id WHERE q.item_id IS NULL", "Discursiva fora do simulado");
            semLinhas(conexao, "SELECT id FROM mensagens WHERE data_envio>?", "Mensagem futura");
            semLinhas(conexao, "SELECT id FROM log_auditoria WHERE data_registro>?", "Log futuro");
        } finally {
            conexao.close();
        }
        System.out.println("HistoricoDemonstracaoIntegracaoTest: 40 tabelas e coerencia conferidas.");
    }

    private static int contar(Connection conexao, String sql) throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement(sql);
        try {
            ResultSet resultado = consulta.executeQuery();
            try {
                resultado.next();
                return resultado.getInt(1);
            } finally {
                resultado.close();
            }
        } finally {
            consulta.close();
        }
    }

    private static void semLinhas(Connection conexao, String sql, String mensagem) throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement(sql);
        try {
            if (sql.indexOf("?") >= 0) {
                consulta.setString(1, new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
            }
            ResultSet resultado = consulta.executeQuery();
            try {
                if (resultado.next()) {
                    throw new AssertionError(mensagem + ": " + resultado.getInt(1));
                }
            } finally {
                resultado.close();
            }
        } finally {
            consulta.close();
        }
    }
}
