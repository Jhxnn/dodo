package com.dodo;


import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.awt.*;
import java.util.Comparator;

public class App extends Application {

    private final ObservableList<Tarefa> tarefas = FXCollections.observableArrayList();
    private ListView<Tarefa> listView;
    private Label lblStatus;

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #1a1a2e;");

        root.setTop(criarCabecalho());
        root.setLeft(criarPainel());
        root.setCenter(criarLista());
        root.setBottom(criarRodape());

        Scene scene = new Scene(root, 820, 560);
        stage.setTitle("DODO — Gerenciador de Tarefas");
        stage.setScene(scene);
        Image icone = new Image(getClass().getResourceAsStream("/logo.png"));
        stage.getIcons().add(icone);
        stage.show();
    }

    private HBox criarCabecalho() {
        Label titulo = new Label("DODO");
        titulo.setFont(Font.font("Monospaced", FontWeight.BOLD, 28));
        titulo.setTextFill(Color.web("#e94560"));

        Label sub = new Label("gerenciador de tarefas");
        sub.setFont(Font.font("Monospaced", 12));
        sub.setTextFill(Color.web("#888"));

        ImageView logo = new ImageView(new Image(getClass().getResourceAsStream("/logo.png")));
        logo.setFitHeight(40);
        logo.setFitWidth(40);
        logo.setPreserveRatio(true);

        VBox texts = new VBox(2, titulo, sub);
        texts.setAlignment(Pos.CENTER_LEFT);

        HBox box = new HBox(texts);
        box.setPadding(new Insets(18, 24, 14, 24));
        box.setStyle("-fx-background-color: #16213e; -fx-border-color: #0f3460; -fx-border-width: 0 0 2 0;");

        return box;
    }

    private VBox criarPainel() {
        Label lblOrdenar = new Label("ORDENAR POR");
        lblOrdenar.setFont(Font.font("Monospaced", FontWeight.BOLD, 10));
        lblOrdenar.setTextFill(Color.web("#888"));

        ComboBox<String> cbOrdem = new ComboBox<>();
        cbOrdem.getItems().addAll("Criação", "Prioridade");
        cbOrdem.setValue("Criação");
        estilizarCombo(cbOrdem);
        cbOrdem.setOnAction(e -> ordenar(cbOrdem.getValue()));

        Label lblFiltro = new Label("FILTRAR POR STATUS");
        lblFiltro.setFont(Font.font("Monospaced", FontWeight.BOLD, 10));
        lblFiltro.setTextFill(Color.web("#888"));
        lblFiltro.setPadding(new Insets(12, 0, 0, 0));

        ComboBox<String> cbFiltro = new ComboBox<>();
        cbFiltro.getItems().addAll("Todas", "Pendente", "Em Andamento", "Concluída");
        cbFiltro.setValue("Todas");
        estilizarCombo(cbFiltro);
        cbFiltro.setOnAction(e -> filtrar(cbFiltro.getValue()));

        Button btnNova = criarBotao("+ Nova Tarefa", "#e94560");
        btnNova.setMaxWidth(Double.MAX_VALUE);
        btnNova.setOnAction(e -> abrirDialogoCriar());

        Button btnEditar = criarBotao("✎ Editar", "#0f3460");
        btnEditar.setMaxWidth(Double.MAX_VALUE);
        btnEditar.setOnAction(e -> abrirDialogoEditar());

        Button btnExcluir = criarBotao("✕ Excluir", "#333");
        btnExcluir.setMaxWidth(Double.MAX_VALUE);
        btnExcluir.setOnAction(e -> excluirSelecionada());

        Button btnConcluir = criarBotao("✔ Concluir", "#1a5276");
        btnConcluir.setMaxWidth(Double.MAX_VALUE);
        btnConcluir.setOnAction(e -> concluirSelecionada());

        VBox painel = new VBox(6,
                lblOrdenar, cbOrdem,
                lblFiltro, cbFiltro,
                new Separator(),
                btnNova, btnEditar, btnConcluir, btnExcluir
        );
        painel.setPadding(new Insets(16));
        painel.setPrefWidth(170);
        painel.setStyle("-fx-background-color: #16213e;");
        VBox.setVgrow(painel, Priority.ALWAYS);
        return painel;
    }

    private VBox criarLista() {
        listView = new ListView<>(tarefas);
        listView.setStyle("-fx-background-color: #1a1a2e; -fx-border-color: #0f3460; -fx-border-width: 0 0 0 1;");
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Tarefa t, boolean empty) {
                super.updateItem(t, empty);
                if (empty || t == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: #1a1a2e;");
                    return;
                }

                String cor = switch (t.getStatus()) {
                    case CONCLUIDA -> "#2ecc71";
                    case EM_ANDAMENTO -> "#f39c12";
                    default -> "#e94560";
                };

                String statusLabel = switch (t.getStatus()) {
                    case CONCLUIDA -> "CONCLUÍDA";
                    case EM_ANDAMENTO -> "EM ANDAMENTO";
                    default -> "PENDENTE";
                };

                String priorLabel = switch (t.getPrioridade()) {
                    case ALTA -> "▲ ALTA";
                    case MEDIA -> "● MÉDIA";
                    default -> "▼ BAIXA";
                };

                Label titulo = new Label(t.getTitulo());
                titulo.setFont(Font.font("Monospaced", FontWeight.BOLD, 13));
                titulo.setTextFill(Color.WHITE);

                Label desc = new Label(t.getDescricao().isEmpty() ? "sem descrição" : t.getDescricao());
                desc.setFont(Font.font("Monospaced", 11));
                desc.setTextFill(Color.web("#aaa"));

                Label status = new Label(statusLabel);
                status.setFont(Font.font("Monospaced", FontWeight.BOLD, 10));
                status.setTextFill(Color.web(cor));
                status.setStyle("-fx-background-color: " + cor + "22; -fx-padding: 2 6 2 6; -fx-background-radius: 3;");

                Label prior = new Label(priorLabel);
                prior.setFont(Font.font("Monospaced", 10));
                prior.setTextFill(Color.web("#888"));

                HBox tags = new HBox(8, status, prior);
                tags.setAlignment(Pos.CENTER_LEFT);

                VBox cell = new VBox(3, titulo, desc, tags);
                cell.setPadding(new Insets(8, 10, 8, 10));

                setGraphic(cell);
                setStyle("-fx-background-color: " + (isSelected() ? "#0f3460" : "#1a1a2e") + "; -fx-padding: 0;");
            }
        });

        listView.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> listView.refresh());

        VBox box = new VBox(listView);
        VBox.setVgrow(listView, Priority.ALWAYS);
        return box;
    }

    private HBox criarRodape() {
        lblStatus = new Label("Pronto.");
        lblStatus.setFont(Font.font("Monospaced", 11));
        lblStatus.setTextFill(Color.web("#888"));

        HBox box = new HBox(lblStatus);
        box.setPadding(new Insets(8, 16, 8, 16));
        box.setStyle("-fx-background-color: #16213e; -fx-border-color: #0f3460; -fx-border-width: 1 0 0 0;");
        return box;
    }

    private void abrirDialogoCriar() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Nova Tarefa");

        TextField txtTitulo = criarCampo("Título *");
        TextField txtDesc = criarCampo("Descrição");
        ComboBox<Tarefa.Prioridade> cbPrior = new ComboBox<>();
        cbPrior.getItems().addAll(Tarefa.Prioridade.values());
        cbPrior.setValue(Tarefa.Prioridade.MEDIA);
        estilizarCombo(cbPrior);

        Label lblErro = new Label("");
        lblErro.setTextFill(Color.web("#e94560"));
        lblErro.setFont(Font.font("Monospaced", 11));

        Button btnSalvar = criarBotao("Salvar", "#e94560");
        btnSalvar.setOnAction(e -> {
            String titulo = txtTitulo.getText().trim();
            if (titulo.isEmpty()) { lblErro.setText("Título obrigatório."); return; }
            boolean duplicada = tarefas.stream().anyMatch(t ->
                    t.getTitulo().equalsIgnoreCase(titulo) &&
                    t.getDescricao().equalsIgnoreCase(txtDesc.getText().trim()));
            if (duplicada) { lblErro.setText("Tarefa duplicada."); return; }
            tarefas.add(new Tarefa(titulo, txtDesc.getText().trim(), cbPrior.getValue()));
            status("Tarefa criada: " + titulo);
            dialog.close();
        });

        VBox layout = new VBox(10,
                label("TÍTULO"), txtTitulo,
                label("DESCRIÇÃO"), txtDesc,
                label("PRIORIDADE"), cbPrior,
                lblErro, btnSalvar
        );
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #16213e;");

        dialog.setScene(new Scene(layout, 320, 280));
        dialog.show();
    }

    private void abrirDialogoEditar() {
        Tarefa t = listView.getSelectionModel().getSelectedItem();
        if (t == null) { status("Selecione uma tarefa."); return; }

        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Editar Tarefa");

        TextField txtTitulo = criarCampo("Título *");
        txtTitulo.setText(t.getTitulo());
        TextField txtDesc = criarCampo("Descrição");
        txtDesc.setText(t.getDescricao());

        ComboBox<Tarefa.Status> cbStatus = new ComboBox<>();
        cbStatus.getItems().addAll(Tarefa.Status.values());
        cbStatus.setValue(t.getStatus());
        estilizarCombo(cbStatus);

        ComboBox<Tarefa.Prioridade> cbPrior = new ComboBox<>();
        cbPrior.getItems().addAll(Tarefa.Prioridade.values());
        cbPrior.setValue(t.getPrioridade());
        estilizarCombo(cbPrior);

        Label lblErro = new Label("");
        lblErro.setTextFill(Color.web("#e94560"));
        lblErro.setFont(Font.font("Monospaced", 11));

        Button btnSalvar = criarBotao("Salvar", "#e94560");
        btnSalvar.setOnAction(e -> {
            String titulo = txtTitulo.getText().trim();
            if (titulo.isEmpty()) { lblErro.setText("Título obrigatório."); return; }
            t.setTitulo(titulo);
            t.setDescricao(txtDesc.getText().trim());
            t.setStatus(cbStatus.getValue());
            t.setPrioridade(cbPrior.getValue());
            listView.refresh();
            status("Tarefa atualizada: " + titulo);
            dialog.close();
        });

        VBox layout = new VBox(10,
                label("TÍTULO"), txtTitulo,
                label("DESCRIÇÃO"), txtDesc,
                label("STATUS"), cbStatus,
                label("PRIORIDADE"), cbPrior,
                lblErro, btnSalvar
        );
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #16213e;");

        dialog.setScene(new Scene(layout, 320, 320));
        dialog.show();
    }

    private void excluirSelecionada() {
        Tarefa t = listView.getSelectionModel().getSelectedItem();
        if (t == null) { status("Selecione uma tarefa."); return; }
        tarefas.remove(t);
        status("Tarefa excluída: " + t.getTitulo());
    }

    private void concluirSelecionada() {
        Tarefa t = listView.getSelectionModel().getSelectedItem();
        if (t == null) { status("Selecione uma tarefa."); return; }
        t.setStatus(Tarefa.Status.CONCLUIDA);
        listView.refresh();
        status("Tarefa concluída: " + t.getTitulo());
    }

    private void ordenar(String criterio) {
        if ("Prioridade".equals(criterio)) {
            tarefas.sort(Comparator.comparing(Tarefa::getPrioridade).reversed());
        } else {
            tarefas.sort(Comparator.comparingInt(Tarefa::getId));
        }
    }

    private void filtrar(String filtro) {
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Tarefa t, boolean empty) {
                super.updateItem(t, empty);
                if (empty || t == null) {
                    setGraphic(null);
                    setStyle("-fx-background-color: #1a1a2e;");
                    return;
                }
                boolean visivel = switch (filtro) {
                    case "Pendente" -> t.getStatus() == Tarefa.Status.PENDENTE;
                    case "Em Andamento" -> t.getStatus() == Tarefa.Status.EM_ANDAMENTO;
                    case "Concluída" -> t.getStatus() == Tarefa.Status.CONCLUIDA;
                    default -> true;
                };
                setManaged(visivel);
                setVisible(visivel);
                setPrefHeight(visivel ? USE_COMPUTED_SIZE : 0);
                if (!visivel) { setGraphic(null); return; }

                Label titulo = new Label(t.getTitulo());
                titulo.setFont(Font.font("Monospaced", FontWeight.BOLD, 13));
                titulo.setTextFill(Color.WHITE);
                Label desc = new Label(t.getDescricao().isEmpty() ? "sem descrição" : t.getDescricao());
                desc.setFont(Font.font("Monospaced", 11));
                desc.setTextFill(Color.web("#aaa"));
                String cor = switch (t.getStatus()) {
                    case CONCLUIDA -> "#2ecc71";
                    case EM_ANDAMENTO -> "#f39c12";
                    default -> "#e94560";
                };
                String statusLabel = switch (t.getStatus()) {
                    case CONCLUIDA -> "CONCLUÍDA";
                    case EM_ANDAMENTO -> "EM ANDAMENTO";
                    default -> "PENDENTE";
                };
                Label status = new Label(statusLabel);
                status.setFont(Font.font("Monospaced", FontWeight.BOLD, 10));
                status.setTextFill(Color.web(cor));
                status.setStyle("-fx-background-color: " + cor + "22; -fx-padding: 2 6 2 6; -fx-background-radius: 3;");
                VBox cell = new VBox(3, titulo, desc, status);
                cell.setPadding(new Insets(8, 10, 8, 10));
                setGraphic(cell);
                setStyle("-fx-background-color: " + (isSelected() ? "#0f3460" : "#1a1a2e") + ";");
            }
        });
    }

    private Button criarBotao(String texto, String cor) {
        Button btn = new Button(texto);
        btn.setFont(Font.font("Monospaced", FontWeight.BOLD, 11));
        btn.setTextFill(Color.WHITE);
        btn.setStyle("-fx-background-color: " + cor + "; -fx-cursor: hand; -fx-padding: 7 12;");
        btn.setOnMouseEntered(e -> btn.setOpacity(0.85));
        btn.setOnMouseExited(e -> btn.setOpacity(1.0));
        return btn;
    }

    private TextField criarCampo(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setFont(Font.font("Monospaced", 12));
        tf.setStyle("-fx-background-color: #1a1a2e; -fx-text-fill: white; -fx-border-color: #0f3460; -fx-border-width: 1; -fx-prompt-text-fill: #555;");
        return tf;
    }

    private <T> void estilizarCombo(ComboBox<T> cb) {
        cb.setStyle("-fx-background-color: #1a1a2e; -fx-text-fill: white; -fx-border-color: #0f3460; -fx-border-width: 1;");
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
                setStyle("-fx-text-fill: white; -fx-background-color: #1a1a2e; -fx-font-family: Monospaced;");
            }
        });
    }

    private Label label(String texto) {
        Label l = new Label(texto);
        l.setFont(Font.font("Monospaced", FontWeight.BOLD, 10));
        l.setTextFill(Color.web("#888"));
        return l;
    }

    private void status(String msg) {
        lblStatus.setText(msg);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
