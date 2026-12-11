package dao;

import model.Perfil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

public class PerfilDao extends AcessoBanco {

    public ArrayList<Perfil> listar() {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement consulta = conexao.prepareStatement("SELECT id FROM perfis ORDER BY id");
            ResultSet resultado = consulta.executeQuery();
            ArrayList<Perfil> perfis = new ArrayList<>();
            while (resultado.next()) {
                Perfil perfil = Perfil.buscarPorCodigo(resultado.getInt("id"));
                if (perfil != null) {
                    perfis.add(perfil);
                }
            }
            resultado.close();
            consulta.close();
            return perfis;
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao consultar perfis: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public HashMap<Perfil, Integer> contarUsuariosPorPerfil() {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement consulta = conexao.prepareStatement(
                    "SELECT p.id, COUNT(u.id) AS quantidade FROM perfis p "
                            + "LEFT JOIN usuarios u ON u.perfil_id = p.id GROUP BY p.id ORDER BY p.id");
            ResultSet resultado = consulta.executeQuery();
            HashMap<Perfil, Integer> quantidades = new HashMap<>();
            while (resultado.next()) {
                Perfil perfil = Perfil.buscarPorCodigo(resultado.getInt("id"));
                if (perfil != null) {
                    quantidades.put(perfil, resultado.getInt("quantidade"));
                }
            }
            resultado.close();
            consulta.close();
            return quantidades;
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao contar usuarios por perfil: ", erro);
        } finally {
            fechar(conexao);
        }
    }
}
