package dao;

import model.MatrizPermissoes;
import model.Perfil;
import model.Permissao;

import java.util.ArrayList;

public final class EsquemaBanco {
    private static final String[][] TABELAS = {
        {"versao_esquema", "CREATE TABLE versao_esquema (versao INT PRIMARY KEY)"},
        {"perfis", "CREATE TABLE perfis (id INT PRIMARY KEY, nome VARCHAR(30) NOT NULL UNIQUE)"},
        {"permissoes", "CREATE TABLE permissoes (id INT PRIMARY KEY, modulo VARCHAR(50) NOT NULL, acao VARCHAR(30) NOT NULL, descricao VARCHAR(200) NOT NULL, UNIQUE (modulo, acao))"},
        {"perfis_permissoes", "CREATE TABLE perfis_permissoes (perfil_id INT NOT NULL, permissao_id INT NOT NULL, PRIMARY KEY (perfil_id, permissao_id), FOREIGN KEY (perfil_id) REFERENCES perfis(id), FOREIGN KEY (permissao_id) REFERENCES permissoes(id))"},
        {"cursos", "CREATE TABLE cursos (id INT PRIMARY KEY AUTO_INCREMENT, nome VARCHAR(100) NOT NULL, sigla VARCHAR(20) NOT NULL UNIQUE, nivel VARCHAR(20) NOT NULL DEFAULT 'Graduacao', area VARCHAR(100) NOT NULL, carga_horaria INT NOT NULL, coordenador VARCHAR(100) NOT NULL, CHECK (nivel = 'Graduacao' OR nivel = 'Pos-graduacao'), CHECK (carga_horaria > 0))"},
        {"usuarios", "CREATE TABLE usuarios (id INT PRIMARY KEY AUTO_INCREMENT, nome VARCHAR(100) NOT NULL, login VARCHAR(50) NOT NULL UNIQUE, email VARCHAR(100) NOT NULL UNIQUE, senha VARCHAR(50) NOT NULL, matricula VARCHAR(50) UNIQUE, perfil_id INT NOT NULL, ativo BOOLEAN NOT NULL DEFAULT TRUE, trocar_senha BOOLEAN NOT NULL DEFAULT FALSE, FOREIGN KEY (perfil_id) REFERENCES perfis(id))"},
        {"estudantes", "CREATE TABLE estudantes (usuario_id INT PRIMARY KEY, curso_id INT, FOREIGN KEY (usuario_id) REFERENCES usuarios(id), FOREIGN KEY (curso_id) REFERENCES cursos(id))"},
        {"professores", "CREATE TABLE professores (usuario_id INT PRIMARY KEY, titulacao VARCHAR(50), area_atuacao VARCHAR(100), FOREIGN KEY (usuario_id) REFERENCES usuarios(id))"},
        {"monitores", "CREATE TABLE monitores (usuario_id INT PRIMARY KEY, tipo VARCHAR(30) NOT NULL, FOREIGN KEY (usuario_id) REFERENCES usuarios(id))"},
        {"periodos", "CREATE TABLE periodos (id INT PRIMARY KEY AUTO_INCREMENT, curso_id INT NOT NULL, numero INT NOT NULL, nome VARCHAR(100) NOT NULL, ano INT, semestre INT, data_inicio DATE, data_fim DATE, ativo BOOLEAN NOT NULL DEFAULT TRUE, UNIQUE (curso_id, numero), CHECK (numero > 0), CHECK (semestre = 1 OR semestre = 2), CHECK (data_fim > data_inicio), FOREIGN KEY (curso_id) REFERENCES cursos(id))"},
        {"materias", "CREATE TABLE materias (id INT PRIMARY KEY AUTO_INCREMENT, periodo_id INT NOT NULL, nome VARCHAR(100) NOT NULL, codigo VARCHAR(20) UNIQUE, carga_horaria INT, professor_id INT, UNIQUE (periodo_id, nome), CHECK (carga_horaria > 0), FOREIGN KEY (periodo_id) REFERENCES periodos(id), FOREIGN KEY (professor_id) REFERENCES professores(usuario_id))"},
        {"participantes", "CREATE TABLE participantes (materia_id INT NOT NULL, usuario_id INT NOT NULL, PRIMARY KEY (materia_id, usuario_id), FOREIGN KEY (materia_id) REFERENCES materias(id), FOREIGN KEY (usuario_id) REFERENCES usuarios(id))"},
        {"aulas", "CREATE TABLE aulas (id INT PRIMARY KEY AUTO_INCREMENT, materia_id INT NOT NULL, titulo VARCHAR(100) NOT NULL, data_aula DATE, descricao VARCHAR(500), media_esperada DECIMAL(4,2) NOT NULL DEFAULT 7.00, CHECK (media_esperada BETWEEN 0 AND 10), FOREIGN KEY (materia_id) REFERENCES materias(id))"},
        {"horarios_monitor", "CREATE TABLE horarios_monitor (id INT PRIMARY KEY AUTO_INCREMENT, monitor_id INT NOT NULL, materia_id INT NOT NULL, dia VARCHAR(10) NOT NULL, hora_inicio VARCHAR(5) NOT NULL, hora_fim VARCHAR(5) NOT NULL, CHECK (dia = 'Segunda' OR dia = 'Terca' OR dia = 'Quarta' OR dia = 'Quinta' OR dia = 'Sexta' OR dia = 'Sabado'), CHECK (hora_fim > hora_inicio), FOREIGN KEY (monitor_id) REFERENCES monitores(usuario_id), FOREIGN KEY (materia_id) REFERENCES materias(id))"},
        {"feedbacks", "CREATE TABLE feedbacks (id INT PRIMARY KEY AUTO_INCREMENT, aula_id INT NOT NULL, estudante_id INT NOT NULL, nota INT NOT NULL, comentario VARCHAR(200), UNIQUE (aula_id, estudante_id), CHECK (nota BETWEEN 0 AND 10), FOREIGN KEY (aula_id) REFERENCES aulas(id), FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id))"},
        {"materiais", "CREATE TABLE materiais (id INT PRIMARY KEY AUTO_INCREMENT, materia_id INT NOT NULL, titulo VARCHAR(100) NOT NULL, tipo VARCHAR(30) NOT NULL, referencia VARCHAR(300) NOT NULL, autor_id INT NOT NULL, aula_id INT, FOREIGN KEY (materia_id) REFERENCES materias(id), FOREIGN KEY (autor_id) REFERENCES usuarios(id), FOREIGN KEY (aula_id) REFERENCES aulas(id))"},
        {"grupos_estudo", "CREATE TABLE grupos_estudo (id INT PRIMARY KEY AUTO_INCREMENT, materia_id INT NOT NULL, nome VARCHAR(100) NOT NULL, aula_id INT, UNIQUE (materia_id, nome), FOREIGN KEY (materia_id) REFERENCES materias(id), FOREIGN KEY (aula_id) REFERENCES aulas(id))"},
        {"chats", "CREATE TABLE chats (id INT PRIMARY KEY AUTO_INCREMENT, tipo VARCHAR(10) NOT NULL, materia_id INT, aula_id INT UNIQUE, grupo_id INT UNIQUE, UNIQUE (materia_id, tipo), CHECK (((tipo = 'GERAL' OR tipo = 'EQUIPE') AND materia_id IS NOT NULL AND aula_id IS NULL AND grupo_id IS NULL) OR (tipo = 'AULA' AND aula_id IS NOT NULL AND materia_id IS NULL AND grupo_id IS NULL) OR (tipo = 'GRUPO' AND grupo_id IS NOT NULL AND materia_id IS NULL AND aula_id IS NULL)), FOREIGN KEY (materia_id) REFERENCES materias(id), FOREIGN KEY (aula_id) REFERENCES aulas(id), FOREIGN KEY (grupo_id) REFERENCES grupos_estudo(id))"},
        {"mensagens", "CREATE TABLE mensagens (id INT PRIMARY KEY AUTO_INCREMENT, chat_id INT NOT NULL, autor_id INT NOT NULL, texto VARCHAR(500) NOT NULL, data_envio DATE NOT NULL, hora_envio VARCHAR(5) NOT NULL, FOREIGN KEY (chat_id) REFERENCES chats(id), FOREIGN KEY (autor_id) REFERENCES usuarios(id))"},
        {"grupos_estudo_alunos", "CREATE TABLE grupos_estudo_alunos (grupo_id INT NOT NULL, estudante_id INT NOT NULL, PRIMARY KEY (grupo_id, estudante_id), FOREIGN KEY (grupo_id) REFERENCES grupos_estudo(id), FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id))"},
        {"grupos_estudo_monitores", "CREATE TABLE grupos_estudo_monitores (grupo_id INT NOT NULL, monitor_id INT NOT NULL, PRIMARY KEY (grupo_id, monitor_id), FOREIGN KEY (grupo_id) REFERENCES grupos_estudo(id), FOREIGN KEY (monitor_id) REFERENCES monitores(usuario_id))"},
        {"pedidos_monitoria", "CREATE TABLE pedidos_monitoria (id INT PRIMARY KEY AUTO_INCREMENT, materia_id INT NOT NULL, estudante_id INT NOT NULL, aula_id INT, monitor_id INT, duvida VARCHAR(300) NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'Solicitado', data_monitoria DATE, horario VARCHAR(5), CHECK (status = 'Solicitado' OR status = 'Aceito' OR status = 'Recusado'), FOREIGN KEY (materia_id) REFERENCES materias(id), FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id), FOREIGN KEY (aula_id) REFERENCES aulas(id), FOREIGN KEY (monitor_id) REFERENCES monitores(usuario_id))"},
        {"atividades", "CREATE TABLE atividades (id INT PRIMARY KEY AUTO_INCREMENT, grupo_id INT NOT NULL, titulo VARCHAR(100) NOT NULL, descricao VARCHAR(500), prazo DATE NOT NULL, FOREIGN KEY (grupo_id) REFERENCES grupos_estudo(id))"},
        {"entregas_atividade", "CREATE TABLE entregas_atividade (id INT PRIMARY KEY AUTO_INCREMENT, atividade_id INT NOT NULL, estudante_id INT NOT NULL, resposta VARCHAR(1000) NOT NULL, data_entrega DATE NOT NULL, avaliada BOOLEAN NOT NULL DEFAULT FALSE, nota INT, comentario VARCHAR(300), UNIQUE (atividade_id, estudante_id), CHECK (nota IS NULL OR nota BETWEEN 0 AND 10), FOREIGN KEY (atividade_id) REFERENCES atividades(id), FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id))"},
        {"candidaturas_monitoria", "CREATE TABLE candidaturas_monitoria (id INT PRIMARY KEY AUTO_INCREMENT, estudante_id INT NOT NULL, materia_id INT NOT NULL, motivacao VARCHAR(500) NOT NULL, status VARCHAR(20) NOT NULL DEFAULT 'Pendente', data_candidatura DATE NOT NULL, CHECK (status = 'Pendente' OR status = 'Aprovada' OR status = 'Recusada'), FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id), FOREIGN KEY (materia_id) REFERENCES materias(id))"},
        {"log_auditoria", "CREATE TABLE log_auditoria (id INT PRIMARY KEY AUTO_INCREMENT, usuario_id INT NOT NULL, data_registro DATE NOT NULL, hora_registro VARCHAR(5) NOT NULL, acao VARCHAR(100) NOT NULL, detalhes VARCHAR(500), FOREIGN KEY (usuario_id) REFERENCES usuarios(id))"},
        {"fontes_normativas", "CREATE TABLE fontes_normativas (id INT PRIMARY KEY AUTO_INCREMENT, area VARCHAR(100), titulo VARCHAR(150) NOT NULL, url VARCHAR(300) NOT NULL, situacao VARCHAR(12) NOT NULL, observacao VARCHAR(300), data_verificacao DATE, CHECK (situacao = 'Rascunho' OR situacao = 'Vigente' OR situacao = 'Substituida'))"},
        {"competencias_enade", "CREATE TABLE competencias_enade (id INT PRIMARY KEY AUTO_INCREMENT, edicao INT NOT NULL, componente VARCHAR(25) NOT NULL, codigo VARCHAR(10) NOT NULL, descricao VARCHAR(300) NOT NULL, fonte_id INT NOT NULL, UNIQUE (fonte_id, edicao, codigo), CHECK (componente = 'Formacao Geral' OR componente = 'Componente Especifico'), FOREIGN KEY (fonte_id) REFERENCES fontes_normativas(id))"},
        {"objetos_conhecimento", "CREATE TABLE objetos_conhecimento (id INT PRIMARY KEY AUTO_INCREMENT, edicao INT NOT NULL, componente VARCHAR(25) NOT NULL, numero INT NOT NULL, descricao VARCHAR(200) NOT NULL, fonte_id INT NOT NULL, UNIQUE (fonte_id, edicao, componente, numero), CHECK (componente = 'Formacao Geral' OR componente = 'Componente Especifico'), FOREIGN KEY (fonte_id) REFERENCES fontes_normativas(id))"},
        {"itens_avaliacao", "CREATE TABLE itens_avaliacao (id INT PRIMARY KEY AUTO_INCREMENT, materia_id INT NOT NULL, autor_id INT NOT NULL, tipo VARCHAR(10) NOT NULL, competencia_id INT NOT NULL, objeto_id INT NOT NULL, dificuldade VARCHAR(10) NOT NULL, texto_base VARCHAR(1500), enunciado VARCHAR(1000) NOT NULL, fonte VARCHAR(300), aprovado BOOLEAN NOT NULL DEFAULT FALSE, CHECK (tipo = 'Objetiva' OR tipo = 'Discursiva'), CHECK (dificuldade = 'Facil' OR dificuldade = 'Medio' OR dificuldade = 'Dificil'), FOREIGN KEY (materia_id) REFERENCES materias(id), FOREIGN KEY (autor_id) REFERENCES usuarios(id), FOREIGN KEY (competencia_id) REFERENCES competencias_enade(id), FOREIGN KEY (objeto_id) REFERENCES objetos_conhecimento(id))"},
        {"alternativas_item", "CREATE TABLE alternativas_item (id INT PRIMARY KEY AUTO_INCREMENT, item_id INT NOT NULL, letra CHAR(1) NOT NULL, texto VARCHAR(300) NOT NULL, justificativa VARCHAR(500) NOT NULL, correta BOOLEAN NOT NULL, UNIQUE (item_id, letra), CHECK (letra = 'A' OR letra = 'B' OR letra = 'C' OR letra = 'D' OR letra = 'E'), FOREIGN KEY (item_id) REFERENCES itens_avaliacao(id))"},
        {"simulados", "CREATE TABLE simulados (id INT PRIMARY KEY AUTO_INCREMENT, materia_id INT NOT NULL, titulo VARCHAR(100) NOT NULL, finalidade VARCHAR(20) NOT NULL, situacao VARCHAR(10) NOT NULL DEFAULT 'Rascunho', data_criacao DATE NOT NULL, UNIQUE (materia_id, titulo), CHECK (finalidade = 'Diagnostico' OR finalidade = 'Revisao tematica' OR finalidade = 'Simulado completo' OR finalidade = 'Reavaliacao' OR finalidade = 'Vale nota'), CHECK (situacao = 'Rascunho' OR situacao = 'Publicado' OR situacao = 'Encerrado'), FOREIGN KEY (materia_id) REFERENCES materias(id))"},
        {"questoes_simulado", "CREATE TABLE questoes_simulado (simulado_id INT NOT NULL, item_id INT NOT NULL, ordem INT NOT NULL, PRIMARY KEY (simulado_id, item_id), UNIQUE (simulado_id, ordem), FOREIGN KEY (simulado_id) REFERENCES simulados(id), FOREIGN KEY (item_id) REFERENCES itens_avaliacao(id))"},
        {"participacoes_simulado", "CREATE TABLE participacoes_simulado (id INT PRIMARY KEY AUTO_INCREMENT, simulado_id INT NOT NULL, estudante_id INT NOT NULL, data_inicio DATE NOT NULL, finalizada BOOLEAN NOT NULL DEFAULT FALSE, percepcao_enviada BOOLEAN NOT NULL DEFAULT FALSE, UNIQUE (simulado_id, estudante_id), FOREIGN KEY (simulado_id) REFERENCES simulados(id), FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id))"},
        {"respostas_objetivas", "CREATE TABLE respostas_objetivas (participacao_id INT NOT NULL, item_id INT NOT NULL, alternativa_id INT NOT NULL, PRIMARY KEY (participacao_id, item_id), FOREIGN KEY (participacao_id) REFERENCES participacoes_simulado(id), FOREIGN KEY (item_id) REFERENCES itens_avaliacao(id), FOREIGN KEY (alternativa_id) REFERENCES alternativas_item(id))"},
        {"respostas_discursivas", "CREATE TABLE respostas_discursivas (id INT PRIMARY KEY AUTO_INCREMENT, participacao_id INT NOT NULL, item_id INT NOT NULL, texto VARCHAR(3000) NOT NULL, corrigida BOOLEAN NOT NULL DEFAULT FALSE, comentario VARCHAR(500), UNIQUE (participacao_id, item_id), FOREIGN KEY (participacao_id) REFERENCES participacoes_simulado(id), FOREIGN KEY (item_id) REFERENCES itens_avaliacao(id))"},
        {"notas_criterio", "CREATE TABLE notas_criterio (resposta_id INT NOT NULL, criterio VARCHAR(20) NOT NULL, nota INT NOT NULL, PRIMARY KEY (resposta_id, criterio), CHECK (nota BETWEEN 0 AND 10), CHECK (criterio = 'COMPREENSAO' OR criterio = 'DOMINIO_TECNICO' OR criterio = 'ARGUMENTACAO' OR criterio = 'CLAREZA'), FOREIGN KEY (resposta_id) REFERENCES respostas_discursivas(id))"},
        {"percepcoes_simulado", "CREATE TABLE percepcoes_simulado (id INT PRIMARY KEY AUTO_INCREMENT, simulado_id INT NOT NULL, dificuldade INT NOT NULL, tempo_suficiente BOOLEAN NOT NULL, preparo INT NOT NULL, comentario VARCHAR(500), CHECK (dificuldade BETWEEN 1 AND 5), CHECK (preparo BETWEEN 1 AND 5), FOREIGN KEY (simulado_id) REFERENCES simulados(id))"},
        {"aulas_objetos", "CREATE TABLE aulas_objetos (aula_id INT NOT NULL, objeto_id INT NOT NULL, PRIMARY KEY (aula_id, objeto_id), FOREIGN KEY (aula_id) REFERENCES aulas(id), FOREIGN KEY (objeto_id) REFERENCES objetos_conhecimento(id))"},
        {"planos_reforco", "CREATE TABLE planos_reforco (id INT PRIMARY KEY AUTO_INCREMENT, materia_id INT NOT NULL, objeto_id INT NOT NULL, aula_id INT, grupo_id INT, diagnostico_id INT NOT NULL, reavaliacao_id INT, descricao VARCHAR(500) NOT NULL, concluido BOOLEAN NOT NULL DEFAULT FALSE, data_abertura DATE NOT NULL, data_conclusao DATE, CHECK (concluido = FALSE OR (reavaliacao_id IS NOT NULL AND data_conclusao IS NOT NULL)), FOREIGN KEY (materia_id) REFERENCES materias(id), FOREIGN KEY (objeto_id) REFERENCES objetos_conhecimento(id), FOREIGN KEY (aula_id) REFERENCES aulas(id), FOREIGN KEY (grupo_id) REFERENCES grupos_estudo(id), FOREIGN KEY (diagnostico_id) REFERENCES simulados(id), FOREIGN KEY (reavaliacao_id) REFERENCES simulados(id))"},
    };

