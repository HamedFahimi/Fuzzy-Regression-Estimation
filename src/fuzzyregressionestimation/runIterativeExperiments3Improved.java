
package fuzzyregressionestimation;

import java.io.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.commons.math3.linear.Array2DRowRealMatrix;
import org.apache.commons.math3.linear.ArrayRealVector;
import org.apache.commons.math3.linear.DecompositionSolver;
import org.apache.commons.math3.linear.QRDecomposition;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.linear.RealVector;

import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;

public class runIterativeExperiments3Improved {

    // Print a compact progress message every five minutes.
    private static final long PROGRESS_INTERVAL_NANOS =
            5L * 60L * 1_000_000_000L;

    private long searchStartTime;
    private long lastProgressTime;

    private final int numberOfSamples;
    private final int numberOfUnknownParameters;
    private final int numberOfKnownParameters;
    private final int NUMBER_OF_GENERATED_INSTANCES;

    public static float centralAlpha_0Fixed;
    public static float centralAlpha_1Fixed;
    public static float centralAlpha_2Fixed;
    public static float centralAlpha_3Fixed;
    public static float centralAlpha_4Fixed;
    public static float centralAlpha_5Fixed;

    public static float centralBeta_0Fixed;
    public static float centralBeta_1Fixed;
    public static float centralBeta_2Fixed;
    public static float centralBeta_3Fixed;
    public static float centralBeta_4Fixed;
    public static float centralBeta_5Fixed;

    public static float centralGamma_0Fixed;
    public static float centralGamma_1Fixed;
    public static float centralGamma_2Fixed;
    public static float centralGamma_3Fixed;
    public static float centralGamma_4Fixed;
    public static float centralGamma_5Fixed;

    private static float[] centralAlphas;
    private static float[] centralBetas;
    private static float[] centralGammas;

    // Only the best candidate found so far is retained.
    private static final class BestCandidate {

        double globalMinO = Double.MAX_VALUE;

        int bestH1 = -1;
        int bestH2 = -1;

        long bestSolIdx = -1;

        float[] bestAlphas;
        float[] bestBetas;
        float[] bestGammas;
    }

    private static final java.util.List<float[]> allFileResults =
            new java.util.ArrayList<>();

    private static final long MAX_COMBINATIONS_TO_TRY =
            1_000_000L;

    private static final java.util.Random sampler =
            new java.util.Random();

    static float[][] matrixOfData;

     private static final String DATA_FILE_NAME = "ShanghaiData-test-30-rows.xls";

    //private static final String DATA_FILE_NAME = "ShanghaiData-normalized-truncated.xls";

    private static final class CoefficientRowGroup {

        final float[] coefficients;
        final List<Integer> originalRowIndices;

        CoefficientRowGroup(float[] coefficients) {
            this.coefficients = coefficients.clone();
            this.originalRowIndices = new ArrayList<>();
        }
    }

    public runIterativeExperiments3Improved(
            int experimentNumber,
            int n,
            int NUMBER_OF_GENERATED_INSTANCES,
            int numberOfKnownParameters,
            int numberOfUnknownParameters) {

        numberOfSamples = n;

        this.NUMBER_OF_GENERATED_INSTANCES =
                NUMBER_OF_GENERATED_INSTANCES;

        this.numberOfKnownParameters = numberOfKnownParameters;
        this.numberOfUnknownParameters = numberOfUnknownParameters;

        matrixOfData = new float[n][numberOfKnownParameters];

        centralAlphas = new float[numberOfUnknownParameters];
        centralBetas = new float[numberOfUnknownParameters];
        centralGammas = new float[numberOfUnknownParameters];

        for (int i = 0; i < n; i++) {
            matrixOfData[i][0] = 1.0f;
        }
    }

