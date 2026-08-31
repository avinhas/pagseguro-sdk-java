package br.com.uol.pagseguro.api.common.domain.builder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

import org.junit.Test;

import br.com.uol.pagseguro.api.common.domain.Parameter;
import br.com.uol.pagseguro.api.common.domain.enums.Currency;
import br.com.uol.pagseguro.api.preapproval.PreApprovalCharging;
import br.com.uol.pagseguro.api.preapproval.PreApprovalChargingBuilder;
import br.com.uol.pagseguro.api.preapproval.PreApprovalRegistration;
import br.com.uol.pagseguro.api.preapproval.PreApprovalRegistrationBuilder;
import br.com.uol.pagseguro.api.preapproval.cancel.PreApprovalCancellation;
import br.com.uol.pagseguro.api.preapproval.cancel.PreApprovalCancellationBuilder;
import br.com.uol.pagseguro.api.preapproval.search.PreApprovalSearch;
import br.com.uol.pagseguro.api.preapproval.search.PreApprovalSearchBuilder;
import br.com.uol.pagseguro.api.transaction.TransactionIdentify;
import br.com.uol.pagseguro.api.transaction.TransactionIdentifyBuilder;
import br.com.uol.pagseguro.api.transaction.search.TransactionSearch;
import br.com.uol.pagseguro.api.transaction.search.TransactionSearchBuilder;

public class RequestBuildersTest {

  private static final Date FROM = new Date(1478653200000L);
  private static final Date TO = new Date(1478739600000L);

  private static Parameter parameter(String name) {
    return new ParameterBuilder().withName(name).withValue("value").build();
  }

  @Test
  public void shouldBuildPreApprovalCharging() {
    PreApprovalCharging charging = new PreApprovalChargingBuilder()
        .withCode("CODE")
        .withReference("reference")
        .addItem(new PaymentItemBuilder().withId("1").withDescription("item")
            .withAmount(new BigDecimal("10.00")).withQuantity(1))
        .addItems(Arrays.asList(new PaymentItemBuilder().withId("2").withDescription("other")
            .withAmount(new BigDecimal("20.00")).withQuantity(2).build()))
        .addParameter(parameter("first"))
        .addParameter(new ParameterBuilder().withName("second").withValue("value"))
        .addParameters(Arrays.asList(parameter("third")))
        .build();

    assertEquals("CODE", charging.getCode());
    assertEquals("reference", charging.getReference());
    assertEquals(2, charging.getItems().size());
    assertEquals(3, charging.getParameters().size());
  }

  @Test
  public void shouldBuildPreApprovalRegistration() {
    PreApprovalRegistration registration = new PreApprovalRegistrationBuilder()
        .withReference("reference")
        .withCurrency(Currency.BRL)
        .withRedirectURL("http://redirect")
        .withNotificationURL("http://notification")
        .withExtraAmount(new BigDecimal("1.00"))
        .withSender(new SenderBuilder().withName("Sender").withEmail("sender@email.com"))
        .withShipping(new ShippingBuilder().withCost(new BigDecimal("5.00")))
        .withPreApproval(new PreApprovalRequestBuilder().withName("plan"))
        .addParameter(parameter("first"))
        .addParameter(new ParameterBuilder().withName("second").withValue("value"))
        .addParameters(Arrays.asList(parameter("third")))
        .build();

    assertEquals("reference", registration.getReference());
    assertEquals(Currency.BRL, registration.getCurrency());
    assertEquals("http://redirect", registration.getRedirectURL());
    assertEquals("http://notification", registration.getNotificationURL());
    assertNotNull(registration.getSender());
    assertNotNull(registration.getShipping());
    assertEquals("plan", registration.getPreApproval().getName());
    assertEquals(3, registration.getParameters().size());
  }

  @Test
  public void shouldBuildPreApprovalCancellation() {
    PreApprovalCancellation cancellation = new PreApprovalCancellationBuilder()
        .withCode("CODE")
        .addParameter(parameter("first"))
        .addParameter(new ParameterBuilder().withName("second").withValue("value"))
        .addParameters(Arrays.asList(parameter("third")))
        .build();

    assertEquals("CODE", cancellation.getCode());
    assertEquals(3, cancellation.getParameters().size());
  }

  @Test
  public void shouldBuildTransactionIdentify() {
    TransactionIdentify identify = new TransactionIdentifyBuilder()
        .withCode("CODE")
        .addParameter(parameter("first"))
        .addParameter(new ParameterBuilder().withName("second").withValue("value"))
        .addParameters(Arrays.asList(parameter("third")))
        .build();

    assertEquals("CODE", identify.getCode());
    assertEquals(3, identify.getParameters().size());
  }

  @Test
  public void shouldBuildTransactionSearch() {
    TransactionSearch search = new TransactionSearchBuilder()
        .withDateRange(new DateRangeBuilder().between(FROM, TO))
        .withReference("reference")
        .withPage(2)
        .withMaxResults(50)
        .addParameter(parameter("first"))
        .addParameter(new ParameterBuilder().withName("second").withValue("value"))
        .addParameters(Arrays.asList(parameter("third")))
        .build();

    assertEquals("reference", search.getReference());
    assertEquals(Integer.valueOf(2), search.getPage());
    assertEquals(Integer.valueOf(50), search.getMaxResults());
    assertEquals(FROM, search.getDateRange().getFrom());
    assertEquals(3, search.getParameters().size());
  }

  @Test
  public void shouldBuildPreApprovalSearch() {
    PreApprovalSearch search = new PreApprovalSearchBuilder()
        .withDateRange(new DateRangeBuilder().between(FROM, TO).build())
        .withReference("reference")
        .withPage(1)
        .withMaxResults(10)
        .addParameter(parameter("first"))
        .addParameter(new ParameterBuilder().withName("second").withValue("value"))
        .addParameters(Arrays.asList(parameter("third")))
        .build();

    assertEquals("reference", search.getReference());
    assertEquals(Integer.valueOf(1), search.getPage());
    assertEquals(Integer.valueOf(10), search.getMaxResults());
    assertEquals(TO, search.getDateRange().getTo());
    assertEquals(3, search.getParameters().size());
  }
}
