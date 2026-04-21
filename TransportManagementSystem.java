import java.util.Scanner;

public class TransportManagement {

    // ---------------- MAIN DATA ARRAYS ----------------
    static int[] tripId = new int[50];
    static String[] driver = new String[50];
    static String[] vehicle = new String[50];
    static String[] from = new String[50];
    static String[] to = new String[50];
    static boolean[] completed = new boolean[50];
    static int recordCount = 0;

    // ---------------- PRIORITY QUEUE (MAX HEAP) ----------------
    static int[] priorityHeap = new int[50];
    static int heapSize = 0;

    // ---------------- UNDO / REDO STACKS ----------------
    static String[] undoStack = new String[50];
    static int undoTop = -1;

    static String[] redoStack = new String[50];
    static int redoTop = -1;

    // ---------------- UTILITY FUNCTIONS ----------------
    static void pushUndo(String action) {
        undoStack[++undoTop] = action;
    }

    static String popUndo() {
        if (undoTop == -1) return null;
        return undoStack[undoTop--];
    }

    static void pushRedo(String action) {
        redoStack[++redoTop] = action;
    }

    static String popRedo() {
        if (redoTop == -1) return null;
        return redoStack[redoTop--];
    }

    // ---------------- HEAP FUNCTIONS ----------------
    static void insertPriority(int id) {
        priorityHeap[++heapSize] = id;
        int i = heapSize;

        // heapify up
        while (i > 1 && priorityHeap[i] > priorityHeap[i / 2]) {
            int temp = priorityHeap[i];
            priorityHeap[i] = priorityHeap[i / 2];
            priorityHeap[i / 2] = temp;
            i = i / 2;
        }
    }

    static int removePriority() {
        if (heapSize == 0) return -1;

        int max = priorityHeap[1];
        priorityHeap[1] = priorityHeap[heapSize--];

        // heapify down
        int i = 1;
        while (true) {
            int left = i * 2;
            int right = i * 2 + 1;
            int largest = i;

            if (left <= heapSize && priorityHeap[left] > priorityHeap[largest])
                largest = left;

            if (right <= heapSize && priorityHeap[right] > priorityHeap[largest])
                largest = right;

            if (largest == i) break;

            int temp = priorityHeap[i];
            priorityHeap[i] = priorityHeap[largest];
            priorityHeap[largest] = temp;

            i = largest;
        }

        return max;
    }

    // ---------------- CORE FUNCTIONS ----------------

    // 1. ADD NEW RECORD
    static void addRecord(int id, String d, String v, String f, String t) {
        tripId[recordCount] = id;
        driver[recordCount] = d;
        vehicle[recordCount] = v;
        from[recordCount] = f;
        to[recordCount] = t;
        completed[recordCount] = false;
        recordCount++;

        pushUndo("ADD " + id);
        System.out.println("Record added.");
    }

    // 2. SEARCH RECORD
    static void searchRecord(int id) {
        for (int i = 0; i < recordCount; i++) {
            if (tripId[i] == id) {
                System.out.println("Trip Found: Driver=" + driver[i] + ", Vehicle=" + vehicle[i]);
                return;
            }
        }
        System.out.println("Record Not Found.");
    }

    // 3. UPDATE OR DELETE
    static void updateRecord(int id, String newDriver) {
        for (int i = 0; i < recordCount; i++) {
            if (tripId[i] == id) {
                driver[i] = newDriver;
                pushUndo("UPDATE " + id);
                System.out.println("Record Updated.");
                return;
            }
        }
        System.out.println("Record Not Found.");
    }

    static void deleteRecord(int id) {
        for (int i = 0; i < recordCount; i++) {
            if (tripId[i] == id) {

                pushUndo("DELETE " + id);

                for (int j = i; j < recordCount - 1; j++) {
                    tripId[j] = tripId[j + 1];
                    driver[j] = driver[j + 1];
                    vehicle[j] = vehicle[j + 1];
                    from[j] = from[j + 1];
                    to[j] = to[j + 1];
                    completed[j] = completed[j + 1];
                }
                recordCount--;
                System.out.println("Record Deleted.");
                return;
            }
        }
        System.out.println("Record Not Found.");
    }

