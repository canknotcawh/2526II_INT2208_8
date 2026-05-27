// ── LoanApproval.java ──────────────────────────────────────────────
package cs2045;

public class LoanApproval {

    public static final String INVALID       = "Invalid Input";
    public static final String REJECT        = "REJECT";
    public static final String MANUAL_REVIEW = "MANUAL REVIEW";
    public static final String APPROVE       = "APPROVE";

    private static final int    AGE_MIN      = 18;
    private static final int    AGE_MAX      = 65;
    private static final double INCOME_MIN   = 5.0;
    private static final double INCOME_MAX   = 500.0;
    private static final double INCOME_SPLIT = 15.0;
    private static final int    CS_MIN       = 300;
    private static final int    CS_MAX       = 850;
    private static final int    CS_HIGH_MAX  = 500;
    private static final int    CS_MED_MAX   = 700;

    public static String evaluate(int age, double income,
                                  int creditScore, String employment) {
        // Validation
        if (age < AGE_MIN || age > AGE_MAX) return INVALID;

        double inc = Math.round(income * 10.0) / 10.0;
        if (inc < INCOME_MIN || inc > INCOME_MAX) return INVALID;

        if (creditScore < CS_MIN || creditScore > CS_MAX) return INVALID;

        if (employment == null ||
           (!employment.equals("C") && !employment.equals("F")))
            return INVALID;

        // Risk classification
        String risk;
        if      (creditScore <= CS_HIGH_MAX) risk = "High";
        else if (creditScore <= CS_MED_MAX)  risk = "Medium";
        else                                 risk = "Low";

        // Business logic
        if ("High".equals(risk)) return REJECT;

        if (inc < INCOME_SPLIT) {
            if ("Low".equals(risk) && "C".equals(employment))
                return MANUAL_REVIEW;
            return REJECT;
        } else {
            return "C".equals(employment) ? APPROVE : MANUAL_REVIEW;
        }
    }
}