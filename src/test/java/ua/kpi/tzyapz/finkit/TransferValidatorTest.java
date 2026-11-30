package ua.kpi.tzyapz.finkit;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferValidatorTest {
    private static final String FROM = "UA213223130000026007233566001";
    private static final String TO = "UA903052992990004149123456789";
    private final TransferValidator validator = new TransferValidator();
    @ParameterizedTest
    @CsvSource({"-1, false", "-0.01, false", "0, false", "0.01, true"})
    @DisplayName("BL-40 - сума переказу має бути додатною")
    void nonPositiveAmountIsRejected(String amount, boolean allowed) {
        var errors = validate(TO, amount, "1000", "0");
        assertEquals(allowed ? List.of() : List.of(TransferError.AMOUNT_NOT_POSITIVE), errors);
    }
    @ParameterizedTest
    @CsvSource({"999.99, true", "1000, true", "1000.01, false"})
    @DisplayName("BL-40 — можна переказати весь залишок включно")
    void amountAboveBalanceIsRejected(String amount, boolean allowed) {
        var errors = validate(TO, amount, "1000", "0");
        assertEquals(allowed ? List.of() : List.of(TransferError.INSUFFICIENT_FUNDS), errors);
    }
    //BUG-013 - модуль відхиляє переказ при досягненні денного ліміту рівно 50000 грн.
    @ParameterizedTest(name = "Вже переказано {0} грн, новий переказ {1} грн, дозволено = {2}")
    @CsvSource({"0, 49999.99, true", "0, 50000.00, true", "0, 50000.01, false",
                "30000, 19999.99, true", "30000, 20000.00, true", "30000, 20000.01, false"})
    @DisplayName("BL-40 — загальна сума переказів за день може дорівнювати 50000 грн")
    void dailyLimitBoundaries(String spent, String amount, boolean allowed) {
        var errors = validate(TO, amount, "60000", spent);
        assertEquals(allowed ? List.of() : List.of(TransferError.DAILY_LIMIT_EXCEEDED), errors);
    }
    @ParameterizedTest
    @CsvSource({FROM + ", false", TO + ", true"})
    @DisplayName("BL-40 - рахунки відправника й одержувача мають відрізнятися")
    void sameAccountIsRejected(String recipient, boolean allowed) {
        var errors = validate(recipient, "1", "1000", "0");
        assertEquals(allowed ? List.of() : List.of(TransferError.SAME_ACCOUNT), errors);
    }
    private List<TransferError> validate(String recipient, String amount, String balance, String spent) {
        return validator.validate(FROM, recipient, new BigDecimal(amount),
                new BigDecimal(balance), new BigDecimal(spent));
    }
}
package ua.kpi.tzyapz.finkit;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransferValidatorTest {

    private static final String FROM = "UA213223130000026007233566001";
    private static final String TO = "UA903052992990004149123456789";

    private final TransferValidator validator = new TransferValidator();

    // ==================== BL-40 ====================

    @ParameterizedTest
    @CsvSource({
            "-1, false",
            "-0.01, false",
            "0, false",
            "0.01, true"
    })
    @DisplayName("BL-40 - сума переказу має бути додатною")
    void nonPositiveAmountIsRejected(String amount, boolean allowed) {
        var errors = validate(TO, amount, "1000", "0");

        assertEquals(
                allowed ? List.of() : List.of(TransferError.AMOUNT_NOT_POSITIVE),
                errors
        );
    }

    @ParameterizedTest
    @CsvSource({
            "999.99, true",
            "1000, true",
            "1000.01, false"
    })
    @DisplayName("BL-40 — можна переказати весь залишок включно")
    void amountAboveBalanceIsRejected(String amount, boolean allowed) {
        var errors = validate(TO, amount, "1000", "0");

        assertEquals(
                allowed ? List.of() : List.of(TransferError.INSUFFICIENT_FUNDS),
                errors
        );
    }

    // BUG-013 - модуль відхиляє переказ при досягненні
    // денного ліміту рівно 50000 грн.
    @ParameterizedTest(name = "Вже переказано {0} грн, новий переказ {1} грн, дозволено = {2}")
    @CsvSource({
            "0, 49999.99, true",
            "0, 50000.00, true",
            "0, 50000.01, false",
            "30000, 19999.99, true",
            "30000, 20000.00, true",
            "30000, 20000.01, false"
    })
    @DisplayName("BL-40 — загальна сума переказів за день може дорівнювати 50000 грн")
    void dailyLimitBoundaries(String spent, String amount, boolean allowed) {
        var errors = validate(TO, amount, "60000", spent);

        assertEquals(
                allowed ? List.of() : List.of(TransferError.DAILY_LIMIT_EXCEEDED),
                errors
        );
    }

    @ParameterizedTest
    @CsvSource({FROM + ", false", TO + ", true"})
    @DisplayName("BL-40 - рахунки відправника й одержувача мають відрізнятися")
    void sameAccountIsRejected(String recipient, boolean allowed) {
        var errors = validate(recipient, "1", "1000", "0");

        assertEquals(
                allowed ? List.of() : List.of(TransferError.SAME_ACCOUNT),
                errors
        );
    }

    // ==================== BL-50 ====================
    // Автор: Лапінський Вадим

    @ParameterizedTest(name = "IBAN: {0}, valid = {1}")
    @CsvSource({
            "UA123456789012345678901234567, true",
            "UA12345678901234567890123456, false",
            "UA1234567890123456789012345678, false",
            "ua123456789012345678901234567, false",
            "UA123456789012A45678901234567, false",
            "'', false",
            ", false"
    })
    @DisplayName("BL-50 — IBAN має містити UA та 27 цифр")
    void ibanFormat(String iban, boolean expected) {
        boolean actual = TransferValidator.isValidIban(iban);

        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("BL-50 — некоректний IBAN відправника відхиляється")
    void invalidSenderIban() {
        var errors = validator.validate(
                "UA123",
                TO,
                new BigDecimal("100"),
                new BigDecimal("1000"),
                BigDecimal.ZERO
        );

        assertEquals(
                List.of(TransferError.INVALID_FROM_IBAN),
                errors
        );
    }

    // ДЕФЕКТ (v1): модуль не перевіряє формат IBAN одержувача.
    @Test
    @DisplayName("BL-50 — некоректний IBAN одержувача відхиляється")
    void invalidRecipientIban() {
        var errors = validate("UA123", "100", "1000", "0");

        assertEquals(
                List.of(TransferError.INVALID_TO_IBAN),
                errors
        );
    }

    // ==================== Helper ====================

    private List<TransferError> validate(
            String recipient,
            String amount,
            String balance,
            String spent
    ) {
        return validator.validate(
                FROM,
                recipient,
                new BigDecimal(amount),
                new BigDecimal(balance),
                new BigDecimal(spent)
        );
    }
}