    // 4. DISPLAY SORTED RECORDS (by tripId)
    static void displaySorted() {
        for (int i = 0; i < recordCount - 1; i++) {
            for (int j = 0; j < recordCount - i - 1; j++) {
                if (tripId[j] > tripId[j + 1]) {
                    int tmp = tripId[j];
                    tripId[j] = tripId[j + 1];
                    tripId[j + 1] = tmp;

                    String t1 = driver[j];
                    driver[j] = driver[j + 1];
                    driver[j + 1] = t1;
                }
            }
        }

        System.out.println("---- Sorted Records ----");
        for (int i = 0; i < recordCount; i++) {
            System.out.println(tripId[i] + " | " + driver[i] + " | " + vehicle[i]);
        }
    }

    // 5. GENERATE REPORT
    static void report() {
        int comp = 0;
        for (int i = 0; i < recordCount; i++)
            if (completed[i]) comp++;

        System.out.println("Total Trips: " + recordCount);
        System.out.println("Completed Trips: " + comp);
        System.out.println("Pending Trips: " + (recordCount - comp));
    }

    // 6. PRIORITY TRIP PROCESSING
    static void addPriorityTrip(int id) {
        insertPriority(id);
        System.out.println("Trip added with priority.");
    }

    static void processUrgentTrip() {
        int urgent = removePriority();
        if (urgent == -1)
            System.out.println("No urgent trips.");
        else
            System.out.println("Urgent Trip Processed: " + urgent);
    }

    // 7. UNDO/REDO
    static void undo() {
        String last = popUndo();
        if (last == null) {
            System.out.println("Nothing to undo.");
            return;
        }
        pushRedo(last);
        System.out.println("Undo done: " + last);
    }

    static void redo() {
        String last = popRedo();
        if (last == null) {
            System.out.println("Nothing to redo.");
            return;
        }
        pushUndo(last);
        System.out.println("Redo done: " + last);
    }

    // --------------- MAIN MENU ---------------
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;

        while (true) {
            System.out.println("\n--- TRANSPORT MANAGEMENT SYSTEM ---");
            System.out.println("1. Add Record");
            System.out.println("2. Search");
            System.out.println("3. Update");
            System.out.println("4. Delete");
            System.out.println("5. Display Sorted");
            System.out.println("6. Reports");
            System.out.println("7. Add Priority Trip");
            System.out.println("8. Process Urgent Trip");
            System.out.println("9. Undo");
            System.out.println("10. Redo");
            System.out.println("11. Exit");
            System.out.print("Choice: ");
            choice = sc.nextInt();

            if (choice == 1) {
                System.out.print("Trip ID: "); int id = sc.nextInt();
                System.out.print("Driver: "); String d = sc.next();
                System.out.print("Vehicle: "); String v = sc.next();
                System.out.print("From: "); String f = sc.next();
                System.out.print("To: "); String t = sc.next();
                addRecord(id, d, v, f, t);
            }
            else if (choice == 2) {
                System.out.print("Enter ID: "); searchRecord(sc.nextInt());
            }
            else if (choice == 3) {
                System.out.print("ID: "); int id = sc.nextInt();
                System.out.print("New Driver: "); String d = sc.next();
                updateRecord(id, d);
            }
            else if (choice == 4) {
                System.out.print("Enter ID: "); deleteRecord(sc.nextInt());
            }
            else if (choice == 5) displaySorted();
            else if (choice == 6) report();
            else if (choice == 7) {
                System.out.print("Trip ID: "); addPriorityTrip(sc.nextInt());
            }
            else if (choice == 8) processUrgentTrip();
            else if (choice == 9) undo();
            else if (choice == 10) redo();
            else if (choice == 11) break;
            else System.out.println("Invalid choice.");
        }
    }
}