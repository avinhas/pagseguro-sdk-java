package br.com.uol.pagseguro.api.direct.preapproval;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;

import br.com.uol.pagseguro.api.common.domain.builder.DateRangeBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.ParameterBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PaymentItemBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PreApprovalCreditCardBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PreApprovalHolderBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PreApprovalPaymentMethodBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PreApprovalRequestBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PreApprovalSenderRiskDataBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.ReceiverBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.SenderBuilder;
import br.com.uol.pagseguro.api.common.domain.enums.DirectPreApprovalStatus;
import br.com.uol.pagseguro.api.common.domain.enums.DiscountType;
import br.com.uol.pagseguro.api.common.domain.enums.PaymentOrderStatus;
import br.com.uol.pagseguro.api.common.domain.enums.Period;
import br.com.uol.pagseguro.api.common.domain.enums.PreApprovalPaymentMethodType;
import br.com.uol.pagseguro.api.common.domain.enums.PreApprovalStatus;
import br.com.uol.pagseguro.api.utils.RequestMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DirectPreApprovalConvertersTest {

  @Test
  public void shouldConvertRegistrationToJson() {
    DirectPreApprovalRequestRegistration registration = new DirectPreApprovalRequestRegistrationBuilder()
        .withReference("reference")
        .withRedirectURL("redirectURL")
        .withReviewURL("reviewURL")
        .withReceiver(new ReceiverBuilder().withEmail("receiver@email.com"))
        .withPreApproval(new PreApprovalRequestBuilder()
            .withName("plan name")
            .withPeriod(Period.MONTHLY)
            .withAmountPerPayment(new BigDecimal("9.99"))
            .withDateRange(new DateRangeBuilder().between(new Date(0), new Date(86400000L))))
        .addParameter(new ParameterBuilder().withName("custom").withValue("value"))
        .build();

    String json = new DirectPreApprovalRequestRegistrationJsonConverter().convert(registration).toString();

    assertTrue(json, json.contains("\"reference\":\"reference\""));
    assertTrue(json, json.contains("\"redirectURL\":\"redirectURL\""));
    assertTrue(json, json.contains("\"reviewURL\":\"reviewURL\""));
    assertTrue(json, json.contains("\"preApproval\":{\"name\":\"plan name\""));
    assertTrue(json, json.contains("\"amountPerPayment\":9.99"));
    assertTrue(json, json.contains("\"period\":\"MONTHLY\""));
    assertTrue(json, json.contains("\"receiver\":{\"email\":\"receiver@email.com\"}"));
    assertTrue(json, json.contains("\"custom\":\"value"));
  }

  @Test
  public void shouldConvertAccessionToJson() {
    DirectPreApprovalAccession accession = new DirectPreApprovalAccessionBuilder()
        .withPlan("plan")
        .withReference("reference")
        .withSender(new SenderBuilder().withName("name").withEmail("email@email.com"))
        .withPaymentMethod(new PreApprovalPaymentMethodBuilder()
            .withType(PreApprovalPaymentMethodType.CREDITCARD)
            .withCreditCard(new PreApprovalCreditCardBuilder()
                .withToken("token")
                .withHolder(new PreApprovalHolderBuilder().withName("holder name"))))
        .addParameter(new ParameterBuilder().withName("custom").withValue("value"))
        .build();

    String json = new DirectPreApprovalAccessionJsonConverter().convert(accession).toString();

    assertTrue(json, json.contains("\"plan\":\"plan\""));
    assertTrue(json, json.contains("\"reference\":\"reference\""));
    assertTrue(json, json.contains("\"sender\":{\"name\":\"name\",\"email\":\"email@email.com\"}"));
    assertTrue(json, json.contains("\"paymentMethod\":{\"type\":\"CREDITCARD\""));
    assertTrue(json, json.contains("\"token\":\"token\""));
    assertTrue(json, json.contains("\"holder\":{\"name\":\"holder name\"}"));
    assertTrue(json, json.contains("\"custom\":\"value"));
  }

  @Test
  public void shouldConvertChargeToJson() {
    DirectPreApprovalCharge charge = new DirectPreApprovalChargeBuilder()
        .withCode("code")
        .withReference("reference")
        .withSenderHash("hash")
        .withSenderIp("127.0.0.1")
        .addItem(new PaymentItemBuilder()
            .withId("0001")
            .withDescription("description")
            .withQuantity(1)
            .withAmount(new BigDecimal("9.99")))
        .build();

    String json = new DirectPreApprovalChargeJsonConvert().convert(charge).toString();

    assertTrue(json, json.contains("\"preApprovalCode\":\"code\""));
    assertTrue(json, json.contains("\"senderHash\":\"hash\""));
    assertTrue(json, json.contains("\"senderIp\":\"127.0.0.1\""));
    assertTrue(json, json.contains("\"items\":[{\"id\":\"0001\""));
    assertTrue(json, json.contains("\"amount\":\"9.99\""));
  }

  @Test
  public void shouldConvertDiscountToJsonWithoutTheCode() {
    DirectPreApprovalDiscount discount = new DirectPreApprovalDiscountBuilder()
        .withCode("code")
        .withType(DiscountType.DISCOUNT_AMOUNT)
        .withValue("9.99")
        .build();

    assertEquals("{\"type\":\"DISCOUNT_AMOUNT\",\"value\":\"9.99\"}",
        new DirectPreApprovalDiscountJsonConvert().convert(discount).toString());
  }

  @Test
  public void shouldConvertEditionToJsonWithoutTheCode() {
    DirectPreApprovalEdition edition = new DirectPreApprovalEditionBuilder()
        .withCode("code")
        .withAmountPerPayment("9.99")
        .withUpdateSubscriptions(Boolean.TRUE)
        .build();

    assertEquals("{\"amountPerPayment\":\"9.99\",\"updateSubscriptions\":\"true\"}",
        new DirectPreApprovalEditionJsonConvert().convert(edition).toString());
  }

  @Test
  public void shouldConvertChangingStatusToJson() {
    DirectPreApprovalChangingStatus changingStatus = new DirectPreApprovalChangingStatusBuilder()
        .withCode("code")
        .withStatus(PreApprovalStatus.ACTIVE)
        .build();

    assertEquals("{\"status\":\"ACTIVE\"}",
        new DirectPreApprovalChangingStatusJsonConvert().convert(changingStatus).toString());
  }

  @Test
  public void shouldConvertChangingPaymentMethodToJson() {
    DirectPreApprovalChangingPaymentMethod changing = new DirectPreApprovalChangingPaymentMethodBuilder()
        .withPreApprovalCode("code")
        .withType(PreApprovalPaymentMethodType.CREDITCARD)
        .withSenderRiskData(new PreApprovalSenderRiskDataBuilder().withIp("127.0.0.1").withHash("hash"))
        .withCreditCard(new PreApprovalCreditCardBuilder()
            .withToken("token")
            .withHolder(new PreApprovalHolderBuilder().withName("holder name")))
        .build();

    String json = new DirectPreApprovalChangingPaymentMethodJsonConvert().convert(changing).toString();

    assertTrue(json, json.contains("\"type\":\"CREDITCARD\""));
    assertTrue(json, json.contains("\"sender\":{\"ip\":\"127.0.0.1\",\"hash\":\"hash\"}"));
    assertTrue(json, json.contains("\"creditCard\":{\"token\":\"token\""));
  }

  @Test
  public void shouldConvertNullObjectToEmptyJson() {
    assertEquals("{}", new DirectPreApprovalDiscountJsonConvert().convert(null).toString());
  }

  @Test
  public void shouldConvertPaymentOrdersListToMap() {
    DirectPreApprovalPaymentOrdersList list = new DirectPreApprovalPaymentOrdersListBuilder()
        .withCode("code")
        .withStatus(PaymentOrderStatus.PAGA)
        .withPage(1)
        .withMaxPageResults(10)
        .build();

    RequestMap expected = new RequestMap()
        .putInteger("status", PaymentOrderStatus.PAGA.getValue())
        .putInteger("page", 1)
        .putInteger("maxPageResults", 10);

    assertEquals(expected, new DirectPreApprovalPaymentOrdersListMapConvert().convert(list));
  }

  @Test
  public void shouldConvertByDayIntervalListToMap() {
    DirectPreApprovalByDayIntervalList list = new DirectPreApprovalByDayIntervalListBuilder()
        .withInterval(30)
        .withPage(1)
        .withMaxPageResults(10)
        .build();

    RequestMap expected = new RequestMap()
        .putInteger("page", 1)
        .putInteger("maxPageResults", 10)
        .putInteger("interval", 30);

    assertEquals(expected, new DirectPreApprovalByDayIntervalListMapConvert().convert(list));
  }

  @Test
  public void shouldConvertByDateIntervalListToMap() {
    Date from = new Date(0);
    Date to = new Date(86400000L);
    DirectPreApprovalByDateIntervalList list = new DirectPreApprovalByDateIntervalListBuilder()
        .withDateRange(new DateRangeBuilder().between(from, to))
        .withPage(1)
        .withMaxPageResults(10)
        .withStatus(DirectPreApprovalStatus.ACTIVE)
        .withCode("code")
        .withSenderEmail("sender@email.com")
        .build();

    RequestMap converted = new DirectPreApprovalByDateIntervalListMapConvert().convert(list);

    RequestMap expected = new RequestMap()
        .putInteger("page", 1)
        .putInteger("maxPageResults", 10)
        .putDate("initialDate", from, new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm"))
        .putDate("finalDate", to, new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm"))
        .putString("status", DirectPreApprovalStatus.ACTIVE.getValue())
        .putString("code", "code")
        .putString("senderEmail", "sender@email.com");

    assertEquals(expected, converted);
  }

  @Test
  public void shouldConvertNullObjectToEmptyMap() {
    assertEquals(new RequestMap(), new DirectPreApprovalByDayIntervalListMapConvert().convert(null));
  }
}
