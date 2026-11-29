package ch.dboeckli.guru.jpa.creditcard.listener;

import ch.dboeckli.guru.jpa.creditcard.domain.CreditCard;
import ch.dboeckli.guru.jpa.creditcard.util.EncryptionUtil;
import org.hibernate.event.spi.PostLoadEvent;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PostLoadListenerTest {

    private static final String CVV = "123";

    private final PostLoadListener listener = new PostLoadListener();

    @Test
    void decryptsCvv() {
        CreditCard creditCard = new CreditCard();
        creditCard.setId(1L);
        creditCard.setCvv(EncryptionUtil.encrypt(CVV));

        listener.onPostLoad(eventFor(creditCard));

        assertThat(creditCard.getCvv()).isEqualTo(CVV);
    }

    @Test
    void ignoresEmptyCvv() {
        CreditCard creditCard = new CreditCard();
        creditCard.setCvv("");

        listener.onPostLoad(eventFor(creditCard));

        assertThat(creditCard.getCvv()).isEmpty();
    }

    @Test
    void ignoresNullCvv() {
        CreditCard creditCard = new CreditCard();

        listener.onPostLoad(eventFor(creditCard));

        assertThat(creditCard.getCvv()).isNull();
    }

    @Test
    void ignoresOtherEntities() {
        assertThatCode(() -> listener.onPostLoad(eventFor(new Object()))).doesNotThrowAnyException();
    }

    @Test
    void logsErrorWhenDecryptionFails() {
        CreditCard creditCard = mock(CreditCard.class);
        when(creditCard.getCvv()).thenThrow(new RuntimeException("decryption failed"));

        assertThatCode(() -> listener.onPostLoad(eventFor(creditCard))).doesNotThrowAnyException();
    }

    private static PostLoadEvent eventFor(Object entity) {
        PostLoadEvent event = mock(PostLoadEvent.class);
        when(event.getEntity()).thenReturn(entity);
        return event;
    }

}