    public static final int VERSAO = 4;

    public static final int EDICAO_ENADE = 2026;

    private static final String DATA_VERIFICACAO = "2026-11-18";
    private static final String NAO_CONFERIDO = "Existencia conferida em 18/11/2026 na pagina de legislacao do Inep; "
            + "o conteudo nao foi conferido no Diario Oficial.";

    private static final String[][] FONTES = {
        {"1", "Portaria MEC n. 276/2026 (areas do Enade 2026)", "https://mecnormas.mec.gov.br/pesquisa/detalhar/9174",
            "Vigente", "Conferida em 18/11/2026: Engenharia de Computacao e a area 31 dos bacharelados.", null},
        {"2", "Portaria Inep n. 154/2026 (Formacao Geral)",
            "https://www.in.gov.br/en/web/dou/-/portaria-n-154-de-14-de-abril-de-2026-699921720", "Rascunho", NAO_CONFERIDO, null},
        {"3", "Portaria Inep n. 161/2026 (Engenharia de Computacao)",
            "https://www.in.gov.br/web/dou/-/portaria-n-161-de-14-de-abril-de-2026-699947779", "Rascunho", NAO_CONFERIDO, "Engenharia de Computacao"}
    };

    private static final String[][] COMPETENCIAS = {
        {"FG1", "Formacao Geral", "Interpretar, produzir e compartilhar conteudos de maneira etica e efetiva", "2"},
        {"FG2", "Formacao Geral", "Compreender perspectivas diferentes", "2"},
        {"FG3", "Formacao Geral", "Analisar cenarios complexos", "2"},
        {"FG4", "Formacao Geral", "Identificar desafios e oportunidades", "2"},
        {"FG5", "Formacao Geral", "Tomar decisoes fundamentadas", "2"},
        {"FG6", "Formacao Geral", "Resolver problemas considerando impactos sociais", "2"},
        {"CE1", "Componente Especifico", "Aplicar fundamentos quantitativos, logicos e arquiteturais para analisar e "
            + "resolver problemas envolvendo hardware e software", "3"},
        {"CE2", "Componente Especifico", "Avaliar, selecionar e gerenciar sistemas e infraestruturas computacionais "
            + "considerando criterios tecnicos, economicos, sociais, normativos, de seguranca e de viabilidade", "3"}
    };

