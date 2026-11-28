package br.edu.ufersa.hanoi.ui;

import br.edu.ufersa.hanoi.estrutura.Lista;
import br.edu.ufersa.hanoi.modelo.Ranking;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class TelaRanking extends VBox {

    private final Navegador navegador;
    private final TableView<LinhaRanking> tabela = new TableView<>();
    private final TextField campoBusca = new TextField();
    private final ToggleGroup grupoNiveis = new ToggleGroup();
    private int nivelAtual = Ranking.NIVEL_MINIMO;

    public TelaRanking(Navegador navegador) {
        super(12);
        this.navegador = navegador;
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(15, 20, 15, 20));
        getStyleClass().add("raiz");

        Label titulo = new Label("Ranking");
        titulo.getStyleClass().add("titulo-tela");

        campoBusca.setPromptText("Buscar jogador pelo nome");
        campoBusca.setMaxWidth(320);
        campoBusca.getStyleClass().add("campo-nome");
        campoBusca.textProperty().addListener((obs, antigo, novo) -> atualizarTabela());

        configurarTabela();

        Button voltar = new Button("<< Menu");
        voltar.getStyleClass().add("botao-voltar");
        voltar.setOnAction(e -> navegador.mostrarMenu());

        getChildren().addAll(titulo, criarFiltroNiveis(), campoBusca, tabela, voltar);
        atualizarTabela();
    }

    // ---------- Filtro de nível (pílulas) ----------

    private HBox criarFiltroNiveis() {
        HBox linha = new HBox(10);
        linha.setAlignment(Pos.CENTER);

        for (int nivel = Ranking.NIVEL_MINIMO; nivel <= Ranking.NIVEL_MAXIMO; nivel++) {
            ToggleButton pilula = new ToggleButton(nivel + " argolas");
            pilula.setToggleGroup(grupoNiveis);
            pilula.setUserData(nivel);
            pilula.getStyleClass().add("pilula");
            if (nivel == nivelAtual) {
                pilula.setSelected(true);
            }
            linha.getChildren().add(pilula);
        }

        grupoNiveis.selectedToggleProperty().addListener((obs, antigo, novo) -> {
            if (novo == null) {
                antigo.setSelected(true); // nunca fica sem nível selecionado
                return;
            }
            nivelAtual = (int) novo.getUserData();
            atualizarTabela();
        });
        return linha;
    }

    // ---------- Tabela ----------

    private void configurarTabela() {
        tabela.getStyleClass().add("tabela-ranking");
        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setMaxWidth(700);
        tabela.setPrefHeight(332);
        tabela.setFocusTraversable(false);

        TableColumn<LinhaRanking, Integer> colPosicao = new TableColumn<>("POSIÇÃO");
        colPosicao.setCellValueFactory(new PropertyValueFactory<>("posicao"));
        colPosicao.setCellFactory(coluna -> criarCelulaPosicao());
        colPosicao.setMinWidth(110);
        colPosicao.setMaxWidth(110);

        TableColumn<LinhaRanking, String> colNome = new TableColumn<>("NOME");
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));

        TableColumn<LinhaRanking, Integer> colMovimentos = new TableColumn<>("MOVIMENTOS");
        colMovimentos.setCellValueFactory(new PropertyValueFactory<>("movimentos"));
        colMovimentos.getStyleClass().add("coluna-centro");
        colMovimentos.setMinWidth(130);
        colMovimentos.setMaxWidth(130);

        TableColumn<LinhaRanking, String> colTempo = new TableColumn<>("TEMPO");
        colTempo.setCellValueFactory(new PropertyValueFactory<>("tempo"));
        colTempo.getStyleClass().add("coluna-centro");
        colTempo.setMinWidth(110);
        colTempo.setMaxWidth(110);

        // Ordenar clicando no cabeçalho bagunçaria a posição, então fica desligado
        colPosicao.setSortable(false);
        colNome.setSortable(false);
        colMovimentos.setSortable(false);
        colTempo.setSortable(false);

        tabela.getColumns().add(colPosicao);
        tabela.getColumns().add(colNome);
        tabela.getColumns().add(colMovimentos);
        tabela.getColumns().add(colTempo);
    }

    // Posição em um "selo": círculo colorido para 1º, 2º e 3º; número simples nos demais
    private TableCell<LinhaRanking, Integer> criarCelulaPosicao() {
        return new TableCell<>() {
            @Override
            protected void updateItem(Integer posicao, boolean vazio) {
                super.updateItem(posicao, vazio);
                if (vazio || posicao == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label selo = new Label(String.valueOf(posicao));
                selo.getStyleClass().add("selo-posicao");
                if (posicao <= 3) {
                    selo.getStyleClass().add("podio-" + posicao);
                }
                setGraphic(selo);
                setText(null);
                setAlignment(Pos.CENTER);
            }
        };
    }

    // ---------- Dados ----------

    private void atualizarTabela() {
        String texto = campoBusca.getText();
        boolean buscando = texto != null && !texto.isBlank();

        Label vazio = new Label(buscando
                ? "Nenhum jogador encontrado."
                : "Ninguém resolveu este nível ainda. Seja o primeiro!");
        vazio.getStyleClass().add("mensagem-vazia");
        tabela.setPlaceholder(vazio);

        tabela.setItems(montarLinhas(nivelAtual, texto));
    }

    // Texto vazio = ranking inteiro; com texto = só os encontrados (mantendo a posição original)
    private ObservableList<LinhaRanking> montarLinhas(int nivel, String texto) {
        Ranking ranking = navegador.getRanking();
        ObservableList<LinhaRanking> linhas = FXCollections.observableArrayList();

        Lista<Integer> indices = ranking.buscarPorNome(nivel, texto);
        for (int i = 0; i < indices.tamanho(); i++) {
            int indice = indices.get(i);
            linhas.add(new LinhaRanking(indice + 1, ranking.get(nivel, indice)));
        }
        return linhas;
    }
}