    public static void main(String[] args) throws IOException {

        String directory = Config.getDirectory();

        if (!new File(directory).isDirectory()) {

            System.err.println(
                    "The folder written in directory.txt does not exist: "
                    + directory);

            return;
        }

        int[] params = getTheParametersFromInput();

        int n = params[0];
        int NUMBER_OF_GENERATED_INSTANCES = params[1];
        int experimentNumber = params[2];

        int numberOfKnownParameters = 10;
        int numberOfUnknownParameters = 7;

        runIterativeExperiments3Improved A =
                new runIterativeExperiments3Improved(
                        experimentNumber,
                        n,
                        NUMBER_OF_GENERATED_INSTANCES,
                        numberOfKnownParameters,
                        numberOfUnknownParameters);

        A.runExperimentsOverThisData(
                DATA_FILE_NAME,
                experimentNumber,
                numberOfUnknownParameters);
    }

    public void deletedEveryExistingExcelFileInTheDirectory(
            String directory) {

        File folder = new File(directory);

        File[] files = folder.listFiles(
                (dir, name) ->
                        name.toLowerCase().endsWith(".xls")
                        || name.toLowerCase().endsWith(".xls")
                        || name.toLowerCase().endsWith(".csv"));

        if (files != null) {

            for (File file : files) {

                if (!file.delete()) {
                    System.out.println(
                            "Could not delete: " + file.getName());
                }
            }
        }
    }

    public void launchTheEntireExperiment(int experimentNumber)
            throws FileNotFoundException, IOException {

        allFileResults.clear();

        String dataName;

        for (int r = 0; r < NUMBER_OF_GENERATED_INSTANCES; r++) {

            dataName = "generatedData" + r + ".xls";

            runExperimentsOverThisData(
                    dataName,
                    experimentNumber,
                    getNumberOfUnknownParameters());

            System.out.println(
                    "got rid of running experiments on instance " + r);
        }
    }

    public void generateDataDependingOnTheExperiment(
            int experimentNumber) {

        if (experimentNumber == 1) {

            Scanner input = new Scanner(System.in);

            float outlierFactor;

            System.out.println("What is your outlier factor?");
            outlierFactor = input.nextFloat();

            CreateDataInExcelFile2Parameters L1 =
                    new CreateDataInExcelFile2Parameters();

            for (int q = 0; q < numberOfGeneratedInstances(); q++) {

                L1.generateDataOfExperiment1(
                        q,
                        getNumberOfSamples(),
                        outlierFactor);
            }

        } else if (experimentNumber == 2) {

            CreateDataInExcelFile5Parameters L2 =
                    new CreateDataInExcelFile5Parameters();

            Scanner input = new Scanner(System.in);

            float outlierFactor;

            System.out.println("What is your outlier factor?");
            outlierFactor = input.nextFloat();

            for (int q = 0; q < numberOfGeneratedInstances(); q++) {

                int numberOfOkSamples =
                        (int) (outlierFactor * getNumberOfSamples());

                L2.generateDataOfExperiment2(
                        q,
                        getNumberOfSamples(),
                        numberOfOkSamples);
            }
        }
    }

    public int numberOfGeneratedInstances() {
        return NUMBER_OF_GENERATED_INSTANCES;
    }

    public int getNumberOfSamples() {
        return numberOfSamples;
    }

    public int getNumberOfknownParameters() {
        return numberOfKnownParameters;
    }

    public int getNumberOfUnknownParameters() {
        return numberOfUnknownParameters;
    }

    public void runExperimentsOverThisData(
            String dataName,
            int experimentNumber,
            int numberOfUnknownParameters) {

        try {

            developTheMatrixOfData3(dataName);

            int indexOfRightvestorInDataFile = 7;

            establishTheSystemOfEquationsAndSolve2(
                    experimentNumber,
                    numberOfUnknownParameters,
                    indexOfRightvestorInDataFile);

        } catch (IOException e) {

            System.err.println(
                    "Could not read data file "
                    + dataName + " : " + e);
        }
    }

