-- Banco de dados do MindDebug
-- Mesmo esquema de src/dao/EsquemaBanco.java (o teste ScriptBancoTest confere).
-- Execute uma vez, com o banco ainda vazio. O sistema tambem cria as tabelas sozinho.

CREATE DATABASE minddebug;
USE minddebug;

-- Tabelas, na ordem em que precisam ser criadas

CREATE TABLE versao_esquema (
    versao INT PRIMARY KEY
);

CREATE TABLE perfis (
    id INT PRIMARY KEY,
    nome VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE permissoes (
    id INT PRIMARY KEY,
    modulo VARCHAR(50) NOT NULL,
    acao VARCHAR(30) NOT NULL,
    descricao VARCHAR(200) NOT NULL,
    UNIQUE (modulo, acao)
);

CREATE TABLE perfis_permissoes (
    perfil_id INT NOT NULL,
    permissao_id INT NOT NULL,
    PRIMARY KEY (perfil_id, permissao_id),
    FOREIGN KEY (perfil_id) REFERENCES perfis(id),
    FOREIGN KEY (permissao_id) REFERENCES permissoes(id)
);

CREATE TABLE cursos (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    sigla VARCHAR(20) NOT NULL UNIQUE,
    nivel VARCHAR(20) NOT NULL DEFAULT 'Graduacao',
    area VARCHAR(100) NOT NULL,
    carga_horaria INT NOT NULL,
    coordenador VARCHAR(100) NOT NULL,
    CHECK (nivel = 'Graduacao' OR nivel = 'Pos-graduacao'),
    CHECK (carga_horaria > 0)
);

CREATE TABLE usuarios (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(50) NOT NULL,
    matricula VARCHAR(50) UNIQUE,
    perfil_id INT NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    trocar_senha BOOLEAN NOT NULL DEFAULT FALSE,
    FOREIGN KEY (perfil_id) REFERENCES perfis(id)
);

CREATE TABLE estudantes (
    usuario_id INT PRIMARY KEY,
    curso_id INT,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    FOREIGN KEY (curso_id) REFERENCES cursos(id)
);

CREATE TABLE professores (
    usuario_id INT PRIMARY KEY,
    titulacao VARCHAR(50),
    area_atuacao VARCHAR(100),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE monitores (
    usuario_id INT PRIMARY KEY,
    tipo VARCHAR(30) NOT NULL,
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE periodos (
    id INT PRIMARY KEY AUTO_INCREMENT,
    curso_id INT NOT NULL,
    numero INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    ano INT,
    semestre INT,
    data_inicio DATE,
    data_fim DATE,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (curso_id, numero),
    CHECK (numero > 0),
    CHECK (semestre = 1 OR semestre = 2),
    CHECK (data_fim > data_inicio),
    FOREIGN KEY (curso_id) REFERENCES cursos(id)
);

CREATE TABLE materias (
    id INT PRIMARY KEY AUTO_INCREMENT,
    periodo_id INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    codigo VARCHAR(20) UNIQUE,
    carga_horaria INT,
    professor_id INT,
    UNIQUE (periodo_id, nome),
    CHECK (carga_horaria > 0),
    FOREIGN KEY (periodo_id) REFERENCES periodos(id),
    FOREIGN KEY (professor_id) REFERENCES professores(usuario_id)
);

CREATE TABLE participantes (
    materia_id INT NOT NULL,
    usuario_id INT NOT NULL,
    PRIMARY KEY (materia_id, usuario_id),
    FOREIGN KEY (materia_id) REFERENCES materias(id),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE aulas (
    id INT PRIMARY KEY AUTO_INCREMENT,
    materia_id INT NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    data_aula DATE,
    descricao VARCHAR(500),
    media_esperada DECIMAL(4,2) NOT NULL DEFAULT 7.00,
    CHECK (media_esperada BETWEEN 0 AND 10),
    FOREIGN KEY (materia_id) REFERENCES materias(id)
);

CREATE TABLE horarios_monitor (
    id INT PRIMARY KEY AUTO_INCREMENT,
    monitor_id INT NOT NULL,
    materia_id INT NOT NULL,
    dia VARCHAR(10) NOT NULL,
    hora_inicio VARCHAR(5) NOT NULL,
    hora_fim VARCHAR(5) NOT NULL,
    CHECK (dia = 'Segunda' OR dia = 'Terca' OR dia = 'Quarta' OR dia = 'Quinta' OR dia = 'Sexta' OR dia = 'Sabado'),
    CHECK (hora_fim > hora_inicio),
    FOREIGN KEY (monitor_id) REFERENCES monitores(usuario_id),
    FOREIGN KEY (materia_id) REFERENCES materias(id)
);

CREATE TABLE feedbacks (
    id INT PRIMARY KEY AUTO_INCREMENT,
    aula_id INT NOT NULL,
    estudante_id INT NOT NULL,
    nota INT NOT NULL,
    comentario VARCHAR(200),
    UNIQUE (aula_id, estudante_id),
    CHECK (nota BETWEEN 0 AND 10),
    FOREIGN KEY (aula_id) REFERENCES aulas(id),
    FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id)
);

CREATE TABLE materiais (
    id INT PRIMARY KEY AUTO_INCREMENT,
    materia_id INT NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    referencia VARCHAR(300) NOT NULL,
    autor_id INT NOT NULL,
    aula_id INT,
    FOREIGN KEY (materia_id) REFERENCES materias(id),
    FOREIGN KEY (autor_id) REFERENCES usuarios(id),
    FOREIGN KEY (aula_id) REFERENCES aulas(id)
);

CREATE TABLE grupos_estudo (
    id INT PRIMARY KEY AUTO_INCREMENT,
    materia_id INT NOT NULL,
    nome VARCHAR(100) NOT NULL,
    aula_id INT,
    UNIQUE (materia_id, nome),
    FOREIGN KEY (materia_id) REFERENCES materias(id),
    FOREIGN KEY (aula_id) REFERENCES aulas(id)
);

CREATE TABLE chats (
    id INT PRIMARY KEY AUTO_INCREMENT,
    tipo VARCHAR(10) NOT NULL,
    materia_id INT,
    aula_id INT UNIQUE,
    grupo_id INT UNIQUE,
    UNIQUE (materia_id, tipo),
    CHECK (((tipo = 'GERAL' OR tipo = 'EQUIPE') AND materia_id IS NOT NULL AND aula_id IS NULL AND grupo_id IS NULL) OR (tipo = 'AULA' AND aula_id IS NOT NULL AND materia_id IS NULL AND grupo_id IS NULL) OR (tipo = 'GRUPO' AND grupo_id IS NOT NULL AND materia_id IS NULL AND aula_id IS NULL)),
    FOREIGN KEY (materia_id) REFERENCES materias(id),
    FOREIGN KEY (aula_id) REFERENCES aulas(id),
    FOREIGN KEY (grupo_id) REFERENCES grupos_estudo(id)
);

CREATE TABLE mensagens (
    id INT PRIMARY KEY AUTO_INCREMENT,
    chat_id INT NOT NULL,
    autor_id INT NOT NULL,
    texto VARCHAR(500) NOT NULL,
    data_envio DATE NOT NULL,
    hora_envio VARCHAR(5) NOT NULL,
    FOREIGN KEY (chat_id) REFERENCES chats(id),
    FOREIGN KEY (autor_id) REFERENCES usuarios(id)
);

CREATE TABLE grupos_estudo_alunos (
    grupo_id INT NOT NULL,
    estudante_id INT NOT NULL,
    PRIMARY KEY (grupo_id, estudante_id),
    FOREIGN KEY (grupo_id) REFERENCES grupos_estudo(id),
    FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id)
);

CREATE TABLE grupos_estudo_monitores (
    grupo_id INT NOT NULL,
    monitor_id INT NOT NULL,
    PRIMARY KEY (grupo_id, monitor_id),
    FOREIGN KEY (grupo_id) REFERENCES grupos_estudo(id),
    FOREIGN KEY (monitor_id) REFERENCES monitores(usuario_id)
);

CREATE TABLE pedidos_monitoria (
    id INT PRIMARY KEY AUTO_INCREMENT,
    materia_id INT NOT NULL,
    estudante_id INT NOT NULL,
    aula_id INT,
    monitor_id INT,
    duvida VARCHAR(300) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Solicitado',
    data_monitoria DATE,
    horario VARCHAR(5),
    CHECK (status = 'Solicitado' OR status = 'Aceito' OR status = 'Recusado'),
    FOREIGN KEY (materia_id) REFERENCES materias(id),
    FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id),
    FOREIGN KEY (aula_id) REFERENCES aulas(id),
    FOREIGN KEY (monitor_id) REFERENCES monitores(usuario_id)
);

CREATE TABLE atividades (
    id INT PRIMARY KEY AUTO_INCREMENT,
    grupo_id INT NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    descricao VARCHAR(500),
    prazo DATE NOT NULL,
    FOREIGN KEY (grupo_id) REFERENCES grupos_estudo(id)
);

CREATE TABLE entregas_atividade (
    id INT PRIMARY KEY AUTO_INCREMENT,
    atividade_id INT NOT NULL,
    estudante_id INT NOT NULL,
    resposta VARCHAR(1000) NOT NULL,
    data_entrega DATE NOT NULL,
    avaliada BOOLEAN NOT NULL DEFAULT FALSE,
    nota INT,
    comentario VARCHAR(300),
    UNIQUE (atividade_id, estudante_id),
    CHECK (nota IS NULL OR nota BETWEEN 0 AND 10),
    FOREIGN KEY (atividade_id) REFERENCES atividades(id),
    FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id)
);

