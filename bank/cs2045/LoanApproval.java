package bank.cs2045;

/**
 * CS2045 Bank – Loan Approval Decision Engine
 *
 * Evaluates personal loan applications based on 4 input parameters:
 *   age          – integer, must be in [18, 65]
 *   income       – double (1 decimal place), must be in [5.0, 500.0]
 *   creditScore  – integer, must be in [300, 850]
 *   employment   – String, only "C" (Contract) or "F" (Freelance)
 */
public class LoanApproval {

    // ── Result constants ─────────────────────────────────────────────────
    public static final String INVALID       = "Invalid Input";
    public static final String REJECT        = "REJECT";
    public static final String MANUAL_REVIEW = "MANUAL REVIEW";
    public static final String APPROVE       = "APPROVE";

    // ── Domain boundaries ────────────────────────────────────────────────
    private static final int    AGE_MIN      = 18;
    private static final int    AGE_MAX      = 65;
    private static final double INCOME_MIN   = 5.0;
    private static final double INCOME_MAX   = 500.0;
    private static final double INCOME_SPLIT = 15.0;   // business-logic threshold
    private static final int    CS_MIN       = 300;
    private static final int    CS_MAX       = 850;
    private static final int    CS_HIGH_MAX  = 500;    // High  : 300–500
    private static final int    CS_MED_MAX   = 700;    // Medium: 501–700
                                                       // Low   : 701–850

    /**
     * Core decision function.
     *
     * @param age          customer age
     * @param income       monthly income in million VND (1 decimal)
     * @param creditScore  credit score
     * @param employment   "C" = Contract, "F" = Freelance
     * @return one of the four result constants
     */
    public static String evaluate(int age, double income,
                                  int creditScore, String employment) {

        // ── 1. Input validation ──────────────────────────────────────────
        if (age < AGE_MIN || age > AGE_MAX)
            return INVALID;

        double roundedIncome = Math.round(income * 10.0) / 10.0;
        if (roundedIncome < INCOME_MIN || roundedIncome > INCOME_MAX)
            return INVALID;

        if (creditScore < CS_MIN || creditScore > CS_MAX)
            return INVALID;

        if (employment == null || (!employment.equals("C") && !employment.equals("F")))
            return INVALID;

        // ── 2. Credit-risk classification ────────────────────────────────
        String risk;
        if (creditScore <= CS_HIGH_MAX)       risk = "High";
        else if (creditScore <= CS_MED_MAX)   risk = "Medium";
        else                                  risk = "Low";

        // ── 3. Business logic ──────────────────────────
        // RR1 – High risk → always REJECT
        if ("High".equals(risk))
            return REJECT;

        if (roundedIncome < INCOME_SPLIT) {
            // RR3 – Low + low income + Contract → MANUAL REVIEW
            if ("Low".equals(risk) && "C".equals(employment))
                return MANUAL_REVIEW;
            // RR2 – Medium + low income (any emp) → REJECT
            // RR4 – Low   + low income + Freelance → REJECT
            return REJECT;
        } else {
            // RR5 – Medium/Low + high income + Contract → APPROVE
            if ("C".equals(employment))
                return APPROVE;
            // RR6 – Medium/Low + high income + Freelance → MANUAL REVIEW
            return MANUAL_REVIEW;
        }
    }
}