    public void developTheMatrixOfData3(String dataName)
            throws FileNotFoundException, IOException {

        int rowIndex = 0;

        try (FileInputStream fis =
                     new FileInputStream(
                             new File(Config.getDirectory() + dataName));

             HSSFWorkbook wb = new HSSFWorkbook(fis)) {

            HSSFSheet sheet = wb.getSheetAt(0);

            for (Row row : sheet) {

                int totalColumns = row.getLastCellNum();

                for (int excelCol = 0;
                        excelCol < totalColumns;
                        excelCol++) {

                    Cell cell = row.getCell(excelCol);

                    if (cell != null) {

                        matrixOfData[rowIndex][excelCol + 1] =
                                truncate(
                                        (float) cell.getNumericCellValue(),
                                        2);
                    }
                }

                rowIndex++;

                if (rowIndex >= getNumberOfSamples()) {
                    break;
                }
            }
        }
    }

    public void developTheMatrixOfData(
            String dataName,
            int experimentNumber)
            throws FileNotFoundException, IOException {

        int i = 0;
        int j;

        FileInputStream fis =
                new FileInputStream(
                        new File(Config.getDirectory() + dataName));

        HSSFWorkbook wb = new HSSFWorkbook(fis);

        HSSFSheet sheet = wb.getSheetAt(0);

        for (Row row : sheet) {

            j = 1;

            for (Cell cell : row) {

                matrixOfData[i][j] =
                        truncate(
                                (float) cell.getNumericCellValue(),
                                2);

                j++;
            }

            i++;
        }
    }

    public void createNewColumnsOfExcelOutputFile(
            int experimentNumber,
            int numberOfUnknownParameters,
            int whichParameter,
            int dimensionOfRightvestorInDataFile) {

        establishTheSystemOfEquationsAndSolve2(
                experimentNumber,
                numberOfUnknownParameters,
                dimensionOfRightvestorInDataFile);
    }

    // ============================================================
    // APPROACH A: INCREMENTAL EXACT-RANK ENUMERATION
    // ============================================================

    public void establishTheSystemOfEquationsAndSolve2(
            int experimentNumber,
            int numberOfUnknownParameters,
            int dimensionOfRightvestorInDataFile) {

        BestCandidate bestCandidate = new BestCandidate();

        List<CoefficientRowGroup> groups =
                createCoefficientGroups(numberOfUnknownParameters);

        System.out.println(
                "Original observations: " + numberOfSamples);

        System.out.println(
                "Distinct coefficient groups: " + groups.size());

        if (groups.size() < numberOfUnknownParameters) {

            System.out.println(
                    "Not enough distinct coefficient groups.");

            return;
        }

        CoefficientRowGroup[] selectedGroups =
                new CoefficientRowGroup[numberOfUnknownParameters];

        /*
         * counters[0] = full-rank group combinations reaching leaf
         * counters[1] = nonsingular complete matrices confirmed
         * counters[2] = response combinations evaluated
         * counters[3] = partial exact-rank tests performed
         * counters[4] = partial selections rejected
         * counters[5] = unexpected singular complete matrices
         */
        long[] counters = new long[6];

        searchStartTime = System.nanoTime();
        lastProgressTime = searchStartTime;

        enumerateCoefficientGroupCombinations(
                groups,
                selectedGroups,
                0,
                0,
                numberOfUnknownParameters,
                dimensionOfRightvestorInDataFile,
                bestCandidate,
                counters);

        long elapsedNanos = System.nanoTime() - searchStartTime;

        System.out.println();
        System.out.println("========== FINAL SEARCH REPORT ==========");

        System.out.println(
                "Full-rank coefficient-group combinations reaching leaf: "
                + counters[0]);

        System.out.println(
                "Nonsingular complete matrices confirmed: "
                + counters[1]);

        System.out.println(
                "Response combinations evaluated: "
                + counters[2]);

        System.out.println(
                "Partial exact-rank tests performed: "
                + counters[3]);

        System.out.println(
                "Partial selections rejected: "
                + counters[4]);

        System.out.println(
                "Unexpected singular complete matrices: "
                + counters[5]);

        System.out.printf(
                "Elapsed time: %.3f seconds%n",
                elapsedNanos / 1_000_000_000.0);

        if (bestCandidate.bestSolIdx == -1) {

            System.out.println(
                    "No candidate produced a valid objective value; "
                    + "no result was written.");

            return;
        }

        System.out.println(
                "Best solution number: "
                + bestCandidate.bestSolIdx
                + "; objective = "
                + bestCandidate.globalMinO);

        System.out.println(
                "Best h1: " + bestCandidate.bestH1
                + "; best h2: " + bestCandidate.bestH2);

        saveBestSolutionToResults(
                bestCandidate.bestAlphas,
                bestCandidate.bestBetas,
                bestCandidate.bestGammas,
                bestCandidate.globalMinO,
                true);
    }

