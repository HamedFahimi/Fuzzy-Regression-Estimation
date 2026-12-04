
package fuzzyregressionestimation;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

/**
 * Standalone diagnostic for a fuzzy-regression data file.
 *
 * Expected layout in the Excel sheet:
 *   columns A-F: six explanatory/coefficient variables
 *   columns G-I: three response variables
 *
 * The program checks:
 *   1. Exact repetitions among the six coefficient columns.
 *   2. Exact repetitions among all nine data columns.
 *   3. Near-repetitions among the six coefficient columns, using a tolerance.
 *   4. Invalid/incomplete rows.
 *
 * It does NOT run the regression or enumerate row combinations.
 */
public class DataRepetitionAnalyzer {

    // Change this path if the file is stored elsewhere.
    private static final String DATA_FILE =
            "ShanghaiData-normalized.xls";

    // Sheet index: 0 means the first worksheet.
    private static final int SHEET_INDEX = 0;

    // Set to 1 if Excel row 1 contains column headings; otherwise leave 0.
    // This is a zero-based row index.
    private static final int FIRST_DATA_ROW_INDEX = 0;

    // Excel columns A-F are the six explanatory variables.
    private static final int FIRST_COEFFICIENT_COLUMN_INDEX = 0;
    private static final int NUMBER_OF_COEFFICIENT_COLUMNS = 6;

    // Excel columns A-I: six explanatory variables + three responses.
    private static final int FIRST_FULL_ROW_COLUMN_INDEX = 0;
    private static final int NUMBER_OF_FULL_ROW_COLUMNS = 9;

    // Near-duplicate tolerance. Exact duplicates are checked separately.
    private static final double TOLERANCE = 1.0e-9;

    private static final class DataRecord {
        final int excelRowNumber;
        final double[] coefficients;
        final double[] fullRow;

        DataRecord(int excelRowNumber, double[] coefficients, double[] fullRow) {
            this.excelRowNumber = excelRowNumber;
            this.coefficients = coefficients;
            this.fullRow = fullRow;
        }
    }

    private static final class RowKey {
        private final long[] values;

        RowKey(double[] row) {
            values = new long[row.length];
            for (int i = 0; i < row.length; i++) {
                // Treat +0.0 and -0.0 as the same numerical value.
                double value = (row[i] == 0.0) ? 0.0 : row[i];
                values[i] = Double.doubleToLongBits(value);
            }
        }

        @Override
        public boolean equals(Object obj) {
            if (!(obj instanceof RowKey)) {
                return false;
            }
            RowKey other = (RowKey) obj;
            return Arrays.equals(values, other.values);
        }

        @Override
        public int hashCode() {
            return Arrays.hashCode(values);
        }
    }

