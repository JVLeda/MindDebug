package model;

import excecao.RegraDeNegocioException;

import java.util.Date;

public class PlanoReforco extends Entidade {
    private ObjetoConhecimento objeto;
    private Aula aula;
    private GrupoEstudo grupo;
    private Simulado diagnostico;
    private Simulado reavaliacao;
    private String descricao;
    private boolean concluido;
    private Date dataAbertura;
    private Date dataConclusao;

    public PlanoReforco(ObjetoConhecimento objeto, Aula aula, GrupoEstudo grupo, Simulado diagnostico, String descricao,
            Date dataAbertura) {
        this.objeto = objeto;
        this.aula = aula;
        this.grupo = grupo;
        this.diagnostico = diagnostico;
        this.descricao = descricao;
        this.dataAbertura = dataAbertura;
    }

    public void concluir(Simulado simuladoDeReavaliacao, Date data) {
        if (concluido) {
            throw new RegraDeNegocioException("O plano ja foi concluido.");
        }
        carregarConclusao(simuladoDeReavaliacao, data);
    }

    public void carregarConclusao(Simulado simuladoDeReavaliacao, Date data) {
        reavaliacao = simuladoDeReavaliacao;
        dataConclusao = data;
        concluido = true;
    }

    // O percentual e -1 quando nao ha respostas para calcular.
    public double percentualAntes() {
        return diagnostico.mediaNos(diagnostico.itensDoObjeto(objeto));
    }

    // O percentual e -1 quando nao ha respostas para calcular.
    public double percentualDepois() {
        if (reavaliacao == null) {
            return -1;
        }
        return reavaliacao.mediaNos(reavaliacao.itensDoObjeto(objeto));
    }

    public boolean temGanhoMedido() {
        return percentualAntes() >= 0 && percentualDepois() >= 0;
    }

    // O ganho em pontos percentuais so e valido quando temGanhoMedido() retorna verdadeiro.
    public double calcularGanho() {
        return percentualDepois() - percentualAntes();
    }

    public ObjetoConhecimento getObjeto() {
        return objeto;
    }

    public Aula getAula() {
        return aula;
    }

    public GrupoEstudo getGrupo() {
        return grupo;
    }

    public Simulado getDiagnostico() {
        return diagnostico;
    }

    public Simulado getReavaliacao() {
        return reavaliacao;
    }

    public String getDescricao() {
        return descricao;
    }

    public boolean isConcluido() {
        return concluido;
    }

    public Date getDataAbertura() {
        return dataAbertura;
    }

    public Date getDataConclusao() {
        return dataConclusao;
    }
}