    private List<CoefficientRowGroup> createCoefficientGroups(
            int numberOfUnknownParameters) {

        Map<String, CoefficientRowGroup> groupedRows =
                new LinkedHashMap<>();

        for (int row = 0; row < numberOfSamples; row++) {

            StringBuilder key = new StringBuilder();

            float[] coefficients =
                    new float[numberOfUnknownParameters - 1];

            for (int col = 1;
                    col < numberOfUnknownParameters;
                    col++) {

                float value = matrixOfData[row][col];

                coefficients[col - 1] = value;

                key.append(Float.floatToIntBits(value))
                        .append("_");
            }

            String coefficientKey = key.toString();

            CoefficientRowGroup group =
                    groupedRows.get(coefficientKey);

            if (group == null) {

                group = new CoefficientRowGroup(coefficients);

                groupedRows.put(coefficientKey, group);
            }

            group.originalRowIndices.add(row);
        }

        return new ArrayList<>(groupedRows.values());
    }

    private void enumerateCoefficientGroupCombinations(
            List<CoefficientRowGroup> groups,
            CoefficientRowGroup[] selectedGroups,
            int depth,
            int start,
            int numberOfUnknownParameters,
            int dimensionOfRightvestorInDataFile,
            BestCandidate bestCandidate,
            long[] counters) {

        if (depth == numberOfUnknownParameters) {

            counters[0]++;

            double[][] A =
                    new double[numberOfUnknownParameters]
                            [numberOfUnknownParameters];

            for (int eq = 0;
                    eq < numberOfUnknownParameters;
                    eq++) {

                A[eq][0] = 1.0;

                float[] coefficients =
                        selectedGroups[eq].coefficients;

                for (int var = 1;
                        var < numberOfUnknownParameters;
                        var++) {

                    A[eq][var] = coefficients[var - 1];
                }
            }

            // Retain the original exact test for verification.
            if (ExactMatrixUtils.isSingular(A)) {

                counters[5]++;

                System.err.println(
                        "WARNING: Incremental rank test accepted "
                        + "a singular complete matrix.");

                return;
            }

            counters[1]++;

            RealMatrix matrixA =
                    new Array2DRowRealMatrix(A);

            DecompositionSolver solver =
                    new QRDecomposition(matrixA).getSolver();

            enumerateResponseCombinations(
                    selectedGroups,
                    0,
                    new double[numberOfUnknownParameters],
                    new double[numberOfUnknownParameters],
                    new double[numberOfUnknownParameters],
                    solver,
                    dimensionOfRightvestorInDataFile,
                    bestCandidate,
                    counters);

            return;
        }

        int remaining =
                numberOfUnknownParameters - depth;

        for (int i = start;
                i <= groups.size() - remaining;
                i++) {

            selectedGroups[depth] = groups.get(i);

            // Construct the partially selected coefficient matrix.
            double[][] partialMatrix =
                    new double[depth + 1][numberOfUnknownParameters];

            for (int eq = 0; eq <= depth; eq++) {

                partialMatrix[eq][0] = 1.0;

                float[] coefficients =
                        selectedGroups[eq].coefficients;

                for (int var = 1;
                        var < numberOfUnknownParameters;
                        var++) {

                    partialMatrix[eq][var] =
                            coefficients[var - 1];
                }
            }

            counters[3]++;

            // A dependent partial selection cannot become
            // independent by adding more rows.
            if (!ExactMatrixUtils.hasFullRowRank(partialMatrix)) {

                counters[4]++;

                continue;
            }

            enumerateCoefficientGroupCombinations(
                    groups,
                    selectedGroups,
                    depth + 1,
                    i + 1,
                    numberOfUnknownParameters,
                    dimensionOfRightvestorInDataFile,
                    bestCandidate,
                    counters);
        }
    }

