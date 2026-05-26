package bank.cs2045;

/**
 * CS2045 Bank – Loan Approval Test Suite
 * 33 test cases: Group A (Invalid, 7) + Group B (BVA, 12) + Group C (Business Logic, 14)
 *
 * Run: javac -d . LoanApproval.java LoanApprovalTest.java && java bank.cs2045.LoanApprovalTest
 */
public class LoanApprovalTest {

    // ── ANSI colours ──────────────────────────────────────────────────────
    private static final String GRN  = "\033[92m";
    private static final String RED  = "\033[91m";
    private static final String CYN  = "\033[96m";
    private static final String BLD  = "\033[1m";
    private static final String RST  = "\033[0m";

    // ── Test record ───────────────────────────────────────────────────────
    record TC(String id, int age, double income, int cs,
              String emp, String expected, String note) {}

    // ── Test data (33 TC) ─────────────────────────────────────────────────
    static final TC[] CASES = {

        // ── Group A: Invalid Input (TC01–TC07) ────────────────────────────
        new TC("TC01", 17,   20.0, 600, "C", LoanApproval.INVALID, "age < 18"),
        new TC("TC02", 66,   20.0, 600, "C", LoanApproval.INVALID, "age > 65"),
        new TC("TC03", 30,    4.9, 600, "C", LoanApproval.INVALID, "income < 5.0"),
        new TC("TC04", 30,  500.1, 600, "C", LoanApproval.INVALID, "income > 500.0"),
        new TC("TC05", 30,   20.0, 299, "C", LoanApproval.INVALID, "credit_score < 300"),
        new TC("TC06", 30,   20.0, 851, "C", LoanApproval.INVALID, "credit_score > 850"),
        new TC("TC07", 30,   20.0, 600, "X", LoanApproval.INVALID, "employment invalid"),

        // ── Group B: BVA boundaries (TC08–TC19) ──────────────────────────
        new TC("TC08", 18,   20.0, 600, "C", LoanApproval.APPROVE,        "age=18 (boundary min)"),
        new TC("TC09", 65,   20.0, 600, "C", LoanApproval.APPROVE,        "age=65 (boundary max)"),
        new TC("TC10", 30,    5.0, 600, "C", LoanApproval.REJECT,         "income=5.0 (min) → Med+<15+C"),
        new TC("TC11", 30,  500.0, 600, "C", LoanApproval.APPROVE,        "income=500.0 (max)"),
        new TC("TC12", 30,   14.9, 600, "C", LoanApproval.REJECT,         "income=14.9 (just below 15)"),
        new TC("TC13", 30,   15.0, 600, "C", LoanApproval.APPROVE,        "income=15.0 (split boundary)"),
        new TC("TC14", 30,   20.0, 300, "C", LoanApproval.REJECT,         "cs=300 (High min)"),
        new TC("TC15", 30,   20.0, 500, "C", LoanApproval.REJECT,         "cs=500 (High max)"),
        new TC("TC16", 30,   20.0, 501, "C", LoanApproval.APPROVE,        "cs=501 (Medium min)"),
        new TC("TC17", 30,   20.0, 700, "C", LoanApproval.APPROVE,        "cs=700 (Medium max)"),
        new TC("TC18", 30,   20.0, 701, "C", LoanApproval.APPROVE,        "cs=701 (Low min)"),
        new TC("TC19", 30,   20.0, 850, "C", LoanApproval.APPROVE,        "cs=850 (Low max)"),

        // ── Group C: Business logic – 6 reduced rules (TC20–TC33) ────────
        new TC("TC20", 30,   10.0, 400, "C", LoanApproval.REJECT,         "RR1: High+<15+C"),
        new TC("TC21", 30,   10.0, 400, "F", LoanApproval.REJECT,         "RR1: High+<15+F"),
        new TC("TC22", 30,   30.0, 400, "C", LoanApproval.REJECT,         "RR1: High+≥15+C"),
        new TC("TC23", 30,   30.0, 400, "F", LoanApproval.REJECT,         "RR1: High+≥15+F"),
        new TC("TC24", 30,   10.0, 600, "C", LoanApproval.REJECT,         "RR2: Med+<15+C"),
        new TC("TC25", 30,   10.0, 600, "F", LoanApproval.REJECT,         "RR2: Med+<15+F"),
        new TC("TC26", 30,   10.0, 750, "C", LoanApproval.MANUAL_REVIEW,  "RR3: Low+<15+C"),
        new TC("TC27", 30,   10.0, 750, "F", LoanApproval.REJECT,         "RR4: Low+<15+F"),
        new TC("TC28", 30,   20.0, 600, "C", LoanApproval.APPROVE,        "RR5: Med+≥15+C"),
        new TC("TC29", 30,   20.0, 750, "C", LoanApproval.APPROVE,        "RR5: Low+≥15+C"),
        new TC("TC30", 30,   15.0, 501, "C", LoanApproval.APPROVE,        "RR5: Med+income=15+C"),
        new TC("TC31", 30,   15.0, 701, "C", LoanApproval.APPROVE,        "RR5: Low+income=15+C"),
        new TC("TC32", 30,   20.0, 600, "F", LoanApproval.MANUAL_REVIEW,  "RR6: Med+≥15+F"),
        new TC("TC33", 30,   20.0, 750, "F", LoanApproval.MANUAL_REVIEW,  "RR6: Low+≥15+F"),
    };

