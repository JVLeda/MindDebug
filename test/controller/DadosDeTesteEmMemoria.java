package controller;

import dao.BancoDados;
import model.Aula;
import model.Chat;
import model.Curso;
import model.Materia;
import model.Material;
import model.Mensagem;
import model.Periodo;
import model.Usuario;

public class DadosDeTesteEmMemoria {
    private static final int DISTANCIA = 900000;

    public static BancoDados montar() {
        BancoDados banco = new BancoDados();
        new DadosIniciais().montar(banco);
        afastarIds(banco);
        return banco;
    }

    private static void afastarIds(BancoDados dados) {
        for (Usuario usuario : dados.getUsuarios()) {
            usuario.setId(usuario.getId() + DISTANCIA);
        }
        for (Curso curso : dados.getCursos()) {
            curso.setId(curso.getId() + DISTANCIA);
            for (Periodo periodo : curso.getPeriodos()) {
                periodo.setId(periodo.getId() + DISTANCIA);
                for (Materia materia : periodo.getMaterias()) {
                    materia.setId(materia.getId() + DISTANCIA);
                    for (Aula aula : materia.getAulas()) {
                        aula.setId(aula.getId() + DISTANCIA);
                    }
                    for (Material material : materia.getMateriais()) {
                        material.setId(material.getId() + DISTANCIA);
                    }
                    afastarIdsDasMensagens(materia.getChatGeral());
                    afastarIdsDasMensagens(materia.getChatEquipe());
                }
            }
        }
    }

    private static void afastarIdsDasMensagens(Chat chat) {
        for (Mensagem mensagem : chat.getMensagens()) {
            mensagem.setId(mensagem.getId() + DISTANCIA);
        }
    }
}