    // ============================================================
    // RESPONSE-COMBINATION ENUMERATION
    // ============================================================

    private void enumerateResponseCombinations(
            CoefficientRowGroup[] selectedGroups,
            int depth,
            double[] B,
            double[] C,
            double[] D,
            DecompositionSolver solver,
            int dimensionOfRightvestorInDataFile,
            BestCandidate bestCandidate,
            long[] counters) {

        if (depth == selectedGroups.length) {

            long solutionIndex = counters[2];

            counters[2]++;

            float[] alphaSolution =
                    solveTheSystem(solver, B);

            float[] betaSolution =
                    solveTheSystem(solver, C);

            float[] gammaSolution =
                    solveTheSystem(solver, D);

            evaluateCandidateAndUpdateBest(
                    alphaSolution,
                    betaSolution,
                    gammaSolution,
                    solutionIndex,
                    bestCandidate);

            long currentTime = System.nanoTime();

            if (currentTime - lastProgressTime >= PROGRESS_INTERVAL_NANOS) {
                printProgress(counters, bestCandidate, currentTime);
                lastProgressTime = currentTime;
            }

            return;
        }

        CoefficientRowGroup group =
                selectedGroups[depth];

        for (int rowIndex : group.originalRowIndices) {

            float[] sourceRow =
                    matrixOfData[rowIndex];

            B[depth] =
                    sourceRow[dimensionOfRightvestorInDataFile];

            C[depth] =
                    sourceRow[dimensionOfRightvestorInDataFile + 1];

            D[depth] =
                    sourceRow[dimensionOfRightvestorInDataFile + 2];

            enumerateResponseCombinations(
                    selectedGroups,
                    depth + 1,
                    B,
                    C,
                    D,
                    solver,
                    dimensionOfRightvestorInDataFile,
                    bestCandidate,
                    counters);
        }
    }

    // ============================================================
    // PROGRESS REPORTING
    // ============================================================

    private void printProgress(
            long[] counters,
            BestCandidate bestCandidate,
            long currentTime) {

        long elapsedSeconds =
                (currentTime - searchStartTime) / 1_000_000_000L;

        long hours = elapsedSeconds / 3600;
        long minutes = (elapsedSeconds % 3600) / 60;
        long seconds = elapsedSeconds % 60;

        System.out.printf(
                "Search is still running | Elapsed: %02d:%02d:%02d"
                + " | Response combinations: %,d",
                hours, minutes, seconds, counters[2]);

        if (bestCandidate.bestSolIdx >= 0) {
            System.out.printf(
                    " | Best objective: %.12f",
                    bestCandidate.globalMinO);
        }

        System.out.println();
    }

    // ============================================================
    // ORIGINAL CANDIDATE EVALUATION -- UNCHANGED
    // ============================================================

