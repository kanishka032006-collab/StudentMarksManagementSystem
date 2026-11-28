import java.util.Arrays;
import java.util.Scanner;

/**
 * ============================================================================
 * Project Title : Student Marks Management System
 * Description   : A menu-driven Core Java console application demonstrating
 *                 1D, 2D, and Jagged Arrays, along with comprehensive String,
 *                 StringBuilder, StringBuffer, and java.util.Arrays operations.
 * Concepts Used : Arrays (1D, 2D, Jagged), Strings (Immutability, methods),
 *                 StringBuilder, StringBuffer, Loops, Methods, Input Validation.
 * ============================================================================
 */
public class StudentMarksManagementSystem {

    // Maximum initial capacity for students (can expand dynamically using Arrays.copyOf)
    private static int capacity = 20;
    private static int studentCount = 0;

    // Parallel Arrays for Student Details
    private static int[] rollNumbers = new int[capacity];
    private static String[] names = new String[capacity];
    private static String[] departments = new String[capacity];

    // 2D Jagged Array for storing subject marks for each student
    // Each row marks[i] is a 1D array representing subject marks of student i
    private static int[][] marks = new int[capacity][];

    // Minimum passing mark for each subject
    private static final int PASS_MARK = 40;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Preload some initial records to make testing quick and convenient
        loadInitialData();

        boolean exit = false;
        while (!exit) {
            printMainMenu();
            int choice = getIntInput(scanner, "Enter your choice (1-9): ");

            System.out.println();
            switch (choice) {
                case 1:
                    addStudent(scanner);
                    break;
                case 2:
                    displayAllStudents();
                    break;
                case 3:
                    updateStudentMarks(scanner);
                    break;
                case 4:
                    calculateStudentResults();
                    break;
                case 5:
                    searchStudentMenu(scanner);
                    break;
                case 6:
                    sortStudentsMenu(scanner);
                    break;
                case 7:
                    stringOperationsMenu(scanner);
                    break;
                case 8:
                    displayClassStatistics();
                    break;
                case 9:
                    System.out.println("=====================================================");
                    System.out.println(" Thank you for using Student Marks Management System!");
                    System.out.println(" Program exited successfully.");
                    System.out.println("=====================================================");
                    exit = true;
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice! Please enter a number between 1 and 9.");
            }
            System.out.println();
        }

