/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rpcproject;

/**
 *
 * @author user
 */

import java.math.BigInteger;
import java.util.*;

public class MathService {

    // 1. Fibonacci
    public BigInteger fibonacci(int n) {
        
        if (n < 0) throw new IllegalArgumentException("N must be positive");
        
        BigInteger a = BigInteger.ZERO;
        BigInteger b = BigInteger.ONE;
        
        for (int i = 0; i < n; i++) {
            BigInteger temp = a.add(b);
            a = b;
            b = temp;
        }
        return a;
    }

    // 2. Check if a number is prime
    public boolean isPrime(long n) {

        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;

        for (long i = 3; i <= n / i; i += 2) {
            if (n % i == 0) return false;
        }
        
        return true;
    }

    // 3. Find all prime numbers up to N
    public List<Integer> primesUpTo(int n) {

        if (n < 0) throw new IllegalArgumentException("N must be positive");

        boolean[] prime = new boolean[n + 1];

        Arrays.fill(prime, true);

        if (n >= 0) prime[0] = false;
        if (n >= 1) prime[1] = false;

        for (int p = 2; p <= n / p; p++) {
            if (prime[p]) {
                for (int j = p * p; j <= n; j += p) {
                    prime[j] = false;
                }
            }
        }

        List<Integer> result = new ArrayList<>();

        for (int i = 2; i <= n; i++) {
            if (prime[i]) result.add(i);
        }

        return result;
    }

    // 4. Factorial
    public BigInteger factorial(int n) {

        if (n < 0) throw new IllegalArgumentException("N must be positive");

        BigInteger result = BigInteger.ONE;

        for (int i = 2; i <= n; i++) {
            result = result.multiply(BigInteger.valueOf(i));
        }

        return result;
    }

    // 5. Greatest Common Divisor
    public BigInteger gcd(long a, long b) {
        return BigInteger.valueOf(a).abs().gcd(BigInteger.valueOf(b).abs());
    }

    // 6. Least Common Multiple
    public BigInteger lcm(long a, long b) {

        BigInteger x = BigInteger.valueOf(a);
        BigInteger y = BigInteger.valueOf(b);

        if (x.signum() == 0 || y.signum() == 0)
            return BigInteger.ZERO;

        return x.divide(x.gcd(y)).multiply(y).abs();
    }

    // 7. Power
    public double power(double base, int exponent) {
        if (base == 0 && exponent < 0) throw new IllegalArgumentException("Zero cannot have a negative exponent");
        return Math.pow(base, exponent);
    }

    // 8. Square root
    public double squareRoot(double n) {
        if (n < 0) throw new IllegalArgumentException("Cannot calculate square root of a negative number");
        return Math.sqrt(n);
    }

    // 9. Sum
    public double sum(double[] numbers) {

        double result = 0;

        for (double number : numbers) {
            result += number;
        }

        return result;
    }

    // 10. Average
    public double average(double[] numbers) {

        if (numbers.length == 0) throw new IllegalArgumentException("At least one number is required");
        return sum(numbers) / numbers.length;
    }

    // 11. Check if even
    public boolean isEven(long n) {
        return n % 2 == 0;
    }

    // 12. Check if odd
    public boolean isOdd(long n) {
        return n % 2 != 0;
    }

    // RPC method dispatcher
    public String execute(String method, String[] params) {
        switch (method.toLowerCase()) {
            case "fibonacci":
                requireCount(params, 1);
                return fibonacci(Integer.parseInt(params[0])).toString();
            case "isprime":
                requireCount(params, 1);
                return String.valueOf(isPrime(Long.parseLong(params[0])));
            case "primesupto":
                requireCount(params, 1);
                return primesUpTo(Integer.parseInt(params[0])).toString();
            case "factorial":
                requireCount(params, 1);
                return factorial(Integer.parseInt(params[0])).toString();
            case "gcd":
                requireCount(params, 2);
                return gcd(Long.parseLong(params[0]), Long.parseLong(params[1])).toString();
            case "lcm":
                requireCount(params, 2);
                return lcm(Long.parseLong(params[0]), Long.parseLong(params[1])).toString();
            case "power":
                requireCount(params, 2);
                return String.valueOf(power(Double.parseDouble(params[0]), Integer.parseInt(params[1])));
            case "squareroot":
                requireCount(params, 1);
                return String.valueOf(squareRoot(Double.parseDouble(params[0])));
            case "sum":
                return String.valueOf(sum(parseNumbers(params)));
            case "average":
                return String.valueOf(average(parseNumbers(params)));
            case "iseven":
                requireCount(params, 1);
                return String.valueOf(isEven(Long.parseLong(params[0])));
            case "isodd":
                requireCount(params, 1);
                return String.valueOf(isOdd(Long.parseLong(params[0])));
            default:
                throw new IllegalArgumentException(
                        "Unknown mathematical operation: " + method);
        }
    }

    private void requireCount(String[] params, int expected) {
        if (params.length != expected) {
            throw new IllegalArgumentException("Expected " + expected + " parameters");
        }
    }

    private double[] parseNumbers(String[] params) {

        if (params.length == 0) {
            throw new IllegalArgumentException("At least one number is required");
        }

        double[] numbers = new double[params.length];

        for (int i = 0; i < params.length; i++) {
            numbers[i] = Double.parseDouble(params[i]);
            if (!Double.isFinite(numbers[i])) {
                throw new IllegalArgumentException("Invalid number");
            }
        }

        return numbers;
    }
}
