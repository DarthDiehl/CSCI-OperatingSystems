package defualt;

import java.io.*;
import java.util.*;
import java.time.*;

/**
 * File: assingmet1.java
 * Class: CSCI 3341-A-B
 * Author: Bailey Diehl
 * Created on: Oct 9, 2025
 * Last Modified: Oct 13, 2025
 * Description: Reads records from file "xyz", identifies three sections by leading
 *              asterisks, prints the raw record, then assigns sections to Reveal,
 *              Expose, and Extract.
 *              - May need to update variable "today" with date accurate age.
 */
public class assignment0v1 {
    // Print Counts
    private static final int REVEAL_REPEATS = 1; //30
    private static final int EXPOSE_REPEATS = 1; //50
    private static final int EXTRACT_REPEATS = 1; //40

    private static class Rec {
        String raw;
        String s1, s2, s3;
    }

    public static void main(String[] args) {
        StringBuilder buf = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader("xyz"))) {
            String line;
            while ((line = br.readLine()) != null) buf.append(line).append('\n');
        } catch (Exception e) {
            System.out.println("Can't find file");
            return;
        }

        // read sections marked by *, **, *** ending with $
        List<Rec> records = new ArrayList<>();
        String text = buf.toString();
        int n = text.length();
        int i = 0;
        Rec cur = null;
        int rawStart = -1;

        while (i < n) {
            // find next section start
            while (i < n && text.charAt(i) != '*') i++;
            if (i >= n) break;

            int starStart = i;
            int stars = 0;
            while (i < n && text.charAt(i) == '*') { stars++; i++; }
            if (stars < 1 || stars > 3) continue;

            int contentStart = i;
            int nextDollar = text.indexOf('$', contentStart);
            if (nextDollar == -1) {                 // cut off tail
                if (cur != null) records.add(cur);  // add incomplete as invalid
                break;
            }

            int nextStar = text.indexOf('*', contentStart);

            // fragment: another '*' before '$'
            if (nextStar != -1 && nextStar < nextDollar) {
                if (cur != null) records.add(cur);  // incomplete -> invalid
                cur = null;                         // reset
                i = nextStar;                       // resync at new '*'
                continue;
            }

            // grab content 
            String content = text.substring(contentStart, nextDollar);

            if (cur == null) { cur = new Rec(); rawStart = starStart; }

            // duplicate section inside the same record & make current record invalid
            boolean dup = (stars == 1 && cur.s1 != null) ||
                          (stars == 2 && cur.s2 != null) ||
                          (stars == 3 && cur.s3 != null);
            if (dup) {
                records.add(cur);        // existing record is invalid?
                cur = new Rec();         // start fresh beginning at this section
                rawStart = starStart;
            }

            if (stars == 1) cur.s1 = content;
            else if (stars == 2) cur.s2 = content;
            else cur.s3 = content;

            // complete record!
            if (cur.s1 != null && cur.s2 != null && cur.s3 != null) {
                cur.raw = text.substring(rawStart, nextDollar + 1); // exact raw
                records.add(cur);
                cur = null;
                rawStart = -1;
            }

            i = nextDollar + 1; // advance
        }
        // if leftover incomplete record, just mark it invalid during processing below
        if (cur != null) records.add(cur);

        int recNo = 1;
        for (Rec r : records) {
            if (r.s1 == null || r.s2 == null || r.s3 == null) {
                System.out.println("Record " + recNo + " is invalid");
               // System.out.println("Record is invalid");
                recNo++;
                continue;
            }

            System.out.print("RECORD " + recNo + ": ");
            System.out.print(r.raw);
            if (!r.raw.endsWith("\n")) System.out.print("\n");

            // make three threads and run them
            Thread t1 = new Reveal(r.s1);
            Thread t2 = new Expose(r.s2);
            Thread t3 = new Extract(r.s3);

            t1.start();
            t2.start(); 
            t3.start();
            
            try { 
            	t1.join(); 
            	t2.join();
            	t3.join();
            } catch (InterruptedException ex) {}
            recNo++;
        }
    }

    // ---------- Threads ----------

    static class Reveal extends Thread {
        private final String s1;
        Reveal(String s1) { this.s1 = s1; }

        public void run() {
            String first = "", mid = "", last = "", dob = null;

            // tokens like BMMDDYYYY, FFname, LMlast, MFm
            String[] toks = s1.trim().split("\\s+");
            for (String t : toks) {
                if (t.startsWith("B") && t.length() >= 9) dob = t.substring(1, Math.min(9, t.length()));
                else if (t.startsWith("F") && t.length() > 1) first = t.substring(1);
                else if (t.startsWith("L") && t.length() > 1)  last = t.substring(1);
                else if (t.startsWith("M") && t.length() > 1)  mid = String.valueOf(t.charAt(1));
            }

            String ageOut = "Missing.";
            if (dob != null && dob.length() == 8) {
                try {
                	int mm = Integer.parseInt(dob.substring(0, 2));
                	int dd = Integer.parseInt(dob.substring(2, 4));
                	int yyyy = Integer.parseInt(dob.substring(4));
                	LocalDate birth = LocalDate.of(yyyy, mm, dd);
                	LocalDate today = LocalDate.of(2025, 10, 13); 
                	Period p = Period.between(birth, today);
                	ageOut = p.getYears() + " years, " + p.getMonths() + " month" + (p.getMonths()==1?"":"s")
                	       + ", and " + p.getDays() + " day" + (p.getDays()==1?"":"s") + ".";
                } catch (Exception e) {
                    ageOut = "Invalid.";
                }
            }
            
            System.out.println("Section 1 : " + s1);
            for (int i = 0; i < REVEAL_REPEATS; i++) {
                System.out.println("LAST NAME IS: " + (last.isEmpty() ? "Missing" : last));
                System.out.println("FIRST NAME IS: " + (first.isEmpty() ? "Missing" : first));
                System.out.println("MIDDLE INITIAL IS: " + (mid.isEmpty() ? "Missing" : mid));
                System.out.println("AGE IS: " + ageOut);
            }
        }
    }

    static class Expose extends Thread {
        private final String s2;
        Expose(String s2) { this.s2 = s2; }

        public void run() {
            // up to 10 ints between -5 and 100
            ArrayList<Integer> xs = new ArrayList<>();
            for (String p : s2.split(",")) {
                if (xs.size() == 10) break;
                p = p.trim();
                if (p.isEmpty()) continue;
                try {
                    int v = Integer.parseInt(p);
                    if (v >= -5 && v <= 100) xs.add(v);
                } catch (Exception ignored) {}
            }

            int n = xs.size();
            double avg = 0, sd = 0;
            if (n > 0) {
                long sum = 0; for (int v : xs) sum += v;
                avg = sum / (double) n;
                if (n > 1) {
                    double ss = 0; for (int v : xs) { double d = v - avg; ss += d * d; }
                    sd = Math.sqrt(ss / (n - 1));
                }
            }
            ArrayList<Integer> outs = new ArrayList<>();
            if (n > 0 && sd > 0) {
                double thr = 2 * sd;
                for (int v : xs) if (Math.abs(v - avg) > thr) outs.add(v);
            }

            StringBuilder outStr = new StringBuilder();
            for (int i = 0; i < outs.size(); i++) {
                if (i > 0) outStr.append(", ");
                outStr.append(outs.get(i));
            }

            System.out.println("Section 2 : " + s2);
            for (int i = 0; i < EXPOSE_REPEATS; i++) {
                System.out.println("NUMBER OF VALID SCORES: " + n);
                System.out.println("THE AVERAGE IS: " + (n == 0 ? "0" : Math.round(avg)));
                System.out.println("S.D. is: " + (n <= 1 ? "0.00" : String.format("%.2f", sd)));
                System.out.println("OUTLIERS ARE: " + (outs.isEmpty() ? "none" : outStr.toString()));
            }
        }
    }

    static class Extract extends Thread {
        private final String s3;
        Extract(String s3) { this.s3 = s3; }

        public void run() {
            // up to 5 non-negative ints
            ArrayList<Integer> nums = new ArrayList<>();
            for (String p : s3.split(",")) {
                if (nums.size() == 5) break;
                p = p.trim();
                if (p.isEmpty()) continue;
                try {
                    int v = Integer.parseInt(p);
                    if (v >= 0) nums.add(v);
                } catch (Exception ignored) {}
            }
            int valid = nums.size();

            String password = "-";
            if (!nums.isEmpty()) {
                int max = nums.get(0), min = nums.get(0);
                for (int v : nums) { if (v > max) max = v; if (v < min) min = v; }

                // NEW1: max - x (unique)
                ArrayList<Integer> NEW1 = new ArrayList<>();
                for (int x : nums) { int y = max - x; if (!NEW1.contains(y)) NEW1.add(y); }
                // NEW2: x - min (unique)
                ArrayList<Integer> NEW2 = new ArrayList<>();
                for (int x : nums) { int y = x - min; if (!NEW2.contains(y)) NEW2.add(y); }
                // NEW2clean = NEW2 without overlaps
                ArrayList<Integer> NEW2c = new ArrayList<>();
                for (int y : NEW2) if (!NEW1.contains(y)) NEW2c.add(y);
                // M = NEW1 + NEW2c
                ArrayList<Integer> M = new ArrayList<>(NEW1); M.addAll(NEW2c);
                // N = M mod 26
                ArrayList<Integer> N = new ArrayList<>();
                for (int x : M) { int r = x % 26; if (r < 0) r += 26; N.add(r); }
                // P letters (A=0)
                StringBuilder P = new StringBuilder();
                for (int v : N) P.append((char)('A' + v));
                // Q = N mod 10
                ArrayList<Integer> Q = new ArrayList<>();
                for (int v : N) Q.add(v % 10);
                // symbols
                String symbols = "!@#45%8967";
                StringBuilder R = new StringBuilder();
                for (int q : Q) R.append(symbols.charAt(q));
                // interleave
                StringBuilder pass = new StringBuilder();
                int L = Math.min(P.length(), R.length());
                for (int i = 0; i < L; i++) pass.append(P.charAt(i)).append(R.charAt(i));
                if (P.length() > R.length()) pass.append(P.substring(R.length()));
                password = pass.toString();
            }

            System.out.println("Section 3 : " + s3);
            for (int i = 0; i < EXTRACT_REPEATS; i++) {
                System.out.println("NUMBER OF VALID SCORES: " + valid);
                System.out.println("PASSWORD IS: " + password);
            }
        }
    }
}