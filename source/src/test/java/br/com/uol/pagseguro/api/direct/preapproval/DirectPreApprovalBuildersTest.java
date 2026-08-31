package br.com.uol.pagseguro.api.direct.preapproval;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

import br.com.uol.pagseguro.api.common.domain.Parameter;
import br.com.uol.pagseguro.api.common.domain.PaymentItem;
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
import br.com.uol.pagseguro.api.common.domain.builder.ShippingBuilder;
import br.com.uol.pagseguro.api.common.domain.enums.Currency;
import br.com.uol.pagseguro.api.common.domain.enums.DirectPreApprovalStatus;
import br.com.uol.pagseguro.api.common.domain.enums.DiscountType;
import br.com.uol.pagseguro.api.common.domain.enums.PaymentOrderStatus;
import br.com.uol.pagseguro.api.common.domain.enums.PreApprovalPaymentMethodType;
import br.com.uol.pagseguro.api.common.domain.enums.PreApprovalStatus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class DirectPreApprovalBuildersTest {

  @Test
  public void registrationBuilderShouldCarryEveryValue() {
    DirectPreApprovalRequestRegistration registration = new DirectPreApprovalRequestRegistrationBuilder()
        .withRedirectURL("redirectURL")
        .withNotificationURL("notificationURL")
        .withCurrency(Currency.BRL)
        .withExtraAmount(new BigDecimal("9.99"))
        .withReference("reference")
        .withReviewURL("reviewURL")
        .withMaxUses(3)
        .withShipping(new ShippingBuilder().withCost(new BigDecimal("1.00")))
        .withSender(new SenderBuilder().withEmail("email@email.com"))
        .withReceiver(new ReceiverBuilder().withEmail("receiver@email.com"))
        .withPreApproval(new PreApprovalRequestBuilder().withName("plan name"))
        .addParameter(new ParameterBuilder().withName("first").withValue("1"))
        .addParameters(Arrays.<Parameter>asList(
            new ParameterBuilder().withName("second").withValue("2").build()))
        .build();

    assertEquals("redirectURL", registration.getRedirectURL());
    assertEquals("notificationURL", registration.getNotificationURL());
    assertEquals(Currency.BRL, registration.getCurrency());
    assertEquals(new BigDecimal("9.99"), registration.getExtraAmount());
    assertEquals("reference", registration.getReference());
    assertEquals("reviewURL", registration.getReviewURL());
    assertEquals(Integer.valueOf(3), registration.getMaxUses());
    assertEquals(new BigDecimal("1.00"), registration.getShipping().getCost());
    assertEquals("email@email.com", registration.getSender().getEmail());
    assertEquals("receiver@email.com", registration.getReceiver().getEmail());
    assertEquals("plan name", registration.getPreApproval().getName());
    assertEquals(2, registration.getParameters().size());
    assertEquals("first", registration.getParameters().get(0).getName());
    assertEquals("second", registration.getParameters().get(1).getName());
  }

  @Test
  public void registrationBuilderShouldDefaultToBrlAndNoParameters() {
    DirectPreApprovalRequestRegistration registration =
        new DirectPreApprovalRequestRegistrationBuilder().build();

    assertEquals(Currency.BRL, registration.getCurrency());
    assertTrue(registration.getParameters().isEmpty());
    assertNull(registration.getReference());
  }

  @Test
  public void accessionBuilderShouldCarryEveryValue() {
    DirectPreApprovalAccession accession = new DirectPreApprovalAccessionBuilder()
        .withPlan("plan")
        .withReference("reference")
        .withSender(new SenderBuilder().withEmail("email@email.com"))
        .withPaymentMethod(new PreApprovalPaymentMethodBuilder()
            .withType(PreApprovalPaymentMethodType.CREDITCARD)
            .withCreditCard(new PreApprovalCreditCardBuilder().withToken("token")))
        .addParameter(new ParameterBuilder().withName("first").withValue("1"))
        .addParameters(Arrays.<Parameter>asList(
            new ParameterBuilder().withName("second").withValue("2").build()))
        .build();

    assertEquals("plan", accession.getPlan());
    assertEquals("reference", accession.getReference());
    assertEquals("email@email.com", accession.getSender().getEmail());
    assertEquals("CREDITCARD", accession.getPaymentMethod().getType());
    assertEquals("token", accession.getPaymentMethod().getPreApprovalCreditCard().getToken());
    assertEquals(2, accession.getParameters().size());
  }

  @Test
  public void chargeBuilderShouldCarryEveryValue() {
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
        .addItems(Arrays.<PaymentItem>asList(new PaymentItemBuilder()
            .withId("0002")
            .withDescription("other")
            .withQuantity(2)
            .withAmount(new BigDecimal("1.99"))
            .build()))
        .build();

    assertEquals("code", charge.getPreApprovalCode());
    assertEquals("reference", charge.getReference());
    assertEquals("hash", charge.getSenderHash());
    assertEquals("127.0.0.1", charge.getSenderIp());
    assertEquals(2, charge.getItems().size());
    assertEquals("0001", charge.getItems().get(0).getId());
    assertEquals("0002", charge.getItems().get(1).getId());
  }

  @Test
  public void discountBuilderShouldStoreTypeValue() {
    DirectPreApprovalDiscount discount = new DirectPreApprovalDiscountBuilder()
        .withCode("code")
        .withType(DiscountType.DISCOUNT_AMOUNT)
        .withValue("9.99")
        .build();

    assertEquals("code", discount.getCode());
    assertEquals("DISCOUNT_AMOUNT", discount.getType());
    assertEquals("9.99", discount.getValue());
  }

  @Test
  public void editionBuilderShouldNotUpdateSubscriptionsByDefault() {
    DirectPreApprovalEdition edition = new DirectPreApprovalEditionBuilder()
        .withCode("code")
        .withAmountPerPayment("9.99")
        .build();

    assertEquals("code", edition.getCode());
    assertEquals("9.99", edition.getAmountPerPayment());
    assertEquals(Boolean.FALSE, edition.getUpdateSubscriptions());
  }

  @Test
  public void editionBuilderShouldAcceptSubscriptionsUpdate() {
    DirectPreApprovalEdition edition = new DirectPreApprovalEditionBuilder()
        .withUpdateSubscriptions(Boolean.TRUE)
        .build();

    assertEquals(Boolean.TRUE, edition.getUpdateSubscriptions());
  }

  @Test
  public void changingStatusBuilderShouldAcceptStatusAsTextOrEnum() {
    DirectPreApprovalChangingStatus fromEnum = new DirectPreApprovalChangingStatusBuilder()
        .withCode("code")
        .withStatus(PreApprovalStatus.SUSPENDED)
        .build();
    DirectPreApprovalChangingStatus fromText = new DirectPreApprovalChangingStatusBuilder()
        .withStatus("ACTIVE")
        .build();

    assertEquals("code", fromEnum.getCode());
    assertEquals("SUSPENDED", fromEnum.getStatus());
    assertEquals("ACTIVE", fromText.getStatus());
  }

  @Test
  public void changingPaymentMethodBuilderShouldCarryEveryValue() {
    DirectPreApprovalChangingPaymentMethod changing = new DirectPreApprovalChangingPaymentMethodBuilder()
        .withPreApprovalCode("code")
        .withType(PreApprovalPaymentMethodType.CREDITCARD)
        .withSenderRiskData(new PreApprovalSenderRiskDataBuilder().withHash("hash").withIp("127.0.0.1"))
        .withCreditCard(new PreApprovalCreditCardBuilder()
            .withToken("token")
            .withHolder(new PreApprovalHolderBuilder().withName("holder name")))
        .build();

    assertEquals("code", changing.getPreApprovalCode());
    assertEquals("CREDITCARD", changing.getType());
    assertEquals("hash", changing.getSenderRiskData().getHash());
    assertEquals("127.0.0.1", changing.getSenderRiskData().getIp());
    assertEquals("token", changing.getCreditCard().getToken());
    assertEquals("holder name", changing.getCreditCard().getHolder().getName());
  }

  @Test
  public void cancellationBuilderShouldStoreCode() {
    assertEquals("code", new DirectPreApprovalCancellationBuilder().withCode("code").build().getCode());
  }

  @Test
  public void paymentRetryBuilderShouldStoreBothCodes() {
    DirectPreApprovalPaymentRetry retry = new DirectPreApprovalPaymentRetryBuilder()
        .withPreApprovalCode("preApprovalCode")
        .withPaymentOrderCode("paymentOrderCode")
        .build();

    assertEquals("preApprovalCode", retry.getPreApprovalCode());
    assertEquals("paymentOrderCode", retry.getPaymentOrderCode());
  }

  @Test
  public void searchBuildersShouldStoreCode() {
    assertEquals("accession",
        new DirectPreApprovalSearchByAccessionCodeBuilder().withCode("accession").build().getCode());
    assertEquals("notification",
        new DirectPreApprovalSearchByNotificationCodeBuilder().withCode("notification").build().getCode());
  }

  @Test
  public void paymentOrdersListBuilderShouldAcceptStatusAsCodeOrEnum() {
    DirectPreApprovalPaymentOrdersList fromCode = new DirectPreApprovalPaymentOrdersListBuilder()
        .withCode("code")
        .withPage(2)
        .withMaxPageResults(10)
        .withStatus(3)
        .build();
    DirectPreApprovalPaymentOrdersList fromEnum = new DirectPreApprovalPaymentOrdersListBuilder()
        .withStatus(PaymentOrderStatus.PAGA)
        .build();

    assertEquals("code", fromCode.getCode());
    assertEquals(Integer.valueOf(2), fromCode.getPage());
    assertEquals(Integer.valueOf(10), fromCode.getMaxPageResults());
    assertEquals(Integer.valueOf(3), fromCode.getStatus());
    assertEquals(PaymentOrderStatus.PAGA.getValue(), fromEnum.getStatus());
  }

  @Test
  public void byDayIntervalListBuilderShouldCarryFilters() {
    DirectPreApprovalByDayIntervalList list = new DirectPreApprovalByDayIntervalListBuilder()
        .withInterval(30)
        .withPage(1)
        .withMaxPageResults(20)
        .build();

    assertEquals(Integer.valueOf(30), list.getInterval());
    assertEquals(Integer.valueOf(1), list.getPage());
    assertEquals(Integer.valueOf(20), list.getMaxPageResults());
  }

  @Test
  public void byDateIntervalListBuilderShouldCarryFilters() {
    Date from = new Date(0);
    Date to = new Date(86400000L);
    DirectPreApprovalByDateIntervalList list = new DirectPreApprovalByDateIntervalListBuilder()
        .withDateRange(new DateRangeBuilder().between(from, to))
        .withPage(1)
        .withMaxPageResults(20)
        .withStatus(DirectPreApprovalStatus.ACTIVE)
        .withCode("code")
        .withSenderEmail("sender@email.com")
        .build();
    DirectPreApprovalByDateIntervalList withTextStatus = new DirectPreApprovalByDateIntervalListBuilder()
        .withStatus("PENDING")
        .build();

    assertEquals(from, list.getDateRange().getFrom());
    assertEquals(to, list.getDateRange().getTo());
    assertEquals(Integer.valueOf(1), list.getPage());
    assertEquals(Integer.valueOf(20), list.getMaxPageResults());
    assertEquals(DirectPreApprovalStatus.ACTIVE.getValue(), list.getStatus());
    assertEquals("code", list.getCode());
    assertEquals("sender@email.com", list.getSenderEmail());
    assertEquals("PENDING", withTextStatus.getStatus());
  }

  @Test
  public void buildShouldReflectLaterBuilderChanges() {
    DirectPreApprovalCancellationBuilder builder = new DirectPreApprovalCancellationBuilder();
    DirectPreApprovalCancellation cancellation = builder.build();

    builder.withCode("code");

    assertEquals("code", cancellation.getCode());
    assertSame(cancellation.getClass(), builder.build().getClass());
  }
}
