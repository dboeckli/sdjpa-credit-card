package ch.dboeckli.guru.jpa.creditcard.interceptor;

import ch.dboeckli.guru.jpa.creditcard.domain.CreditCard;
import ch.dboeckli.guru.jpa.creditcard.util.EncryptionUtil;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EncryptionInterceptorTest {

    private static final String CREDIT_CARD_NUMBER = "12345678900000";

    private final EncryptionInterceptor interceptor = new EncryptionInterceptor();

    @Test
    void onLoadDecryptsCreditCardNumber() {
        CreditCard creditCard = new CreditCard();
        Object[] state = { EncryptionUtil.encrypt(CREDIT_CARD_NUMBER) };

        boolean result = interceptor.onLoad(creditCard, 1L, state, new String[] { "creditCardNumber" }, null);

        assertThat(result).isTrue();
        assertThat(state[0]).isEqualTo(CREDIT_CARD_NUMBER);
    }

    @Test
    void onLoadReturnsFalseForEmptyCreditCardNumber() {
        Object[] state = { "" };

        boolean result = interceptor.onLoad(new CreditCard(), 1L, state, new String[] { "creditCardNumber" }, null);

        assertThat(result).isFalse();
        assertThat((String) state[0]).isEmpty();
    }

    @Test
    void onLoadReturnsFalseForNullCreditCardNumber() {
        Object[] state = { null };

        boolean result = interceptor.onLoad(new CreditCard(), 1L, state, new String[] { "creditCardNumber" }, null);

        assertThat(result).isFalse();
        assertThat(state[0]).isNull();
    }

    @Test
    void onLoadReturnsFalseWhenPropertyIsMissing() {
        Object[] state = { "some-value" };

        boolean result = interceptor.onLoad(new CreditCard(), 1L, state, new String[] { "cvv" }, null);

        assertThat(result).isFalse();
    }

    @Test
    void onLoadReturnsFalseForOtherEntities() {
        assertThat(interceptor.onLoad(new Object(), 1L, new Object[] { "value" }, new String[] { "creditCardNumber" },
                null))
            .isFalse();
    }

    @Test
    void onPersistEncryptsCreditCardNumber() {
        CreditCard creditCard = new CreditCard();
        Object[] state = { CREDIT_CARD_NUMBER };

        boolean result = interceptor.onPersist(creditCard, 1L, state, new String[] { "creditCardNumber" }, null);

        assertThat(result).isTrue();
        assertThat(state[0]).isNotEqualTo(CREDIT_CARD_NUMBER);
        assertThat(EncryptionUtil.isBase64Encoded((String) state[0])).isTrue();
    }

    @Test
    void onPersistReturnsFalseForEmptyCreditCardNumber() {
        Object[] state = { "" };

        boolean result = interceptor.onPersist(new CreditCard(), 1L, state, new String[] { "creditCardNumber" }, null);

        assertThat(result).isFalse();
        assertThat((String) state[0]).isEmpty();
    }

    @Test
    void onPersistReturnsFalseForNullCreditCardNumber() {
        Object[] state = { null };

        boolean result = interceptor.onPersist(new CreditCard(), 1L, state, new String[] { "creditCardNumber" }, null);

        assertThat(result).isFalse();
        assertThat(state[0]).isNull();
    }

    @Test
    void onPersistReturnsFalseWhenPropertyIsMissing() {
        boolean result = interceptor.onPersist(new CreditCard(), 1L, new Object[] { "value" }, new String[] { "cvv" },
                null);

        assertThat(result).isFalse();
    }

    @Test
    void onPersistReturnsFalseForOtherEntities() {
        assertThat(interceptor.onPersist(new Object(), 1L, new Object[] { "value" },
                new String[] { "creditCardNumber" }, null))
            .isFalse();
    }

    @Test
    void onFlushDirtyEncryptsCreditCardNumber() {
        CreditCard creditCard = new CreditCard();
        Object[] currentState = { CREDIT_CARD_NUMBER };

        boolean result = interceptor.onFlushDirty(creditCard, 1L, currentState, new Object[] { null },
                new String[] { "creditCardNumber" }, null);

        assertThat(result).isTrue();
        assertThat(currentState[0]).isNotEqualTo(CREDIT_CARD_NUMBER);
        assertThat(EncryptionUtil.isBase64Encoded((String) currentState[0])).isTrue();
    }

    @Test
    void onFlushDirtyReturnsFalseForEmptyCreditCardNumber() {
        Object[] currentState = { "" };

        boolean result = interceptor.onFlushDirty(new CreditCard(), 1L, currentState, new Object[] { null },
                new String[] { "creditCardNumber" }, null);

        assertThat(result).isFalse();
        assertThat((String) currentState[0]).isEmpty();
    }

    @Test
    void onFlushDirtyReturnsFalseForNullCreditCardNumber() {
        Object[] currentState = { null };

        boolean result = interceptor.onFlushDirty(new CreditCard(), 1L, currentState, new Object[] { null },
                new String[] { "creditCardNumber" }, null);

        assertThat(result).isFalse();
        assertThat(currentState[0]).isNull();
    }

    @Test
    void onFlushDirtyReturnsFalseWhenPropertyIsMissing() {
        boolean result = interceptor.onFlushDirty(new CreditCard(), 1L, new Object[] { "value" }, new Object[] { null },
                new String[] { "cvv" }, null);

        assertThat(result).isFalse();
    }

    @Test
    void onFlushDirtyReturnsFalseForOtherEntities() {
        assertThat(interceptor.onFlushDirty(new Object(), 1L, new Object[] { "value" }, new Object[] { null },
                new String[] { "creditCardNumber" }, null))
            .isFalse();
    }

}
