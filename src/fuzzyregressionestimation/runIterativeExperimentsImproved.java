package fuzzyregressionestimation;

import java.io.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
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

public class runIterativeExperimentsImproved {

    private final int numberOfSamples; // = NumberOfRowsOfDataFile
    private final int numberOfUnknownParameters; //i.e. number of Alpha_i's (Beta_is, Gamma_i's)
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
//    private static float outlierFactor;
    private static float[] centralAlphas;
    private static float[] centralBetas;
    private static float[] centralGammas;
    private static List<List<Float>> alphaParameters;
    private static List<List<Float>> betaParameters;
    private static List<List<Float>> gammaParameters;
    private static final java.util.List<float[]> allFileResults = new java.util.ArrayList<>();
    static float[][] matrixOfData;

    // Only the best candidate is retained during exhaustive enumeration.
    private static final class BestCandidate {
        double globalMinO = Double.MAX_VALUE;
        long bestSolIdx = -1;
        float[] bestAlphas;
        float[] bestBetas;
        float[] bestGammas;
    }

    // Rows with identical independent-variable values share one coefficient group.
    private static final class CoefficientRowGroup {
        final float[] coefficients;
        final List<Integer> originalRowIndices = new ArrayList<>();

        CoefficientRowGroup(float[] coefficients) {
            this.coefficients = coefficients.clone();
        }
    }

    public runIterativeExperimentsImproved(int experimentNumber, int n, int NUMBER_OF_GENERATED_INSTANCES, int numberOfKnownParameters, int numberOfUnknownParameters) {
        numberOfSamples = n;
        this.NUMBER_OF_GENERATED_INSTANCES = NUMBER_OF_GENERATED_INSTANCES;
        this.numberOfKnownParameters = numberOfKnownParameters;
        this.numberOfUnknownParameters = numberOfUnknownParameters;
        alphaParameters = new ArrayList<>(numberOfUnknownParameters);
        betaParameters = new ArrayList<>(numberOfUnknownParameters);
        for (int i = 0; i < numberOfUnknownParameters; i++) {
            alphaParameters.add(new ArrayList<>());
            betaParameters.add(new ArrayList<>());
        }
        if (experimentNumber == 1) {
            matrixOfData = new float[n][numberOfKnownParameters];
            centralAlphas = new float[numberOfUnknownParameters];
            centralBetas = new float[numberOfUnknownParameters];
            centralGammas = new float[numberOfUnknownParameters];
            centralAlphas[0] = 10.0f;
            centralAlphas[1] = 3.0f;
            centralBetas[0] = -15.0f;
            centralBetas[1] = 0.1f;
            centralGammas[0] = -40.0f;
            centralGammas[1] = 0.2f;
            gammaParameters = new ArrayList<>(numberOfUnknownParameters);
            for (int i = 0; i < numberOfUnknownParameters; i++) {
                gammaParameters.add(new ArrayList<>());
            }
        } else if (experimentNumber == 2) {
            matrixOfData = new float[n][numberOfKnownParameters - 1];    //I substract 1, because the last two columns in this case are identical
            centralAlphas = new float[numberOfUnknownParameters];
            centralBetas = new float[numberOfUnknownParameters];
            for (int r = 0; r < numberOfUnknownParameters; r++) {
                centralAlphas[r] = 1.0f;
            }
            centralBetas[0] = 0.0f;
            for (int r = 1; r < numberOfUnknownParameters - 1; r++) {
                centralBetas[r] = 0.1f;
            }
            centralBetas[numberOfUnknownParameters - 1] = 1.0f;
        }
        for (int i = 0; i < n; i++) {
            matrixOfData[i][0] = 1.0f;
        }
    }