        scanner.close();
    }

    // =========================================================================
    // 0. INITIAL DATA LOADER
    // =========================================================================
    /**
     * Preloads sample student records demonstrating both fixed 5-subject arrays
     * and jagged arrays (students with different number of subjects/electives).
     */
    private static void loadInitialData() {
        // Student 1: 5 subjects (Standard)
        rollNumbers[0] = 101;
        names[0] = "Alice Smith";
        departments[0] = "Computer Science";
        marks[0] = new int[]{85, 92, 78, 88, 95}; // 1D array of 5 subjects

        // Student 2: 5 subjects (Standard)
        rollNumbers[1] = 102;
        names[1] = "Bob Johnson";
        departments[1] = "Electrical Engineering";
        marks[1] = new int[]{65, 58, 72, 60, 55};

        // Student 3: 4 subjects (Jagged Array demonstration)
        rollNumbers[2] = 103;
        names[2] = "Charlie Brown";
        departments[2] = "Mechanical Engineering";
        marks[2] = new int[]{90, 84, 91, 89}; // 4 subjects

        // Student 4: 6 subjects (Jagged Array demonstration)
        rollNumbers[3] = 104;
        names[3] = "Diana Prince";
        departments[3] = "Information Technology";
        marks[3] = new int[]{95, 98, 94, 92, 89, 97}; // 6 subjects

        // Student 5: 5 subjects (One fail mark demonstration)
        rollNumbers[4] = 105;
        names[4] = "Ethan Hunt";
        departments[4] = "Civil Engineering";
        marks[4] = new int[]{75, 38, 82, 67, 70}; // 38 is fail

        studentCount = 5;
    }

    // =========================================================================
    // 1. ADD STUDENT DETAILS & STORE MARKS
    // =========================================================================
    /**
     * Requirement 1 & 2:
     * - Enter student name, roll number, and department.
     * - Store student details using arrays.
     * - Store marks using a 1D array, and jagged 2D array for varying subject counts.
     */
    private static void addStudent(Scanner scanner) {
        System.out.println("-----------------------------------------------------");
        System.out.println("                ADD NEW STUDENT                      ");
        System.out.println("-----------------------------------------------------");

        // Check if array capacity is reached; if so, expand using Arrays.copyOf()
        if (studentCount >= capacity) {
            expandCapacity();
        }

        // 1. Roll Number (with duplicate check)
        int roll;
        while (true) {
            roll = getIntInput(scanner, "Enter Roll Number (e.g., 106): ");
            if (roll <= 0) {
                System.out.println("[ERROR] Roll number must be a positive integer.");
                continue;
            }
            if (findStudentIndexByRoll(roll) != -1) {
                System.out.println("[ERROR] Roll Number " + roll + " already exists! Please enter a unique roll number.");
            } else {
                break;
            }
        }

        // 2. Student Name
        System.out.print("Enter Student Full Name: ");
        String name = scanner.nextLine().trim();
        while (name.isEmpty()) {
            System.out.print("[ERROR] Name cannot be empty. Enter Student Full Name: ");
            name = scanner.nextLine().trim();
        }

        // 3. Department
        System.out.print("Enter Department: ");
        String dept = scanner.nextLine().trim();
        while (dept.isEmpty()) {
            System.out.print("[ERROR] Department cannot be empty. Enter Department: ");
            dept = scanner.nextLine().trim();
        }

        // 4. Number of Subjects (Supports standard 5 subjects or Jagged Array customization)
        System.out.println("\nSubject Configuration:");
        System.out.println("1. Standard 5 Subjects");
        System.out.println("2. Custom Number of Subjects (Jagged Array)");
        int subChoice = getIntInput(scanner, "Choose option (1 or 2): ");

        int numSubjects = 5;
        if (subChoice == 2) {
            while (true) {
                numSubjects = getIntInput(scanner, "Enter number of subjects (1 to 10): ");
                if (numSubjects >= 1 && numSubjects <= 10) {
                    break;
                }
                System.out.println("[ERROR] Please enter a valid number of subjects between 1 and 10.");
            }
        }

        // 5. Enter marks for each subject (1D array)
        int[] studentMarks = new int[numSubjects];
        System.out.println("\nEnter marks (0 - 100) for " + numSubjects + " subject(s):");
        for (int i = 0; i < numSubjects; i++) {
            while (true) {
                int mark = getIntInput(scanner, "  Subject " + (i + 1) + " Mark: ");
                if (mark >= 0 && mark <= 100) {
                    studentMarks[i] = mark;
                    break;
                }
                System.out.println("  [ERROR] Mark must be between 0 and 100.");
            }
        }

        // Store into parallel arrays and 2D jagged marks array
        rollNumbers[studentCount] = roll;
        names[studentCount] = name;
        departments[studentCount] = dept;
        marks[studentCount] = studentMarks; // 2D jagged array assignment

        studentCount++;
        System.out.println("\n[SUCCESS] Student '" + name + "' (Roll: " + roll + ") added successfully!");
    }

    /**
     * Dynamically doubles the capacity of all parallel arrays using Arrays.copyOf.
     */
    private static void expandCapacity() {
        int newCapacity = capacity * 2;
        rollNumbers = Arrays.copyOf(rollNumbers, newCapacity);
        names = Arrays.copyOf(names, newCapacity);
        departments = Arrays.copyOf(departments, newCapacity);
        marks = Arrays.copyOf(marks, newCapacity);
        capacity = newCapacity;
        System.out.println("[INFO] Array capacity expanded to " + newCapacity + " using Arrays.copyOf().");
    }

    // =========================================================================
    // 2. DISPLAY ALL STUDENTS
    // =========================================================================
    /**
     * Requirement 3:
     * - Display all student records.
     * - Iterate through arrays using loops.
     */
    private static void displayAllStudents() {
        System.out.println("=====================================================================================================");
        System.out.println("                                      ALL STUDENT RECORDS                                            ");
        System.out.println("=====================================================================================================");

        if (studentCount == 0) {
            System.out.println("No student records available to display.");
            return;
        }

        System.out.printf("%-6s | %-20s | %-22s | %-10s | %-30s%n",
                "Roll", "Name", "Department", "Subjects", "Marks (1D Array per Student)");
        System.out.println("-----------------------------------------------------------------------------------------------------");

        // Iterate through arrays using a for loop
        for (int i = 0; i < studentCount; i++) {
            String marksString = Arrays.toString(marks[i]); // Arrays.toString() demonstration
            System.out.printf("%-6d | %-20s | %-22s | %-10d | %-30s%n",
                    rollNumbers[i],
                    names[i],
                    departments[i],
                    marks[i].length,
                    marksString);
        }
        System.out.println("=====================================================================================================");
        System.out.println("Total Students Registered: " + studentCount);
    }

    // =========================================================================
    // 3. UPDATE STUDENT MARKS
    // =========================================================================
    /**
     * Requirement 3:
     * - Access and update student marks.
     */
    private static void updateStudentMarks(Scanner scanner) {
        System.out.println("-----------------------------------------------------");
        System.out.println("               UPDATE STUDENT MARKS                  ");
        System.out.println("-----------------------------------------------------");

        if (studentCount == 0) {
            System.out.println("No student records found to update.");
            return;
        }

        int roll = getIntInput(scanner, "Enter Roll Number of student to update: ");
        int index = findStudentIndexByRoll(roll);

        if (index == -1) {
            System.out.println("[ERROR] Student with Roll Number " + roll + " not found!");
            return;
        }

        System.out.println("\nStudent Found: " + names[index] + " (" + departments[index] + ")");
        System.out.println("Current Marks: " + Arrays.toString(marks[index]));

        int numSubjects = marks[index].length;
        System.out.println("\nSelect subject to update (1 to " + numSubjects + "):");
        for (int i = 0; i < numSubjects; i++) {
            System.out.println("  " + (i + 1) + ". Subject " + (i + 1) + " (Current Mark: " + marks[index][i] + ")");
        }

        int subIndex;
        while (true) {
            subIndex = getIntInput(scanner, "Enter subject number: ") - 1;
            if (subIndex >= 0 && subIndex < numSubjects) {
                break;
            }
            System.out.println("[ERROR] Invalid subject number. Please enter between 1 and " + numSubjects + ".");
        }

        int newMark;
        while (true) {
            newMark = getIntInput(scanner, "Enter new mark for Subject " + (subIndex + 1) + " (0-100): ");
            if (newMark >= 0 && newMark <= 100) {
                break;
            }
            System.out.println("[ERROR] Mark must be between 0 and 100.");
        }

        int oldMark = marks[index][subIndex];
        marks[index][subIndex] = newMark;

        System.out.println("\n[SUCCESS] Subject " + (subIndex + 1) + " mark updated from " + oldMark + " to " + newMark + "!");
        System.out.println("Updated Marks: " + Arrays.toString(marks[index]));
    }

    // =========================================================================
    // 4. CALCULATE RESULTS
    // =========================================================================
    /**
     * Requirement 4:
     * - Calculate total marks and average.
     * - Find highest and lowest marks.
     * - Display pass or fail status and grade.
     */
    private static void calculateStudentResults() {
        System.out.println("===============================================================================================================");
        System.out.println("                                          STUDENT ACADEMIC RESULTS                                             ");
        System.out.println("===============================================================================================================");

        if (studentCount == 0) {
            System.out.println("No student records available.");
            return;
        }

        System.out.printf("%-6s | %-18s | %-5s | %-7s | %-5s | %-5s | %-6s | %-6s | %-20s%n",
                "Roll", "Name", "Total", "Average", "High", "Low", "Grade", "Status", "Remarks");
        System.out.println("---------------------------------------------------------------------------------------------------------------");

        for (int i = 0; i < studentCount; i++) {
            int[] currentMarks = marks[i];
            int total = calculateTotal(currentMarks);
            double avg = calculateAverage(currentMarks);
            int highest = findHighest(currentMarks);
            int lowest = findLowest(currentMarks);
            boolean pass = isPass(currentMarks);
            String grade = calculateGrade(avg, pass);
            String status = pass ? "PASS" : "FAIL";
            String remarks = pass ? (avg >= 75 ? "Distinction" : "Passed") : "Needs Improvement";

            System.out.printf("%-6d | %-18s | %-5d | %-7.2f | %-5d | %-5d | %-6s | %-6s | %-20s%n",
                    rollNumbers[i], names[i], total, avg, highest, lowest, grade, status, remarks);
        }
        System.out.println("===============================================================================================================");
        System.out.println("Note: Passing criteria requires at least " + PASS_MARK + " marks in EVERY subject.");
    }

    // Calculation helper methods
    private static int calculateTotal(int[] studentMarks) {
        int sum = 0;
        for (int mark : studentMarks) { // Enhanced for-loop demonstration
            sum += mark;
        }
        return sum;
    }

    private static double calculateAverage(int[] studentMarks) {
        if (studentMarks.length == 0) return 0.0;
        return (double) calculateTotal(studentMarks) / studentMarks.length;
    }

    private static int findHighest(int[] studentMarks) {
        int max = studentMarks[0];
        for (int i = 1; i < studentMarks.length; i++) {
            if (studentMarks[i] > max) {
                max = studentMarks[i];
            }
        }
        return max;
    }

    private static int findLowest(int[] studentMarks) {
        int min = studentMarks[0];
        for (int i = 1; i < studentMarks.length; i++) {
            if (studentMarks[i] < min) {
                min = studentMarks[i];
            }
        }
        return min;
    }

    private static boolean isPass(int[] studentMarks) {
        for (int mark : studentMarks) {
            if (mark < PASS_MARK) {
                return false; // Failed in at least one subject
            }
        }
        return true;
    }

    private static String calculateGrade(double avg, boolean pass) {
        if (!pass) return "F";
        if (avg >= 90) return "A+";
        if (avg >= 80) return "A";
        if (avg >= 70) return "B";
        if (avg >= 60) return "C";
        if (avg >= 50) return "D";
        return "E";
    }

    // =========================================================================
    // 5. SEARCH STUDENT
    // =========================================================================
    /**
     * Requirement 5:
     * - Search by roll number.
     * - Search by student name.
     */
    private static void searchStudentMenu(Scanner scanner) {
        boolean back = false;
        while (!back) {
            System.out.println("-----------------------------------------------------");
            System.out.println("                   SEARCH STUDENT                    ");
            System.out.println("-----------------------------------------------------");
            System.out.println("1. Search by Roll Number (Linear Search)");
            System.out.println("2. Search by Roll Number (Binary Search - requires sorted roll numbers)");
            System.out.println("3. Search by Student Name (Case-insensitive match)");
            System.out.println("4. Back to Main Menu");

            int choice = getIntInput(scanner, "Enter search choice (1-4): ");
            System.out.println();
            switch (choice) {
                case 1:
                    searchByRollNumber(scanner);
                    break;
                case 2:
                    searchByRollNumberBinary(scanner);
                    break;
                case 3:
                    searchByName(scanner);
                    break;
                case 4:
                    back = true;
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice. Please select 1 to 4.");
            }
            if (!back) System.out.println();
        }
    }

    private static void searchByRollNumber(Scanner scanner) {
        int roll = getIntInput(scanner, "Enter Roll Number to search: ");
        int index = findStudentIndexByRoll(roll); // Linear search

        if (index != -1) {
            System.out.println("\n[MATCH FOUND via Linear Search]");
            displaySingleStudentCard(index);
        } else {
            System.out.println("\n[NOT FOUND] No student found with Roll Number " + roll + ".");
        }
    }

    /**
     * Demonstrates Arrays.binarySearch() as required by technical requirements.
     */
    private static void searchByRollNumberBinary(Scanner scanner) {
        int roll = getIntInput(scanner, "Enter Roll Number to search with Arrays.binarySearch(): ");

        // Create a sorted copy of roll numbers to meet Arrays.binarySearch precondition
        int[] sortedRolls = Arrays.copyOf(rollNumbers, studentCount);
        Arrays.sort(sortedRolls);

        System.out.println("Sorted Roll Numbers: " + Arrays.toString(sortedRolls));
        int searchResult = Arrays.binarySearch(sortedRolls, roll);

        if (searchResult >= 0) {
            System.out.println("[SUCCESS] Roll Number " + roll + " found at index " + searchResult + " in sorted array!");
            // Map back to student details
            int origIndex = findStudentIndexByRoll(roll);
            if (origIndex != -1) {
                displaySingleStudentCard(origIndex);
            }
        } else {
            System.out.println("[NOT FOUND] Roll Number " + roll + " not found (Insertion point: " + (-searchResult - 1) + ").");
        }
    }

    private static void searchByName(Scanner scanner) {
        System.out.print("Enter Student Name or part of name to search: ");
        String searchName = scanner.nextLine().trim();

        if (searchName.isEmpty()) {
            System.out.println("[ERROR] Search query cannot be empty.");
            return;
        }

        boolean found = false;
        System.out.println("\n--- Search Results for \"" + searchName + "\" ---");
        for (int i = 0; i < studentCount; i++) {
            // Case-insensitive comparison using contains / equalsIgnoreCase
            if (names[i].toLowerCase().contains(searchName.toLowerCase())) {
                displaySingleStudentCard(i);
                found = true;
            }
        }

        if (!found) {
            System.out.println("[NOT FOUND] No student matches name: \"" + searchName + "\".");
        }
    }

    private static void displaySingleStudentCard(int index) {
        int[] currentMarks = marks[index];
        int total = calculateTotal(currentMarks);
        double avg = calculateAverage(currentMarks);
        boolean pass = isPass(currentMarks);

        System.out.println("-----------------------------------------------------");
        System.out.println(" Roll Number  : " + rollNumbers[index]);
        System.out.println(" Name         : " + names[index]);
        System.out.println(" Department   : " + departments[index]);
        System.out.println(" Subjects     : " + currentMarks.length);
        System.out.println(" Marks        : " + Arrays.toString(currentMarks));
        System.out.println(" Total Marks  : " + total + " / " + (currentMarks.length * 100));
        System.out.printf(" Average      : %.2f%%%n", avg);
        System.out.println(" Status       : " + (pass ? "PASS" : "FAIL"));
        System.out.println(" Grade        : " + calculateGrade(avg, pass));
        System.out.println("-----------------------------------------------------");
    }

    private static int findStudentIndexByRoll(int roll) {
        for (int i = 0; i < studentCount; i++) {
            if (rollNumbers[i] == roll) {
                return i;
            }
        }
        return -1;
    }

    // =========================================================================
    // 6. SORT STUDENT RECORDS
    // =========================================================================
    /**
     * Requirement 6:
     * - Sort students by name.
     * - Sort students by total marks.
     * Synchronizes swaps across all parallel arrays.
     */
    private static void sortStudentsMenu(Scanner scanner) {
        boolean back = false;
        while (!back) {
            System.out.println("-----------------------------------------------------");
            System.out.println("                 SORT STUDENT RECORDS                ");
            System.out.println("-----------------------------------------------------");
            System.out.println("1. Sort by Student Name (Alphabetical A - Z)");
            System.out.println("2. Sort by Total Marks (Rank-wise Descending)");
            System.out.println("3. Back to Main Menu");

            int choice = getIntInput(scanner, "Enter your choice (1-3): ");
            System.out.println();
            switch (choice) {
                case 1:
                    sortByName();
                    System.out.println("[SUCCESS] Students sorted alphabetically by Name.");
                    displayAllStudents();
                    break;
                case 2:
                    sortByTotalMarks();
                    System.out.println("[SUCCESS] Students sorted by Total Marks (Descending).");
                    calculateStudentResults();
                    break;
                case 3:
                    back = true;
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice. Please select 1, 2, or 3.");
            }
            if (!back) System.out.println();
        }
    }

    /**
     * Bubble Sort by Student Name using String.compareTo().
     * Swaps rollNumbers, names, departments, and marks arrays synchronously.
     */
    private static void sortByName() {
        for (int i = 0; i < studentCount - 1; i++) {
            for (int j = 0; j < studentCount - i - 1; j++) {
                // String compareTo() for alphabetical ordering
                if (names[j].compareToIgnoreCase(names[j + 1]) > 0) {
                    swapStudents(j, j + 1);
                }
            }
        }
    }

    /**
     * Bubble Sort by Total Marks descending (Rank 1 to N).
     */
    private static void sortByTotalMarks() {
        for (int i = 0; i < studentCount - 1; i++) {
            for (int j = 0; j < studentCount - i - 1; j++) {
                int total1 = calculateTotal(marks[j]);
                int total2 = calculateTotal(marks[j + 1]);
                if (total1 < total2) { // Descending order
                    swapStudents(j, j + 1);
                }
            }
        }
    }

    private static void swapStudents(int i, int j) {
        // Swap roll numbers
        int tempRoll = rollNumbers[i];
        rollNumbers[i] = rollNumbers[j];
        rollNumbers[j] = tempRoll;

        // Swap names
        String tempName = names[i];
        names[i] = names[j];
        names[j] = tempName;

        // Swap departments
        String tempDept = departments[i];
        departments[i] = departments[j];
        departments[j] = tempDept;

        // Swap marks (2D jagged array rows)
        int[] tempMarks = marks[i];
        marks[i] = marks[j];
        marks[j] = tempMarks;
    }

    // =========================================================================
    // 7. STRING OPERATIONS SUITE
    // =========================================================================
    /**
     * Requirement 7:
     * - Compare student names using equals().
     * - Demonstrate String immutability.
     * - Use StringBuilder to format student details.
     * - Use StringBuffer for modifying strings.
     * - Use String concatenation and String formatting.
     * - Split and join student names.
     * - Count character frequency in student names.
     * - Count words in a department description.
     * - Check whether a student name is a palindrome.
     * - Check whether two strings are anagrams.
     */
    private static void stringOperationsMenu(Scanner scanner) {
        boolean back = false;
        while (!back) {
            System.out.println("------------------------------------------------------------------");
            System.out.println("                    STRING OPERATIONS MENU                        ");
            System.out.println("------------------------------------------------------------------");
            System.out.println(" 1. Compare Student Names using equals() & equalsIgnoreCase()");
            System.out.println(" 2. Demonstrate String Immutability");
            System.out.println(" 3. Format Student Details using StringBuilder");
            System.out.println(" 4. Modify Strings using StringBuffer (Thread-Safe Buffer)");
            System.out.println(" 5. Demonstrate String Concatenation & String Formatting");
            System.out.println(" 6. Split and Join Student Names");
            System.out.println(" 7. Count Character Frequency in a Student Name");
            System.out.println(" 8. Count Words in a Department Description");
            System.out.println(" 9. Check whether a String/Name is a Palindrome");
            System.out.println("10. Check whether Two Strings are Anagrams");
            System.out.println("11. Run ALL String Operations Demonstrations (Full Showcase)");
            System.out.println("12. Back to Main Menu");

            int choice = getIntInput(scanner, "Enter your choice (1-12): ");
            System.out.println();

            switch (choice) {
                case 1:
                    demoNameComparison(scanner);
                    break;
                case 2:
                    demoStringImmutability();
                    break;
                case 3:
                    demoStringBuilderFormatting();
                    break;
                case 4:
                    demoStringBufferModification();
                    break;
                case 5:
                    demoConcatenationAndFormatting();
                    break;
                case 6:
                    demoSplitAndJoin(scanner);
                    break;
                case 7:
                    demoCharacterFrequency(scanner);
                    break;
                case 8:
                    demoWordCount(scanner);
                    break;
                case 9:
                    demoPalindrome(scanner);
                    break;
                case 10:
                    demoAnagram(scanner);
                    break;
                case 11:
                    runAllStringDemonstrations();
                    break;
                case 12:
                    back = true;
                    break;
                default:
                    System.out.println("[ERROR] Invalid choice! Please select between 1 and 12.");
            }
            System.out.println();
        }
    }

    // 7.1 Compare student names using equals() and equalsIgnoreCase()
    private static void demoNameComparison(Scanner scanner) {
        System.out.println("=== 1. String Comparison using equals() & equalsIgnoreCase() ===");
        System.out.print("Enter First Name: ");
        String s1 = scanner.nextLine().trim();
        System.out.print("Enter Second Name: ");
        String s2 = scanner.nextLine().trim();

        System.out.println("\nResults:");
        System.out.println("  s1.equals(s2)             : " + s1.equals(s2) + " (Case-sensitive check)");
        System.out.println("  s1.equalsIgnoreCase(s2)   : " + s1.equalsIgnoreCase(s2) + " (Case-insensitive check)");
        System.out.println("  s1.compareTo(s2)          : " + s1.compareTo(s2) + " (Lexicographical order)");
        System.out.println("  (s1 == s2)                : " + (s1 == s2) + " (Reference equality in heap/pool)");
    }

    // 7.2 Demonstrate String Immutability
    private static void demoStringImmutability() {
        System.out.println("=== 2. Demonstration of String Immutability ===");
        String original = "Java";
        System.out.println("Original String                  : " + original);
        System.out.println("Memory Identity HashCode         : " + System.identityHashCode(original));

        // Attempt to modify without reassignment
        original.concat(" Programming");
        System.out.println("After calling .concat(\" Programming\") without reassignment:");
        System.out.println("Original String remains unchanged: " + original);

        // Reassigning creates a completely new String object
        original = original.concat(" Programming");
        System.out.println("\nAfter reassignment (original = original.concat(\" Programming\")):");
        System.out.println("New String Value                 : " + original);
        System.out.println("New Memory Identity HashCode     : " + System.identityHashCode(original));
        System.out.println("Conclusion: In Java, String objects are immutable. Any modification creates a new object.");
    }

    // 7.3 Format Student Details using StringBuilder
    private static void demoStringBuilderFormatting() {
        System.out.println("=== 3. Format Student Details using StringBuilder ===");
        if (studentCount == 0) {
            System.out.println("No student records available.");
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("================ STUDENT REPORT CARD ================\n");
        for (int i = 0; i < studentCount; i++) {
            sb.append(String.format("Student #%d:\n", (i + 1)))
              .append("  Roll No    : ").append(rollNumbers[i]).append("\n")
              .append("  Name       : ").append(names[i]).append("\n")
              .append("  Department : ").append(departments[i]).append("\n")
              .append("  Marks      : ").append(Arrays.toString(marks[i])).append("\n")
              .append("  Total      : ").append(calculateTotal(marks[i])).append("\n")
              .append("  Average    : ").append(String.format("%.2f", calculateAverage(marks[i]))).append("%\n")
              .append("-----------------------------------------------------\n");
        }
        System.out.print(sb.toString());
    }

    // 7.4 Modify Strings using StringBuffer
    private static void demoStringBufferModification() {
        System.out.println("=== 4. Modifying Strings using StringBuffer (Mutable & Thread-Safe) ===");
        StringBuffer buffer = new StringBuffer("Department: CSE");
        System.out.println("Initial StringBuffer : " + buffer);

        // Append
        buffer.append(" - Section A");
        System.out.println("After append()       : " + buffer);

        // Insert
        buffer.insert(12, "Advanced ");
        System.out.println("After insert()       : " + buffer);

        // Replace
        buffer.replace(0, 10, "Dept");
        System.out.println("After replace()      : " + buffer);

        // Reverse
        buffer.reverse();
        System.out.println("After reverse()      : " + buffer);

        // Reverse back
        buffer.reverse();
        System.out.println("Reversed back        : " + buffer);
        System.out.println("Length: " + buffer.length() + ", Capacity: " + buffer.capacity());
    }

    // 7.5 String Concatenation and String Formatting
    private static void demoConcatenationAndFormatting() {
        System.out.println("=== 5. String Concatenation and String Formatting ===");
        String first = "Student";
        String second = "Portal";

        // Operator concatenation
        String usingPlus = first + " " + second + " 2026";
        System.out.println("Concatenation using '+' operator : " + usingPlus);

        // Method concatenation
        String usingConcat = first.concat(" ").concat(second);
        System.out.println("Concatenation using .concat()     : " + usingConcat);

        // String formatting
        String formatted = String.format("Formatted Record: ID=%04d | Name=%-15s | Percentage=%6.2f%%",
                101, "Alice Smith", 87.60);
        System.out.println("Formatted String (String.format) : " + formatted);
    }

    // 7.6 Split and Join Student Names
    private static void demoSplitAndJoin(Scanner scanner) {
        System.out.println("=== 6. Split and Join Student Names ===");
        System.out.print("Enter full student name (First Middle Last): ");
        String fullName = scanner.nextLine().trim();

        if (fullName.isEmpty()) {
            fullName = "John Ronald Reuel Tolkien";
            System.out.println("Using default sample name: " + fullName);
        }

        // Split into tokens
        String[] parts = fullName.split("\\s+");
        System.out.println("\nSplit into parts (Array length: " + parts.length + "):");
        for (int i = 0; i < parts.length; i++) {
            System.out.println("  Part [" + i + "]: " + parts[i]);
        }

        // Join back using delimiter
        String joinedWithHyphen = String.join("-", parts);
        System.out.println("\nJoined with hyphen '-' : " + joinedWithHyphen);

        String joinedWithComma = String.join(", ", parts);
        System.out.println("Joined with comma  ', ' : " + joinedWithComma);
    }

    // 7.7 Count Character Frequency in Student Names
    private static void demoCharacterFrequency(Scanner scanner) {
        System.out.println("=== 7. Count Character Frequency in Student Name ===");
        System.out.print("Enter name to analyze character frequency: ");
        String input = scanner.nextLine().trim();

        if (input.isEmpty()) {
            if (studentCount > 0) {
                input = names[0];
            } else {
                input = "Alice Smith";
            }
            System.out.println("Using sample name: " + input);
        }

        // Array-based frequency counter for ASCII characters (0 - 255)
        int[] freq = new int[256];
        char[] chars = input.toCharArray();

        for (char c : chars) {
            if (c != ' ') { // Ignore spaces
                freq[c]++;
            }
        }

        System.out.println("\nCharacter Frequency Table for \"" + input + "\":");
        System.out.println("-------------------------");
        System.out.printf("%-10s | %-10s%n", "Character", "Frequency");
        System.out.println("-------------------------");
        for (int i = 0; i < 256; i++) {
            if (freq[i] > 0) {
                System.out.printf("   '%-5c' | %-10d%n", (char) i, freq[i]);
            }
        }
        System.out.println("-------------------------");
    }

    // 7.8 Count Words in a Department Description
    private static void demoWordCount(Scanner scanner) {
        System.out.println("=== 8. Count Words in Department Description ===");
        System.out.println("Enter a department description or press Enter for default sample:");
        String desc = scanner.nextLine().trim();

        if (desc.isEmpty()) {
            desc = "The Department of Computer Science and Engineering fosters innovation, programming excellence, and deep learning.";
            System.out.println("Using sample description:\n\"" + desc + "\"");
        }

        // Split by whitespace
        String[] words = desc.split("\\s+");
        int count = desc.isEmpty() ? 0 : words.length;

        System.out.println("\nTotal Words Count: " + count);
        System.out.println("Words List: " + Arrays.toString(words));
    }

    // 7.9 Check whether a student name or string is a Palindrome
    private static void demoPalindrome(Scanner scanner) {
        System.out.println("=== 9. Check Palindrome String / Name ===");
        System.out.print("Enter word or name to test: ");
        String text = scanner.nextLine().trim();

        if (text.isEmpty()) {
            text = "Madam";
            System.out.println("Using sample: " + text);
        }

        boolean result = isPalindrome(text);
        System.out.println("\nAnalysis:");
        System.out.println("  Original Text      : \"" + text + "\"");
        System.out.println("  Cleaned Lowercase  : \"" + text.replaceAll("[^a-zA-Z0-9]", "").toLowerCase() + "\"");
        System.out.println("  Is Palindrome?     : " + (result ? "YES, it is a Palindrome!" : "NO, it is NOT a Palindrome."));
    }

    private static boolean isPalindrome(String str) {
        // Remove spaces and punctuation, convert to lowercase
        String clean = str.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        int left = 0;
        int right = clean.length() - 1;

        while (left < right) {
            if (clean.charAt(left) != clean.charAt(right)) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

    // 7.10 Check whether two strings are Anagrams
    private static void demoAnagram(Scanner scanner) {
        System.out.println("=== 10. Check whether Two Strings are Anagrams ===");
        System.out.print("Enter First String  : ");
        String s1 = scanner.nextLine().trim();
        System.out.print("Enter Second String : ");
        String s2 = scanner.nextLine().trim();

        if (s1.isEmpty() || s2.isEmpty()) {
            s1 = "Listen";
            s2 = "Silent";
            System.out.println("Using default sample: \"" + s1 + "\" and \"" + s2 + "\"");
        }

        boolean result = isAnagram(s1, s2);
        System.out.println("\nAnalysis:");
        System.out.println("  String 1     : \"" + s1 + "\"");
        System.out.println("  String 2     : \"" + s2 + "\"");
        System.out.println("  Are Anagrams?: " + (result ? "YES! They are anagrams." : "NO! They are not anagrams."));
    }

    /**
     * Checks if two strings are anagrams using toCharArray(), Arrays.sort(), and Arrays.equals().
     */
    private static boolean isAnagram(String str1, String str2) {
        // Clean strings (remove spaces, lowercase)
        String s1 = str1.replaceAll("\\s+", "").toLowerCase();
        String s2 = str2.replaceAll("\\s+", "").toLowerCase();

        if (s1.length() != s2.length()) {
            return false;
        }

        char[] arr1 = s1.toCharArray();
        char[] arr2 = s2.toCharArray();

        // Use Arrays.sort() and Arrays.equals()
        Arrays.sort(arr1);
        Arrays.sort(arr2);

        return Arrays.equals(arr1, arr2);
    }

    // 7.11 Run All String Demonstrations at once
    private static void runAllStringDemonstrations() {
        System.out.println("******************************************************************");
        System.out.println("             RUNNING ALL STRING OPERATIONS DEMONSTRATIONS         ");
        System.out.println("******************************************************************\n");

        // 1. Comparison
        System.out.println("1. String Comparison:");
        String a = "Alice";
        String b = "alice";
        System.out.println("   \"Alice\".equals(\"alice\")           : " + a.equals(b));
        System.out.println("   \"Alice\".equalsIgnoreCase(\"alice\")  : " + a.equalsIgnoreCase(b));

        // 2. Immutability
        System.out.println("\n2. String Immutability:");
        demoStringImmutability();

        // 3. StringBuilder
        System.out.println("\n3. StringBuilder Report Card Preview:");
        demoStringBuilderFormatting();

        // 4. StringBuffer
        System.out.println("\n4. StringBuffer Modifying Methods:");
        demoStringBufferModification();

        // 5. Concatenation and Formatting
        System.out.println("\n5. Concatenation and Formatting:");
        demoConcatenationAndFormatting();

        // 6. Split & Join
        System.out.println("\n6. Split and Join:");
        String testName = "John William Smith";
        String[] parts = testName.split(" ");
        System.out.println("   Split: " + Arrays.toString(parts));
        System.out.println("   Join with '/': " + String.join("/", parts));

        // 7. Character Frequency
        System.out.println("\n7. Character Frequency for \"Engineering\":");
        String word = "Engineering";
        int[] freq = new int[256];
        for (char c : word.toCharArray()) freq[c]++;
        for (int i = 0; i < 256; i++) {
            if (freq[i] > 0) {
                System.out.print("   '" + (char) i + "': " + freq[i]);
            }
        }
        System.out.println();

        // 8. Word Count
        System.out.println("\n8. Word Count in Department Description:");
        String desc = "Computer Science Department promotes software engineering practices.";
        System.out.println("   Text: \"" + desc + "\"");
        System.out.println("   Word Count: " + desc.split("\\s+").length);

        // 9. Palindrome
        System.out.println("\n9. Palindrome Check:");
        System.out.println("   \"Madam\" -> " + isPalindrome("Madam"));
        System.out.println("   \"Student\" -> " + isPalindrome("Student"));

        // 10. Anagram
        System.out.println("\n10. Anagram Check:");
        System.out.println("   \"Silent\" & \"Listen\" -> " + isAnagram("Silent", "Listen"));
        System.out.println("   \"Java\" & \"Python\"   -> " + isAnagram("Java", "Python"));

        System.out.println("\n******************************************************************");
        System.out.println("                 ALL STRING DEMONSTRATIONS COMPLETED              ");
        System.out.println("******************************************************************");
    }

    // =========================================================================
    // 8. DISPLAY CLASS STATISTICS & ARRAY OPERATIONS
    // =========================================================================
    /**
     * Requirement 8 & Menu Option 8:
     * - Display Class Statistics (Topper, lowest scorer, class average, pass %).
     * - Demonstrate Array Operations:
     *   * Copy student marks into another array (Arrays.copyOf)
     *   * Compare two arrays (Arrays.equals)
     *   * Arrays.sort(), Arrays.binarySearch(), Arrays.toString()
     */
    private static void displayClassStatistics() {
        System.out.println("=================================================================================");
        System.out.println("                          CLASS STATISTICS & INSIGHTS                            ");
        System.out.println("=================================================================================");

        if (studentCount == 0) {
            System.out.println("No student records available for statistics.");
            return;
        }

        int topperIndex = 0;
        int lowestIndex = 0;
        double highestAvg = calculateAverage(marks[0]);
        double lowestAvg = calculateAverage(marks[0]);
        double totalClassAvgSum = 0;
        int passCount = 0;

        for (int i = 0; i < studentCount; i++) {
            double avg = calculateAverage(marks[i]);
            totalClassAvgSum += avg;

            if (avg > highestAvg) {
                highestAvg = avg;
                topperIndex = i;
            }
            if (avg < lowestAvg) {
                lowestAvg = avg;
                lowestIndex = i;
            }
            if (isPass(marks[i])) {
                passCount++;
            }
        }

        double overallClassAvg = totalClassAvgSum / studentCount;
        double passPercentage = ((double) passCount / studentCount) * 100.0;

        System.out.println("Total Students Enrolled      : " + studentCount);
        System.out.printf("Class Overall Average        : %.2f%%%n", overallClassAvg);
        System.out.printf("Class Pass Percentage        : %.2f%% (%d passed, %d failed)%n",
                passPercentage, passCount, (studentCount - passCount));
        System.out.println("---------------------------------------------------------------------------------");
        System.out.printf("Class Topper                 : %s (Roll: %d) with %.2f%% average%n",
                names[topperIndex], rollNumbers[topperIndex], highestAvg);
        System.out.printf("Lowest Scorer                : %s (Roll: %d) with %.2f%% average%n",
                names[lowestIndex], rollNumbers[lowestIndex], lowestAvg);
        System.out.println("=================================================================================");

        // Array Operations Demonstration
        demonstrateArrayOperations();
    }

    /**
     * Dedicated method showcasing:
     * 1. Arrays.copyOf()
     * 2. Arrays.equals()
     * 3. Arrays.sort()
     * 4. Arrays.toString()
     * 5. Arrays.binarySearch()
     */
    private static void demonstrateArrayOperations() {
        System.out.println("\n---------------------------------------------------------------------------------");
        System.out.println("                       ARRAY OPERATIONS DEMONSTRATION                            ");
        System.out.println("---------------------------------------------------------------------------------");

        if (studentCount == 0) return;

        // Choose Student 1's marks for array operations demo
        int[] originalMarks = marks[0];
        System.out.println("1. Original Marks Array for Student 1 (" + names[0] + "):");
        System.out.println("   Using Arrays.toString() : " + Arrays.toString(originalMarks));

        // 2. Arrays.copyOf()
        int[] copiedMarks = Arrays.copyOf(originalMarks, originalMarks.length);
        System.out.println("\n2. Copied Marks using Arrays.copyOf():");
        System.out.println("   Copied Array             : " + Arrays.toString(copiedMarks));

        // 3. Arrays.equals() before sorting
        boolean areEqualBefore = Arrays.equals(originalMarks, copiedMarks);
        System.out.println("\n3. Comparing Arrays using Arrays.equals():");
        System.out.println("   Arrays.equals(original, copy) : " + areEqualBefore + " (Exact element-wise match)");

        // 4. Arrays.sort()
        Arrays.sort(copiedMarks);
        System.out.println("\n4. Sorting Copied Array using Arrays.sort():");
        System.out.println("   Sorted Copied Array      : " + Arrays.toString(copiedMarks));
        System.out.println("   Original Remains         : " + Arrays.toString(originalMarks));

        // Arrays.equals() after sorting
        boolean areEqualAfter = Arrays.equals(originalMarks, copiedMarks);
        System.out.println("   Arrays.equals() after sort    : " + areEqualAfter);

        // 5. Arrays.binarySearch()
        int target = copiedMarks[copiedMarks.length / 2]; // middle element in sorted array
        int searchIndex = Arrays.binarySearch(copiedMarks, target);
        System.out.println("\n5. Binary Search using Arrays.binarySearch():");
        System.out.println("   Searching for mark " + target + " in sorted array:");
        System.out.println("   Found at index           : " + searchIndex);

        // Searching for non-existent mark
        int nonExistent = 999;
        int notFoundIndex = Arrays.binarySearch(copiedMarks, nonExistent);
        System.out.println("   Searching for non-existent mark " + nonExistent + ": returned index " + notFoundIndex);

        // 6. Jagged Array Inspection
        System.out.println("\n6. Jagged 2D Array Inspection (Students have different numbers of subjects):");
        for (int i = 0; i < studentCount; i++) {
            System.out.printf("   Row marks[%d] for %-15s has length %d -> %s%n",
                    i, names[i], marks[i].length, Arrays.toString(marks[i]));
        }
        System.out.println("---------------------------------------------------------------------------------");
    }

    // =========================================================================
    // UI & INPUT UTILITIES
    // =========================================================================
    private static void printMainMenu() {
        System.out.println("=====================================================");
        System.out.println("          STUDENT MARKS MANAGEMENT SYSTEM            ");
        System.out.println("=====================================================");
        System.out.println(" 1. Add Student");
        System.out.println(" 2. Display All Students");
        System.out.println(" 3. Update Student Marks");
        System.out.println(" 4. Calculate Student Results");
        System.out.println(" 5. Search Student");
        System.out.println(" 6. Sort Students");
        System.out.println(" 7. String Operations");
        System.out.println(" 8. Display Class Statistics");
        System.out.println(" 9. Exit");
        System.out.println("=====================================================");
    }

    /**
     * Helper to read an integer safely with input validation.
     */
    private static int getIntInput(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[ERROR] Invalid number format! Please enter an integer.");
            }
        }
    }
}
