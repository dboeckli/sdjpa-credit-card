package ch.dboeckli.guru.jpa.creditcard.listener;

import ch.dboeckli.guru.jpa.creditcard.domain.CreditCard;
import ch.dboeckli.guru.jpa.creditcard.util.EncryptionUtil;
import org.hibernate.event.spi.PreUpdateEvent;
import org.hibernate.persister.entity.EntityPersister;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PreUpdateListenerTest {

    private static final String CVV = "123";

    private final PreUpdateListener listener = new PreUpdateListener();

    @Test
    void encryptsChangedCvv() {
        CreditCard creditCard = new CreditCard();
        creditCard.setId(1L);
        creditCard.setCvv(CVV);
        Object[] state = { 1L, CVV, "12345678900000" };

        boolean result = listener.onPreUpdate(eventFor(creditCard, state, "id", "cvv", "creditCardNumber"));

        assertThat(result).isFalse();
        assertThat(state[1]).isEqualTo(creditCard.getCvv());
        assertThat(EncryptionUtil.isBase64Encoded((String) state[1])).isTrue();
    }

    @Test
    void ignoresNullCvv() {
        CreditCard creditCard = new CreditCard();
        Object[] state = { 1L, null };

        listener.onPreUpdate(eventFor(creditCard, state, "id", "cvv"));

        assertThat(state[1]).isNull();
    }

    @Test
    void ignoresAlreadyEncodedCvv() {
        CreditCard creditCard = new CreditCard();
        creditCard.setCvv(EncryptionUtil.encrypt(CVV));
        Object[] state = { 1L, creditCard.getCvv() };

        listener.onPreUpdate(eventFor(creditCard, state, "id", "cvv"));

        assertThat(state[1]).isEqualTo(creditCard.getCvv());
    }

    @Test
    void ignoresOtherEntities() {
        boolean result = listener.onPreUpdate(eventFor(new Object(), new Object[] { CVV }, "cvv"));

        assertThat(result).isFalse();
    }

    @Test
    void warnsWhenCvvPropertyIsMissing() {
        CreditCard creditCard = new CreditCard();
        creditCard.setId(1L);
        creditCard.setCvv(CVV);
        Object[] state = { 1L, CVV };

        assertThatCode(() -> listener.onPreUpdate(eventFor(creditCard, state, "id", "creditCardNumber")))
            .doesNotThrowAnyException();
    }

    @Test
    void logsErrorWhenEncryptionFails() {
        CreditCard creditCard = mock(CreditCard.class);
        when(creditCard.getCvv()).thenReturn(CVV).thenThrow(new RuntimeException("encryption failed"));
        Object[] state = { 1L, CVV };

        assertThatCode(() -> listener.onPreUpdate(eventFor(creditCard, state, "id", "cvv"))).doesNotThrowAnyException();
    }

    private static PreUpdateEvent eventFor(Object entity, Object[] state, String... propertyNames) {
        EntityPersister persister = mock(EntityPersister.class);
        when(persister.getPropertyNames()).thenReturn(propertyNames);

        PreUpdateEvent event = mock(PreUpdateEvent.class);
        when(event.getEntity()).thenReturn(entity);
        when(event.getState()).thenReturn(state);
        when(event.getPersister()).thenReturn(persister);
        return event;
    }

}