    public static void main(String[] args) throws IOException {
        String directory = Config.getDirectory();
        if (!new File(directory).isDirectory()) {
            System.err.println("The folder written in directory.txt does not exist: " + directory);
            return;
        }
        int n;
        int NUMBER_OF_GENERATED_INSTANCES;
        int experimentNumber;
        int[] params = getTheParametersFromInput();
        n = params[0];
        NUMBER_OF_GENERATED_INSTANCES = params[1];
        experimentNumber = params[2];

//        n = 10;
//        NUMBER_OF_GENERATED_INSTANCES = 10;
//        experimentNumber = 2;
        int numberOfKnownParameters = 0;
        int numberOfUnknownParameters = 0;
        if (experimentNumber == 1) {
            numberOfKnownParameters = 5;
            numberOfUnknownParameters = 2;
        }
        if (experimentNumber == 2) {
            numberOfKnownParameters = 9;
            numberOfUnknownParameters = 6;
        }
        runIterativeExperiments A = new runIterativeExperiments(experimentNumber, n, NUMBER_OF_GENERATED_INSTANCES, numberOfKnownParameters, numberOfUnknownParameters);
        A.deletedEveryExistingExcelFileInTheDirectory(directory);
        A.launchTheEntireExperiment(experimentNumber);
    }

    public void deletedEveryExistingExcelFileInTheDirectory(String directory) {
        File folder = new File(directory);
        File[] files
                = folder.listFiles((dir, name)
                        -> name.toLowerCase().endsWith(".xls")
                        || name.toLowerCase().endsWith(".xls")
                        || name.toLowerCase().endsWith(".csv"));

        if (files != null) {
            for (File file : files) {
                if (!file.delete()) {
                    System.out.println("Could not delete: " + file.getName());
                }
            }
        }
    }

    public void launchTheEntireExperiment(int experimentNumber) throws FileNotFoundException, IOException {
        allFileResults.clear(); // start with no collected rows
        generateDataDependingOnTheExperiment(experimentNumber);
        String dataName;
        for (int r = 0; r < NUMBER_OF_GENERATED_INSTANCES; r++) {
            dataName = "generatedData" + r + ".xls";
            runExperimentsOverThisData(dataName, experimentNumber, getNumberOfUnknownParameters());
            System.out.println("got rid of running experiments on instance " + r);
        }
    }

