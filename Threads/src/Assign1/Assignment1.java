package Assign1;
import java.io.*;
import java.util.*;

/**
 * File: Assignment1.java
 * Class: CSCI 3341-A-B
 * Author: Bailey Diehl
 * Created on: Feb. 24, 2026
 * Last Modified: March 4, 2026
 * Description: Reads records from file "xyz", identifies two sections by leading
 *              Roman Numerals, prints the raw record, then assigns sections to Reveal,
 *              Expose, and Extract.
 * - Code contains my debug prints as well.
 */

public class Assignment1 {

	// Here for debug and extra control
    private static final int REVEAL_REPEATS = 30;//30
    private static final int EXTRACT_DIAG_REPEATS = 20;//20
    private static final int EXTRACT_ROWCOL_REPEATS = 10;//10
    private static final int EXPOSE_REPEATS = 20;//20

    public static void main(String[] args) {

        try (BufferedReader br = new BufferedReader(new FileReader("xyz"))) {

            String record;
            // Debug tool
            //int recordNumber = 1;

            while ((record = br.readLine()) != null) {

                record = record.trim();
                if (record.isEmpty()) continue;
                
                 // Print RAW record 
                 //System.out.println("RECORD " + recordNumber + ": " + record);
                
                 // a) Prints RAW record for SUBMISSION
                 System.out.println(record);

                Sections sections = splitSections(record);

                // Validate section existence
                if (sections.secI == null || sections.secII == null) {
                    System.out.println("Record is invalid");
                    //recordNumber++;
                    continue;
                }
                // d)
                // Validate section I (Reveal/Extract)
                int[] fourInts = parseFourIntegers(sections.secI);
                if (fourInts == null) {
                    System.out.println("Record is invalid");
                    //recordNumber++;
                    continue;
                }

                // Validate section II (Expose)
                if (!validateExposeSection(sections.secII)) {
                    System.out.println("Record is invalid");
                    //recordNumber++;
                    continue;
                }

                // b)
                Thread reveal = new Reveal(fourInts);
                Thread extract = new Extract(fourInts);
                Thread expose = new Expose(sections.secII);

                reveal.start();
                extract.start();
                expose.start();

                reveal.join();
                extract.join();
                expose.join();

                //recordNumber++;
            }

        } catch (Exception e) {
            System.out.println("File xyz not found.");
        }
    }

    // ======================= SECTION SPLITTING =======================================
    // c)
    static class Sections {
        String secI;
        String secII;
    }

    private static Sections splitSections(String rec) {
        Sections out = new Sections();

        int posII = -1; // start of "II" marker
        int posI  = -1; // start of single "I" marker for section I

        // Find Section II marker: "II" followed by a LETTER
        for (int i = 0; i <= rec.length() - 3; i++) {
            if (rec.charAt(i) == 'I' &&
                rec.charAt(i + 1) == 'I' &&
                Character.isLetter(rec.charAt(i + 2))) {
                posII = i;
                break;
            }
        }

        // Find Section I marker: single 'I' (not "II") followed by a DIGIT
        // @ Record 8
        for (int i = 0; i <= rec.length() - 2; i++) {
            if (rec.charAt(i) == 'I') {
                // skip "II"
                if (i + 1 < rec.length() && rec.charAt(i + 1) == 'I') continue;

                if (Character.isDigit(rec.charAt(i + 1))) {
                    posI = i;
                    break;
                }
            }
        }

        if (posII == -1 || posI == -1) return out; // missing a section

        // Extract sections depending on order
        if (posII < posI) {
            out.secII = rec.substring(posII + 2, posI).trim(); // after "II" up to "I"
            out.secI  = rec.substring(posI + 1).trim();        // after "I" to end
        } else {
            out.secI  = rec.substring(posI + 1, posII).trim(); // after "I" up to "II"
            out.secII = rec.substring(posII + 2).trim();       // after "II" to end
        }

        return out;
    }

    // ========================= REVEAL THREAD =======================================

    static class Reveal extends Thread {

        private final int[] nums;

        Reveal(int[] nums) {
            super("Reveal");
            this.nums = nums;
        }

