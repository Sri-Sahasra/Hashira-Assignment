import java.io.*;
import java.nio.file.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.json.*;

public class Main {

    // Method to convert a value from a given base to decimal (BigInteger)
    public static BigInteger convertToDecimal(String value, int base) {
        // BigInteger constructor can take a string and base to convert to decimal
        return new BigInteger(value, base);
    }

    // Method to perform Lagrange Interpolation to find f(0) (constant term)
    // Uses BigDecimal for high-precision calculation
    public static BigDecimal lagrangeInterpolation(BigInteger[] x, BigInteger[] y, int n) {
        BigDecimal result = BigDecimal.ZERO;

        // Loop over each point for Lagrange formula
        for (int i = 0; i < n; i++) {
            BigDecimal term = new BigDecimal(y[i]); // Start with y[i]
            
            // Multiply by Lagrange basis polynomial
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    // numerator = 0 - x[j] = -x[j]
                    BigDecimal numerator = new BigDecimal(BigInteger.ZERO.subtract(x[j]));
                    // denominator = x[i] - x[j]
                    BigDecimal denominator = new BigDecimal(x[i].subtract(x[j]));
                    // Multiply term by fraction (-x[j]) / (x[i] - x[j])
                    term = term.multiply(numerator.divide(denominator, 50, BigDecimal.ROUND_HALF_UP));
                }
            }
            // Add current term to result
            result = result.add(term);
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        // Step 1: Read JSON input file (input.json should be in project folder)
        String content = new String(Files.readAllBytes(Paths.get("input.json")));
        JSONObject obj = new JSONObject(content);

        // Step 2: Extract "keys" from JSON
        JSONObject keys = obj.getJSONObject("keys");
        int n = keys.getInt("n"); // Total number of roots in JSON
        int k = keys.getInt("k"); // Minimum roots required for interpolation

        // Step 3: Extract all roots from JSON and convert them to decimal
        BigInteger[] roots = new BigInteger[n];
        int idx = 0;
        for (String key : obj.keySet()) {
            if (key.equals("keys")) continue; // Skip "keys" object
            JSONObject rootObj = obj.getJSONObject(key);
            int base = Integer.parseInt(rootObj.getString("base")); // Base of the number
            String value = rootObj.getString("value");             // Value in that base
            roots[idx++] = convertToDecimal(value, base);          // Convert to decimal
        }

        // Step 4: Prepare x and y arrays for Lagrange interpolation
        BigInteger[] x = new BigInteger[k]; // x-coordinates (1,2,...,k)
        BigInteger[] y = new BigInteger[k]; // y-coordinates (roots)
        for (int i = 0; i < k; i++) {
            x[i] = BigInteger.valueOf(i + 1); // x = 1,2,...,k
            y[i] = roots[i];                  // corresponding y values
        }

        // Step 5: Compute constant term using Lagrange interpolation
        BigDecimal constant = lagrangeInterpolation(x, y, k);

        // Step 6: Print the constant term (rounded to nearest integer)
        System.out.println("Constant term: " + constant.toBigInteger());
    }
}