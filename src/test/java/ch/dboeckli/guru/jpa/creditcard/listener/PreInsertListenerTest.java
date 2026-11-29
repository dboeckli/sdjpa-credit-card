package ch.dboeckli.guru.jpa.creditcard.listener;

import ch.dboeckli.guru.jpa.creditcard.domain.CreditCard;
import ch.dboeckli.guru.jpa.creditcard.util.EncryptionUtil;
import org.hibernate.event.spi.PreInsertEvent;
import org.hibernate.persister.entity.EntityPersister;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PreInsertListenerTest {

    private static final String CVV = "123";

    private final PreInsertListener listener = new PreInsertListener();

    @Test
    void encryptsCvv() {
        CreditCard creditCard = new CreditCard();
        creditCard.setCvv(CVV);
        Object[] state = { 1L, CVV, "12345678900000" };

        boolean result = listener.onPreInsert(eventFor(creditCard, state, "id", "cvv", "creditCardNumber"));

        assertThat(result).isFalse();
        assertThat(state[1]).isEqualTo(creditCard.getCvv());
        assertThat(EncryptionUtil.isBase64Encoded((String) state[1])).isTrue();
    }

    @Test
    void ignoresOtherEntities() {
        boolean result = listener.onPreInsert(eventFor(new Object(), new Object[] { CVV }, "cvv"));

        assertThat(result).isFalse();
    }

    @Test
    void warnsWhenCvvPropertyIsMissing() {
        CreditCard creditCard = new CreditCard();
        creditCard.setCvv(CVV);
        Object[] state = { 1L, CVV };

        assertThatCode(() -> listener.onPreInsert(eventFor(creditCard, state, "id", "creditCardNumber")))
            .doesNotThrowAnyException();
    }

    @Test
    void logsErrorWhenEncryptionFails() {
        CreditCard creditCard = mock(CreditCard.class);
        when(creditCard.getCvv()).thenThrow(new RuntimeException("encryption failed"));

        assertThatCode(() -> listener.onPreInsert(eventFor(creditCard, new Object[] { CVV }, "cvv")))
            .doesNotThrowAnyException();
    }

    private static PreInsertEvent eventFor(Object entity, Object[] state, String... propertyNames) {
        EntityPersister persister = mock(EntityPersister.class);
        when(persister.getPropertyNames()).thenReturn(propertyNames);

        PreInsertEvent event = mock(PreInsertEvent.class);
        when(event.getEntity()).thenReturn(entity);
        when(event.getState()).thenReturn(state);
        when(event.getPersister()).thenReturn(persister);
        return event;
    }

}
