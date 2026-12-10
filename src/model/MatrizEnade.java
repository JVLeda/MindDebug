package model;

import java.util.ArrayList;

// Trocar a edicao da matriz nao altera simulados de edicoes anteriores.
public class MatrizEnade {
    private ArrayList<FonteNormativa> fontes = new ArrayList<>();
    private ArrayList<CompetenciaEnade> competencias = new ArrayList<>();
    private ArrayList<ObjetoConhecimento> objetos = new ArrayList<>();

    public void adicionarFonte(FonteNormativa fonte) {
        fontes.add(fonte);
    }

    public void adicionarCompetencia(CompetenciaEnade competencia) {
        competencias.add(competencia);
    }

    public void adicionarObjeto(ObjetoConhecimento objeto) {
        objetos.add(objeto);
    }

    public ArrayList<CompetenciaEnade> competenciasDo(ComponenteEnade componente) {
        ArrayList<CompetenciaEnade> doComponente = new ArrayList<>();
        for (CompetenciaEnade competencia : competencias) {
            if (competencia.getComponente() == componente) {
                doComponente.add(competencia);
            }
        }
        return doComponente;
    }

    public ArrayList<ObjetoConhecimento> objetosDo(ComponenteEnade componente) {
        ArrayList<ObjetoConhecimento> doComponente = new ArrayList<>();
        for (ObjetoConhecimento objeto : objetos) {
            if (objeto.getComponente() == componente) {
                doComponente.add(objeto);
            }
        }
        return doComponente;
    }

    public ArrayList<FonteNormativa> getFontes() {
        return fontes;
    }

    public ArrayList<CompetenciaEnade> getCompetencias() {
        return competencias;
    }

    public ArrayList<ObjetoConhecimento> getObjetos() {
        return objetos;
    }
}
