// package Hashira_Assignment;
import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class ShamirSecretSolver {

    // Lagrange Interpolation to find f(0) = constant term c
    public static BigInteger lagrangeInterpolation(List<Integer> xVals, List<BigInteger> yVals, int k) {
        BigInteger secret = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger xi = BigInteger.valueOf(xVals.get(i));
            BigInteger yi = yVals.get(i);

            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                BigInteger xj = BigInteger.valueOf(xVals.get(j));
                numerator = numerator.multiply(xj.negate());
                denominator = denominator.multiply(xi.subtract(xj));
            }

            BigInteger term = yi.multiply(numerator).divide(denominator);
            secret = secret.add(term);
        }

        return secret;
    }

    
    public static BigInteger decodeValue(String value, int base) {
        return new BigInteger(value, base);
    }

   
    public static BigInteger solveFromJson(String filePath) {
        try {
            JSONParser parser = new JSONParser();
            JSONObject inputJson = (JSONObject) parser.parse(new FileReader(filePath));

            JSONObject keys = (JSONObject) inputJson.get("keys");
            int n = ((Long) keys.get("n")).intValue();
            int k = ((Long) keys.get("k")).intValue();

            List<Integer> xVals = new ArrayList<>();
            List<BigInteger> yVals = new ArrayList<>();

            // Extract the first k roots
            int count = 0;
            for (Object key : inputJson.keySet()) {
                if (key.equals("keys")) continue;

                int x = Integer.parseInt((String) key);
                JSONObject point = (JSONObject) inputJson.get(key);
                int base = Integer.parseInt((String) point.get("base"));
                String value = (String) point.get("value");

                BigInteger y = decodeValue(value, base);
                xVals.add(x);
                yVals.add(y);

                count++;
                if (count == k) break;
            }

            return lagrangeInterpolation(xVals, yVals, k);

        } catch (Exception e) {
            e.printStackTrace();
            return BigInteger.valueOf(-1);
        }
    }

    public static void main(String[] args) {
        String file1 = "Hashira_Assignment/testcase1.json"; 
        String file2 = "Hashira_Assignment/testcase2.json"; 

        BigInteger secret1 = solveFromJson(file1);
        BigInteger secret2 = solveFromJson(file2);

        System.out.println("Secret from Test Case 1: " + secret1);
        System.out.println("Secret from Test Case 2: " + secret2);
    }
}
