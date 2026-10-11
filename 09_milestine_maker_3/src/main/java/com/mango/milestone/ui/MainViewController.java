package com.mango.milestone.ui;

import com.mango.milestone.model.Milestone;
import com.mango.milestone.model.Task;
import com.mango.milestone.service.AiScheduleService;
import com.mango.milestone.service.PdfParserService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class MainViewController {
    private final Stage stage;
    private final PdfParserService pdfService = new PdfParserService();
    private final AiScheduleService aiService = new AiScheduleService();
    private final List<Milestone> milestoneList = new ArrayList<>();

    private TextField apiKeyField;
    private Label fileStatusLabel;
    private File selectedPdfFile;
    private VBox roadmapContainer;
    private ProgressBar progressBar;
    private Label progressPercentLabel;
    private Label dDaySummaryLabel;
    private Button analyzeBtn;

    public MainViewController(Stage stage) { this.stage = stage; }

    public BorderPane createRootView() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;");

        HBox header = new HBox(15);
        header.setPadding(new Insets(16, 24, 16, 24));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-width: 0 0 1 0;");

        Label appTitle = new Label("🚩 모두의 이정표 (Milestone Maker)");
        appTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        Label appSub = new Label("문서(PDF) 기반 AI 일정 및 마일스톤 자동 수립");
        appSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button sampleBtn = new Button("💡 예시 로드맵 불러오기");
        sampleBtn.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-padding: 6 12;");
        sampleBtn.setOnAction(e -> loadSampleData());

        header.getChildren().addAll(appTitle, appSub, spacer, sampleBtn);
        root.setTop(header);

        SplitPane splitPane = new SplitPane();
        splitPane.getItems().addAll(createLeftPanel(), createRightPanel());
        splitPane.setDividerPositions(0.32);
        root.setCenter(splitPane);
        return root;
    }

    private VBox createLeftPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setStyle("-fx-background-color: #ffffff;");

        Label title = new Label("⚙️ AI 설정 및 문서 분석");
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #334155;");

        Label apiLabel = new Label("Google Gemini API Key");
        apiKeyField = new PasswordField();
        apiKeyField.setPromptText("API Key 입력");

        Label pdfLabel = new Label("📄 과업 문서 / 사업계획서 (PDF)");
        Button selectPdfBtn = new Button("PDF 파일 선택...");
        selectPdfBtn.setMaxWidth(Double.MAX_VALUE);
        selectPdfBtn.setOnAction(e -> handleSelectPdf());

        fileStatusLabel = new Label("선택된 파일 없음");
        fileStatusLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");

        analyzeBtn = new Button("🚀 AI 일정 자동 수립 시작");
        analyzeBtn.setMaxWidth(Double.MAX_VALUE);
        analyzeBtn.setStyle("-fx-background-color: #4f46e5; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 12px; -fx-background-radius: 8px;");
        analyzeBtn.setOnAction(e -> handleAnalyze());

        panel.getChildren().addAll(title, new Separator(), apiLabel, apiKeyField, pdfLabel, selectPdfBtn, fileStatusLabel, new Separator(), analyzeBtn);
        return panel;
    }

    private VBox createRightPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));

        HBox statsCard = new HBox(20);
        statsCard.setPadding(new Insets(15));
        statsCard.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12px; -fx-border-color: #e2e8f0;");
        statsCard.setAlignment(Pos.CENTER_LEFT);

        VBox progressBox = new VBox(5);
        progressPercentLabel = new Label("0%");
        progressPercentLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(160);
        progressBox.getChildren().addAll(new Label("전체 진행률"), progressPercentLabel, progressBar);

        VBox dDayBox = new VBox(5);
        dDaySummaryLabel = new Label("-");
        dDaySummaryLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #e11d48;");
        dDayBox.getChildren().addAll(new Label("가장 임박한 D-Day"), dDaySummaryLabel);

        statsCard.getChildren().addAll(progressBox, new Separator(javafx.geometry.Orientation.VERTICAL), dDayBox);

        roadmapContainer = new VBox(12);
        ScrollPane scrollPane = new ScrollPane(roadmapContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        roadmapContainer.getChildren().add(new Label("상단의 '예시 로드맵 불러오기' 또는 좌측에서 PDF를 분석하세요."));
        panel.getChildren().addAll(statsCard, new Label("📌 수립된 이정표 (타임라인)"), scrollPane);
        return panel;
    }

    private void handleSelectPdf() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Documents", "*.pdf"));
        File file = chooser.showOpenDialog(stage);
        if (file != null) {
            this.selectedPdfFile = file;
            fileStatusLabel.setText("선택됨: " + file.getName());
            fileStatusLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
        }
    }

    private void handleAnalyze() {
        if (selectedPdfFile == null) { showAlert("알림", "PDF 파일을 선택해 주세요."); return; }
        String apiKey = apiKeyField.getText().trim();
        if (apiKey.isEmpty()) { showAlert("알림", "Gemini API Key를 입력해 주세요."); return; }

        roadmapContainer.getChildren().clear();
        roadmapContainer.getChildren().add(new Label("AI 분석 중... 잠시만 기다려주세요."));
        analyzeBtn.setDisable(true);

        new Thread(() -> {
            try {
                String text = pdfService.extractText(selectedPdfFile);
                List<Milestone> list = aiService.extractMilestonesFromDocument(text, apiKey);
                Platform.runLater(() -> {
                    milestoneList.clear();
                    milestoneList.addAll(list);
                    renderMilestones();
                    analyzeBtn.setDisable(false);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    analyzeBtn.setDisable(false);
                    showAlert("오류", e.getMessage());
                });
            }
        }).start();
    }

    private void loadSampleData() {
        milestoneList.clear();
        Milestone m1 = new Milestone("m-1", "예비창업패키지 사업계획서 검증", "요구사항 및 RFP 분석", "기획", "2026-10-15", "2026-10-25");
        m1.getTasks().add(new Task("t-1", "시장 분석 및 페르소나 정의", true));
        m1.getTasks().add(new Task("t-2", "정부지원사업비 집행 계획", true));

        Milestone m2 = new Milestone("m-2", "JavaFX 데스크톱 MVP 개발", "PDFBox 및 AI 일정 자동수립 구현", "개발", "2026-10-26", "2026-11-15");
        m2.getTasks().add(new Task("t-3", "PDF 텍스트 추출 모듈", true));
        m2.getTasks().add(new Task("t-4", "외부 AI API 비동기 연동", false));

        milestoneList.add(m1);
        milestoneList.add(m2);
        renderMilestones();
    }

    private void renderMilestones() {
        roadmapContainer.getChildren().clear();
        int idx = 1;
        for (Milestone m : milestoneList) {
            VBox card = new VBox(8);
            card.setPadding(new Insets(14));
            card.setStyle("-fx-background-color: white; -fx-background-radius: 10px; -fx-border-color: #cbd5e1;");

            HBox top = new HBox(10);
            top.setAlignment(Pos.CENTER_LEFT);
            Label badge = new Label("Step " + (idx++));
            badge.setStyle("-fx-background-color: #e0e7ff; -fx-text-fill: #4338ca; -fx-padding: 3 8; -fx-background-radius: 6;");
            Label title = new Label(m.getTitle());
            title.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            Label dDay = new Label(m.getTargetDate() != null ? m.getTargetDate() : "");
            dDay.setStyle("-fx-text-fill: #e11d48; -fx-font-weight: bold;");
            top.getChildren().addAll(badge, title, sp, dDay);

            Label desc = new Label(m.getDescription());
            desc.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

            VBox tasks = new VBox(4);
            for (Task t : m.getTasks()) {
                CheckBox cb = new CheckBox(t.getTitle());
                cb.setSelected(t.isCompleted());
                cb.setOnAction(e -> { t.setCompleted(cb.isSelected()); updateStats(); });
                tasks.getChildren().add(cb);
            }
            card.getChildren().addAll(top, desc, tasks);
            roadmapContainer.getChildren().add(card);
        }
        updateStats();
    }

    private void updateStats() {
        int total = 0, done = 0;
        for (Milestone m : milestoneList) {
            for (Task t : m.getTasks()) {
                total++;
                if (t.isCompleted()) done++;
            }
        }
        double p = total == 0 ? 0 : ((double) done / total);
        progressBar.setProgress(p);
        progressPercentLabel.setText((int)(p * 100) + "%");
        dDaySummaryLabel.setText(milestoneList.isEmpty() ? "-" : "D-Day 집계중");
    }

    private void showAlert(String t, String c) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(t); a.setHeaderText(null); a.setContentText(c); a.showAndWait();
    }
}
