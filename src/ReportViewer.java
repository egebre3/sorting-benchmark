/**
 * File:    ReportViewer.java
 * Date:    June 9, 2026
 * Author:  Eyob Gebreselassie
 * Purpose: GUI report viewer for the benchmark data files produced by
 *          BenchmarkSorts.  When the program starts it prompts the user
 *          to select one of the two data files through a JFileChooser,
 *          parses the 12 size lines, and displays the per-size
 *          statistics in a JTable with five columns:
 *
 *              Size | Avg Count | Coef Count | Avg Time | Coef Time
 *
 *          The coefficient of variance is reported as a percentage
 *          (standard deviation divided by mean, times 100) and tells
 *          us how sensitive the algorithm is to the particular data
 *          set it was given.  A very small coefficient of variance
 *          indicates that the algorithm performs very consistently
 *          across different random inputs of the same size; a large
 *          one indicates that the particular arrangement of the input
 *          matters a lot.
 */
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class ReportViewer {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                runViewer();
            }
        });
    }

    private static void runViewer() {
        JFileChooser chooser = new JFileChooser(System.getProperty("user.dir"));
        chooser.setDialogTitle("Select a benchmark data file");
        int result = chooser.showOpenDialog(null);
        if (result != JFileChooser.APPROVE_OPTION) {
            System.exit(0);
        }
        File file = chooser.getSelectedFile();

        DefaultTableModel model;
        try {
            model = buildModel(file);
        } catch (IOException ioe) {
            JOptionPane.showMessageDialog(null,
                "Could not read file: " + ioe.getMessage(),
                "File Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTable table = new JTable(model);
        table.setRowHeight(22);
        table.setFillsViewportHeight(true);
        rightAlignColumns(table);

        JFrame frame = new JFrame("Benchmark Report - " + file.getName());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.add(new JScrollPane(table), BorderLayout.CENTER);
        frame.setPreferredSize(new Dimension(640, 380));
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Reads the supplied data file and returns a DefaultTableModel
     * containing one row per size line.  Each line is expected to
     * start with the data set size followed by 40 pairs of (count, time)
     * values delimited by whitespace.
     */
    private static DefaultTableModel buildModel(File file) throws IOException {
        Object[] columns = { "Size", "Avg Count", "Coef Count",
                             "Avg Time", "Coef Time" };
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] tokens = line.split("\\s+");
                if (tokens.length < 3 || (tokens.length - 1) % 2 != 0) {
                    throw new IOException(
                        "Malformed line (need an odd number of tokens: size + pairs): "
                        + line);
                }

                int n = Integer.parseInt(tokens[0]);
                int pairs = (tokens.length - 1) / 2;

                List<Double> counts = new ArrayList<Double>(pairs);
                List<Double> times  = new ArrayList<Double>(pairs);
                for (int i = 0; i < pairs; i++) {
                    counts.add(Double.parseDouble(tokens[1 + 2 * i]));
                    times .add(Double.parseDouble(tokens[2 + 2 * i]));
                }

                double avgC = mean(counts);
                double covC = coefOfVariancePercent(counts);
                double avgT = mean(times);
                double covT = coefOfVariancePercent(times);

                model.addRow(new Object[] {
                    Integer.valueOf(n),
                    String.format("%,.2f", avgC),
                    String.format("%.2f%%", covC),
                    String.format("%,.2f", avgT),
                    String.format("%.2f%%", covT)
                });
            }
        }

        return model;
    }

    /** Right-aligns numeric columns for readability. */
    private static void rightAlignColumns(JTable table) {
        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c = 0; c < table.getColumnCount(); c++) {
            table.getColumnModel().getColumn(c).setCellRenderer(right);
        }
    }

    private static double mean(List<Double> xs) {
        if (xs.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (double x : xs) {
            sum += x;
        }
        return sum / xs.size();
    }

    /**
     * Coefficient of variance, expressed as a percentage.
     * Uses the population standard deviation (divides by n, not n-1)
     * which is the convention used in the project's example screenshot.
     */
    private static double coefOfVariancePercent(List<Double> xs) {
        double m = mean(xs);
        if (m == 0.0 || xs.isEmpty()) {
            return 0.0;
        }
        double squaredErrSum = 0.0;
        for (double x : xs) {
            double d = x - m;
            squaredErrSum += d * d;
        }
        double sd = Math.sqrt(squaredErrSum / xs.size());
        return (sd / m) * 100.0;
    }
}
