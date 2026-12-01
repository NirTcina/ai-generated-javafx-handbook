package com.example.taskflow.ui;

import com.example.taskflow.AppContext;
import com.example.taskflow.application.TaskDraft;
import com.example.taskflow.application.TaskFilter;
import com.example.taskflow.application.TaskStatistics;
import com.example.taskflow.application.ValidationException;
import com.example.taskflow.domain.model.Priority;
import com.example.taskflow.domain.model.Task;
import com.example.taskflow.domain.model.TaskStatus;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 主界面 Controller。
 *
 * <p>职责边界：只做“把界面事件翻译成应用服务调用，再把结果写回控件”。
 * 这里不写文件、不拼 JSON、不计算业务规则；这些都在 Service / Repository 中。</p>
 */
public final class MainController {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final List<String> PRIORITY_CLASSES =
            List.of("priority-low", "priority-medium", "priority-high", "priority-urgent");
    private static final List<String> STATUS_CLASSES =
            List.of("status-todo", "status-progress", "status-done");

    private final AppContext context;
    private final UiLoader uiLoader;

    private final ObservableList<TaskRow> master = FXCollections.observableArrayList();
    private FilteredList<TaskRow> filtered;
    private SortedList<TaskRow> sorted;

    @FXML
    private BorderPane root;
    @FXML
    private TableView<TaskRow> taskTable;
    @FXML
    private TableColumn<TaskRow, Boolean> doneColumn;
    @FXML
    private TableColumn<TaskRow, String> titleColumn;
    @FXML
    private TableColumn<TaskRow, Priority> priorityColumn;
    @FXML
    private TableColumn<TaskRow, LocalDate> dueColumn;
    @FXML
    private TableColumn<TaskRow, TaskStatus> statusColumn;
    @FXML
    private TableColumn<TaskRow, String> tagsColumn;
    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<String> statusFilter;
    @FXML
    private ComboBox<String> priorityFilter;
    @FXML
    private Label statusLabel;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private ProgressBar exportProgress;
    @FXML
    private Label progressLabel;
    @FXML
    private Label detailTitle;
    @FXML
    private Label detailMeta;
    @FXML
    private TextArea detailDescription;
    @FXML
    private Button editButton;
    @FXML
    private Button deleteButton;
    @FXML
    private Button toggleButton;
    @FXML
    private CheckMenuItem darkModeItem;
    @FXML
    private PieChart statusChart;
    @FXML
    private BarChart<String, Number> priorityChart;

    public MainController(AppContext context) {
        this.context = context;
        this.uiLoader = new UiLoader(context);
    }

    @FXML
    public void initialize() {
        setupTable();
        setupFilters();
        setupDetailPane();
        setupCharts();
        darkModeItem.setSelected(context.settings().isDarkTheme());
        refresh();
    }

    // ---------------------------------------------------------------- 表格

    private void setupTable() {
        filtered = new FilteredList<>(master, row -> true);
        sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(taskTable.comparatorProperty());
        taskTable.setItems(sorted);
        taskTable.setPlaceholder(new Label(I18n.get("table.empty")));
        taskTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        doneColumn.setCellValueFactory(cell -> cell.getValue().doneProperty());
        doneColumn.setCellFactory(column -> new TableCell<TaskRow, Boolean>() {
            private final CheckBox checkBox = new CheckBox();

            {
                checkBox.setOnAction(event -> {
                    TaskRow row = getTableRow() == null ? null : getTableRow().getItem();
                    if (row != null) {
                        toggleTask(row.task());
                    }
                });
            }

            @Override
            protected void updateItem(Boolean value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    checkBox.setSelected(Boolean.TRUE.equals(value));
                    setGraphic(checkBox);
                }
            }
        });

        titleColumn.setCellValueFactory(cell -> cell.getValue().titleProperty());

        priorityColumn.setCellValueFactory(cell -> cell.getValue().priorityProperty());
        priorityColumn.setCellFactory(column -> new TableCell<TaskRow, Priority>() {
            @Override
            protected void updateItem(Priority priority, boolean empty) {
                super.updateItem(priority, empty);
                getStyleClass().removeAll(PRIORITY_CLASSES);
                if (empty || priority == null) {
                    setText(null);
                } else {
                    setText(I18n.get("priority." + priority.name()));
                    getStyleClass().add("priority-" + priority.name().toLowerCase(Locale.ROOT));
                }
            }
        });