    // ── Runner ────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        int passed = 0, failed = 0;

        System.out.println();
        System.out.println(BLD + "═".repeat(80) + RST);
        System.out.println(BLD + "  CS2045 LOAN APPROVAL — JAVA TEST RESULTS" + RST);
        System.out.println("═".repeat(80));

        String[] groupNames = {"A: Invalid Input", "B: BVA Boundary", "C: Business Logic"};
        int[][] groupRanges = {{0,7},{7,19},{19,33}};

        for (int g = 0; g < 3; g++) {
            int from = groupRanges[g][0], to = groupRanges[g][1];
            int gPass = 0;
            for (int i = from; i < to; i++) {
                String actual = LoanApproval.evaluate(
                    CASES[i].age(), CASES[i].income(),
                    CASES[i].cs(),  CASES[i].emp());
                if (actual.equals(CASES[i].expected())) gPass++;
            }
            System.out.printf("%n" + CYN + BLD + "  Group %s  (%d/%d passed)" + RST + "%n",
                groupNames[g], gPass, to - from);
            System.out.println("  " + "─".repeat(76));
            System.out.printf("  %-6s %-8s %4s %7s %5s %4s  %-16s %s%n",
                "TC", "Status", "age", "income", "cs", "emp", "Expected", "Note");
            System.out.println("  " + "─".repeat(76));

            for (int i = from; i < to; i++) {
                TC t = CASES[i];
                String actual = LoanApproval.evaluate(t.age(), t.income(), t.cs(), t.emp());
                boolean ok = actual.equals(t.expected());
                if (ok) passed++; else failed++;
                String status = ok
                    ? GRN + "PASS" + RST
                    : RED + "FAIL" + RST;
                System.out.printf("  %-6s %-18s %4d %7.1f %5d %4s  %-16s %s%n",
                    t.id(), status, t.age(), t.income(), t.cs(), t.emp(),
                    t.expected(), t.note());
                if (!ok)
                    System.out.printf("           %s← actual: %s%s%n", RED, actual, RST);
            }
        }

        int total = passed + failed;
        int barW = 52, barF = barW * passed / total;
        String bar = GRN + "█".repeat(barF) + RST + "░".repeat(barW - barF);
        System.out.println();
        System.out.println("═".repeat(80));
        System.out.println("  " + bar);
        String col = failed == 0 ? GRN : RED;
        System.out.printf("%n  %s%s  %d/%d PASSED  ·  %d FAILED%s%n",
            col, BLD, passed, total, failed, RST);
        if (failed == 0)
            System.out.println("  " + GRN + BLD + "  ✓ All 33 test cases PASSED" + RST);
        System.out.println("═".repeat(80));
        System.out.println();
        System.exit(failed == 0 ? 0 : 1);
    }
}
