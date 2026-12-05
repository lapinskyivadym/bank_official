cat << 'EOF' > src/test/java/ua/kpi/tzyapz/finkit/LoanCalculatorTest.java
package ua.kpi.tzyapz.finkit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("BL-10..BL-30: Кредитний калькулятор LoanCalculator")
class LoanCalculatorTest {

    private final LoanCalculator calculator = new LoanCalculator();

    @ParameterizedTest(name = "[{index}] P={0}, r={1}%, n={2} -> {3}")
    @DisplayName("BL-10: Щомісячний ануїтетний платіж відповідає формулі")
    @CsvSource({
            "100000, 12, 12, 8884.88",
            "100000, 7, 12, 8652.67",   // BUG-011: падає на v1 через проміжне округлення ставки та double
            "50000, 15, 24, 2424.33",
            "1000000, 40, 60, 38751.64" // BUG-011: падає на v1 через проміжне округлення ставки та double
    })
    void monthlyPaymentMatchesFormula(BigDecimal principal, BigDecimal rate, int months, BigDecimal expected) {
        assertEquals(expected, calculator.monthlyPayment(principal, rate, months));
    }

    @Test
    @DisplayName("BL-20: Загальна переплата дорівнює A*n - P з округленим платежем A")
    void totalInterestEqualsPaymentTimesMonthsMinusPrincipal() {
        BigDecimal actual = calculator.totalInterest(
                new BigDecimal("100000"),
                new BigDecimal("12"),
                12
        );
        assertEquals(new BigDecimal("6618.56"), actual);
    }

    @ParameterizedTest(name = "[{index}] P={0}, r={1}%, n={2}, err={3} -> {4}")
    @DisplayName("BL-30: Межі суми кредиту P in [1000; 1000000]")
    @CsvSource({
            "999.99, 12, 12, true, ",
            "1000, 12, 12, false, 88.85",
            "1000000, 12, 12, false, 88848.79",
            "1000000.01, 12, 12, true, "
    })
    void principalBoundaries(BigDecimal principal, BigDecimal rate, int months, boolean expectException, BigDecimal expectedPayment) {
        if (expectException) {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.monthlyPayment(principal, rate, months));
        } else {
            assertEquals(expectedPayment, calculator.monthlyPayment(principal, rate, months));
        }
    }

    @ParameterizedTest(name = "[{index}] P={0}, r={1}%, n={2}, err={3} -> {4}")
    @DisplayName("BL-30: Межі строку кредиту n in [3; 60]")
    @CsvSource({
            "10000, 12, 2, true, ",
            "10000, 12, 3, false, 3400.22", // BUG-010: падає на v1 (IllegalArgumentException через months <= MIN_MONTHS)
            "10000, 12, 60, false, 222.44",
            "10000, 12, 61, true, "
    })
    void monthsBoundaries(BigDecimal principal, BigDecimal rate, int months, boolean expectException, BigDecimal expectedPayment) {
        if (expectException) {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.monthlyPayment(principal, rate, months));
        } else {
            assertEquals(expectedPayment, calculator.monthlyPayment(principal, rate, months));
        }
    }

    @ParameterizedTest(name = "[{index}] P={0}, r={1}%, n={2}, err={3} -> {4}")
    @DisplayName("BL-30: Межі річної ставки r in [5; 40]%")
    @CsvSource({
            "100000, 4.99, 12, true, ",
            "100000, 5, 12, false, 8560.75",   // BUG-011: падає на v1 через проміжне округлення ставки та double
            "100000, 40, 12, false, 10247.08",
            "100000, 40.01, 12, true, "
    })
    void rateBoundaries(BigDecimal principal, BigDecimal rate, int months, boolean expectException, BigDecimal expectedPayment) {
        if (expectException) {
            assertThrows(IllegalArgumentException.class,
                    () -> calculator.monthlyPayment(principal, rate, months));
        } else {
            assertEquals(expectedPayment, calculator.monthlyPayment(principal, rate, months));
        }
    }

    @Test
    @DisplayName("BL-30: Null-аргументи викликають IllegalArgumentException")
    void nullArgumentsThrow() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.monthlyPayment(null, new BigDecimal("12"), 12));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.monthlyPayment(new BigDecimal("100000"), null, 12));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.totalInterest(null, new BigDecimal("12"), 12));
        assertThrows(IllegalArgumentException.class,
                () -> calculator.totalInterest(new BigDecimal("100000"), null, 12));
    }
}
EOF
