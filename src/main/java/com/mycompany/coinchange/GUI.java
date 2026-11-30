package com.mycompany.coinchange;

import java.io.File;
import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;

// The whole JavaFX window, in one class. Each tab is a small nested class:
//   SolveTab       (uses SolveTask in the background)
//   BenchmarkTab   (runs Benchmark and charts its CSV)
// GUI does not extend Application, so Java lets us run JavaFX from the classpath (NetBeans' Run button).
public class GUI {

    // Starts JavaFX, which then builds the window on its own thread
    public static void main(String[] args) {
        Platform.startup(() -> showWindow(new Stage()));
    }

    // Builds and shows the window: one tab per feature
    private static void showWindow(Stage stage) {
        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().add(new SolveTab());
        tabs.getTabs().add(new BenchmarkTab());

        Scene scene = new Scene(tabs, 1150, 720);
        scene.getStylesheets().add(GUI.class.getResource("style.css").toExternalForm());

        stage.setTitle("Coin Change Optimizer");
        stage.setScene(scene);
        stage.show();
    }

    // Runs a task on a background thread. Daemon = closing the window also stops it.
    private static void runInBackground(Task<?> task) {
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    // ==================== SOLVE TAB ====================

    // Tab 1: pick a currency and an amount, run all the algorithms, compare the results.
    static class SolveTab extends Tab {

        private static final String DATA_FOLDER = "data";

        private final ComboBox<String> fileBox = new ComboBox<>();
        private final Button browseButton = new Button("Browse...");
        private final TextField amountField = new TextField();
        private final Button solveButton = new Button("Solve");
        private final Label errorLabel = new Label();
        private final Label infoLabel = new Label();
        private final Label messageLabel = new Label();
        private final Label waysLabel = new Label();
        private final TableView<ResultRow> table = new TableView<>();

        // Builds the layout of the tab
        public SolveTab() {
            super("Solve");
            fileBox.setId("fileBox");
            amountField.setId("amountField");
            solveButton.setId("solveButton");
            amountField.setPromptText("smallest unit, e.g. cents");
            errorLabel.getStyleClass().add("error");
            infoLabel.setWrapText(true);
            messageLabel.setWrapText(true);
            fileBox.setPrefWidth(260);
            solveButton.setDefaultButton(true);

            browseButton.setOnAction(e -> browse());
            solveButton.setOnAction(e -> solve());
            fileBox.setOnAction(e -> clearResults());
            amountField.textProperty().addListener((obs, oldText, newText) -> clearResults());

            HBox inputs = new HBox(10, new Label("Currency:"), fileBox, browseButton,
                    new Label("Amount:"), amountField, solveButton);
            inputs.setAlignment(Pos.CENTER_LEFT);

            buildTable();
            VBox.setVgrow(table, Priority.ALWAYS);
            VBox root = new VBox(10, inputs, errorLabel, infoLabel, messageLabel, waysLabel, table);
            root.setPadding(new Insets(15));
            setContent(root);

            clearResults();
            loadFileNames();
        }

        // Fills the dropdown with the .txt files of the data folder
        private void loadFileNames() {
            File[] files = new File(DATA_FOLDER).listFiles();
            if (files == null) {
                showError("No 'data' folder found. Run from the project root, or use Browse...");
                return;
            }
            List<String> paths = new ArrayList<>();
            for (int i = 0; i < files.length; i++) {
                if (files[i].isFile() && files[i].getName().endsWith(".txt")) {
                    paths.add(files[i].getPath());
                }
            }
            Collections.sort(paths);
            fileBox.getItems().setAll(paths);
            if (!paths.isEmpty()) {
                fileBox.setValue(paths.get(0));
            }
        }

        // Lets the user choose any file and adds it to the dropdown
        private void browse() {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Choose a currency file");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text files", "*.txt"));
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("All files", "*.*"));
            File file = chooser.showOpenDialog(browseButton.getScene().getWindow());
            if (file != null) {
                if (!fileBox.getItems().contains(file.getPath())) {
                    fileBox.getItems().add(file.getPath());
                }
                fileBox.setValue(file.getPath());
            }
        }

        // Creates the five columns
        private void buildTable() {
            table.setId("resultTable");
            addColumn("Algorithm", 210);
            addColumn("Coins", 80);
            addColumn("Time (ms)", 100);
            addColumn("Verdict", 150);
            addColumn("Coins used", 480);
            table.setPlaceholder(new Label("Choose a currency and an amount, then press Solve."));
        }

        // Adds one text column; long texts also get a tooltip so they can be read in full
        private void addColumn(String title, double width) {
            TableColumn<ResultRow, String> column = new TableColumn<>(title);
            column.setPrefWidth(width);
            column.setSortable(false);
            column.setCellValueFactory(c -> new ReadOnlyStringWrapper(valueOf(c.getValue(), title)));
            column.setCellFactory(c -> new TableCell<>() {
                @Override
                protected void updateItem(String text, boolean empty) {
                    super.updateItem(text, empty);
                    setText(empty ? null : text);
                    setTooltip(empty || text == null || text.length() < 40 ? null : new Tooltip(text));
                }
            });
            table.getColumns().add(column);
        }

        // Which field of a row belongs in which column
        private static String valueOf(ResultRow row, String title) {
            switch (title) {
                case "Algorithm": return row.algorithm;
                case "Coins":     return row.coins;
                case "Time (ms)": return row.time;
                case "Verdict":   return row.verdict;
                default:          return row.coinsUsed;
            }
        }

        // Checks the inputs, then runs a SolveTask in the background
        private void solve() {
            clearResults();
            if (fileBox.getValue() == null) {
                showError("Please choose a currency file first.");
                return;
            }
            int amount;
            try {
                amount = Integer.parseInt(amountField.getText().trim());
            } catch (NumberFormatException e) {
                amount = -1;                            // not a whole number (or too big): rejected just below
            }
            if (amount < 0 || amount == Integer.MAX_VALUE) {
                showError("Please enter a whole number from 0 to " + (Integer.MAX_VALUE - 1) + ".");
                return;
            }

            SolveTask task = new SolveTask(fileBox.getValue(), amount);
            task.setOnSucceeded(e -> {
                setBusy(false);
                showReport(task.getValue());
            });
            task.setOnFailed(e -> {
                setBusy(false);
                showError(friendlyError(task.getException()));
            });
            setBusy(true);
            infoLabel.setText("Solving...");
            runInBackground(task);
        }

        // Turns an exception from the task into a readable sentence
        private static String friendlyError(Throwable error) {
            if (error instanceof java.io.IOException) {
                return "Could not read that file as text.";
            }
            if (error instanceof IllegalArgumentException) {
                return "Bad file: " + error.getMessage();
            }
            if (error instanceof OutOfMemoryError) {
                return "Not enough memory for this amount. Try a smaller one.";
            }
            return "Something went wrong: " + error;
        }

        // Puts a finished report on the screen
        private void showReport(SolveReport report) {
            infoLabel.setText(report.info);
            messageLabel.setText(report.message);
            messageLabel.getStyleClass().setAll("label", "message", report.style);
            waysLabel.setText(report.ways);
            table.getItems().setAll(report.rows);
        }

        // Disables the inputs while a task is running
        private void setBusy(boolean busy) {
            fileBox.setDisable(busy);
            browseButton.setDisable(busy);
            amountField.setDisable(busy);
            solveButton.setDisable(busy);
        }

        // Shows a red error line
        private void showError(String text) {
            infoLabel.setText("");
            errorLabel.setText(text);
        }

        // Removes the previous results, so they never stay next to different inputs
        private void clearResults() {
            errorLabel.setText("");
            infoLabel.setText("");
            messageLabel.setText("");
            messageLabel.getStyleClass().setAll("label");
            waysLabel.setText("");
            table.getItems().clear();
        }
    }

    // Solves one amount with every algorithm, in the background. Same steps as the CLI.
    static class SolveTask extends Task<SolveReport> {

        private static final int MAX_TABLE = 2_000_000;   // same limits as the CLI
        private static final int MAX_WAYS = 100_000;

        private final String path;
        private final int amount;

        public SolveTask(String path, int amount) {
            this.path = path;
            this.amount = amount;
        }

        // Runs on the background thread: GCD step, solvers, verdicts, number of ways
        @Override
        protected SolveReport call() throws IOException {
            SolveReport report = new SolveReport();
            int[] coins = CurrencyLoader.load(path);
            report.info = "Coins: " + Arrays.toString(coins);

            // 1. GCD step: shrink the problem without changing the answer
            int g = CurrencyLoader.gcdOf(coins);
            if (amount % g != 0) {
                report.message = "Impossible: every coin is a multiple of " + g + ", but " + amount + " is not.";
                return report;
            }
            int[] reduced = new int[coins.length];
            for (int i = 0; i < coins.length; i++) {
                reduced[i] = coins[i] / g;
            }
            int reducedAmount = amount / g;
            if (g > 1) {
                report.info += "\nAll coins are multiples of " + g + ", so we solve for "
                        + reducedAmount + " instead of " + amount + ".";
            }
            if (reducedAmount > MAX_TABLE) {
                report.message = "Amount too large: the DP table would need too much memory. Try a smaller amount.";
                return report;
            }

            // 2. Run and time every solver. BFS is last: its answer is the reference.
            BFSVerifier bfs = new BFSVerifier();
            CoinChangeSolver[] solvers = {new GreedySolver(), new DPSolver(), new BranchAndBoundSolver(), bfs};
            Result[] results = new Result[solvers.length];
            double[] times = new double[solvers.length];
            for (int s = 0; s < solvers.length; s++) {
                long start = System.nanoTime();
                results[s] = solvers[s].solve(reduced, reducedAmount);
                times[s] = (System.nanoTime() - start) / 1_000_000.0;
            }
            Result greedy = results[0];
            Result optimum = results[solvers.length - 1];
            report.info += "\nBFS explored " + bfs.getNumOfStates() + " states.";

            // 3. One table row per solver, graded against BFS
            for (int s = 0; s < solvers.length; s++) {
                Result r = results[s];
                String count = r.possible ? String.valueOf(r.coinCount) : "-";
                String used = r.possible ? describe(r.coinsUsed, g) : "impossible";
                String time = String.format(Locale.ROOT, "%.3f", times[s]);
                String verdict = BFSVerifier.verify(r, reduced, reducedAmount, optimum).toString();
                report.rows.add(new ResultRow(solvers[s].name(), count, time, verdict, used));
            }

            // 4. Was greedy optimal?  5. How many ways are there?
            setGreedyMessage(report, greedy, optimum,
                    BFSVerifier.verify(greedy, reduced, reducedAmount, optimum));
            report.ways = countWays(reduced, reducedAmount);
            return report;
        }

        // Chooses the highlighted message and its colour
        private static void setGreedyMessage(SolveReport report, Result greedy, Result optimum,
                                             BFSVerifier.Verdict verdict) {
            if (!optimum.possible) {
                report.message = "No combination of these coins makes this amount.";
            } else if (verdict == BFSVerifier.Verdict.CORRECT) {
                report.message = "✔ Greedy was optimal for this amount.";
                report.style = "message-good";
            } else if (verdict == BFSVerifier.Verdict.SUBOPTIMAL) {
                report.message = "⚠ Greedy was NOT optimal (" + greedy.coinCount + " vs " + optimum.coinCount + " coins).";
                report.style = "message-warning";
            } else if (verdict == BFSVerifier.Verdict.MISSED_SOLUTION) {
                report.message = "✘ Greedy FAILED: it could not pay the amount, but an exact answer uses "
                        + optimum.coinCount + " coins.";
            } else {
                report.message = "✘ Greedy returned an invalid answer.";
            }
        }

        // Number of ways as text, shortened if it is longer than 40 digits
        private static String countWays(int[] coins, int amount) {
            if (amount > MAX_WAYS) {
                return "Number of ways: skipped (amount too large to count quickly)";
            }
            BigInteger ways = WaysCounter.count(coins, amount);
            String text = ways.toString();
            if (text.length() > 40) {
                text = "a " + text.length() + "-digit number (" + text.substring(0, 12) + "...)";
            }
            return "Number of ways: " + text;
        }

        // Turns [24, 6, 24] into "2 x 24 + 1 x 6", multiplying back by the GCD
        static String describe(List<Integer> coinsUsed, int g) {
            if (coinsUsed.isEmpty()) {
                return "(no coins)";
            }
            List<Integer> sorted = new ArrayList<>(coinsUsed);
            Collections.sort(sorted, Collections.reverseOrder());

            StringBuilder sb = new StringBuilder();
            int count = 0;
            for (int i = 0; i < sorted.size(); i++) {
                int coin = sorted.get(i);
                count++;
                boolean lastOfGroup = i == sorted.size() - 1 || sorted.get(i + 1) != coin;
                if (lastOfGroup) {
                    if (sb.length() > 0) {
                        sb.append(" + ");
                    }
                    sb.append(count).append(" x ").append(coin * g);
                    count = 0;
                }
            }
            return sb.toString();
        }
    }

    // Everything the Solve tab shows after one run.
    static class SolveReport {

        final List<ResultRow> rows = new ArrayList<>();
        String info = "";               // coins, GCD step, BFS states
        String message = "";            // the highlighted message
        String style = "message-bad";   // CSS class of that message
        String ways = "";
    }

    // One line of the results table in the Solve tab.
    static class ResultRow {

        final String algorithm;
        final String coins;
        final String time;
        final String verdict;
        final String coinsUsed;

        public ResultRow(String algorithm, String coins, String time, String verdict, String coinsUsed) {
            this.algorithm = algorithm;
            this.coins = coins;
            this.time = time;
            this.verdict = verdict;
            this.coinsUsed = coinsUsed;
        }
    }

    // ==================== BENCHMARK TAB ====================

    // Tab 3: runs Benchmark.run(), then draws results/benchmark.csv.
    static class BenchmarkTab extends Tab {

        private static final Path CSV = Path.of("results/benchmark.csv");
        private static final double MIN_MS = 0.0001;    // smallest time the CSV can show (log of 0 doesn't exist)
        private static final String[] SOLVERS = {"Greedy", "Dynamic Programming (2D)", "Branch and Bound", "BFS"};

        private final Button runButton = new Button("Run benchmark");
        private final ComboBox<String> currencyBox = new ComboBox<>();
        private final ProgressIndicator spinner = new ProgressIndicator();
        private final Label status = new Label();
        private final NumberAxis yAxis = new NumberAxis();
        private final LineChart<String, Number> chart = new LineChart<>(new CategoryAxis(), yAxis);
        private final TableView<BenchmarkRow> table = new TableView<>();
        private List<BenchmarkRow> rows = new ArrayList<>();

        // Builds the layout and shows the last saved results, if any
        public BenchmarkTab() {
            super("Benchmark");
            runButton.setId("runButton");
            currencyBox.setId("currencyBox");
            chart.setId("benchmarkChart");
            status.setWrapText(true);
            spinner.setPrefSize(24, 24);
            spinner.setVisible(false);
            runButton.setOnAction(e -> runBenchmark());
            currencyBox.setOnAction(e -> showCurrency());

            buildChart();
            buildTable();
            HBox controls = new HBox(10, runButton, new Label("Currency:"), currencyBox, spinner);
            controls.setAlignment(Pos.CENTER_LEFT);
            SplitPane split = new SplitPane(chart, table);
            split.setDividerPositions(0.64);
            VBox.setVgrow(split, Priority.ALWAYS);
            VBox root = new VBox(10, controls, status, split);
            root.setPadding(new Insets(15));
            setContent(root);

            if (Files.exists(CSV)) {
                loadResults("Showing the last saved results. Press Run benchmark to measure again.");
            } else {
                status.setText("No results yet. Press Run benchmark.");
            }
        }

        // Amounts are categories and times are plotted as log10(ms), so every gap means "10 times more"
        private void buildChart() {
            chart.setAnimated(false);
            chart.setHorizontalZeroLineVisible(false);      // 0 is just log10(1 ms), not a special line
            chart.getXAxis().setLabel("Amount (each step is x10)");
            yAxis.setLabel("Median time in ms (log scale)");
            yAxis.setAutoRanging(false);
            yAxis.setTickUnit(1);
            yAxis.setMinorTickVisible(false);
            yAxis.setTickLabelFormatter(new StringConverter<Number>() {
                @Override
                public String toString(Number exponent) {       // -3 -> "0.001",  1 -> "10"
                    int e = (int) Math.round(exponent.doubleValue());
                    return String.format(Locale.ROOT, "%." + Math.max(0, -e) + "f", Math.pow(10, e));
                }

                @Override
                public Number fromString(String text) {
                    return Math.log10(Double.parseDouble(text));
                }
            });
        }

        // The exact numbers behind the chart
        private void buildTable() {
            addColumn("Solver", 195);
            addColumn("Amount", 80);
            addColumn("Median (ms)", 90);
        }

        // Adds one text column
        private void addColumn(String title, double width) {
            TableColumn<BenchmarkRow, String> column = new TableColumn<>(title);
            column.setPrefWidth(width);
            column.setSortable(false);
            column.setCellValueFactory(c -> new ReadOnlyStringWrapper(valueOf(c.getValue(), title)));
            table.getColumns().add(column);
        }

        // Which field of a row belongs in which column
        private static String valueOf(BenchmarkRow row, String title) {
            switch (title) {
                case "Solver": return row.solver;
                case "Amount": return formatAmount(row.amount);
                default:       return formatMs(row.medianMs);
            }
        }

        // Runs the real Benchmark class in the background, then reloads its CSV
        private void runBenchmark() {
            Task<Void> task = new Task<>() {
                @Override
                protected Void call() throws IOException {
                    Benchmark.run();
                    return null;
                }
            };
            task.setOnSucceeded(e -> {
                setBusy(false);
                loadResults("Benchmark finished. Saved to " + CSV + ".");
            });
            task.setOnFailed(e -> {
                setBusy(false);
                status.setText("Benchmark failed: " + task.getException());
            });
            setBusy(true);
            status.setText("Running benchmarks (this can take a minute)...");
            runInBackground(task);
        }

        // Shows the spinner and disables the button while the benchmark runs
        private void setBusy(boolean busy) {
            runButton.setDisable(busy);
            spinner.setVisible(busy);
        }

        // Reads the CSV and refreshes the dropdown, keeping the chosen currency when possible
        private void loadResults(String message) {
            try {
                rows = readCsv();
            } catch (IOException | IllegalArgumentException e) {
                status.setText("Could not read " + CSV + ": " + e.getMessage());
                return;
            }
            List<String> currencies = new ArrayList<>();
            for (int i = 0; i < rows.size(); i++) {
                if (!currencies.contains(rows.get(i).currency)) {
                    currencies.add(rows.get(i).currency);
                }
            }
            if (currencies.isEmpty()) {
                status.setText("The benchmark has no results. Is the 'data' folder in the project root?");
                return;
            }
            String selected = currencyBox.getValue();
            currencyBox.getItems().setAll(currencies);
            currencyBox.setValue(currencies.contains(selected) ? selected : currencies.get(0));
            status.setText(message);
            showCurrency();
        }

        // Line 0 of the file is the header; columns are currency, solver, amount, median_ms, ...
        private static List<BenchmarkRow> readCsv() throws IOException {
            List<String> lines = Files.readAllLines(CSV);
            List<BenchmarkRow> result = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                String[] parts = lines.get(i).split(",");
                if (parts.length < 4) {
                    continue;                           // blank or incomplete line
                }
                result.add(new BenchmarkRow(parts[0], parts[1],
                        Integer.parseInt(parts[2]), Double.parseDouble(parts[3])));
            }
            return result;
        }

        // Redraws the chart and the table for the chosen currency
        private void showCurrency() {
            String currency = currencyBox.getValue();
            if (currency == null) {
                return;
            }
            chart.getData().clear();
            table.getItems().clear();
            chart.setTitle(currency + ": median time vs amount");
            double lowest = Double.MAX_VALUE;
            double highest = -Double.MAX_VALUE;

            for (int s = 0; s < SOLVERS.length; s++) {              // fixed order = fixed colours
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName(SOLVERS[s]);
                List<BenchmarkRow> shown = new ArrayList<>();
                for (int i = 0; i < rows.size(); i++) {
                    BenchmarkRow row = rows.get(i);
                    if (row.currency.equals(currency) && row.solver.equals(SOLVERS[s])) {
                        double log = Math.log10(Math.max(row.medianMs, MIN_MS));
                        lowest = Math.min(lowest, log);
                        highest = Math.max(highest, log);
                        series.getData().add(new XYChart.Data<>(formatAmount(row.amount), log));
                        shown.add(row);
                    }
                }
                chart.getData().add(series);
                table.getItems().addAll(shown);

                for (int p = 0; p < shown.size(); p++) {            // the points exist only once in the chart
                    Tooltip tip = new Tooltip(SOLVERS[s] + "\namount " + formatAmount(shown.get(p).amount)
                            + "\n" + formatMs(shown.get(p).medianMs) + " ms");
                    Tooltip.install(series.getData().get(p).getNode(), tip);
                }
            }
            if (lowest <= highest) {                                // round outwards to whole powers of 10
                yAxis.setLowerBound(Math.floor(lowest));
                yAxis.setUpperBound(Math.max(Math.ceil(highest), Math.floor(lowest) + 1));
            }
        }

        // 1000000 -> "1,000,000"
        private static String formatAmount(int amount) {
            return String.format(Locale.ROOT, "%,d", amount);
        }

        // 4 decimals, like the CSV
        private static String formatMs(double ms) {
            return String.format(Locale.ROOT, "%.4f", ms);
        }
    }

    // One line of results/benchmark.csv (only the columns the GUI shows).
    static class BenchmarkRow {

        final String currency;
        final String solver;
        final int amount;
        final double medianMs;

        public BenchmarkRow(String currency, String solver, int amount, double medianMs) {
            this.currency = currency;
            this.solver = solver;
            this.amount = amount;
            this.medianMs = medianMs;
        }
    }
}