    public void generateDataDependingOnTheExperiment(int experimentNumber) {
        if (experimentNumber == 1) {
            Scanner input = new Scanner(System.in);
            float outlierFactor;
            System.out.println("What is your outlier factor?");
            outlierFactor = input.nextFloat();
            CreateDataInExcelFile2Parameters L1 = new CreateDataInExcelFile2Parameters();
            for (int q = 0; q < numberOfGeneratedInstances(); q++) {
                L1.generateDataOfExperiment1(q, getNumberOfSamples(), outlierFactor);
            }
        } else if (experimentNumber == 2) {
            CreateDataInExcelFile5Parameters L2 = new CreateDataInExcelFile5Parameters();
            Scanner input = new Scanner(System.in);
            float outlierFactor;
            System.out.println("What is your outlier factor?");
            outlierFactor = input.nextFloat();
            for (int q = 0; q < numberOfGeneratedInstances(); q++) {
                int numberOfOkSamples = (int) (outlierFactor * getNumberOfSamples());
                L2.generateDataOfExperiment2(q, getNumberOfSamples(), numberOfOkSamples);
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

    public void runExperimentsOverThisData(String dataName, int experimentNumber, int numberOfUnknownParameters) {
        try {
            if (experimentNumber == 1) {
                developTheMatrixOfData(dataName, experimentNumber);
            } else {
                developTheMatrixOfData3(dataName);
            }
            int indexOfRightvestorInDataFile = 2;
            if (experimentNumber == 2) {
                indexOfRightvestorInDataFile = 6;
            }
            establishTheSystemOfEquationsAndSolve2(
                    experimentNumber, numberOfUnknownParameters,
                    indexOfRightvestorInDataFile);
        } catch (IOException e) {
            System.err.println("Could not read data file " + dataName + " : " + e);
        }

    }

    public void developTheMatrixOfData3(String dataName) throws FileNotFoundException, IOException {
        int rowIndex = 0;

        try (FileInputStream fis = new FileInputStream(new File(Config.getDirectory() + dataName)); HSSFWorkbook wb = new HSSFWorkbook(fis)) {

            HSSFSheet sheet = wb.getSheetAt(0);

            for (Row row : sheet) {
                // Set first column to 1
                //    matrixOfData[rowIndex][0] = 1.0f;

                // Get total columns in Excel row
                int totalColumns = row.getLastCellNum();

                // Read from column 1 (Excel column 0) up to totalColumns-2 (skip last)
                for (int excelCol = 0; excelCol < totalColumns - 1; excelCol++) {
                    Cell cell = row.getCell(excelCol);
                    if (cell != null) {
                        // Matrix column = excelCol + 1 (because matrix[0] is the "1" column)
                        matrixOfData[rowIndex][excelCol + 1] = truncate((float) cell.getNumericCellValue(), 2);
                    }
                }

                rowIndex++;
                if (rowIndex >= getNumberOfSamples()) {
                    break;
                }
            }
        }
    }

    public void developTheMatrixOfData(String dataName, int experimentNumber) throws FileNotFoundException, IOException {
        int i;
//        for (i = 0; i < n; i++) {
//            matrixOfData[i][0] = 1.0f;
//        }
        i = 0;
        int j;
        FileInputStream fis = new FileInputStream(new File(Config.getDirectory() + dataName));
        HSSFWorkbook wb = new HSSFWorkbook(fis);
        HSSFSheet sheet = wb.getSheetAt(0);
        for (Row row : sheet) {
            j = 1;
            for (Cell cell : row) {
                matrixOfData[i][j] = truncate((float) cell.getNumericCellValue(), 2);
                j++;
            }
            i++;
        }
    }

    public void createNewColumnsOfExcelOutputFile(
            int experimentNumber, int numberOfUnknownParameters,
            int whichParameter, int dimensionOfRightvestorInDataFile) {
        establishTheSystemOfEquationsAndSolve2(
                experimentNumber, numberOfUnknownParameters,
                dimensionOfRightvestorInDataFile);
    }

    // ============================================================
    // GROUPED EXHAUSTIVE ENUMERATION
    // Identical coefficient rows share one matrix and one QR solve.
    // Every distinct response-row choice is still evaluated.
    // ============================================================
    public void establishTheSystemOfEquationsAndSolve2(
            int experimentNumber, int numberOfUnknownParameters,
            int dimensionOfRightvestorInDataFile) {

        if (experimentNumber != 1 && experimentNumber != 2) {
            throw new IllegalArgumentException("Experiment number must be 1 or 2.");
        }

        BestCandidate best = new BestCandidate();
        List<CoefficientRowGroup> groups =
                createCoefficientGroups(numberOfUnknownParameters);

        System.out.println("Original observations: " + numberOfSamples);
        System.out.println("Distinct coefficient groups: " + groups.size());

        if (groups.size() < numberOfUnknownParameters) {
            System.out.println("Not enough distinct coefficient groups.");
            return;
        }

        CoefficientRowGroup[] selected =
                new CoefficientRowGroup[numberOfUnknownParameters];
        long[] counters = new long[3];

        enumerateCoefficientGroupCombinations(
                groups, selected, 0, 0, experimentNumber,
                numberOfUnknownParameters, dimensionOfRightvestorInDataFile,
                best, counters);

        System.out.println("Coefficient-group combinations examined: " + counters[0]);
        System.out.println("Nonsingular coefficient matrices: " + counters[1]);
        System.out.println("Response combinations evaluated: " + counters[2]);

        if (best.bestSolIdx < 0) {
            System.out.println("No candidate produced a valid objective value; no result was written.");
            return;
        }

        System.out.println("Best solution number: " + best.bestSolIdx
                + "; objective = " + best.globalMinO);
        saveBestSolutionToResults(best, experimentNumber);
    }

    private List<CoefficientRowGroup> createCoefficientGroups(
            int numberOfUnknownParameters) {
        Map<String, CoefficientRowGroup> map = new LinkedHashMap<>();
        for (int row = 0; row < numberOfSamples; row++) {
            float[] coefficients = new float[numberOfUnknownParameters - 1];
            StringBuilder key = new StringBuilder();
            for (int col = 1; col < numberOfUnknownParameters; col++) {
                float value = matrixOfData[row][col];
                coefficients[col - 1] = value;
                key.append(Float.floatToIntBits(value)).append('_');
            }
            String k = key.toString();
            CoefficientRowGroup group = map.get(k);
            if (group == null) {
                group = new CoefficientRowGroup(coefficients);
                map.put(k, group);
            }
            group.originalRowIndices.add(row);
        }
        return new ArrayList<>(map.values());
    }

    private void enumerateCoefficientGroupCombinations(
            List<CoefficientRowGroup> groups,
            CoefficientRowGroup[] selected, int depth, int start,
            int experimentNumber, int numberOfUnknownParameters,
            int dimensionOfRightvestorInDataFile,
            BestCandidate best, long[] counters) {

        if (depth == numberOfUnknownParameters) {
            counters[0]++;
            double[][] A = new double[numberOfUnknownParameters][numberOfUnknownParameters];
            for (int eq = 0; eq < numberOfUnknownParameters; eq++) {
                A[eq][0] = 1.0;
                for (int var = 1; var < numberOfUnknownParameters; var++) {
                    A[eq][var] = selected[eq].coefficients[var - 1];
                }
            }

            // This separate exact checker leaves the existing MatrixUtils class untouched.
            if (ExactMatrixUtils.isSingular(A)) {
                return;
            }
            counters[1]++;

            DecompositionSolver solver = new QRDecomposition(
                    new Array2DRowRealMatrix(A)).getSolver();
            enumerateResponseCombinations(
                    selected, 0, new double[numberOfUnknownParameters],
                    new double[numberOfUnknownParameters],
                    experimentNumber == 1 ? new double[numberOfUnknownParameters] : null,
                    solver, experimentNumber, dimensionOfRightvestorInDataFile,
                    best, counters);
            return;
        }

        int remaining = numberOfUnknownParameters - depth;
        for (int i = start; i <= groups.size() - remaining; i++) {
            selected[depth] = groups.get(i);
            enumerateCoefficientGroupCombinations(
                    groups, selected, depth + 1, i + 1, experimentNumber,
                    numberOfUnknownParameters, dimensionOfRightvestorInDataFile,
                    best, counters);
        }
    }

    private void enumerateResponseCombinations(
            CoefficientRowGroup[] selected, int depth,
            double[] B, double[] C, double[] D,
            DecompositionSolver solver, int experimentNumber,
            int dimensionOfRightvestorInDataFile,
            BestCandidate best, long[] counters) {

        if (depth == selected.length) {
            long solutionIndex = counters[2]++;
            float[] alpha = solveTheSystem(solver, B);
            float[] beta = solveTheSystem(solver, C);
            float[] gamma = experimentNumber == 1 ? solveTheSystem(solver, D) : null;
            evaluateCandidateAndUpdateBest(
                    alpha, beta, gamma, solutionIndex, experimentNumber, best);
            return;
        }

        for (int rowIndex : selected[depth].originalRowIndices) {
            float[] row = matrixOfData[rowIndex];
            B[depth] = row[dimensionOfRightvestorInDataFile];
            C[depth] = row[dimensionOfRightvestorInDataFile + 1];
            if (experimentNumber == 1) {
                D[depth] = row[dimensionOfRightvestorInDataFile + 2];
            }
            enumerateResponseCombinations(
                    selected, depth + 1, B, C, D, solver, experimentNumber,
                    dimensionOfRightvestorInDataFile, best, counters);
        }
    }

    private void evaluateCandidateAndUpdateBest(
            float[] alphas, float[] betas, float[] gammas,
            long solutionIndex, int experimentNumber, BestCandidate best) {

        int M = matrixOfData[0].length;
        int numX = experimentNumber == 1 ? M - 3 : M - 2;
        double[] E = new double[numberOfSamples];
        float[] sortedE = new float[numberOfSamples];
        float[] prefixSum = new float[numberOfSamples];

        for (int i = 0; i < numberOfSamples; i++) {
            float sumAlphaX = 0.0f, sumBetaX = 0.0f, sumGammaX = 0.0f;
            float[] row = matrixOfData[i];
            for (int j = 0; j < numX; j++) {
                float xVal = row[j];
                sumAlphaX += alphas[j] * xVal;
                sumBetaX += betas[j] * xVal;
                if (experimentNumber == 1) {
                    sumGammaX += gammas[j] * xVal;
                }
            }
            if (experimentNumber == 1) {
                E[i] = (float) (Math.abs(row[numX] - sumAlphaX)
                        + 0.5 * Math.abs(row[numX + 1] - sumBetaX)
                        + 0.5 * Math.abs(row[numX + 2] - sumGammaX));
            } else {
                E[i] = (float) (Math.abs(row[numX] - sumAlphaX)
                        + Math.abs(row[numX + 1] - sumBetaX));
            }
        }

        Integer[] sortedIndices = new Integer[numberOfSamples];
        for (int i = 0; i < numberOfSamples; i++) sortedIndices[i] = i;
        Arrays.sort(sortedIndices, Comparator.comparingDouble(i -> E[i]));

        float previousSum = 0.0f;
        for (int i = 0; i < numberOfSamples; i++) {
            sortedE[i] = (float) E[sortedIndices[i]];
            prefixSum[i] = previousSum + sortedE[i];
            previousSum += sortedE[i];
        }
        double totalSumE = prefixSum[numberOfSamples - 1];
        if (totalSumE < 1e-12) return;

        for (int h1 = 0; h1 < Math.ceil(numberOfSamples / 4.0) - 1; h1++) {
            boolean processMore = true;
            for (int h2 = 3 * numberOfSamples / 4;
                    h2 < numberOfSamples && processMore; h2++) {
                int currentWindowSize = 2 * (h2 - h1 + 1);
                if (currentWindowSize < numberOfSamples) continue;
                double numerator = h1 == 0 ? prefixSum[h2]
                        : prefixSum[h2] - prefixSum[h1 - 1];
                double currentO = numerator / totalSumE;
                if (currentO < best.globalMinO) {
                    best.globalMinO = currentO;
                    best.bestSolIdx = solutionIndex;
                    best.bestAlphas = alphas.clone();
                    best.bestBetas = betas.clone();
                    if (experimentNumber == 1) best.bestGammas = gammas.clone();
                    processMore = false;
                }
            }
        }
    }

    // Keep the original CSV column ordering and summary rows.
    private void saveBestSolutionToResults(BestCandidate best, int experimentNumber) {
        int K = best.bestAlphas.length;
        int totalParams = experimentNumber == 1 ? 3 * K : 2 * K;
        float[] result = new float[totalParams];
        int p = 0;
        for (int j = 0; j < K; j++) result[p++] = best.bestAlphas[j];
        for (int j = 0; j < K; j++) result[p++] = best.bestBetas[j];
        if (experimentNumber == 1) {
            for (int j = 0; j < K; j++) result[p++] = best.bestGammas[j];
        }
        allFileResults.add(result);

        int instancesDone = allFileResults.size();
        double[] baselines = new double[totalParams];
        int b = 0;
        for (int j = 0; j < K; j++) baselines[b++] = centralAlphas[j];
        for (int j = 0; j < K; j++) baselines[b++] = centralBetas[j];
        if (experimentNumber == 1) {
            for (int j = 0; j < K; j++) baselines[b++] = centralGammas[j];
        }
        double[] sums = new double[totalParams];
        double[] squaredDeviations = new double[totalParams];
        double[] deviations = new double[totalParams];

        File file = new File("OptimizationResults.csv");
        try (PrintWriter pw = new PrintWriter(new FileWriter(file, false))) {
            StringBuilder header = new StringBuilder();
            for (int j = 0; j < K; j++) header.append("alpha").append(j).append(',');
            for (int j = 0; j < K; j++) header.append("beta").append(j)
                    .append(experimentNumber == 2 && j == K - 1 ? "" : ",");
            if (experimentNumber == 1) {
                for (int j = 0; j < K; j++) {
                    header.append("gamma").append(j);
                    if (j < K - 1) header.append(',');
                }
            }
            pw.println(header);

            for (float[] row : allFileResults) {
                for (int col = 0; col < totalParams; col++) {
                    if (col > 0) pw.print(',');
                    pw.printf("%f", row[col]);
                    double value = row[col];
                    sums[col] += value;
                    double deviation = value - baselines[col];
                    squaredDeviations[col] += deviation * deviation;
                    deviations[col] += deviation;
                }
                pw.println();
            }
            for (int col = 0; col < totalParams; col++) {
                if (col > 0) pw.print(',');
            }
            pw.println();
            for (int col = 0; col < totalParams; col++) {
                if (col > 0) pw.print(',');
                pw.printf("%f", sums[col] / instancesDone);
            }
            pw.println();
            for (int col = 0; col < totalParams; col++) {
                if (col > 0) pw.print(',');
                pw.printf("%f", squaredDeviations[col] / instancesDone);
            }
            pw.println();
            for (int col = 0; col < totalParams; col++) {
                if (col > 0) pw.print(',');
                pw.printf("%f", deviations[col] / instancesDone);
            }
            pw.println();
        } catch (IOException e) {
            System.err.println("Could not write OptimizationResults.csv (is it open in Excel? close it): " + e.getMessage());
        }
    }

    // Candidate evaluation now happens during grouped enumeration.
    @Deprecated
    public void findGlobalMinimumOOptimized2(int experimentNumber) {
        System.out.println("Candidate evaluation has already been performed by establishTheSystemOfEquationsAndSolve2().");
    }

    // The solver is supplied by the caller so the same QR decomposition
    // can be reused for all right-hand sides associated with the same A.
    public static float[] solveTheSystem(DecompositionSolver solver, double[] bdata) {
        RealVector b = new ArrayRealVector(bdata);
        RealVector solution = solver.solve(b);
        float[] solu = new float[solution.getDimension()];
        //      System.out.println("Solution:");
        for (int i = 0; i < solution.getDimension(); i++) {
            solu[i] = (float) solution.getEntry(i);
        }
        return solu;
    }



    public static float truncate(float number, int precision) {

        double prec = Math.pow(10, precision);
        int integerPart = (int) number;
        float fractionalPart = number - integerPart;
        fractionalPart *= prec;
        int fractPart = (int) fractionalPart;
        fractionalPart = (float) (integerPart) + (fractPart) / (float) prec;
        return (float) fractionalPart;
    }

    public void emptyTheListOfParameters(int experimentNumber) {
        alphaParameters.clear();
        betaParameters.clear();
        if (experimentNumber == 1) {
            gammaParameters.clear();
        }
        alphaParameters = new ArrayList<>(numberOfUnknownParameters);
        betaParameters = new ArrayList<>(numberOfUnknownParameters);
        for (int i = 0; i < numberOfUnknownParameters; i++) {
            alphaParameters.add(new ArrayList<>());
            betaParameters.add(new ArrayList<>());
        }
        if (experimentNumber == 1) {
            gammaParameters = new ArrayList<>(numberOfUnknownParameters);
            for (int i = 0; i < numberOfUnknownParameters; i++) {
                gammaParameters.add(new ArrayList<>());
            }
        }
    }

    public static int[] getTheParametersFromInput() {
        int[] params = new int[3];
        Scanner input = new Scanner(System.in);
        System.out.println("How many samples per data file is desired?");
        params[0] = input.nextInt();
        System.out.println("How many data files would you like to be generated?");
        params[1] = input.nextInt();
        System.out.println("Which experiment would you like to launch?");
        params[2] = input.nextInt();
        return params;
    }
}
