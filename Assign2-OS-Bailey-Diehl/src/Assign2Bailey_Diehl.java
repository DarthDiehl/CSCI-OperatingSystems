import java.util.*;

public class Assign2Bailey_Diehl {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("Enter reference string (comma separated digits, or 9999 to exit): ");
            String refStr = sc.nextLine().trim();
            if (refStr.equals("9999")) break;
            String[] refs = refStr.split(",");
            List<Integer> reference = new ArrayList<>();
            boolean valid = true;
            for (String r : refs) {
                try {
                    int num = Integer.parseInt(r.trim());
                    if (num < 0 || num > 9) {
                        valid = false;
                        break;
                    }
                    reference.add(num);
                } catch (NumberFormatException e) {
                    valid = false;
                    break;
                }
            }
            if (!valid || reference.size() > 15) {
                System.out.println("Invalid reference string. Must be up to 15 digits (0-9), comma separated.");
                continue;
            }
            System.out.println("Choose algorithm:");
            System.out.println("1. FIFO");
            System.out.println("2. Optimal Replacement");
            System.out.println("3. LRU Using time-of-use (Clock)");
            System.out.println("4. LRU Approximation Using a reference byte");
            System.out.println("5. LFU");
            System.out.print("Enter choice (1-5): ");
            int algo;
            try {
                algo = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice.");
                continue;
            }
            System.out.print("Enter number of frames (2-9): ");
            int frames;
            try {
                frames = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid frames.");
                continue;
            }
            if (frames < 2 || frames > 9) {
                System.out.println("Frames must be 2-9.");
                continue;
            }
            // Now simulate
            switch (algo) {
                case 1:
                    Fifo(reference, frames);
                    break;
                case 2:
                    Optimal(reference, frames);
                    break;
                case 3:
                    Clock(reference, frames);
                    break;
                case 4:
                    RefByte(reference, frames);
                    break;
                case 5:
                    LFU(reference, frames);
                    break;
                default:
                    System.out.println("Invalid choice.");
                    continue;
            }
            System.out.println("---------------------------------------------");
        }
        sc.close();
    }

    private static void printFrames(List<Integer> current, int frames) {
        for (int i = 0; i < frames; i++) {
            if (i < current.size()) {
                System.out.print("| " + current.get(i) + " ");
            } else {
                System.out.print("|   ");
            }
        }
        System.out.println("|");
    }

    private static void Fifo(List<Integer> reference, int frames) {
        System.out.println("Algorithm: FIFO");
        System.out.println("Reference String: " + reference.toString().replaceAll("[\\[\\]]", ""));
        System.out.println("Number of frames: " + frames);
        System.out.println("Content of frames after each page-fault:");
        List<Integer> current = new ArrayList<>();
        Queue<Integer> order = new LinkedList<>();
        int faults = 0;
        for (int page : reference) {
            if (!current.contains(page)) {
                faults++;
                if (current.size() < frames) {
                    current.add(page);
                } else {
                    int remove = order.poll();
                    current.set(current.indexOf(remove), page);
                }
                order.add(page);
                printFrames(new ArrayList<>(order), frames);
                //printFrames(current, frames);
            }
        }
        System.out.println("Number of page faults: " + faults);
    }

    private static void Optimal(List<Integer> reference, int frames) {
        System.out.println("Algorithm: Optimal Replacement");
        System.out.println("Reference String: " + reference.toString().replaceAll("[\\[\\]]", ""));
        System.out.println("Number of frames: " + frames);
        System.out.println("Content of frames after each page-fault:");
        List<Integer> current = new ArrayList<>();
        int faults = 0;
        for (int i = 0; i < reference.size(); i++) {
            int page = reference.get(i);
            if (!current.contains(page)) {
                faults++;
                if (current.size() < frames) {
                    current.add(page);
                } else {
                    // find the one with farthest next use
                    int replaceIndex = -1;
                    int maxDist = -1;
                    for (int j = 0; j < current.size(); j++) {
                        int next = findNextUse(reference, current.get(j), i);
                        if (next > maxDist) {
                            maxDist = next;
                            replaceIndex = j;
                        }
                    }
                    current.set(replaceIndex, page);
                }
                printFrames(current, frames);
            }
        }
        System.out.println("Number of page faults: " + faults);
    }

    private static int findNextUse(List<Integer> reference, int page, int start) {
        for (int i = start + 1; i < reference.size(); i++) {
            if (reference.get(i) == page) {
                return i - start;
            }
        }
        return Integer.MAX_VALUE; // not used again
    }

    private static void Clock(List<Integer> reference, int frames) {
        System.out.println("Algorithm: LRU Using time-of-use (Clock)");
        System.out.println("Reference String: " + reference.toString().replaceAll("[\\[\\]]", ""));
        System.out.println("Number of frames: " + frames);
        System.out.println("Content of frames after each page-fault:");
        List<Integer> current = new ArrayList<>();
        List<Integer> refBits = new ArrayList<>();
        int hand = 0;
        int faults = 0;
        for (int page : reference) {
            int index = current.indexOf(page);
            if (index != -1) {
                // hit, set ref bit to 1
                refBits.set(index, 1);
            } else {
                // fault
                faults++;
                if (current.size() < frames) {
                    current.add(page);
                    refBits.add(1);
                } else {
                    // clock algorithm
                    while (true) {
                        if (refBits.get(hand) == 0) {
                            current.set(hand, page);
                            refBits.set(hand, 1);
                            hand = (hand + 1) % frames;
                            break;
                        } else {
                            refBits.set(hand, 0);
                            hand = (hand + 1) % frames;
                        }
                    }
                }
                printFrames(current, frames);
                System.out.print("Clock: ");
                for (int i = 0; i < frames; i++) {
                    if (i < refBits.size()) {
                        System.out.print(refBits.get(i) + " ");
                    } else {
                        System.out.print("0 ");

                    }
                }
                System.out.println();
            }
        }
        System.out.println("Number of page faults: " + faults);
    }

    private static void RefByte(List<Integer> reference, int frames) {
        System.out.println("Algorithm: LRU Approximation Using a reference byte");
        System.out.println("Reference String: " + reference.toString().replaceAll("[\\[\\]]", ""));
        System.out.println("Number of frames: " + frames);
        System.out.println("Content of frames after each page-fault:");
        List<Integer> current = new ArrayList<>();
        List<Integer> refBytes = new ArrayList<>();
        int faults = 0;
        int refCount = 0;
        for (int i = 0; i < reference.size(); i++) {
            int page = reference.get(i);
            refCount++;
            int index = current.indexOf(page);
            if (index != -1) {
                // hit, set MSB to 1
                refBytes.set(index, refBytes.get(index) | 0x80);
            } else {
                // fault
                faults++;
                if (current.size() < frames) {
                    current.add(page);
                    refBytes.add(0x80);
                } else {
                    // find smallest ref byte
                    int minByte = Integer.MAX_VALUE;
                    int replaceIndex = -1;
                    for (int j = 0; j < current.size(); j++) {
                        if (refBytes.get(j) < minByte) {
                            minByte = refBytes.get(j);
                            replaceIndex = j;
                        }
                    }
                    current.set(replaceIndex, page);
                    refBytes.set(replaceIndex, 0x80);
                }
                printFrames(current, frames);
                System.out.print("Reference bytes: ");
                for (int b : refBytes) {
                    System.out.print(String.format("%8s", Integer.toBinaryString(b)).replace(' ', '0') + " ");
                }
                System.out.println();
            }
            // shift every 3 pages
            if (refCount % 3 == 0 || i == reference.size() - 1) {
                System.out.print("Reference bytes before shifting: ");
                for (int b : refBytes) {
                    System.out.print(String.format("%8s", Integer.toBinaryString(b)).replace(' ', '0') + " ");
                }
                System.out.println();
                // shift right
                for (int j = 0; j < refBytes.size(); j++) {
                    refBytes.set(j, refBytes.get(j) >>> 1);
                }
                System.out.print("Reference bytes after shifting: ");
                for (int b : refBytes) {
                    System.out.print(String.format("%8s", Integer.toBinaryString(b)).replace(' ', '0') + " ");
                }
                System.out.println();
            }
        }
        System.out.println("Number of page faults: " + faults);
    }

    private static void LFU(List<Integer> reference, int frames) {
        System.out.println("Algorithm: LFU");
        System.out.println("Reference String: " + reference.toString().replaceAll("[\\[\\]]", ""));
        System.out.println("Number of frames: " + frames);
        System.out.println("Content of frames after each page-fault:");
        List<Integer> current = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        int faults = 0;
        for (int page : reference) {
            int index = current.indexOf(page);
            if (index != -1) {
                // hit, increment count
                counts.set(index, counts.get(index) + 1);
            } else {
                // fault
                faults++;
                if (current.size() < frames) {
                    current.add(page);
                    counts.add(1);
                } else {
                    // find least frequent
                    int minCount = Integer.MAX_VALUE;
                    int replaceIndex = -1;
                    for (int j = 0; j < current.size(); j++) {
                        if (counts.get(j) < minCount) {
                            minCount = counts.get(j);
                            replaceIndex = j;
                        }
                    }
                    current.set(replaceIndex, page);
                    counts.set(replaceIndex, 1);
                }
                printFrames(current, frames);
            }
        }
        System.out.println("Number of page faults: " + faults);
    }
}
