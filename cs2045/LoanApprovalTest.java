package cs2045;

public class LoanApprovalTest {

    record TC(String id, int age, double income, int cs,
              String emp, String expected, String note) {}

    static final TC[] CASES = {
        // Invalid Input
        new TC("TC01", 17,   20.0, 600, "C", LoanApproval.INVALID,       "age < 18"),
        new TC("TC02", 66,   20.0, 600, "C", LoanApproval.INVALID,       "age > 65"),
        new TC("TC03", 30,    4.9, 600, "C", LoanApproval.INVALID,       "income < 5.0"),
        new TC("TC04", 30,  500.1, 600, "C", LoanApproval.INVALID,       "income > 500.0"),
        new TC("TC05", 30,   20.0, 299, "C", LoanApproval.INVALID,       "cs < 300"),
        new TC("TC06", 30,   20.0, 851, "C", LoanApproval.INVALID,       "cs > 850"),
        new TC("TC07", 30,   20.0, 600, "X", LoanApproval.INVALID,       "employment invalid"),
        // BVA
        new TC("TC08", 18,   20.0, 600, "C", LoanApproval.APPROVE,       "age=18 min"),
        new TC("TC09", 65,   20.0, 600, "C", LoanApproval.APPROVE,       "age=65 max"),
        new TC("TC10", 30,    5.0, 600, "C", LoanApproval.REJECT,        "income=5.0 min"),
        new TC("TC11", 30,  500.0, 600, "C", LoanApproval.APPROVE,       "income=500.0 max"),
        new TC("TC12", 30,   14.9, 600, "C", LoanApproval.REJECT,        "income=14.9"),
        new TC("TC13", 30,   15.0, 600, "C", LoanApproval.APPROVE,       "income=15.0 split"),
        new TC("TC14", 30,   20.0, 300, "C", LoanApproval.REJECT,        "cs=300 High min"),
        new TC("TC15", 30,   20.0, 500, "C", LoanApproval.REJECT,        "cs=500 High max"),
        new TC("TC16", 30,   20.0, 501, "C", LoanApproval.APPROVE,       "cs=501 Medium min"),
        new TC("TC17", 30,   20.0, 700, "C", LoanApproval.APPROVE,       "cs=700 Medium max"),
        new TC("TC18", 30,   20.0, 701, "C", LoanApproval.APPROVE,       "cs=701 Low min"),
        new TC("TC19", 30,   20.0, 850, "C", LoanApproval.APPROVE,       "cs=850 Low max"),
        // Business Logic
        new TC("TC20", 30,   10.0, 400, "C", LoanApproval.REJECT,        "High + income<15 + C"),
        new TC("TC21", 30,   10.0, 400, "F", LoanApproval.REJECT,        "High + income<15 + F"),
        new TC("TC22", 30,   30.0, 400, "C", LoanApproval.REJECT,        "High + income>=15 + C"),
        new TC("TC23", 30,   30.0, 400, "F", LoanApproval.REJECT,        "High + income>=15 + F"),
        new TC("TC24", 30,   10.0, 600, "C", LoanApproval.REJECT,        "Medium + income<15 + C"),
        new TC("TC25", 30,   10.0, 600, "F", LoanApproval.REJECT,        "Medium + income<15 + F"),
        new TC("TC26", 30,   10.0, 750, "C", LoanApproval.MANUAL_REVIEW, "Low + income<15 + C"),
        new TC("TC27", 30,   10.0, 750, "F", LoanApproval.REJECT,        "Low + income<15 + F"),
        new TC("TC28", 30,   20.0, 600, "C", LoanApproval.APPROVE,       "Medium + income>=15 + C"),
        new TC("TC29", 30,   20.0, 750, "C", LoanApproval.APPROVE,       "Low + income>=15 + C"),
        new TC("TC30", 30,   15.0, 501, "C", LoanApproval.APPROVE,       "Medium + income=15 + C"),
        new TC("TC31", 30,   15.0, 701, "C", LoanApproval.APPROVE,       "Low + income=15 + C"),
        new TC("TC32", 30,   20.0, 600, "F", LoanApproval.MANUAL_REVIEW, "Medium + income>=15 + F"),
        new TC("TC33", 30,   20.0, 750, "F", LoanApproval.MANUAL_REVIEW, "Low + income>=15 + F"),
    };

    public static void main(String[] args) {
        int passed = 0, failed = 0;

        for (TC t : CASES) {
            String actual = LoanApproval.evaluate(t.age(), t.income(), t.cs(), t.emp());
            boolean ok = actual.equals(t.expected());
            if (ok) passed++; else failed++;
            System.out.printf("%-6s %-4s  age=%-3d income=%-6.1f cs=%-4d emp=%s  expected=%-16s actual=%s%s%n",
                t.id(), ok ? "PASS" : "FAIL",
                t.age(), t.income(), t.cs(), t.emp(),
                t.expected(), actual, ok ? "" : "  <-- FAIL");
        }

        System.out.println();
        System.out.printf("%d/%d passed, %d failed%n", passed, passed + failed, failed);
    }
}