    private static final String[] TEMAS_FORMACAO_GERAL = {
        "Etica, democracia, cidadania e direitos humanos", "Estado, sociedade e trabalho",
        "Educacao e desenvolvimento humano e social", "Mudancas climaticas e questoes socioambientais",
        "Equidade racial, etnica, geracional, de classe, genero e sexualidade", "Cultura, arte e comunicacao",
        "Ciencia, tecnologia e inovacao", "Globalizacao e politica internacional", "Campo, cidade e qualidade de vida",
        "Territorios, sociodiversidade e diversidade cultural", "Acessibilidade e inclusao social", "Saude e bem-estar"
    };

    private static final String[] OBJETOS_ENGENHARIA = {
        "Matematica e estatistica", "Fisica e ciencia dos materiais", "Matematica discreta e teoria dos grafos",
        "Pesquisa operacional e otimizacao", "Algoritmos, programacao e estruturas de dados",
        "Linguagens formais e automatos", "Engenharia de software", "Interacao humano-computador", "Bancos de dados",
        "Circuitos eletricos e eletronicos", "Sistemas digitais e sistemas embarcados",
        "Organizacao e arquitetura de computadores", "Sistemas operacionais", "Ciencia de dados",
        "Processamento de sinais", "Inteligencia artificial", "Automacao e sistemas de controle",
        "Redes de comunicacao e redes de computadores", "Seguranca de sistemas computacionais",
        "Sistemas distribuidos e processamento paralelo"
    };

