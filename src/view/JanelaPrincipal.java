package view;

import controller.SistemaMindDebug;
import excecao.MindDebugException;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.ItemMenu;
import model.Materia;
import model.Usuario;
import util.PreferenciaTema;
import view.administrador.TelaCursos;
import view.administrador.TelaEnturmacao;
import view.administrador.TelaGestaoDisciplinas;
import view.administrador.TelaPainelAdministrador;
import view.administrador.TelaPeriodos;
import view.administrador.TelaPermissoes;
import view.administrador.TelaUsuarios;
import view.aluno.TelaCandidatura;
import view.aluno.TelaFeedback;
import view.aluno.TelaMinhasAtividades;
import view.aluno.TelaMeusSimulados;
import view.aluno.TelaMinhasAulas;
import view.comum.TelaCadastroAluno;
import view.comum.TelaChat;
import view.comum.TelaChatsPorAula;
import view.comum.TelaEscolherDisciplina;
import view.comum.TelaGruposEConversas;
import view.comum.TelaLogin;
import view.comum.TelaMateriais;
import view.comum.TelaResultadosSimulados;
import view.comum.TelaSemPermissao;
import view.comum.TelaTrocaSenha;
import view.monitor.TelaMeusHorarios;
import view.monitor.TelaMonitoria;
import view.professor.TelaAtividadesDosGrupos;
import view.professor.TelaAulas;
import view.professor.TelaBancoDeQuestoes;
import view.professor.TelaDashboard;
import view.professor.TelaGruposEstudo;
import view.professor.TelaHorariosDosMonitores;
import view.professor.TelaMonitoresDaMateria;
import view.professor.TelaPlanosReforco;
import view.professor.TelaSimulados;

import java.util.ArrayList;

public class JanelaPrincipal {
    private Stage palco;
    private Scene cena;
    private SistemaMindDebug sistema;
    private Usuario usuarioLogado;
    private Materia materiaAberta;
    private ItemMenu itemAberto;
    private BorderPane layout;
    private VBox menu;
    private ScrollPane rolagemDoMenu;
    private PreferenciaTema preferenciaTema = new PreferenciaTema();
    private boolean temaEscuro;
    private Button botaoTema;

    public JanelaPrincipal(Stage palco, SistemaMindDebug sistema) {
        this.palco = palco;
        this.sistema = sistema;
        temaEscuro = preferenciaTema.isTemaEscuro();
        cena = new Scene(new StackPane(), 1200, 760);
        aplicarEstilo(cena);
        aplicarIcone(palco);
        palco.setTitle("MindDebug");
        palco.setMinWidth(980);
        palco.setMinHeight(640);
        palco.setScene(cena);
    }

    // Caminho do CSS dentro das classes compiladas (o IntelliJ copia o minddebug.css junto com o pacote view).
    public static void aplicarEstilo(Scene cena) {
        cena.getStylesheets().add("view/minddebug.css");
    }

    // Icone da janela e da barra de tarefas: simbolo do MindDebug sobre o azul-marinho (guia de identidade visual).
    public static void aplicarIcone(Stage palco) {
        palco.getIcons().add(new Image("view/imagens/icone-app-64.png"));
        palco.getIcons().add(new Image("view/imagens/icone-app-192.png"));
    }

    // Assinatura negativa (texto claro): usada so sobre o azul-marinho, no menu lateral e no fundo das telas de entrada.
    public static ImageView criarLogo(double largura) {
        ImageView logo = new ImageView(new Image("view/imagens/logo-horizontal-negativo.png"));
        logo.setFitWidth(largura);
        logo.setPreserveRatio(true);
        logo.setSmooth(true);
        logo.setAccessibleText("MindDebug");
        return logo;
    }

    public void mostrar() {
        mostrarLogin();
        palco.show();
    }

    public void mostrarLogin() {
        usuarioLogado = null;
        materiaAberta = null;
        itemAberto = null;
        mostrarTelaDeEntrada(new TelaLogin(this));
    }

    public void mostrarCadastroAluno() {
        mostrarTelaDeEntrada(new TelaCadastroAluno(this));
    }

    // RN02J: a troca obrigatoria de senha acontece antes de liberar o menu.
    public void entrar(Usuario usuario) {
        usuarioLogado = usuario;
        if (usuario.isTrocaDeSenhaObrigatoria()) {
            mostrarTelaDeEntrada(new TelaTrocaSenha(this, true));
        } else {
            iniciarSessao();
        }
    }

    public void iniciarSessao() {
        materiaAberta = null;
        layout = new BorderPane();
        rolagemDoMenu = null;
        trocarRaiz(layout);
        abrir(usuarioLogado.getItensDeMenu().get(0));
    }

    public void abrirMateria(Materia materia) {
        materiaAberta = materia;
        abrir(usuarioLogado.getItensDaMateria().get(0));
    }

