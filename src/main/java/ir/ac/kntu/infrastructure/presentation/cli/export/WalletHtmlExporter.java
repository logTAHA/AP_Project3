package ir.ac.kntu.infrastructure.presentation.cli.export;

import ir.ac.kntu.domain.model.Transaction;
import ir.ac.kntu.infrastructure.presentation.cli.Print;

import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;

public class WalletHtmlExporter {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final String templateStart = """
        <!DOCTYPE html>
        <html lang="en">
        <head>
          <meta charset="UTF-8">
          <title>Wallet Report</title>
          <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
          <link rel="stylesheet" href="style/wallet_report.css">
        </head>
        <body>
        <div class="container">
        <canvas id="chart"></canvas>
        <h1>Wallet Report</h1>
        <button id="clearFilterBtn" style="display:none;margin-bottom:15px;padding:8px 14px;background:#fca311;color:#fff;border:none;border-radius:4px;cursor:pointer;">Clear Filter</button>
        <table id="transactionsTable">
          <tr>
            <th data-col="id">ID</th>
            <th data-col="type">Type</th>
            <th data-col="amount">Amount</th>
            <th data-col="date">Date</th>
          </tr>
        """;

    private final String templateEnd = """
        </table>
        <script>
            const chartLabels = %s;
            const chartValues = %s;
            const data = %s;
        </script>
        <script src="script/wallet_report.js"></script>
        </div>
        </body>
        </html>
        """;

    public void export(List<Transaction> transactions) {
        String allDataJson = buildAllTransactionsJson(transactions);
        List<LocalDate> transferDates = extractTransferDates(transactions);
        String labelsJson = "[]";
        String valuesJson = "[]";
        if (!transferDates.isEmpty()) {
            List<String> labels = new ArrayList<>();
            List<Double> values = new ArrayList<>();
            buildChartData(transactions, transferDates, labels, values);
            labelsJson = getJsonStringArray(labels);
            valuesJson = getJsonNumberArray(values);
        }
        StringBuilder html = new StringBuilder();
        html.append(templateStart);
        html.append(String.format(templateEnd, labelsJson, valuesJson, allDataJson));
        writeHtmlToFile(html.toString());
    }

    private String buildAllTransactionsJson(List<Transaction> transactions) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < transactions.size(); i++) {
            Transaction trans = transactions.get(i);
            String dateStr = trans.getCreatedAt().toLocalDateTime().toLocalDate().format(DATE_FMT);
            result.append(String.format(
                    "{\"id\":%d,\"type\":\"%s\",\"amount\":%.2f,\"date\":\"%s\",\"senderWalletId\":%d,\"receiverWalletId\":%d}",
                    trans.getId(), trans.getType(), trans.getAmount(), dateStr, trans.getSenderWalletId(), trans.getReceiverWalletId()
            ));
            if (i < transactions.size() - 1) {
                result.append(",");
            }
        }
        result.append("]");
        return result.toString();
    }

    private List<LocalDate> extractTransferDates(List<Transaction> transactions) {
        List<LocalDate> dates = new ArrayList<>();
        for (Transaction tran : transactions) {
            if ("transfer".equals(tran.getType())) {
                dates.add(tran.getCreatedAt().toLocalDateTime().toLocalDate());
            }
        }
        Collections.sort(dates);
        return dates;
    }

    private void buildChartData(List<Transaction> transactions, List<LocalDate> transferDates, List<String> labels, List<Double> values) {
        LocalDate startDate = transferDates.get(0);
        LocalDate endDate = transferDates.get(transferDates.size() - 1);

        for (LocalDate currentDate = startDate; !currentDate.isAfter(endDate); currentDate = currentDate.plusDays(1)) {
            double totalAmountForDay = 0;

            for (Transaction transaction : transactions) {
                if ("transfer".equals(transaction.getType())) {
                    LocalDate transactionDate = transaction.getCreatedAt().toLocalDateTime().toLocalDate();
                    if (transactionDate.equals(currentDate)) {
                        if (transaction.getSenderWalletId() == 1) {
                            totalAmountForDay += transaction.getAmount();
                        } else if (transaction.getReceiverWalletId() == 1) {
                            totalAmountForDay -= transaction.getAmount();
                        }
                    }
                }
            }

            labels.add(currentDate.format(DATE_FMT));
            values.add(totalAmountForDay);
        }
    }

    private String getJsonStringArray(List<String> items) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            result.append("\"").append(items.get(i)).append("\"");
            if (i < items.size() - 1) {
                result.append(",");
            }
        }
        result.append("]");
        return result.toString();
    }

    private String getJsonNumberArray(List<Double> items) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            result.append(items.get(i));
            if (i < items.size() - 1) {
                result.append(",");
            }
        }
        result.append("]");
        return result.toString();
    }

    private void writeHtmlToFile(String html) {
        String userHome = System.getProperty("user.home");
        String outputPath = userHome + "/Desktop/report/wallet_report.html";

        File file = new File(outputPath);
        if (!file.getParentFile().exists() && !file.getParentFile().mkdirs()) {
            Print.print("Cannot create html report file", Print.RED);
            return;
        }

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(html);
            System.out.println("Wallet report created at: " + file.getAbsolutePath());
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(file.toURI());
                Print.print("File Opened automatically", Print.GREEN);
            } else {
                Print.print("Desktop is not supported open file manually", Print.YELLOW);
            }
        } catch (Exception e) {
            Print.print("Error writing HTML file: " + e.getMessage(), Print.RED);
        }
    }
}