    private EsquemaBanco() {
    }

    public static String[] nomesDasTabelas() {
        String[] nomes = new String[TABELAS.length];
        for (int i = 0; i < TABELAS.length; i++) {
            nomes[i] = TABELAS[i][0];
        }
        return nomes;
    }

    public static String[] comandosDeCriacao() {
        String[] comandos = new String[TABELAS.length];
        for (int i = 0; i < TABELAS.length; i++) {
            comandos[i] = TABELAS[i][1];
        }
        return comandos;
    }

    public static String[] comandosDeDadosFixos() {
        ArrayList<String> comandos = new ArrayList<>();

        for (Perfil perfil : Perfil.values()) {
            comandos.add("INSERT INTO perfis (id, nome) VALUES (" + perfil.getCodigo() + ", '" + perfil.getNome() + "')");
        }

        for (Permissao permissao : Permissao.values()) {
            comandos.add("INSERT INTO permissoes (id, modulo, acao, descricao) VALUES (" + permissao.getCodigo() + ", '"
                    + permissao.getModulo() + "', '" + permissao.getAcao() + "', '" + permissao.getDescricao() + "')");
        }

        MatrizPermissoes padrao = new MatrizPermissoes();
        for (Perfil perfil : Perfil.values()) {
            for (Permissao permissao : padrao.listar(perfil)) {
                comandos.add("INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES ("
                        + perfil.getCodigo() + ", " + permissao.getCodigo() + ")");
            }
        }

        adicionarMatrizEnade(comandos);
        comandos.add("INSERT INTO versao_esquema (versao) VALUES (" + VERSAO + ")");

        return comandos.toArray(new String[0]);
    }

