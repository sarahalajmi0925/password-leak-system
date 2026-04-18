import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;


    public class PasswordLeakSystem {

        // Reads passwords from a text file, one passwords.txt per line
        public static List<String> loadPasswords(String fileName) {
            List<String> passwords = new ArrayList<>();

            try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (!line.isEmpty()) {
                        passwords.add(line);
                    }
                }
            } catch (IOException e) {
                System.out.println("Error reading file: " + e.getMessage());
            }

            return passwords;
        }

        // Linear Search
        public static boolean linearSearch(List<String> list, String target) {
            for (String password : list) {
                if (password.equals(target)) {
                    return true;
                }
            }
            return false;
        }

        // Binary Search (list must be sorted)
        public static boolean binarySearch(List<String> sortedList, String target) {
            int left = 0;
            int right = sortedList.size() - 1;

            while (left <= right) {
                int mid = left + (right - left) / 2;
                int compare = sortedList.get(mid).compareTo(target);

                if (compare == 0) {
                    return true;
                } else if (compare < 0) {
                    left = mid + 1;
                } else {
                    right = mid - 1;
                }
            }

            return false;
        }

        // HashSet Lookup
        public static boolean hashLookup(HashSet<String> set, String target) {
            return set.contains(target);
        }

        // Measure execution time in nanoseconds
        public static long measureLinear(List<String> list, String target) {
            long start = System.nanoTime();
            linearSearch(list, target);
            long end = System.nanoTime();
            return end - start;
        }

        public static long measureBinary(List<String> sortedList, String target) {
            long start = System.nanoTime();
            binarySearch(sortedList, target);
            long end = System.nanoTime();
            return end - start;
        }

        public static long measureHash(HashSet<String> set, String target) {
            long start = System.nanoTime();
            hashLookup(set, target);
            long end = System.nanoTime();
            return end - start;
        }

        // Run each algorithm several times and return average time
        public static long averageLinear(List<String> list, String target, int runs) {
            long total = 0;
            for (int i = 0; i < runs; i++) {
                total += measureLinear(list, target);
            }
            return total / runs;
        }

        public static long averageBinary(List<String> sortedList, String target, int runs) {
            long total = 0;
            for (int i = 0; i < runs; i++) {
                total += measureBinary(sortedList, target);
            }
            return total / runs;
        }

        public static long averageHash(HashSet<String> set, String target, int runs) {
            long total = 0;
            for (int i = 0; i < runs; i++) {
                total += measureHash(set, target);
            }
            return total / runs;
        }

        // Creates a sublist with required dataset size
        public static List<String> getDatasetSize(List<String> fullList, int size) {
            int actualSize = Math.min(size, fullList.size());
            return new ArrayList<>(fullList.subList(0, actualSize));
        }

        public static void main(String[] args) {
            Scanner scanner = new Scanner(System.in);

            // Change this to your dataset file name
            String fileName = "passwords.txt";

            // Load full dataset
            List<String> fullPasswords = loadPasswords(fileName);

            if (fullPasswords.isEmpty()) {
                System.out.println("No passwords loaded. Make sure the file exists and is not empty.");
                return;
            }

            System.out.println("Loaded " + fullPasswords.size() + " passwords from dataset.");

            System.out.print("Enter a password to check: ");
            String userPassword = scanner.nextLine();

            // Build structures for full dataset
            List<String> arrayListPasswords = new ArrayList<>(fullPasswords);

            List<String> sortedPasswords = new ArrayList<>(fullPasswords);
            Collections.sort(sortedPasswords);

            HashSet<String> passwordSet = new HashSet<>(fullPasswords);

            // Check existence
            boolean foundLinear = linearSearch(arrayListPasswords, userPassword);
            boolean foundBinary = binarySearch(sortedPasswords, userPassword);
            boolean foundHash = hashLookup(passwordSet, userPassword);

            System.out.println("\nPassword check result:");
            if (foundLinear || foundBinary || foundHash) {
                System.out.println("The passwords \"" + userPassword + "\" Exist in the leaked dataset");
            } else {
                System.out.println("The password \"" + userPassword + "\" does NOT exist in the leaked dataset.");
            }

            // Measure time for one lookup
            long linearTime = measureLinear(arrayListPasswords, userPassword);
            long binaryTime = measureBinary(sortedPasswords, userPassword);
            long hashTime = measureHash(passwordSet, userPassword);

            System.out.println("\nExecution time for single lookup:");
            System.out.println("Linear Search: " + linearTime + " ns");
            System.out.println("Binary Search: " + binaryTime + " ns");
            System.out.println("HashSet Lookup: " + hashTime + " ns");

            // Experiment with different dataset sizes
            int[] sizes = {1000, 5000, 10000, 50000};
            int runs = 10;

            System.out.println("\nPerformance comparison table (average of " + runs + " runs):");
            System.out.printf("%-12s %-18s %-18s %-18s%n", "Size", "Linear (ns)", "Binary (ns)", "HashSet (ns)");

            for (int size : sizes) {
                if (size > fullPasswords.size()) {
                    continue;
                }

                List<String> testList = getDatasetSize(fullPasswords, size);

                List<String> sortedTestList = new ArrayList<>(testList);
                Collections.sort(sortedTestList);

                HashSet<String> testSet = new HashSet<>(testList);

                long avgLinear = averageLinear(testList, userPassword, runs);
                long avgBinary = averageBinary(sortedTestList, userPassword, runs);
                long avgHash = averageHash(testSet, userPassword, runs);

                System.out.printf("%-12d %-18d %-18d %-18d%n", size, avgLinear, avgBinary, avgHash);
            }

            scanner.close();
        }
    }