    private void evaluateCandidateAndUpdateBest(
            float[] currentAlphas,
            float[] currentBetas,
            float[] currentGammas,
            long solutionIndex,
            BestCandidate bestCandidate) {

        int M = matrixOfData[0].length;

        int numX = M - 3;

        double[] E = new double[numberOfSamples];

        double[] prefixSum2 = new double[numberOfSamples];

        for (int i = 0; i < numberOfSamples; i++) {

            float sumAlphaX = 0;
            float sumBetaX = 0;
            float sumGammaX = 0;

            float[] row = matrixOfData[i];

            for (int j = 0; j < numX; j++) {

                float xVal = row[j];

                sumAlphaX += currentAlphas[j] * xVal;
                sumBetaX += currentBetas[j] * xVal;
                sumGammaX += currentGammas[j] * xVal;
            }

            E[i] = (float) (
                    Math.abs(row[numX] - sumAlphaX)
                    + 0.5 * Math.abs(row[numX + 1] - sumBetaX)
                    + 0.5 * Math.abs(row[numX + 2] - sumGammaX));
        }

        Integer[] sortedIndices = new Integer[numberOfSamples];

        for (int i = 0; i < numberOfSamples; i++) {
            sortedIndices[i] = i;
        }

        Arrays.sort(
                sortedIndices,
                Comparator.comparingDouble(i -> E[i]));

        float[] sortedE = new float[numberOfSamples];

        float previousErrorSum = 0.0f;

        for (int idx = 0; idx < numberOfSamples; idx++) {

            int originalIndex = sortedIndices[idx];

            sortedE[idx] = (float) E[originalIndex];

            prefixSum2[idx] =
                    previousErrorSum + sortedE[idx];

            previousErrorSum += sortedE[idx];
        }

        double totalSumE =
                prefixSum2[numberOfSamples - 1];

        if (totalSumE < 1e-12) {
            return;
        }

        for (int h1 = 0;
                h1 < Math.ceil(numberOfSamples / 4.0) - 1;
                h1++) {

            boolean weNeedToProcessMoreTheCurrentLoop = true;

            for (int h2 = 3 * numberOfSamples / 4;
                    h2 < numberOfSamples
                    && weNeedToProcessMoreTheCurrentLoop;
                    h2++) {

                int currentWindowSize =
                        2 * (h2 - h1 + 1);

                if (currentWindowSize < numberOfSamples) {
                    continue;
                }

                double numerator;

                if (h1 == 0) {

                    numerator = prefixSum2[h2];

                } else {

                    numerator =
                            prefixSum2[h2] - prefixSum2[h1 - 1];
                }

                double currentO =
                        numerator / totalSumE;

                if (currentO < bestCandidate.globalMinO) {

                    bestCandidate.globalMinO = currentO;

                    bestCandidate.bestH1 = h1;
                    bestCandidate.bestH2 = h2;

                    bestCandidate.bestSolIdx = solutionIndex;

                    bestCandidate.bestAlphas =
                            currentAlphas.clone();

                    bestCandidate.bestBetas =
                            currentBetas.clone();

                    bestCandidate.bestGammas =
                            currentGammas.clone();

                    saveBestSolutionToResults(
                            bestCandidate.bestAlphas,
                            bestCandidate.bestBetas,
                            bestCandidate.bestGammas,
                            bestCandidate.globalMinO,
                            false);

                    weNeedToProcessMoreTheCurrentLoop = false;
                }
            }
        }
    }

    // ============================================================
    // RESULT WRITING -- RETAINED
    // ============================================================