    private static void adicionarMatrizEnade(ArrayList<String> comandos) {
        for (String[] fonte : FONTES) {
            String area = "NULL";
            if (fonte[5] != null) {
                area = "'" + fonte[5] + "'";
            }
            comandos.add("INSERT INTO fontes_normativas (id, titulo, url, situacao, observacao, data_verificacao, area) VALUES ("
                    + fonte[0] + ", '" + fonte[1] + "', '" + fonte[2] + "', '" + fonte[3] + "', '" + fonte[4] + "', '"
                    + DATA_VERIFICACAO + "', " + area + ")");
        }
        for (int i = 0; i < COMPETENCIAS.length; i++) {
            String[] competencia = COMPETENCIAS[i];
            comandos.add("INSERT INTO competencias_enade (id, edicao, componente, codigo, descricao, fonte_id) VALUES ("
                    + (i + 1) + ", " + EDICAO_ENADE + ", '" + competencia[1] + "', '" + competencia[0] + "', '"
                    + competencia[2] + "', " + competencia[3] + ")");
        }
        int id = 1;
        for (int i = 0; i < TEMAS_FORMACAO_GERAL.length; i++) {
            comandos.add(inserirObjeto(id, "Formacao Geral", i + 1, TEMAS_FORMACAO_GERAL[i], 2));
            id++;
        }
        for (int i = 0; i < OBJETOS_ENGENHARIA.length; i++) {
            comandos.add(inserirObjeto(id, "Componente Especifico", i + 1, OBJETOS_ENGENHARIA[i], 3));
            id++;
        }
    }

    private static String inserirObjeto(int id, String componente, int numero, String descricao, int fonte) {
        return "INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (" + id + ", "
                + EDICAO_ENADE + ", '" + componente + "', " + numero + ", '" + descricao + "', " + fonte + ")";
    }
}