    public static void main(String[] args) {
        String fileName = (args.length > 0) ? args[0] : DATA_FILE;

        try {
            analyze(fileName);
        } catch (Exception ex) {
            System.err.println("Analysis failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private static void analyze(String fileName) throws IOException {
        File file = new File(fileName);

        if (!file.isFile()) {
            throw new IOException(
                    "Cannot find the Excel file: " + file.getAbsolutePath()
                    + "\nPut the file in the working directory or pass its full path "
                    + "as the program argument.");
        }

        List<DataRecord> records = new ArrayList<DataRecord>();
        List<Integer> invalidRows = new ArrayList<Integer>();

        DataFormatter formatter = new DataFormatter();

        try (FileInputStream input = new FileInputStream(file);
             Workbook workbook = new HSSFWorkbook(input)) {

            if (SHEET_INDEX >= workbook.getNumberOfSheets()) {
                throw new IOException("The workbook does not contain sheet index "
                        + SHEET_INDEX + ".");
            }

            Sheet sheet = workbook.getSheetAt(SHEET_INDEX);
            FormulaEvaluator evaluator =
                    workbook.getCreationHelper().createFormulaEvaluator();

            int lastRowIndex = sheet.getLastRowNum();

            for (int rowIndex = FIRST_DATA_ROW_INDEX;
                 rowIndex <= lastRowIndex; rowIndex++) {

                Row row = sheet.getRow(rowIndex);

                if (row == null || isEntireRowBlank(
                        row, FIRST_FULL_ROW_COLUMN_INDEX,
                        NUMBER_OF_FULL_ROW_COLUMNS, formatter, evaluator)) {
                    continue;
                }

                double[] coefficients = readNumericValues(
                        row,
                        FIRST_COEFFICIENT_COLUMN_INDEX,
                        NUMBER_OF_COEFFICIENT_COLUMNS,
                        formatter,
                        evaluator);

                double[] fullRow = readNumericValues(
                        row,
                        FIRST_FULL_ROW_COLUMN_INDEX,
                        NUMBER_OF_FULL_ROW_COLUMNS,
                        formatter,
                        evaluator);

                if (coefficients == null || fullRow == null) {
                    // Excel row numbers are one-based.
                    invalidRows.add(rowIndex + 1);
                    continue;
                }

                records.add(new DataRecord(rowIndex + 1, coefficients, fullRow));
            }
        }

        System.out.println();
        System.out.println("======================================================");
        System.out.println("DATA REPETITION ANALYSIS");
        System.out.println("======================================================");
        System.out.println("File: " + file.getAbsolutePath());
        System.out.println("Worksheet index: " + SHEET_INDEX);
        System.out.println("Valid observations read: " + records.size());
        System.out.println("Coefficient columns: Excel A-F");
        System.out.println("Response columns: Excel G-I");
        System.out.println("Exact comparison: numerical double values");
        System.out.println("Near-duplicate tolerance: " + TOLERANCE);
        System.out.println();

        if (!invalidRows.isEmpty()) {
            System.out.println("Rows skipped because one or more required cells "
                    + "were missing or non-numeric:");
            System.out.println(invalidRows);
            System.out.println();
        }

        if (records.isEmpty()) {
            System.out.println("No valid data rows were found. Check the column "
                    + "settings and FIRST_DATA_ROW_INDEX.");
            return;
        }

        analyzeExactDuplicates(records, true);
        analyzeExactDuplicates(records, false);
        analyzeNearDuplicates(records);

        System.out.println();
        System.out.println("IMPORTANT:");
        System.out.println("- Coefficient-row repetitions concern only columns A-F.");
        System.out.println("- Full-row repetitions require all nine values in A-I to match.");
        System.out.println("- Identical coefficient rows in a candidate matrix create "
                + "two identical matrix rows; that square matrix is singular.");
        System.out.println("- This program does not infer that two different coefficient "
                + "rows produce the same QR decomposition.");
        System.out.println("======================================================");
    }

    private static boolean isEntireRowBlank(
            Row row, int firstColumn, int numberOfColumns,
            DataFormatter formatter, FormulaEvaluator evaluator) {

        for (int c = firstColumn; c < firstColumn + numberOfColumns; c++) {
            Cell cell = row.getCell(c);
            if (cell != null) {
                String text = formatter.formatCellValue(cell, evaluator);
                if (text != null && !text.trim().isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }


private static double[] readNumericValues(
        Row row, int firstColumn, int numberOfColumns,
        DataFormatter formatter, FormulaEvaluator evaluator) {

    double[] values = new double[numberOfColumns];

    for (int i = 0; i < numberOfColumns; i++) {
        Cell cell = row.getCell(firstColumn + i);

        if (cell == null) {
            return null;
        }

        try {
            int type = cell.getCellType();
            double value;

            if (type == Cell.CELL_TYPE_FORMULA) {
                value = evaluator.evaluate(cell).getNumberValue();

            } else if (type == Cell.CELL_TYPE_NUMERIC) {
                value = cell.getNumericCellValue();

            } else if (type == Cell.CELL_TYPE_STRING) {
                String text = cell.getStringCellValue().trim();

                if (text.isEmpty()) {
                    return null;
                }

                value = Double.parseDouble(text);

            } else {
                return null;
            }

            if (Double.isNaN(value) || Double.isInfinite(value)) {
                return null;
            }

            values[i] = value;

        } catch (Exception ex) {
            return null;
        }
    }

    return values;
}


    private static void analyzeExactDuplicates(
            List<DataRecord> records, boolean coefficientOnly) {

        Map<RowKey, List<DataRecord>> groups =
                new LinkedHashMap<RowKey, List<DataRecord>>();

        for (DataRecord record : records) {
            double[] values = coefficientOnly
                    ? record.coefficients : record.fullRow;

            RowKey key = new RowKey(values);
            List<DataRecord> group = groups.get(key);

            if (group == null) {
                group = new ArrayList<DataRecord>();
                groups.put(key, group);
            }
            group.add(record);
        }

        int repeatedPatterns = 0;
        int extraOccurrences = 0;
        int observationsInRepeatedGroups = 0;
        int maximumFrequency = 1;

        for (List<DataRecord> group : groups.values()) {
            if (group.size() > 1) {
                repeatedPatterns++;
                extraOccurrences += group.size() - 1;
                observationsInRepeatedGroups += group.size();
                maximumFrequency = Math.max(maximumFrequency, group.size());
            }
        }

        String heading = coefficientOnly
                ? "EXACT DUPLICATES: SIX COEFFICIENT COLUMNS (A-F)"
                : "EXACT DUPLICATES: COMPLETE DATA ROWS (A-I)";

        System.out.println("------------------------------------------------------");
        System.out.println(heading);
        System.out.println("------------------------------------------------------");
        System.out.println("Distinct row patterns: " + groups.size());
        System.out.println("Patterns occurring more than once: " + repeatedPatterns);
        System.out.println("Extra duplicate observations: " + extraOccurrences);
        System.out.println("Observations in repeated groups: "
                + observationsInRepeatedGroups);
        System.out.println("Maximum frequency of one pattern: " + maximumFrequency);

        if (repeatedPatterns == 0) {
            System.out.println("No exact repetitions found.");
            System.out.println();
            return;
        }

        int groupNumber = 0;
        for (Map.Entry<RowKey, List<DataRecord>> entry : groups.entrySet()) {
            List<DataRecord> group = entry.getValue();

            if (group.size() > 1) {
                groupNumber++;
                System.out.println();
                System.out.println("Repeated pattern " + groupNumber
                        + "; Excel row numbers = " + getExcelRows(group));
                System.out.println("Values = "
                        + Arrays.toString(coefficientOnly
                                ? group.get(0).coefficients
                                : group.get(0).fullRow));
            }
        }
        System.out.println();
    }

    private static void analyzeNearDuplicates(List<DataRecord> records) {
        System.out.println("------------------------------------------------------");
        System.out.println("NEAR-DUPLICATE COEFFICIENT ROWS");
        System.out.println("------------------------------------------------------");
        System.out.println("Two rows are reported if the absolute difference "
                + "in EVERY coefficient column is <= " + TOLERANCE + ".");
        System.out.println("Exact duplicates are included in this section too.");

        int pairCount = 0;

        for (int i = 0; i < records.size(); i++) {
            DataRecord first = records.get(i);

            for (int j = i + 1; j < records.size(); j++) {
                DataRecord second = records.get(j);

                if (withinTolerance(first.coefficients,
                                    second.coefficients, TOLERANCE)) {
                    pairCount++;
                    System.out.println("Excel rows " + first.excelRowNumber
                            + " and " + second.excelRowNumber);
                    System.out.println("  First : "
                            + Arrays.toString(first.coefficients));
                    System.out.println("  Second: "
                            + Arrays.toString(second.coefficients));
                }
            }
        }

        if (pairCount == 0) {
            System.out.println("No near-duplicate pairs found.");
        } else {
            System.out.println("Total near-duplicate pairs: " + pairCount);
        }
        System.out.println();
    }

    private static boolean withinTolerance(
            double[] first, double[] second, double tolerance) {

        if (first.length != second.length) {
            return false;
        }

        for (int i = 0; i < first.length; i++) {
            if (Math.abs(first[i] - second[i]) > tolerance) {
                return false;
            }
        }
        return true;
    }

    private static List<Integer> getExcelRows(List<DataRecord> group) {
        List<Integer> rows = new ArrayList<Integer>();
        for (DataRecord record : group) {
            rows.add(record.excelRowNumber);
        }
        return rows;
    }
}