        dueColumn.setCellValueFactory(cell -> cell.getValue().dueDateProperty());
        dueColumn.setCellFactory(column -> new TableCell<TaskRow, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                getStyleClass().remove("overdue");
                if (empty) {
                    setText(null);
                    return;
                }
                if (date == null) {
                    setText("—");
                    return;
                }
                setText(DATE_FORMAT.format(date));
                TaskRow row = getTableRow() == null ? null : getTableRow().getItem();
                if (row != null && row.task().isOverdue(LocalDate.now())) {
                    getStyleClass().add("overdue");
                }
            }
        });

        statusColumn.setCellValueFactory(cell -> cell.getValue().statusProperty());
        statusColumn.setCellFactory(column -> new TableCell<TaskRow, TaskStatus>() {
            @Override
            protected void updateItem(TaskStatus status, boolean empty) {
                super.updateItem(status, empty);
                getStyleClass().removeAll(STATUS_CLASSES);
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(I18n.get("status." + status.name()));
                    getStyleClass().add(switch (status) {
                        case TODO -> "status-todo";
                        case IN_PROGRESS -> "status-progress";
                        case DONE -> "status-done";
                    });
                }
            }
        });

        tagsColumn.setCellValueFactory(cell -> cell.getValue().tagsProperty());

        taskTable.setRowFactory(table -> {
            TableRow<TaskRow> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleEditTask();
                }
            });
            return row;
        });
        taskTable.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.DELETE) {
                handleDeleteTask();
            }
        });
    }

    // ---------------------------------------------------------------- 筛选

    private void setupFilters() {
        statusFilter.getItems().setAll(
                I18n.get("filter.allStatus"),
                I18n.get("status.TODO"),
                I18n.get("status.IN_PROGRESS"),
                I18n.get("status.DONE"));
        statusFilter.getSelectionModel().selectFirst();

        priorityFilter.getItems().setAll(
                I18n.get("filter.allPriority"),
                I18n.get("priority.LOW"),
                I18n.get("priority.MEDIUM"),
                I18n.get("priority.HIGH"),
                I18n.get("priority.URGENT"));
        priorityFilter.getSelectionModel().selectFirst();

        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilter());
        statusFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter());
        priorityFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter());
    }

    private void applyFilter() {
        TaskFilter filter = new TaskFilter(searchField.getText(), selectedStatus(), selectedPriority());
        filtered.setPredicate(row -> filter.matches(row.task()));
    }

    private TaskStatus selectedStatus() {
        return switch (statusFilter.getSelectionModel().getSelectedIndex()) {
            case 1 -> TaskStatus.TODO;
            case 2 -> TaskStatus.IN_PROGRESS;
            case 3 -> TaskStatus.DONE;
            default -> null;
        };
    }

    private Priority selectedPriority() {
        return switch (priorityFilter.getSelectionModel().getSelectedIndex()) {
            case 1 -> Priority.LOW;
            case 2 -> Priority.MEDIUM;
            case 3 -> Priority.HIGH;
            case 4 -> Priority.URGENT;
            default -> null;
        };
    }

    // ---------------------------------------------------------------- 详情

    private void setupDetailPane() {
        taskTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldRow, newRow) -> showDetails(newRow));
        showDetails(null);
    }

    private void showDetails(TaskRow row) {
        boolean empty = row == null;
        editButton.setDisable(empty);
        deleteButton.setDisable(empty);
        toggleButton.setDisable(empty);
        if (empty) {
            detailTitle.setText(I18n.get("detail.none"));
            detailMeta.setText(I18n.get("detail.hint"));
            detailDescription.setText("");
            toggleButton.setText(I18n.get("button.markDone"));
            return;
        }
        Task task = row.task();
        detailTitle.setText(task.title());
        detailMeta.setText(I18n.get("priority." + task.priority().name())
                + "  ·  " + (task.dueDate() == null ? I18n.get("detail.noDueDate") : DATE_FORMAT.format(task.dueDate()))
                + "  ·  " + I18n.get("status." + task.status().name()));
        detailDescription.setText(task.description().isBlank()
                ? I18n.get("detail.noDescription")
                : task.description());
        toggleButton.setText(task.isDone()
                ? I18n.get("button.markTodo")
                : I18n.get("button.markDone"));
    }

    // ---------------------------------------------------------------- 图表

    private void setupCharts() {
        statusChart.setAnimated(false);
        priorityChart.setAnimated(false);
    }

    private void updateCharts(TaskStatistics statistics) {
        statusChart.setData(FXCollections.observableArrayList(
                new PieChart.Data(I18n.get("status.TODO"), statistics.todo()),
                new PieChart.Data(I18n.get("status.IN_PROGRESS"), statistics.inProgress()),
                new PieChart.Data(I18n.get("status.DONE"), statistics.done())));

        Map<Priority, Long> counts = master.stream()
                .collect(Collectors.groupingBy(row -> row.task().priority(), Collectors.counting()));
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Priority priority : Priority.values()) {
            series.getData().add(new XYChart.Data<>(
                    I18n.get("priority." + priority.name()),
                    counts.getOrDefault(priority, 0L)));
        }
        priorityChart.getData().setAll(series);
    }

    // ---------------------------------------------------------------- 刷新

    private void refresh() {
        String selectedId = selectedTaskId();
        try {
            List<Task> tasks = context.taskService().findAll();
            master.setAll(tasks.stream().map(TaskRow::new).toList());
            applyFilter();
            restoreSelection(selectedId);
            TaskStatistics statistics = context.taskService().statistics(LocalDate.now());
            updateStatusBar(statistics);
            updateCharts(statistics);
        } catch (RuntimeException error) {
            Dialogs.showError(owner(), I18n.get("error.load"), error);
        }
    }

    private String selectedTaskId() {
        TaskRow row = taskTable.getSelectionModel().getSelectedItem();
        return row == null ? null : row.task().id();
    }

    private void restoreSelection(String id) {
        if (id == null) {
            taskTable.getSelectionModel().clearSelection();
            return;
        }
        for (TaskRow row : sorted) {
            if (row.task().id().equals(id)) {
                taskTable.getSelectionModel().select(row);
                taskTable.scrollTo(row);
                return;
            }
        }
        taskTable.getSelectionModel().clearSelection();
    }

    private void updateStatusBar(TaskStatistics statistics) {
        statusLabel.setText(String.format(
                I18n.get("status.summary"),
                statistics.total(), statistics.todo(), statistics.inProgress(),
                statistics.done(), statistics.overdue()));
        progressBar.setProgress(statistics.completionRate());
        progressLabel.setText(Math.round(statistics.completionRate() * 100) + "%");
    }

    // ---------------------------------------------------------------- 事件

    @FXML
    private void handleNewTask() {
        openEditor(null);
    }

    @FXML
    private void handleEditTask() {
        TaskRow row = taskTable.getSelectionModel().getSelectedItem();
        if (row != null) {
            openEditor(row.task());
        }
    }

    private void openEditor(Task task) {
        try {
            Dialog<TaskDraft> dialog = uiLoader.createEditorDialog(owner(), task);
            Optional<TaskDraft> result = dialog.showAndWait();
            result.ifPresent(draft -> saveTask(task, draft));
        } catch (IOException error) {
            Dialogs.showError(owner(), I18n.get("error.openEditor"), error);
        }
    }

    private void saveTask(Task original, TaskDraft draft) {
        try {
            if (original == null) {
                context.taskService().create(draft);
            } else {
                context.taskService().update(original.id(), draft);
            }
            refresh();
        } catch (ValidationException error) {
            Dialogs.showWarning(owner(), I18n.get("error.validation"), error.userMessage());
        } catch (RuntimeException error) {
            Dialogs.showError(owner(), I18n.get("error.save"), error);
        }
    }

    @FXML
    private void handleDeleteTask() {
        TaskRow row = taskTable.getSelectionModel().getSelectedItem();
        if (row == null) {
            return;
        }
        Optional<ButtonType> answer = Dialogs.confirm(
                owner(),
                I18n.get("confirm.delete.title"),
                String.format(I18n.get("confirm.delete.message"), row.task().title()));
        if (answer.isPresent() && answer.get() == ButtonType.OK) {
            try {
                context.taskService().delete(row.task().id());
                refresh();
            } catch (RuntimeException error) {
                Dialogs.showError(owner(), I18n.get("error.delete"), error);
            }
        }
    }

    @FXML
    private void handleToggleDone() {
        TaskRow row = taskTable.getSelectionModel().getSelectedItem();
        if (row != null) {
            toggleTask(row.task());
        }
    }

    private void toggleTask(Task task) {
        try {
            context.taskService().toggleDone(task.id());
            refresh();
        } catch (RuntimeException error) {
            Dialogs.showError(owner(), I18n.get("error.save"), error);
        }
    }

    @FXML
    private void handleRefresh() {
        refresh();
    }

    @FXML
    private void handleExport() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(I18n.get("export.chooserTitle"));
        chooser.setInitialFileName("tasks-" + LocalDate.now() + ".csv");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = chooser.showSaveDialog(owner());
        if (file == null) {
            return;
        }
        Path target = file.toPath();
        javafx.concurrent.Task<Void> exportTask = new javafx.concurrent.Task<>() {
            @Override
            protected Void call() throws Exception {
                updateMessage(I18n.get("export.running"));
                context.exportService().exportCsv(context.taskService().findAll(), target);
                return null;
            }
        };
        exportProgress.setVisible(true);
        exportProgress.setManaged(true);
        exportProgress.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
        exportTask.setOnSucceeded(event -> {
            hideExportProgress();
            Dialogs.showInfo(owner(), I18n.get("export.doneTitle"),
                    String.format(I18n.get("export.doneMessage"), target));
        });
        exportTask.setOnFailed(event -> {
            hideExportProgress();
            Dialogs.showError(owner(), I18n.get("export.failedTitle"), exportTask.getException());
        });
        Thread worker = new Thread(exportTask, "task-export");
        worker.setDaemon(true);
        worker.start();
    }

    private void hideExportProgress() {
        exportProgress.setVisible(false);
        exportProgress.setManaged(false);
        exportProgress.setProgress(0);
    }

    @FXML
    private void handleToggleTheme() {
        boolean dark = darkModeItem.isSelected();
        if (root.getScene() != null) {
            ThemeManager.apply(root.getScene(), dark);
        }
        context.settings().setDarkTheme(dark);
    }

    @FXML
    private void handleAbout() {
        Dialogs.showInfo(owner(), I18n.get("about.title"), I18n.get("about.content"));
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    private Window owner() {
        return root.getScene() == null ? null : root.getScene().getWindow();
    }
}