    private void saveBestSolutionToResults(
            float[] bestAlphas,
            float[] bestBetas,
            float[] bestGammas,
            double objectiveValue,
            boolean finalizeCurrentResult) {

        int K = bestAlphas.length;

        int totalParams = 3 * K;

        float[] currentResult = new float[totalParams];

        int pIdx = 0;

        // Preserve the original result-row ordering.
        for (int j = 0; j < K; j++) {

            currentResult[pIdx++] = bestAlphas[j];
            currentResult[pIdx++] = bestBetas[j];
            currentResult[pIdx++] = bestGammas[j];
        }

        if (finalizeCurrentResult) {
            allFileResults.add(currentResult);
        }

        List<float[]> rowsToWrite =
                new ArrayList<>(allFileResults);

        if (!finalizeCurrentResult) {
            rowsToWrite.add(currentResult);
        }

        String filename = "OptimizationResults.csv";

        java.io.File file = new java.io.File(filename);

        double[] centralBaselines =
                new double[totalParams];

        int bIdx = 0;

        for (int j = 0; j < K; j++) {

            centralBaselines[bIdx++] = centralAlphas[j];
            centralBaselines[bIdx++] = centralBetas[j];
            centralBaselines[bIdx++] = centralGammas[j];
        }

        double[] columnSums =
                new double[totalParams];

        double[] columnSumSquaredDeviations =
                new double[totalParams];

        double[] columnSumdDeviations =
                new double[totalParams];

        try (java.io.FileWriter fw =
                     new java.io.FileWriter(file, false);

             java.io.PrintWriter pw =
                     new java.io.PrintWriter(fw)) {

            StringBuilder sbHeaders =
                    new StringBuilder();

            for (int j = 0; j < K; j++) {
                sbHeaders.append("alpha").append(j).append(",");
            }

            for (int j = 0; j < K; j++) {
                sbHeaders.append("beta").append(j).append(",");
            }

            for (int j = 0; j < K; j++) {

                sbHeaders.append("gamma").append(j);

                if (j < K - 1) {
                    sbHeaders.append(",");
                }
            }

            pw.println(sbHeaders.toString());

            for (float[] rowParams : rowsToWrite) {

                for (int col = 0; col < totalParams; col++) {

                    pw.printf("%f", rowParams[col]);

                    if (col < totalParams - 1) {
                        pw.print(",");
                    }

                    double val = rowParams[col];

                    columnSums[col] += val;

                    double deviation =
                            val - centralBaselines[col];

                    columnSumSquaredDeviations[col] +=
                            Math.pow(deviation, 2);

                    columnSumdDeviations[col] += deviation;
                }

                pw.println();
            }

            for (int col = 0;
                    col < totalParams - 1;
                    col++) {
                pw.print(",");
            }

            pw.println();

            if (pw.checkError()) {

                System.err.println(
                        "WARNING: An error occurred while writing "
                        + "OptimizationResults.csv. "
                        + "The next improvement will attempt to save again.");
            }

        } catch (java.io.IOException e) {

            System.err.println(
                    "Could not update OptimizationResults.csv. "
                    + "Make sure the file is not open in Excel. "
                    + "The next improvement will attempt to save again. "
                    + e.getMessage());
        }
    }

    // ============================================================
    // ORIGINAL LINEAR SYSTEM SOLVER
    // ============================================================

    public static float[] solveTheSystem(
            DecompositionSolver solver,
            double[] bdata) {

        RealVector b = new ArrayRealVector(bdata);

        RealVector solution = solver.solve(b);

        float[] solu =
                new float[solution.getDimension()];

        for (int i = 0;
                i < solution.getDimension();
                i++) {

            solu[i] =
                    (float) solution.getEntry(i);
        }

        return solu;
    }

    @Deprecated
    public void findGlobalMinimumOOptimized2(int experimentNumber) {

        System.out.println(
                "Candidate evaluation has already been performed "
                + "by establishTheSystemOfEquationsAndSolve2().");
    }

    public static float truncate(float number, int precision) {

        double prec = Math.pow(10, precision);

        int integerPart = (int) number;

        float fractionalPart = number - integerPart;

        fractionalPart *= prec;

        int fractPart = (int) fractionalPart;

        fractionalPart =
                (float) integerPart
                + fractPart / (float) prec;

        return (float) fractionalPart;
    }

    @Deprecated
    public void emptyTheListOfParameters(int experimentNumber) {
        // There are no candidate lists to clear
        // in the streaming implementation.
    }

    public static int[] getTheParametersFromInput() {

        int[] params = new int[3];

        Scanner input = new Scanner(System.in);

        System.out.println(
                "How many samples per data file is desired?");

        params[0] = input.nextInt();

        System.out.println(
                "How many data files would you like to be generated?");

        params[1] = input.nextInt();

        System.out.println(
                "Which experiment would you like to launch?");

        params[2] = input.nextInt();

        return params;
    }
}