    public void abrir(ItemMenu item) {
        itemAberto = item;
        atualizarCabecalhoEMenu();
        if (podeAbrir(item)) {
            try {
                layout.setCenter(criarTela(item).montarTela());
            } catch (MindDebugException erro) {
                itemAberto = null;
                atualizarCabecalhoEMenu();
                layout.setCenter(new TelaSemPermissao(this).montarTela());
            }
        } else {
            itemAberto = null;
            atualizarCabecalhoEMenu();
            layout.setCenter(new TelaSemPermissao(this).montarTela());
        }
    }

    public void mostrarTrocaDeSenha() {
        itemAberto = null;
        atualizarCabecalhoEMenu();
        layout.setCenter(new TelaTrocaSenha(this, false).montarTela());
    }

    public void mostrarTelaNoCentro(TelaBase tela) {
        layout.setCenter(tela.montarTela());
    }

    public void sair() {
        mostrarLogin();
    }

    public SistemaMindDebug getSistema() {
        return sistema;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public Materia getMateriaAberta() {
        return materiaAberta;
    }

    private boolean podeAbrir(ItemMenu item) {
        if (usuarioLogado.getItensDeMenu().contains(item)) {
            return true;
        }
        return materiaAberta != null && usuarioLogado.getItensDaMateria().contains(item);
    }

    private TelaBase criarTela(ItemMenu item) {
        switch (item) {
            case ABRIR_DISCIPLINA:
                return new TelaEscolherDisciplina(this);
            case MEUS_HORARIOS:
                return new TelaMeusHorarios(this);
            case MINHAS_AULAS:
                return new TelaMinhasAulas(this);
            case HORARIOS_MONITORES:
                return new TelaHorariosDosMonitores(this);
            case ATIVIDADES_GRUPOS:
                return new TelaAtividadesDosGrupos(this);
            case MINHAS_ATIVIDADES:
                return new TelaMinhasAtividades(this);
            case GRUPOS_CONVERSAS:
                return new TelaGruposEConversas(this);
            case CANDIDATURA:
                return new TelaCandidatura(this);
            case DASHBOARD:
                return new TelaDashboard(this);
            case FEEDBACK:
                return new TelaFeedback(this);
            case AULAS:
                return new TelaAulas(this);
            case MONITORES:
                return new TelaMonitoresDaMateria(this);
            case GRUPOS:
                return new TelaGruposEstudo(this);
            case MONITORIA:
                return new TelaMonitoria(this);
            case MATERIAIS:
                return new TelaMateriais(this);
            case CHAT_GERAL:
                return new TelaChat(this, "Chat geral", materiaAberta.getChatGeral());
            case CHAT_EQUIPE:
                return new TelaChat(this, "Chat da equipe", materiaAberta.getChatEquipe());
            case CHATS_POR_AULA:
                return new TelaChatsPorAula(this);
            case BANCO_DE_QUESTOES:
                return new TelaBancoDeQuestoes(this);
            case SIMULADOS:
                return new TelaSimulados(this);
            case RESULTADOS_SIMULADOS:
                return new TelaResultadosSimulados(this);
            case PLANOS_REFORCO:
                return new TelaPlanosReforco(this);
            case MEUS_SIMULADOS:
                return new TelaMeusSimulados(this);
            default:
                return criarTelaDeAdministracao(item);
        }
    }

    private TelaBase criarTelaDeAdministracao(ItemMenu item) {
        switch (item) {
            case PAINEL_ADMINISTRADOR:
                return new TelaPainelAdministrador(this);
            case CURSOS:
                return new TelaCursos(this);
            case PERIODOS:
                return new TelaPeriodos(this);
            case DISCIPLINAS:
                return new TelaGestaoDisciplinas(this);
            case USUARIOS:
                return new TelaUsuarios(this);
            case PERMISSOES:
                return new TelaPermissoes(this);
            case ENTURMACAO:
                return new TelaEnturmacao(this);
            default:
                return new TelaSemPermissao(this);
        }
    }

    private void mostrarTelaDeEntrada(TelaBase tela) {
        VBox cartao = new VBox();
        cartao.getStyleClass().add("cartao-entrada");
        cartao.setMaxWidth(500);
        cartao.setMaxHeight(Region.USE_PREF_SIZE);
        cartao.getChildren().add(tela.montarTela());

        VBox centro = new VBox(20);
        centro.setAlignment(Pos.CENTER);
        centro.setMaxWidth(500);
        centro.setMaxHeight(Region.USE_PREF_SIZE);
        centro.getChildren().addAll(criarLogo(260), cartao);

        StackPane fundo = new StackPane();
        fundo.getStyleClass().add("fundo-entrada");
        Button tema = criarBotaoTema();
        StackPane.setAlignment(tema, Pos.TOP_LEFT);
        fundo.getChildren().addAll(centro, tema);
        trocarRaiz(fundo);
    }

    public boolean isTemaEscuro() {
        return temaEscuro;
    }

    public ItemMenu getItemAberto() {
        return itemAberto;
    }

    // A troca vale na hora para a tela inteira: so muda a classe da raiz da cena.
    public void alternarTema() {
        temaEscuro = !temaEscuro;
        preferenciaTema.salvar(temaEscuro);
        aplicarTema();
        atualizarBotaoTema();
    }

    private void trocarRaiz(Parent raiz) {
        cena.setRoot(raiz);
        aplicarTema();
    }

    private void aplicarTema() {
        Parent raiz = cena.getRoot();
        raiz.getStyleClass().remove("tema-escuro");
        if (temaEscuro) {
            raiz.getStyleClass().add("tema-escuro");
        }
    }

    private Button criarBotaoTema() {
        botaoTema = new Button();
        botaoTema.getStyleClass().add("botao-tema");
        botaoTema.setOnAction(new AcaoAlternarTema(this));
        atualizarBotaoTema();
        return botaoTema;
    }

    // Sol no tema claro e lua no escuro; o leitor de tela anuncia a acao do clique.
    private void atualizarBotaoTema() {
        if (botaoTema == null) {
            return;
        }
        if (temaEscuro) {
            botaoTema.setText("☾");
            botaoTema.setAccessibleText("Alternar para o tema claro");
        } else {
            botaoTema.setText("☀");
            botaoTema.setAccessibleText("Alternar para o tema escuro");
        }
    }

    private void atualizarCabecalhoEMenu() {
        layout.setTop(montarCabecalho());
        montarMenu();
    }

    private BorderPane montarCabecalho() {
        Label saudacao = new Label("Ola, " + usuarioLogado.getNome());
        saudacao.getStyleClass().add("saudacao");
        VBox esquerda = new VBox(2);
        esquerda.getChildren().add(saudacao);
        if (materiaAberta != null) {
            Label disciplina = new Label("Disciplina aberta: " + materiaAberta.getNome());
            disciplina.getStyleClass().add("disciplina-aberta");
            esquerda.getChildren().add(disciplina);
        }

        Label perfil = new Label(usuarioLogado.getCargo());
        perfil.getStyleClass().add("perfil");
        Button trocarSenha = new Button("Trocar senha");
        trocarSenha.getStyleClass().add("botao-cabecalho");
        trocarSenha.setOnAction(new AcaoTrocarMinhaSenha(this));
        Button sair = new Button("Sair");
        sair.getStyleClass().add("botao-cabecalho");
        sair.setOnAction(new AcaoSair(this));

        HBox direita = new HBox(10);
        direita.setAlignment(Pos.CENTER_RIGHT);
        direita.getChildren().addAll(perfil, trocarSenha, sair);

        HBox temaESaudacao = new HBox(12);
        temaESaudacao.setAlignment(Pos.CENTER_LEFT);
        temaESaudacao.getChildren().addAll(criarBotaoTema(), esquerda);

        BorderPane cabecalho = new BorderPane();
        cabecalho.getStyleClass().add("cabecalho");
        cabecalho.setLeft(temaESaudacao);
        cabecalho.setRight(direita);
        return cabecalho;
    }

    private void montarMenu() {
        double posicao = 0;
        if (rolagemDoMenu != null) {
            posicao = rolagemDoMenu.getVvalue();
        }
        menu = new VBox();
        menu.getStyleClass().add("menu-lateral");
        rolagemDoMenu = new ScrollPane(menu);
        rolagemDoMenu.setFitToWidth(true);
        rolagemDoMenu.setFitToHeight(true);
        rolagemDoMenu.getStyleClass().add("rolagem-menu");
        rolagemDoMenu.setVvalue(posicao);
        layout.setLeft(rolagemDoMenu);
        Label logo = new Label();
        logo.setGraphic(criarLogo(180));
        logo.setAccessibleText("MindDebug");
        logo.getStyleClass().add("logo-menu");
        menu.getChildren().add(logo);

        adicionarSecao("GERAL", usuarioLogado.getItensDeMenu());
        if (materiaAberta != null) {
            adicionarSecao(materiaAberta.getNome().toUpperCase(), usuarioLogado.getItensDaMateria());
        }
    }

    private void adicionarSecao(String titulo, ArrayList<ItemMenu> itens) {
        Label secao = new Label(titulo);
        secao.getStyleClass().add("secao-menu");
        secao.setWrapText(true);
        menu.getChildren().add(secao);
        for (ItemMenu item : itens) {
            Button botao = new Button(item.getNome());
            botao.getStyleClass().add("item-menu");
            if (item == itemAberto) {
                botao.getStyleClass().add("item-menu-ativo");
            }
            botao.setMaxWidth(Double.MAX_VALUE);
            botao.setOnAction(new AcaoAbrirItemMenu(this, item));
            menu.getChildren().add(botao);
        }
    }
}