CREATE TABLE candidaturas_monitoria (
    id INT PRIMARY KEY AUTO_INCREMENT,
    estudante_id INT NOT NULL,
    materia_id INT NOT NULL,
    motivacao VARCHAR(500) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'Pendente',
    data_candidatura DATE NOT NULL,
    CHECK (status = 'Pendente' OR status = 'Aprovada' OR status = 'Recusada'),
    FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id),
    FOREIGN KEY (materia_id) REFERENCES materias(id)
);

CREATE TABLE log_auditoria (
    id INT PRIMARY KEY AUTO_INCREMENT,
    usuario_id INT NOT NULL,
    data_registro DATE NOT NULL,
    hora_registro VARCHAR(5) NOT NULL,
    acao VARCHAR(100) NOT NULL,
    detalhes VARCHAR(500),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE fontes_normativas (
    id INT PRIMARY KEY AUTO_INCREMENT,
    area VARCHAR(100),
    titulo VARCHAR(150) NOT NULL,
    url VARCHAR(300) NOT NULL,
    situacao VARCHAR(12) NOT NULL,
    observacao VARCHAR(300),
    data_verificacao DATE,
    CHECK (situacao = 'Rascunho' OR situacao = 'Vigente' OR situacao = 'Substituida')
);

CREATE TABLE competencias_enade (
    id INT PRIMARY KEY AUTO_INCREMENT,
    edicao INT NOT NULL,
    componente VARCHAR(25) NOT NULL,
    codigo VARCHAR(10) NOT NULL,
    descricao VARCHAR(300) NOT NULL,
    fonte_id INT NOT NULL,
    UNIQUE (fonte_id, edicao, codigo),
    CHECK (componente = 'Formacao Geral' OR componente = 'Componente Especifico'),
    FOREIGN KEY (fonte_id) REFERENCES fontes_normativas(id)
);

CREATE TABLE objetos_conhecimento (
    id INT PRIMARY KEY AUTO_INCREMENT,
    edicao INT NOT NULL,
    componente VARCHAR(25) NOT NULL,
    numero INT NOT NULL,
    descricao VARCHAR(200) NOT NULL,
    fonte_id INT NOT NULL,
    UNIQUE (fonte_id, edicao, componente, numero),
    CHECK (componente = 'Formacao Geral' OR componente = 'Componente Especifico'),
    FOREIGN KEY (fonte_id) REFERENCES fontes_normativas(id)
);

CREATE TABLE itens_avaliacao (
    id INT PRIMARY KEY AUTO_INCREMENT,
    materia_id INT NOT NULL,
    autor_id INT NOT NULL,
    tipo VARCHAR(10) NOT NULL,
    competencia_id INT NOT NULL,
    objeto_id INT NOT NULL,
    dificuldade VARCHAR(10) NOT NULL,
    texto_base VARCHAR(1500),
    enunciado VARCHAR(1000) NOT NULL,
    fonte VARCHAR(300),
    aprovado BOOLEAN NOT NULL DEFAULT FALSE,
    CHECK (tipo = 'Objetiva' OR tipo = 'Discursiva'),
    CHECK (dificuldade = 'Facil' OR dificuldade = 'Medio' OR dificuldade = 'Dificil'),
    FOREIGN KEY (materia_id) REFERENCES materias(id),
    FOREIGN KEY (autor_id) REFERENCES usuarios(id),
    FOREIGN KEY (competencia_id) REFERENCES competencias_enade(id),
    FOREIGN KEY (objeto_id) REFERENCES objetos_conhecimento(id)
);

CREATE TABLE alternativas_item (
    id INT PRIMARY KEY AUTO_INCREMENT,
    item_id INT NOT NULL,
    letra CHAR(1) NOT NULL,
    texto VARCHAR(300) NOT NULL,
    justificativa VARCHAR(500) NOT NULL,
    correta BOOLEAN NOT NULL,
    UNIQUE (item_id, letra),
    CHECK (letra = 'A' OR letra = 'B' OR letra = 'C' OR letra = 'D' OR letra = 'E'),
    FOREIGN KEY (item_id) REFERENCES itens_avaliacao(id)
);

CREATE TABLE simulados (
    id INT PRIMARY KEY AUTO_INCREMENT,
    materia_id INT NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    finalidade VARCHAR(20) NOT NULL,
    situacao VARCHAR(10) NOT NULL DEFAULT 'Rascunho',
    data_criacao DATE NOT NULL,
    UNIQUE (materia_id, titulo),
    CHECK (finalidade = 'Diagnostico' OR finalidade = 'Revisao tematica' OR finalidade = 'Simulado completo' OR finalidade = 'Reavaliacao' OR finalidade = 'Vale nota'),
    CHECK (situacao = 'Rascunho' OR situacao = 'Publicado' OR situacao = 'Encerrado'),
    FOREIGN KEY (materia_id) REFERENCES materias(id)
);

CREATE TABLE questoes_simulado (
    simulado_id INT NOT NULL,
    item_id INT NOT NULL,
    ordem INT NOT NULL,
    PRIMARY KEY (simulado_id, item_id),
    UNIQUE (simulado_id, ordem),
    FOREIGN KEY (simulado_id) REFERENCES simulados(id),
    FOREIGN KEY (item_id) REFERENCES itens_avaliacao(id)
);

CREATE TABLE participacoes_simulado (
    id INT PRIMARY KEY AUTO_INCREMENT,
    simulado_id INT NOT NULL,
    estudante_id INT NOT NULL,
    data_inicio DATE NOT NULL,
    finalizada BOOLEAN NOT NULL DEFAULT FALSE,
    percepcao_enviada BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (simulado_id, estudante_id),
    FOREIGN KEY (simulado_id) REFERENCES simulados(id),
    FOREIGN KEY (estudante_id) REFERENCES estudantes(usuario_id)
);

CREATE TABLE respostas_objetivas (
    participacao_id INT NOT NULL,
    item_id INT NOT NULL,
    alternativa_id INT NOT NULL,
    PRIMARY KEY (participacao_id, item_id),
    FOREIGN KEY (participacao_id) REFERENCES participacoes_simulado(id),
    FOREIGN KEY (item_id) REFERENCES itens_avaliacao(id),
    FOREIGN KEY (alternativa_id) REFERENCES alternativas_item(id)
);

CREATE TABLE respostas_discursivas (
    id INT PRIMARY KEY AUTO_INCREMENT,
    participacao_id INT NOT NULL,
    item_id INT NOT NULL,
    texto VARCHAR(3000) NOT NULL,
    corrigida BOOLEAN NOT NULL DEFAULT FALSE,
    comentario VARCHAR(500),
    UNIQUE (participacao_id, item_id),
    FOREIGN KEY (participacao_id) REFERENCES participacoes_simulado(id),
    FOREIGN KEY (item_id) REFERENCES itens_avaliacao(id)
);

CREATE TABLE notas_criterio (
    resposta_id INT NOT NULL,
    criterio VARCHAR(20) NOT NULL,
    nota INT NOT NULL,
    PRIMARY KEY (resposta_id, criterio),
    CHECK (nota BETWEEN 0 AND 10),
    CHECK (criterio = 'COMPREENSAO' OR criterio = 'DOMINIO_TECNICO' OR criterio = 'ARGUMENTACAO' OR criterio = 'CLAREZA'),
    FOREIGN KEY (resposta_id) REFERENCES respostas_discursivas(id)
);

CREATE TABLE percepcoes_simulado (
    id INT PRIMARY KEY AUTO_INCREMENT,
    simulado_id INT NOT NULL,
    dificuldade INT NOT NULL,
    tempo_suficiente BOOLEAN NOT NULL,
    preparo INT NOT NULL,
    comentario VARCHAR(500),
    CHECK (dificuldade BETWEEN 1 AND 5),
    CHECK (preparo BETWEEN 1 AND 5),
    FOREIGN KEY (simulado_id) REFERENCES simulados(id)
);

CREATE TABLE aulas_objetos (
    aula_id INT NOT NULL,
    objeto_id INT NOT NULL,
    PRIMARY KEY (aula_id, objeto_id),
    FOREIGN KEY (aula_id) REFERENCES aulas(id),
    FOREIGN KEY (objeto_id) REFERENCES objetos_conhecimento(id)
);

CREATE TABLE planos_reforco (
    id INT PRIMARY KEY AUTO_INCREMENT,
    materia_id INT NOT NULL,
    objeto_id INT NOT NULL,
    aula_id INT,
    grupo_id INT,
    diagnostico_id INT NOT NULL,
    reavaliacao_id INT,
    descricao VARCHAR(500) NOT NULL,
    concluido BOOLEAN NOT NULL DEFAULT FALSE,
    data_abertura DATE NOT NULL,
    data_conclusao DATE,
    CHECK (concluido = FALSE OR (reavaliacao_id IS NOT NULL AND data_conclusao IS NOT NULL)),
    FOREIGN KEY (materia_id) REFERENCES materias(id),
    FOREIGN KEY (objeto_id) REFERENCES objetos_conhecimento(id),
    FOREIGN KEY (aula_id) REFERENCES aulas(id),
    FOREIGN KEY (grupo_id) REFERENCES grupos_estudo(id),
    FOREIGN KEY (diagnostico_id) REFERENCES simulados(id),
    FOREIGN KEY (reavaliacao_id) REFERENCES simulados(id)
);

-- Dados fixos: perfis, permissoes e permissoes padrao de cada perfil

INSERT INTO perfis (id, nome) VALUES (1, 'Administrador');
INSERT INTO perfis (id, nome) VALUES (2, 'Professor');
INSERT INTO perfis (id, nome) VALUES (3, 'Monitor');
INSERT INTO perfis (id, nome) VALUES (4, 'Aluno');
INSERT INTO permissoes (id, modulo, acao, descricao) VALUES (1, 'Estrutura academica', 'Gerenciar', 'Cadastrar cursos, periodos, disciplinas e contas de usuario');
INSERT INTO permissoes (id, modulo, acao, descricao) VALUES (2, 'Monitores', 'Cadastrar', 'Cadastrar monitores');
INSERT INTO permissoes (id, modulo, acao, descricao) VALUES (3, 'Disciplina', 'Gerenciar', 'Criar aulas, grupos de estudo, questoes e simulados da disciplina');
INSERT INTO permissoes (id, modulo, acao, descricao) VALUES (4, 'Monitoria', 'Atender', 'Aceitar ou recusar pedidos de monitoria');
INSERT INTO permissoes (id, modulo, acao, descricao) VALUES (5, 'Conteudo', 'Moderar', 'Remover mensagens e materiais de outros usuarios');
INSERT INTO permissoes (id, modulo, acao, descricao) VALUES (6, 'Feedback', 'Registrar', 'Registrar o entendimento de uma aula');
INSERT INTO permissoes (id, modulo, acao, descricao) VALUES (7, 'Monitoria', 'Solicitar', 'Pedir ajuda a um monitor');
INSERT INTO permissoes (id, modulo, acao, descricao) VALUES (8, 'Simulado', 'Responder', 'Responder os simulados ENADE da disciplina');
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (1, 1);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (1, 2);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (1, 4);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (2, 2);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (2, 3);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (2, 4);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (2, 5);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (3, 4);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (3, 5);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (4, 6);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (4, 7);
INSERT INTO perfis_permissoes (perfil_id, permissao_id) VALUES (4, 8);
INSERT INTO fontes_normativas (id, titulo, url, situacao, observacao, data_verificacao, area) VALUES (1, 'Portaria MEC n. 276/2026 (areas do Enade 2026)', 'https://mecnormas.mec.gov.br/pesquisa/detalhar/9174', 'Vigente', 'Conferida em 18/11/2026: Engenharia de Computacao e a area 31 dos bacharelados.', '2026-11-18', NULL);
INSERT INTO fontes_normativas (id, titulo, url, situacao, observacao, data_verificacao, area) VALUES (2, 'Portaria Inep n. 154/2026 (Formacao Geral)', 'https://www.in.gov.br/en/web/dou/-/portaria-n-154-de-14-de-abril-de-2026-699921720', 'Rascunho', 'Existencia conferida em 18/11/2026 na pagina de legislacao do Inep; o conteudo nao foi conferido no Diario Oficial.', '2026-11-18', NULL);
INSERT INTO fontes_normativas (id, titulo, url, situacao, observacao, data_verificacao, area) VALUES (3, 'Portaria Inep n. 161/2026 (Engenharia de Computacao)', 'https://www.in.gov.br/web/dou/-/portaria-n-161-de-14-de-abril-de-2026-699947779', 'Rascunho', 'Existencia conferida em 18/11/2026 na pagina de legislacao do Inep; o conteudo nao foi conferido no Diario Oficial.', '2026-11-18', 'Engenharia de Computacao');
INSERT INTO competencias_enade (id, edicao, componente, codigo, descricao, fonte_id) VALUES (1, 2026, 'Formacao Geral', 'FG1', 'Interpretar, produzir e compartilhar conteudos de maneira etica e efetiva', 2);
INSERT INTO competencias_enade (id, edicao, componente, codigo, descricao, fonte_id) VALUES (2, 2026, 'Formacao Geral', 'FG2', 'Compreender perspectivas diferentes', 2);
INSERT INTO competencias_enade (id, edicao, componente, codigo, descricao, fonte_id) VALUES (3, 2026, 'Formacao Geral', 'FG3', 'Analisar cenarios complexos', 2);
INSERT INTO competencias_enade (id, edicao, componente, codigo, descricao, fonte_id) VALUES (4, 2026, 'Formacao Geral', 'FG4', 'Identificar desafios e oportunidades', 2);
INSERT INTO competencias_enade (id, edicao, componente, codigo, descricao, fonte_id) VALUES (5, 2026, 'Formacao Geral', 'FG5', 'Tomar decisoes fundamentadas', 2);
INSERT INTO competencias_enade (id, edicao, componente, codigo, descricao, fonte_id) VALUES (6, 2026, 'Formacao Geral', 'FG6', 'Resolver problemas considerando impactos sociais', 2);
INSERT INTO competencias_enade (id, edicao, componente, codigo, descricao, fonte_id) VALUES (7, 2026, 'Componente Especifico', 'CE1', 'Aplicar fundamentos quantitativos, logicos e arquiteturais para analisar e resolver problemas envolvendo hardware e software', 3);
INSERT INTO competencias_enade (id, edicao, componente, codigo, descricao, fonte_id) VALUES (8, 2026, 'Componente Especifico', 'CE2', 'Avaliar, selecionar e gerenciar sistemas e infraestruturas computacionais considerando criterios tecnicos, economicos, sociais, normativos, de seguranca e de viabilidade', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (1, 2026, 'Formacao Geral', 1, 'Etica, democracia, cidadania e direitos humanos', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (2, 2026, 'Formacao Geral', 2, 'Estado, sociedade e trabalho', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (3, 2026, 'Formacao Geral', 3, 'Educacao e desenvolvimento humano e social', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (4, 2026, 'Formacao Geral', 4, 'Mudancas climaticas e questoes socioambientais', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (5, 2026, 'Formacao Geral', 5, 'Equidade racial, etnica, geracional, de classe, genero e sexualidade', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (6, 2026, 'Formacao Geral', 6, 'Cultura, arte e comunicacao', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (7, 2026, 'Formacao Geral', 7, 'Ciencia, tecnologia e inovacao', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (8, 2026, 'Formacao Geral', 8, 'Globalizacao e politica internacional', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (9, 2026, 'Formacao Geral', 9, 'Campo, cidade e qualidade de vida', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (10, 2026, 'Formacao Geral', 10, 'Territorios, sociodiversidade e diversidade cultural', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (11, 2026, 'Formacao Geral', 11, 'Acessibilidade e inclusao social', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (12, 2026, 'Formacao Geral', 12, 'Saude e bem-estar', 2);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (13, 2026, 'Componente Especifico', 1, 'Matematica e estatistica', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (14, 2026, 'Componente Especifico', 2, 'Fisica e ciencia dos materiais', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (15, 2026, 'Componente Especifico', 3, 'Matematica discreta e teoria dos grafos', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (16, 2026, 'Componente Especifico', 4, 'Pesquisa operacional e otimizacao', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (17, 2026, 'Componente Especifico', 5, 'Algoritmos, programacao e estruturas de dados', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (18, 2026, 'Componente Especifico', 6, 'Linguagens formais e automatos', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (19, 2026, 'Componente Especifico', 7, 'Engenharia de software', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (20, 2026, 'Componente Especifico', 8, 'Interacao humano-computador', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (21, 2026, 'Componente Especifico', 9, 'Bancos de dados', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (22, 2026, 'Componente Especifico', 10, 'Circuitos eletricos e eletronicos', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (23, 2026, 'Componente Especifico', 11, 'Sistemas digitais e sistemas embarcados', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (24, 2026, 'Componente Especifico', 12, 'Organizacao e arquitetura de computadores', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (25, 2026, 'Componente Especifico', 13, 'Sistemas operacionais', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (26, 2026, 'Componente Especifico', 14, 'Ciencia de dados', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (27, 2026, 'Componente Especifico', 15, 'Processamento de sinais', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (28, 2026, 'Componente Especifico', 16, 'Inteligencia artificial', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (29, 2026, 'Componente Especifico', 17, 'Automacao e sistemas de controle', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (30, 2026, 'Componente Especifico', 18, 'Redes de comunicacao e redes de computadores', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (31, 2026, 'Componente Especifico', 19, 'Seguranca de sistemas computacionais', 3);
INSERT INTO objetos_conhecimento (id, edicao, componente, numero, descricao, fonte_id) VALUES (32, 2026, 'Componente Especifico', 20, 'Sistemas distribuidos e processamento paralelo', 3);
INSERT INTO versao_esquema (versao) VALUES (4);
