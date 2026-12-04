package fuzzyregressionestimation;

import java.io.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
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

public class runIterativeExperiments3 {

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
    // EXPERIMENT 2 ONLY: if the number of possible row combinations is larger than this number,
    // this many randomly chosen combinations are tried instead of all of them.
    // (If the number of possible combinations is smaller, everything is tried exactly as before.)
    // Change this number to trade accuracy for speed and memory.
    private static final long MAX_COMBINATIONS_TO_TRY = 1_000_000L;
    private static final java.util.Random sampler = new java.util.Random();
    static float[][] matrixOfData;
   // private static final String DATA_FILE_NAME = "ShanghaiData-normalized.xls";
    private static final String DATA_FILE_NAME = "ShanghaiData-normalized-10.xls";

    public runIterativeExperiments3(int experimentNumber, int n, int NUMBER_OF_GENERATED_INSTANCES, int numberOfKnownParameters, int numberOfUnknownParameters) {
        numberOfSamples = n;
        this.NUMBER_OF_GENERATED_INSTANCES = NUMBER_OF_GENERATED_INSTANCES;
        this.numberOfKnownParameters = numberOfKnownParameters;
        this.numberOfUnknownParameters = numberOfUnknownParameters;
        alphaParameters = new ArrayList<>(numberOfUnknownParameters);
        betaParameters = new ArrayList<>(numberOfUnknownParameters);
        gammaParameters = new ArrayList<>(numberOfUnknownParameters);
        for (int i = 0; i < numberOfUnknownParameters; i++) {
            alphaParameters.add(new ArrayList<>());
            betaParameters.add(new ArrayList<>());
            gammaParameters.add(new ArrayList<>());
        }
        matrixOfData = new float[n][numberOfKnownParameters];
        centralAlphas = new float[numberOfUnknownParameters];
        centralBetas = new float[numberOfUnknownParameters];
        centralGammas = new float[numberOfUnknownParameters];
/*
        float[][] paperTable2 = {
            {7.72f, 13.01f, 23.89f}, // x0
            {468.16f, 709.72f, 805.62f}, // x1
            {-26.15f, -20.12f, -14.97f}, // x2
            {-45.65f, -34.11f, -27.52f}, // x3
            {-28.97f, -25.7f, -24.9f}, // x4
            {664.92f, 879.19f, 1034.69f}, // x5
            {-9.52f, -7.65f, -4.59f}}; // x6                   
        for (int j = 0; j < numberOfUnknownParameters; j++) {
            centralAlphas[j] = paperTable2[j][1];                    // alpha = centre
            centralBetas[j] = paperTable2[j][1] - paperTable2[j][0]; // beta  = centre - left
            centralGammas[j] = paperTable2[j][2] - paperTable2[j][1]; // gamma = right - centre
        }
*/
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
        int numberOfKnownParameters = 10;
        int numberOfUnknownParameters = 7;
        runIterativeExperiments3 A = new runIterativeExperiments3(experimentNumber, n, NUMBER_OF_GENERATED_INSTANCES, numberOfKnownParameters, numberOfUnknownParameters);
        A.runExperimentsOverThisData(DATA_FILE_NAME, experimentNumber, numberOfUnknownParameters);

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
        //    generateDataDependingOnTheExperiment(experimentNumber);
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

            developTheMatrixOfData3(dataName);

            int indexOfRightvestorInDataFile = 7;
            establishTheSystemOfEquationsAndSolve2(experimentNumber, numberOfUnknownParameters, indexOfRightvestorInDataFile);
            //    betaParameters = establishTheSystemOfEquationsAndSolve2(experimentNumber, numberOfUnknownParameters, indexOfRightvestorInDataFile + 1);
            //    if (experimentNumber == 1) {
            //        gammaParameters = establishTheSystemOfEquationsAndSolve2(experimentNumber, numberOfUnknownParameters, indexOfRightvestorInDataFile + 2);
            //    }
            findGlobalMinimumOOptimized2(experimentNumber);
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
                for (int excelCol = 0; excelCol < totalColumns; excelCol++) {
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
        //    System.out.print("fjuif");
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

    public void createNewColumnsOfExcelOutputFile(int experimentNumber, int numberOfUnknownParameters, int whichParameter, int dimensionOfRightvestorInDataFile) {
        establishTheSystemOfEquationsAndSolve2(experimentNumber, numberOfUnknownParameters, dimensionOfRightvestorInDataFile);
        if ((experimentNumber == 1 && dimensionOfRightvestorInDataFile > numberOfUnknownParameters + 1)
                || (experimentNumber == 2 && dimensionOfRightvestorInDataFile > numberOfUnknownParameters)) {
            findGlobalMinimumOOptimized2(experimentNumber);

        }
    }

    public void establishTheSystemOfEquationsAndSolve2(int experimentNumber, int numberOfUnknownParameters, int dimensionOfRightvestorInDataFile) {

        // =====================================================
        // ONE-SHOT CONFIGURATION: INITIALIZE TARGET PARAMETER TRACKS
        // =====================================================
        // This replaces 'allOneOfAlphaOrBetaOrGammaSolutions'. 
        // It creates a row container for each individual parameter group.
        //    List<List<Float>> solutionsCorrespondingToTheParameters = new ArrayList<>(numberOfUnknownParameters);
        //    for (int i = 0; i < numberOfUnknownParameters; i++) {
        //        solutionsCorrespondingToTheParameters.add(new ArrayList<>());
        //    }
        // =====================================================
        // INITIAL COMBINATION & TRACKING CACHE
        // =====================================================
        int[] comb = new int[numberOfUnknownParameters];
        int[] lastUsedRowIndex = new int[numberOfUnknownParameters];

        for (int i = 0; i < numberOfUnknownParameters; i++) {
            comb[i] = i;
            lastUsedRowIndex[i] = -1;
        }

        // =====================================================
        // PERSISTENT SYSTEM MATRICES (DOUBLE-BASED AS ORIGINAL)
        // =====================================================
        double[][] A = new double[numberOfUnknownParameters][numberOfUnknownParameters];
        double[] B = new double[numberOfUnknownParameters];
        double[] C = new double[numberOfUnknownParameters];
        double[] D = new double[numberOfUnknownParameters];

        float[] alphaSolution;
        float[] betaSolution;
        float[] gammaSolution = null;

        // OPTIMIZATION: Set the first column entries to 1.0 EXACTLY ONCE
        for (int eq = 0; eq < numberOfUnknownParameters; eq++) {
            A[eq][0] = 1.0;
        }

        // Decide whether to try all combinations or only a random sample of them
//        int nSamples = getNumberOfSamples();
//        double totalCombinations = 1.0;
//        for (int i = 0; i < numberOfUnknownParameters; i++) {
//            totalCombinations = totalCombinations * (nSamples - i) / (i + 1);
//        }
//        boolean sampleRandomly = (experimentNumber == 2) && totalCombinations > MAX_COMBINATIONS_TO_TRY;
//        long combinationsTried = 0;
//        int[] pool = new int[nSamples];
//        for (int i = 0; i < nSamples; i++) {
//            pool[i] = i;
//        }
        int counter_of_systems_of_equations_solver_or_not = 0;
        while (true) {
            counter_of_systems_of_equations_solver_or_not++;
            // Random sampling: choose numberOfUnknownParameters distinct rows at random
//            if (sampleRandomly) {
//                for (int i = 0; i < numberOfUnknownParameters; i++) {
//                    int j = i + sampler.nextInt(nSamples - i);
//                    int tmp = pool[i];
//                    pool[i] = pool[j];
//                    pool[j] = tmp;
//                    comb[i] = pool[i];
//                }
//            }
            // =================================================
            // BUILD A AND B (WITH FIRST COLUMN SKIP & DELTA CHECKS)
            // =================================================
            for (int eq = 0; eq < numberOfUnknownParameters; eq++) {
                int rowIndex = comb[eq];

                // If this row slot hasn't changed, skip entirely
                if (rowIndex == lastUsedRowIndex[eq]) {
                    continue;
                }

                float[] sourceRow = matrixOfData[rowIndex];

                // OPTIMIZATION: Skip column 0 entirely! 
                for (int var = 1; var < numberOfUnknownParameters; var++) {
                    A[eq][var] = (double) sourceRow[var];
                }

                // Fill Right Hand Side vector
                B[eq] = (double) sourceRow[dimensionOfRightvestorInDataFile];
                C[eq] = (double) sourceRow[dimensionOfRightvestorInDataFile + 1];
                D[eq] = (double) sourceRow[dimensionOfRightvestorInDataFile + 2];
                // Mark this slot as updated
                lastUsedRowIndex[eq] = rowIndex;
            }

            // =================================================
            // SOLVE SYSTEM & DIRECT DEPOSITION
            // =================================================
            if (!MatrixUtils.isSingular(A)) {
                // Decompose A only once for this combination of rows.
                RealMatrix matrixA = new Array2DRowRealMatrix(A);
                DecompositionSolver solver = new QRDecomposition(matrixA).getSolver();

                // Reuse the same QR decomposition for all three right-hand sides.
                alphaSolution = solveTheSystem(solver, B);
                betaSolution = solveTheSystem(solver, C);
                gammaSolution = solveTheSystem(solver, D);
                System.out.println("The " + counter_of_systems_of_equations_solver_or_not + "'s system created was solved");

                //test
                /*
                float temp = 0.0f;
                for (int j = 0; j < numberOfUnknownParameters; j++) {
                    for (int i = 0; i < numberOfUnknownParameters; i++) {
                        temp += A[j][i] * alphaSolution[i];
                    }
                    System.out.println(temp);
                    System.out.println(B[j]);
                    temp = 0.0f;
                }
                System.out.println();
                for (int j = 0; j < numberOfUnknownParameters; j++) {
                    for (int i = 0; i < numberOfUnknownParameters; i++) {
                        temp += A[j][i] * betaSolution[i];
                    }
                    System.out.println(temp);
                    System.out.println(C[j]);
                    temp = 0.0f;
                }
                System.out.println("---");
                 */
                // ONE-SHOT VERTICAL DEPOSITION:
                // Distribute parameter elements straight into their target tracks.
                // Completely bypasses temporary horizontal float[] array allocations.
                for (int p = 0; p < numberOfUnknownParameters; p++) {
                    //    solutionsCorrespondingToTheParameters.get(p).add(alphaSolution[p]);
                    alphaParameters.get(p).add(alphaSolution[p]);
                    betaParameters.get(p).add(betaSolution[p]);
                    gammaParameters.get(p).add(gammaSolution[p]);
                }
            } else {
                System.out.println("The " + counter_of_systems_of_equations_solver_or_not + "'s system created was singular");
            }

            // =================================================
            // NEXT COMBINATION (Lexicographical Generator)
            // =================================================
//            if (sampleRandomly) {
//                combinationsTried++;
//                if (combinationsTried >= MAX_COMBINATIONS_TO_TRY) {
//                    break;
//                }
//                continue;
//            }
            int pos = numberOfUnknownParameters - 1;

            while (pos >= 0 && comb[pos] == getNumberOfSamples() - numberOfUnknownParameters + pos) {
                pos--;
            }

            if (pos < 0) {
                break;
            }

            comb[pos]++;

            for (int i = pos + 1; i < numberOfUnknownParameters; i++) {
                comb[i] = comb[i - 1] + 1;
            }
        }

        // =====================================================
        // NATIVE IN-PLACE SORTING BEFORE RETURN
        // =====================================================
        // Sort each parameter track cleanly using high-speed native Timsort loops
        //    for (int p = 0; p < numberOfUnknownParameters; p++) {
        //    java.util.Collections.sort(sortedParameters.get(p));
        //    }
        //why would we ever sort here?
/*
        if (experimentNumber == 1) {
            switch (dimensionOfRightvestorInDataFile) {
                case 2 ->
                    alphaParameters = solutionsCorrespondingToTheParameters;
                case 3 ->
                    betaParameters = solutionsCorrespondingToTheParameters;
                case 4 ->
                    gammaParameters = solutionsCorrespondingToTheParameters;
                default -> {
                }
            }
        } else if (experimentNumber == 2) {
            switch (dimensionOfRightvestorInDataFile) {
                case 6 ->
                    alphaParameters = solutionsCorrespondingToTheParameters;
                case 7 -> {
                    betaParameters = solutionsCorrespondingToTheParameters;
                    gammaParameters = betaParameters;
                }
                default -> {
                }
            }
        }
         */
        // Returns the fully isolated, fully sorted lists directly
        //   return solutionsCorrespondingToTheParameters;
    }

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

    public void findGlobalMinimumOOptimized2(int experimentNumber) {
        //    int N = matrixOfData.length;
//        if (N == 0) {
//            return;
//        }

        int M = matrixOfData[0].length;
        int numX = M - 3;

        //    int h1Max = N / 4 - 1;
        //    int minWindowSize = N / 2;
        double globalMinO = Double.MAX_VALUE;
        int bestH1, bestH2, bestSolIdx = -1;

        int numSolutions = alphaParameters.get(0).size();

        float[] currentAlphas = new float[numX];
        float[] currentBetas = new float[numX];
        float[] currentGammas = new float[numX];

        for (int s = 0; s < numSolutions; s++) {
            for (int j = 0; j < numX; j++) {
                currentAlphas[j] = alphaParameters.get(j).get(s);
                currentBetas[j] = betaParameters.get(j).get(s);
                currentGammas[j] = gammaParameters.get(j).get(s);
            }

            double[] E = new double[numberOfSamples];
            //        double[] prefixSum = new double[N + 1];
            double[] prefixSum2 = new double[numberOfSamples];

            //      prefixSum[0] = 0;
// First, compute E values for all i
            // float[] E = new float[N];
            for (int i = 0; i < numberOfSamples; i++) {
                float sumAlphaX = 0, sumBetaX = 0, sumGammaX = 0;
                float[] row = matrixOfData[i];

                for (int j = 0; j < numX; j++) {
                    float xVal = row[j];
                    sumAlphaX += currentAlphas[j] * xVal;
                    sumBetaX += currentBetas[j] * xVal;
                    sumGammaX += currentGammas[j] * xVal;
                }

                //    System.out.println(Math.abs(row[numX] - sumAlphaX));
                //    System.out.println(0.5 * Math.abs(row[numX + 1] - sumBetaX));
                //    System.out.println(0.5 * Math.abs(row[numX + 2] - sumGammaX));
                E[i] = (float) (Math.abs(row[numX] - sumAlphaX) + 0.5 * Math.abs(row[numX + 1] - sumBetaX) + 0.5 * Math.abs(row[numX + 2] - sumGammaX));

            }

// Sort E and get sorted indices
            Integer[] sortedIndices = new Integer[numberOfSamples];
            for (int i = 0; i < numberOfSamples; i++) {
                sortedIndices[i] = i;
            }
            // for (int i = 0; i < N; i++)
            //  System.out.println(E[i]);
            Arrays.sort(sortedIndices, Comparator.comparingDouble(i -> E[i]));

// Build prefixSum based on SORTED E
            float[] sortedE = new float[numberOfSamples];
            //    float[] prefixSum = new float[N + 1];
            //   float[] prefixSum2 = new float[N]; // if you still need this

            float previousErrorSum = 0.0f;
            for (int idx = 0; idx < numberOfSamples; idx++) {
                int originalIndex = sortedIndices[idx];
                sortedE[idx] = (float) E[originalIndex];
                //   prefixSum[idx + 1] = prefixSum[idx] + sortedE[idx];

//                if (idx == 0) {
//                    prefixSum2[idx] = sortedE[idx];
//                } else {
                prefixSum2[idx] = previousErrorSum + sortedE[idx];
                previousErrorSum += sortedE[idx];
                //    }
            }

// Now iterate over SORTED indices
            double totalSumE = prefixSum2[numberOfSamples - 1];
            if (totalSumE < 1e-12) {
                continue;
            }

// IMPORTANT: h1 and h2 now refer to positions in the SORTED array
            for (int h1 = 0; h1 < Math.ceil(numberOfSamples / 4.0) - 1; h1++) {
                boolean weNeedToProcessMoreTheCurrentLoop = true;
                for (int h2 = 3 * numberOfSamples / 4; h2 < numberOfSamples && weNeedToProcessMoreTheCurrentLoop; h2++) {
                    int currentWindowSize = 2 * (h2 - h1 + 1);
                    if (currentWindowSize < numberOfSamples) {
                        continue;
                    }

                    //    double numerator = prefixSum[h2 + 1] - prefixSum[h1];
                    double numerator;
                    if (h1 == 0) {
                        numerator = prefixSum2[h2];
                    } else {
                        numerator = prefixSum2[h2] - prefixSum2[h1 - 1];
                    }

                    double currentO = numerator / totalSumE;

                    if (currentO < globalMinO) {
                        globalMinO = currentO;
                        bestH1 = h1;        // These are now indices in the SORTED array
                        bestH2 = h2;        // These are now indices in the SORTED array
                        bestSolIdx = s;
                        weNeedToProcessMoreTheCurrentLoop = false;
                    }
                }
            }

            // =========================================================================
            // MEMORY-COLLECTOR & SINGLE-SHOT DYNAMIC WRITE ACTION
            // =========================================================================
            //  if (bestSolIdx != -1) {
            if (s + 1 == numSolutions) {
                int K = numX; // Dynamic number of parameters per group
                int totalParams = 0;
                totalParams = 3 * K;
                // Extract all dynamic winning parameters into one row array
                float[] currentResult;
                currentResult = new float[totalParams];
                int pIdx = 0;
                System.out.println("solution number " + bestSolIdx + " gave the best");
                for (int j = 0; j < K; j++) {
                    currentResult[pIdx++] = alphaParameters.get(j).get(bestSolIdx);
                    currentResult[pIdx++] = betaParameters.get(j).get(bestSolIdx);
                    currentResult[pIdx++] = gammaParameters.get(j).get(bestSolIdx);
                }

                // Save row to memory list
                allFileResults.add(currentResult);
            //    emptyTheListOfParameters(experimentNumber);
                // Process file generation on the 10th result load
                // Rewrite the whole result file after EVERY finished instance, so the empty row and the
                // rows below it (averages, MSE, bias) always reflect the instances done so far
                final int instancesDone = allFileResults.size();
                if (instancesDone > 0) {

                    //    if( s + 1 == numSolutions) {
                    String filename = "OptimizationResults.csv";
                    java.io.File file = new java.io.File(filename);

                    // Stitch together your pre-determined, unique baseline lists
                    double[] centralBaselines = new double[totalParams];
                    int bIdx = 0;

                    for (int j = 0; j < K; j++) {
                        centralBaselines[bIdx++] = centralAlphas[j]; // Match to alpha0, alpha1...
                        centralBaselines[bIdx++] = centralBetas[j];  // Match to beta0, beta1...
                        centralBaselines[bIdx++] = centralGammas[j]; // Match to gamma0, gamma1...
                    }
                    double[] columnSums = new double[totalParams];
                    double[] columnSumSquaredDeviations = new double[totalParams];
                    double[] columnSumdDeviations = new double[totalParams];
                    //    double[] variance = new double[totalParams];

                    // Overwrite old file execution completely
                    try (java.io.FileWriter fw = new java.io.FileWriter(file, false); java.io.PrintWriter pw = new java.io.PrintWriter(fw)) {
                        // Row 1: Generate Dynamic CSV Labels
                        StringBuilder sbHeaders = new StringBuilder();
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

                        // Rows 2 to 11: The exact 10 data rows from memory
                        for (float[] rowParams : allFileResults) {
                            for (int col = 0; col < totalParams; col++) {
                                pw.printf("%f", rowParams[col]);
                                if (col < totalParams - 1) {
                                    pw.print(",");
                                }

                                double val = rowParams[col];
                                columnSums[col] += val;

                                // Deviation calculation using unique individual parameter centers
                                double deviation = val - centralBaselines[col];
                                columnSumSquaredDeviations[col] += Math.pow(deviation, 2);
                                columnSumdDeviations[col] += deviation;   //bias
                            }
                            pw.println();
                        }

                        // Row 12: Blank row spacer matching cell width dynamically
                        for (int col = 0; col < totalParams - 1; col++) {
                            pw.print(",");
                        }
                        pw.println();

                        // Row 13: Pure numeric Averages
                        /*
                        for (int col = 0; col < totalParams; col++) {
                            pw.print(col == 0 ? String.format("%f", columnSums[col] / instancesDone)
                                    : String.format(",%f", columnSums[col] / instancesDone));
                        }
                        pw.println();
                        // Row 14: Pure numeric Mean Squared Deviations from unique baselines
                        for (int col = 0; col < totalParams; col++) {
                            double msd = columnSumSquaredDeviations[col] / instancesDone;
                            pw.print(col == 0 ? String.format("%f", msd) : String.format(",%f", msd));
                        }
                        pw.println();

                        for (int col = 0; col < totalParams; col++) {
                            double msd = columnSumdDeviations[col] / instancesDone;
                            pw.print(col == 0 ? String.format("%f", msd) : String.format(",%f", msd));
                        }
                        pw.println();
*/
                        //        System.out.println("Excel file successfully created fresh with exactly 14 rows.");
                        //        System.out.println("Excel file successfully created fresh with exactly 14 rows.");
                        // Clear the cache for clean resets next time main runs
                        // (the collected rows are kept: the next instance rewrites the file with one more row)
                    } catch (java.io.IOException e) {
                        System.err.println("Could not write OptimizationResults.csv (is it open in Excel? close it): " + e.getMessage());
                    }
                }
            }
            System.out.println("got over with s = " + s);
        }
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
