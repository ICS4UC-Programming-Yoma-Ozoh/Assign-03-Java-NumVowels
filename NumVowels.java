import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Reads lines from input.txt, counts vowels recursively, sorts the lines
 * by vowel count using selection sort, and searches for a target count.
 *
 * @author  Yoma Ozoh
 * @version 1.0
 * @since   2026-12-13
 */
// Main NumVowels class
public final class NumVowels {

    /**
     * Target vowel count to search for.
     */
    // Constant for the binary search target
    private static final int TARGET_VOWELS = 6;

    /**
     * Private constructor to stop objects from being created.
     *
     * @throws IllegalStateException if called.
     */
    // Stops anyone from making a NumVowels object
    private NumVowels() {
        // Throws an error if called
        throw new IllegalStateException("Utility class");
    }

    /**
     * Recursively counts the vowels (a, e, i, o, u) in a string.
     *
     * @param someString the string to check
     * @return the total number of vowels
     */
    // Recursive method to count vowels
    public static int numVowels(final String someString) {
        // Base case: empty string has 0 vowels
        if (someString.length() == 0) {
            // Return 0 when no letters are left
            return 0;
        }

        // Get the first letter in lowercase
        final char firstChar = Character.toLowerCase(someString.charAt(0));
        // Get the rest of the string after the first letter
        final String restOfString = someString.substring(1);

        // Check if the first letter is a vowel
        if (firstChar == 'a' || firstChar == 'e' || firstChar == 'i'
                || firstChar == 'o' || firstChar == 'u') {
            // Add 1 and check the rest of the string
            return 1 + numVowels(restOfString);
        } else {
            // Add 0 and check the rest of the string
            return numVowels(restOfString);
        }
    }

    /**
     * Sorts vowel counts and lines from lowest to highest using Selection Sort.
     *
     * @param counts the array of vowel counts
     * @param lines  the array of lines
     */
    // Selection sort method to order lines by vowel count
    public static void selectionSort(final int[] counts, final String[] lines) {
        // Loop through each spot in the array
        for (int i = 0; i < counts.length - 1; i++) {
            // Start by assuming index i has the smallest count
            int minIndex = i;

            // Check the rest of the unsorted array
            for (int j = i + 1; j < counts.length; j++) {
                // Check if we found a smaller vowel count
                if (counts[j] < counts[minIndex]) {
                    // Save the new smallest index
                    minIndex = j;
                }
            }

            // Swap the smallest vowel count into index i
            final int tempCount = counts[i];
            // Move smallest count to index i
            counts[i] = counts[minIndex];
            // Put the old count at minIndex
            counts[minIndex] = tempCount;

            // Swap the matching line so both arrays stay lined up
            final String tempLine = lines[i];
            // Move matching line to index i
            lines[i] = lines[minIndex];
            // Put the old line at minIndex
            lines[minIndex] = tempLine;
        }
    }

    /**
     * Recursively searches a sorted array for the first match of target.
     *
     * @param counts the sorted array of vowel counts
     * @param target the vowel count to find
     * @param low    the low index boundary
     * @param high   the high index boundary
     * @return the index of the first match, or -1 if not found
     */
    // Recursive binary search method
    public static int recBinSearch(
        final int[] counts,
        final int target,
        final int low,
        final int high
    ) {
        // Base case: target is not in the array
        if (low > high) {
            // Return -1 when not found
            return -1;
        }

        // Calculate the mid index
        final int mid = low + (high - low) / 2;

        // Check if mid matches the target
        if (counts[mid] == target) {
            // Check if there is an earlier match to the left
            if (mid > low && counts[mid - 1] == target) {
                // Keep searching the left half for the first match
                return recBinSearch(counts, target, low, mid - 1);
            } else {
                // Return mid since it is the first match
                return mid;
            }
        // Check if mid is greater than the target
        } else if (counts[mid] > target) {
            // Search the left half
            return recBinSearch(counts, target, low, mid - 1);
        } else {
            // Search the right half
            return recBinSearch(counts, target, mid + 1, high);
        }
    }

    /**
     * Reads input.txt, counts vowels, sorts lines, searches for a target
     * count, and writes everything to output.txt.
     *
     * @param args command-line arguments (not used)
     */
    // Main method
    public static void main(final String[] args) {
        // Point to input.txt
        final File inputFile = new File("input.txt");
        // Point to output.txt
        final File outputFile = new File("output.txt");
        // List to hold each line from the file
        final List<String> lineList = new ArrayList<>();
        // List to hold the vowel count for each line
        final List<Integer> countList = new ArrayList<>();

        // Open input.txt to read and output.txt to write
        try (Scanner scanner = new Scanner(inputFile);
             PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {

            // Write header for vowel counts
            writer.println("Vowel Counts");

            // Read every line in input.txt
            while (scanner.hasNextLine()) {
                // Read the current line
                final String line = scanner.nextLine();
                // Count vowels recursively
                final int vowelCount = numVowels(line);

                // Save the line and its vowel count to the lists
                lineList.add(line);
                // Save vowel count to countList
                countList.add(vowelCount);

                // Check if the line is empty
                if (line.isEmpty()) {
                    // Write empty line output
                    writer.println(
                        "\"\" = Vowels: 0 (Empty Line)"
                    );
                } else {
                    // Write line and vowel count to output.txt
                    writer.println(
                        "\"" + line + "\" = Vowels: " + vowelCount
                    );
                }
            }

            // Convert lineList into an array
            final String[] lines = lineList.toArray(new String[0]);
            // Create an int array for the vowel counts
            final int[] counts = new int[countList.size()];

            // Copy numbers from countList into the counts array
            for (int i = 0; i < countList.size(); i++) {
                // Store each count in the array
                counts[i] = countList.get(i);
            }

            // Sort both arrays from fewest to most vowels
            selectionSort(counts, lines);

            // Add a blank line before the sorted section
            writer.println();
            // Write selection sort header
            writer.println("Sorted by Vowel Count (Selection Sort):");

            // Loop through sorted arrays and print each line
            for (int i = 0; i < counts.length; i++) {
                // Write the count and matching line
                writer.println(
                    counts[i] + " vowels = \"" + lines[i] + "\""
                );
            }

            // Add a blank line before the binary search section
            writer.println();
            // Write binary search header
            writer.println("Binary Search for " + TARGET_VOWELS + " Vowels:");

            // Search for the first line with TARGET_VOWELS
            final int foundIndex = recBinSearch(
                counts, TARGET_VOWELS, 0, counts.length - 1
            );

            // Check if a match was found
            if (foundIndex != -1) {
                // Write the index and matching line
                writer.println(
                    "Found at sorted index " + foundIndex
                    + ": \"" + lines[foundIndex] + "\""
                );
            } else {
                // Write not found message
                writer.println(
                    "No line found with " + TARGET_VOWELS + " vowels."
                );
            }

            // Print completion message to console
            System.out.println("Done! Results in output.txt.");

        // Catch any file errors
        } catch (IOException e) {
            // Print error message
            System.out.println("Error reading or writing files.");
        }
    }
}