        public void run() {

            StringBuilder message = new StringBuilder();

            for (int i = 0; i < 4; i++) {

                int a = nums[i] & 0xFF;
                int b = nums[(i + 1) % 4] & 0xFF;

                int andByte = a & b;
                int orByte = a | b;

                int combined = (andByte << 8) | orByte;

                int mod = combined % 26;
                if (mod < 0) mod += 26;

                message.append((char) ('A' + mod));
            }

            for (int i = 0; i < REVEAL_REPEATS; i++)
            	System.out.println(getName() + ": " + message);
//                System.out.println("DEBUG: " +
//                        nums[0] + "," +
//                        nums[1] + "," +
//                        nums[2] + "," +
//                        nums[3]);
        }
    }

//     ======================== EXTRACT THREAD ========================================

    static class Extract extends Thread {

        private final int[] nums;

        Extract(int[] nums) {
            super("Extract");
            this.nums = nums;
        }

        public void run() {

            int[][] matrix = new int[4][4];

            for (int r = 0; r < 4; r++)
                for (int c = 0; c < 4; c++)
                    matrix[r][c] = Math.abs(nums[c] - nums[r]);

            // Print diagonal 20 times
            String diag = matrix[0][0] + " " +
                          matrix[1][1] + " " +
                          matrix[2][2] + " " +
                          matrix[3][3];
            // 20 times
            for (int i = 0; i < EXTRACT_DIAG_REPEATS; i++)
                System.out.println(getName() + ": " + diag);
            
            // Print row i + column (4-i) 10 times
            for (int i = 0; i < 4; i++) {

                int col = 3 - i;
                StringBuilder line = new StringBuilder();

                for (int c = 0; c < 4; c++)
                    line.append(matrix[i][c]).append(" ");

                for (int r = 0; r < 4; r++)
                    line.append(matrix[r][col]).append(" ");
                // 10 times
                for (int j = 0; j < EXTRACT_ROWCOL_REPEATS; j++)
                    System.out.println(getName() + ": " + line.toString().trim());
                
            }
        }
    }

    // ================= EXPOSE THREAD =================

    static class Expose extends Thread {

        private final String section;

        Expose(String section) {
            super("Expose");
            this.section = section;
        }

        public void run() {

            int split = 0;

            while (split < section.length() &&
                   Character.isLetter(section.charAt(split))) {
                split++;
            }

            String token = section.substring(0, split).toUpperCase();
            List<Integer> numbers = parseAllIntegers(section.substring(split));

            int[][] S = new int[3][3];
            int index = 0;

            for (int r = 0; r < 3; r++)
                for (int c = 0; c < 3; c++)
                    S[r][c] = numbers.get(index++);

            StringBuilder decoded = new StringBuilder();

            for (int i = 0; i < token.length(); i += 3) {

                int[] C = {
                        token.charAt(i) - 'A',
                        token.charAt(i + 1) - 'A',
                        token.charAt(i + 2) - 'A'
                };

                for (int r = 0; r < 3; r++) {

                    int sum = 0;
                    for (int c = 0; c < 3; c++)
                        sum += S[r][c] * C[c];

                    int mod = sum % 26;
                    if (mod < 0) mod += 26;

                    decoded.append((char) ('A' + mod));
                }
            }

            for (int i = 0; i < EXPOSE_REPEATS; i++)
                System.out.println(getName() + ": " + token + " " + decoded);
            
        }
    }

    // ================= UTILITIES =================

    private static int[] parseFourIntegers(String text) {

        List<Integer> nums = parseAllIntegers(text);
        if (nums.size() != 4) return null;

        int[] arr = new int[4];
        for (int i = 0; i < 4; i++)
            arr[i] = nums.get(i);

        return arr;
    }

    private static List<Integer> parseAllIntegers(String text) {

        List<Integer> nums = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {

            char c = text.charAt(i);

            if (Character.isDigit(c)) {
                current.append(c);
            } else {
                if (current.length() > 0) {
                    nums.add(Integer.parseInt(current.toString()));
                    current.setLength(0);
                }
            }
        }

        if (current.length() > 0)
            nums.add(Integer.parseInt(current.toString()));

        return nums;
    }

    private static boolean validateExposeSection(String section) {

        int split = 0;

        while (split < section.length() &&
               Character.isLetter(section.charAt(split))) {
            split++;
        }

        if (split == 0 || split % 3 != 0)
            return false;

        List<Integer> nums = parseAllIntegers(section.substring(split));
        return nums.size() == 9;
    }
}