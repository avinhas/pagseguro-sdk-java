package br.com.uol.pagseguro.api.direct.preapproval;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.IOException;
import java.math.BigDecimal;

import br.com.uol.pagseguro.api.Resource4Test;
import br.com.uol.pagseguro.api.common.domain.DataList;
import br.com.uol.pagseguro.api.common.domain.builder.DateRangeBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PaymentItemBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PreApprovalCreditCardBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PreApprovalPaymentMethodBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PreApprovalRequestBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PreApprovalSenderRiskDataBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.ReceiverBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.SenderBuilder;
import br.com.uol.pagseguro.api.common.domain.enums.DiscountType;
import br.com.uol.pagseguro.api.common.domain.enums.PreApprovalPaymentMethodType;
import br.com.uol.pagseguro.api.common.domain.enums.PreApprovalStatus;
import br.com.uol.pagseguro.api.exception.PagSeguroLibException;
import br.com.uol.pagseguro.api.http.HttpMethod;
import br.com.uol.pagseguro.api.http.HttpJsonRequestBody;
import br.com.uol.pagseguro.api.http.HttpRequestBody;
import br.com.uol.pagseguro.api.http.HttpResponse;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyMap;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
public class DirectPreApprovalsResourceTest extends Resource4Test {

  private static final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>";

  private DirectPreApprovalsResource resource;

  @Before
  public void setUp() {
    resource = new DirectPreApprovalsResource(pagSeguro, httpClient);
  }

  private void respondJsonWith(int status, String body) throws IOException {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenReturn(new HttpResponse(status, body));
  }

  private void respondWith(int status, String body) throws IOException {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenReturn(new HttpResponse(status, body));
  }

  private DirectPreApprovalRequestRegistrationBuilder registration() {
    return new DirectPreApprovalRequestRegistrationBuilder()
        .withReference("reference")
        .withRedirectURL("redirectURL")
        .withReceiver(new ReceiverBuilder().withEmail("receiver@email.com"))
        .withPreApproval(new PreApprovalRequestBuilder()
            .withName("plan name")
            .withAmountPerPayment(new BigDecimal("9.99"))
            .withDateRange(new DateRangeBuilder().between(new java.util.Date(0), new java.util.Date(1))));
  }

  private DirectPreApprovalAccessionBuilder accession() {
    return new DirectPreApprovalAccessionBuilder()
        .withPlan("plan")
        .withReference("reference")
        .withSender(new SenderBuilder().withEmail("email@email.com"))
        .withPaymentMethod(new PreApprovalPaymentMethodBuilder()
            .withType(PreApprovalPaymentMethodType.CREDITCARD)
            .withCreditCard(new PreApprovalCreditCardBuilder().withToken("token")));
  }

  @Test
  public void shouldRegisterPlan() throws Exception {
    respondJsonWith(200, XML_HEADER + "<preApprovalRequest><code>CODE</code>" +
                         "<date>2016-11-09T00:00:00.000-03:00</date></preApprovalRequest>");

    RegisteredDirectPreApprovalRequest registered = resource.register(registration());

    assertEquals("CODE", registered.getPreApprovalCode());
    assertTrue(registered.getRedirectURL().endsWith("CODE"));
    assertTrue(registered.toString().contains("CODE"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnRegister() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.register(registration().build());
  }

  @Test
  public void shouldAccedePlan() throws Exception {
    respondJsonWith(200, XML_HEADER + "<directPreApproval><code>CODE</code>" +
                         "<date>2016-11-09T00:00:00.000-03:00</date></directPreApproval>");

    AccededDirectPreApproval acceded = resource.accede(accession());

    assertEquals("CODE", acceded.getPreApprovalCode());
    assertTrue(acceded.toString().contains("CODE"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnAccede() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.accede(accession().build());
  }

  @Test
  public void shouldEditPlanAmount() throws Exception {
    respondJsonWith(200, "");

    resource.edit(new DirectPreApprovalEditionBuilder().withCode("CODE").withAmountPerPayment("9.99"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnEdit() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.edit(new DirectPreApprovalEditionBuilder().withCode("CODE").build());
  }

  @Test
  public void shouldApplyDiscount() throws Exception {
    respondJsonWith(200, "");

    resource.discount(new DirectPreApprovalDiscountBuilder()
        .withCode("CODE")
        .withType(DiscountType.DISCOUNT_AMOUNT)
        .withValue("9.99"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnDiscount() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.discount(new DirectPreApprovalDiscountBuilder().withCode("CODE")
        .withType(DiscountType.DISCOUNT_AMOUNT).withValue("9.99").build());
  }

  @Test
  public void shouldCancelAccession() throws Exception {
    respondJsonWith(200, "");

    resource.cancel(new DirectPreApprovalCancellationBuilder().withCode("CODE"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnCancel() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.cancel(new DirectPreApprovalCancellationBuilder().withCode("CODE").build());
  }

  @Test
  public void shouldChargeAccession() throws Exception {
    respondJsonWith(200, XML_HEADER + "<result><transactionCode>TRANSACTION</transactionCode>" +
                         "<date>2016-11-09T00:00:00.000-03:00</date></result>");

    ChargedDirectPreApproval charged = resource.charge(new DirectPreApprovalChargeBuilder()
        .withCode("CODE")
        .addItem(new PaymentItemBuilder()
            .withId("0001")
            .withDescription("description")
            .withQuantity(1)
            .withAmount(new BigDecimal("9.99"))));

    assertEquals("TRANSACTION", charged.getTransactionCode());
    assertEquals("2016-11-09T00:00:00.000-03:00", charged.getDate());
    assertTrue(charged.toString().contains("TRANSACTION"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnCharge() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.charge(new DirectPreApprovalChargeBuilder().withCode("CODE").build());
  }

  @Test
  public void shouldChangeAccessionStatus() throws Exception {
    respondJsonWith(200, "");

    resource.changeStatus(new DirectPreApprovalChangingStatusBuilder()
        .withCode("CODE")
        .withStatus(PreApprovalStatus.SUSPENDED));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnChangeStatus() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.changeStatus(new DirectPreApprovalChangingStatusBuilder()
        .withCode("CODE").withStatus(PreApprovalStatus.ACTIVE).build());
  }

  @Test
  public void shouldChangePaymentMethod() throws Exception {
    respondJsonWith(200, "");

    resource.changePaymentMethod(new DirectPreApprovalChangingPaymentMethodBuilder()
        .withPreApprovalCode("CODE")
        .withType(PreApprovalPaymentMethodType.CREDITCARD)
        .withSenderRiskData(new PreApprovalSenderRiskDataBuilder().withHash("hash").withIp("127.0.0.1"))
        .withCreditCard(new PreApprovalCreditCardBuilder().withToken("token")));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnChangePaymentMethod() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.changePaymentMethod(new DirectPreApprovalChangingPaymentMethodBuilder()
        .withPreApprovalCode("CODE").build());
  }

  @Test
  public void shouldListPaymentOrders() throws Exception {
    respondWith(200, XML_HEADER +
                     "<paymentOrdersResult>" +
                     "<date>2016-11-09T00:00:00.000-03:00</date>" +
                     "<currentPage>1</currentPage>" +
                     "<resultsInThisPage>1</resultsInThisPage>" +
                     "<totalPages>1</totalPages>" +
                     "<paymentOrders><paymentOrder>" +
                     "<code>ORDER</code><status>5</status><amount>9.99</amount>" +
                     "<grossAmount>10.99</grossAmount>" +
                     "<lastEventDate>2016-11-09T00:00:00.000-03:00</lastEventDate>" +
                     "<schedulingDate>2016-11-10</schedulingDate>" +
                     "</paymentOrder></paymentOrders>" +
                     "</paymentOrdersResult>");

    DataList<? extends PaymentOrder> orders = resource.listPaymentOrders(
        new DirectPreApprovalPaymentOrdersListBuilder().withCode("CODE").withPage(1));

    assertEquals(Integer.valueOf(1), orders.size());
    assertFalse(orders.isEmpty());
    PaymentOrder order = orders.iterator().next();
    assertEquals("ORDER", order.getCode());
    assertEquals(Integer.valueOf(5), order.getStatus());
    assertEquals(new BigDecimal("9.99"), order.getAmount());
    assertEquals(new BigDecimal("10.99"), order.getGrossAmount());
    assertEquals("2016-11-10", order.getSchedulingDate());
    assertTrue(orders.toString().contains("ORDER"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnListPaymentOrders() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException());

    resource.listPaymentOrders(new DirectPreApprovalPaymentOrdersListBuilder().withCode("CODE").build());
  }

  @Test
  public void shouldSearchByAccessionCode() throws Exception {
    respondJsonWith(200, XML_HEADER +
                         "<preApproval><name>plan name</name><code>CODE</code><tracker>TRACKER</tracker>" +
                         "<status>ACTIVE</status><lastEventDate>2016-11-09T00:00:00.000-03:00</lastEventDate>" +
                         "<reference>reference</reference><charge>AUTO</charge>" +
                         "<date>2016-11-09T00:00:00.000-03:00</date>" +
                         "<sender><name>sender name</name><email>email@email.com</email></sender>" +
                         "</preApproval>");

    SearchedDirectPreApprovalByAccessionCode searched = resource.searchByAccessionCode(
        new DirectPreApprovalSearchByAccessionCodeBuilder().withCode("CODE"));

    assertEquals("plan name", searched.getName());
    assertEquals("CODE", searched.getCode());
    assertEquals("TRACKER", searched.getTracker());
    assertEquals("ACTIVE", searched.getStatus());
    assertEquals("reference", searched.getReference());
    assertEquals("AUTO", searched.getCharge());
    assertEquals("2016-11-09T00:00:00.000-03:00", searched.getDate());
    assertEquals("2016-11-09T00:00:00.000-03:00", searched.getLastEventDate());
    assertEquals("email@email.com", searched.getSender().getEmail());
    assertTrue(searched.toString().contains("CODE"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnSearchByAccessionCode() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.searchByAccessionCode(
        new DirectPreApprovalSearchByAccessionCodeBuilder().withCode("CODE").build());
  }

  @Test
  public void shouldSearchByNotificationCode() throws Exception {
    respondJsonWith(200, XML_HEADER +
                         "<preApproval><name>plan name</name><code>CODE</code><tracker>TRACKER</tracker>" +
                         "<status>ACTIVE</status><lastEventDate>2016-11-09T00:00:00.000-03:00</lastEventDate>" +
                         "<reference>reference</reference><charge>AUTO</charge>" +
                         "<date>2016-11-09T00:00:00.000-03:00</date>" +
                         "<sender><name>sender name</name><email>email@email.com</email></sender>" +
                         "</preApproval>");

    SearchedDirectPreApprovalByNotificationCode searched = resource.searchByNotificationCode(
        new DirectPreApprovalSearchByNotificationCodeBuilder().withCode("CODE"));

    assertEquals("plan name", searched.getName());
    assertEquals("CODE", searched.getCode());
    assertEquals("TRACKER", searched.getTracker());
    assertEquals("ACTIVE", searched.getStatus());
    assertEquals("reference", searched.getReference());
    assertEquals("AUTO", searched.getCharge());
    assertEquals("2016-11-09T00:00:00.000-03:00", searched.getDate());
    assertEquals("2016-11-09T00:00:00.000-03:00", searched.getLastEventDate());
    assertEquals("sender name", searched.getSender().getName());
    assertTrue(searched.toString().contains("TRACKER"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnSearchByNotificationCode() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.searchByNotificationCode(
        new DirectPreApprovalSearchByNotificationCodeBuilder().withCode("CODE").build());
  }

  @Test
  public void shouldRetryPayment() throws Exception {
    respondJsonWith(200, XML_HEADER + "<paymentResult><transactionCode>TRANSACTION</transactionCode>" +
                         "<date>2016-11-09T00:00:00.000-03:00</date></paymentResult>");

    RetriedPayment retried = resource.paymentRetry(new DirectPreApprovalPaymentRetryBuilder()
        .withPreApprovalCode("CODE")
        .withPaymentOrderCode("ORDER"));

    assertEquals("TRANSACTION", retried.getTransactionCode());
    assertTrue(retried.toString().contains("TRANSACTION"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnPaymentRetry() throws Exception {
    when(httpClient.executeJson(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpJsonRequestBody.class))).thenThrow(new IOException());

    resource.paymentRetry(new DirectPreApprovalPaymentRetryBuilder()
        .withPreApprovalCode("CODE").withPaymentOrderCode("ORDER").build());
  }

  @Test
  public void shouldListByDateInterval() throws Exception {
    respondWith(200, searchResultXml());

    DataList<? extends DirectPreApprovalData> list = resource.listDirectPreApprovalByDateInterval(
        new DirectPreApprovalByDateIntervalListBuilder()
            .withDateRange(new DateRangeBuilder().between(new java.util.Date(0), new java.util.Date(1)))
            .withPage(1));

    assertEquals(Integer.valueOf(1), list.size());
    assertFalse(list.isEmpty());
    DirectPreApprovalData data = list.iterator().next();
    assertEquals("CODE", data.getCode());
    assertEquals("plan name", data.getName());
    assertEquals("ACTIVE", data.getStatus());
    assertEquals("TRACKER", data.getTracker());
    assertEquals("reference", data.getReference());
    assertEquals("AUTO", data.getCharge());
    assertEquals("email@email.com", data.getSender().getEmail());
    assertTrue(list.toString().contains("CODE"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnListByDateInterval() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException());

    resource.listDirectPreApprovalByDateInterval(new DirectPreApprovalByDateIntervalListBuilder()
        .withDateRange(new DateRangeBuilder().between(new java.util.Date(0), new java.util.Date(1)))
        .build());
  }

  @Test
  public void shouldListByDayInterval() throws Exception {
    respondWith(200, searchResultXml());

    DataList<? extends DirectPreApprovalData> list = resource.listDirectPreApprovalByDayInterval(
        new DirectPreApprovalByDayIntervalListBuilder().withInterval(30).withPage(1));

    assertEquals(Integer.valueOf(1), list.size());
    assertEquals("CODE", list.iterator().next().getCode());
    assertTrue(list.toString().contains("CODE"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnListByDayInterval() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException());

    resource.listDirectPreApprovalByDayInterval(
        new DirectPreApprovalByDayIntervalListBuilder().withInterval(30).build());
  }

  private String searchResultXml() {
    return XML_HEADER +
           "<preApprovalSearchResult>" +
           "<date>2016-11-09T00:00:00.000-03:00</date>" +
           "<currentPage>1</currentPage>" +
           "<resultsInThisPage>1</resultsInThisPage>" +
           "<totalPages>1</totalPages>" +
           "<preApprovals><preApproval>" +
           "<name>plan name</name><code>CODE</code><tracker>TRACKER</tracker><status>ACTIVE</status>" +
           "<lastEventDate>2016-11-09T00:00:00.000-03:00</lastEventDate>" +
           "<reference>reference</reference><charge>AUTO</charge>" +
           "<date>2016-11-09T00:00:00.000-03:00</date>" +
           "<sender><name>sender name</name><email>email@email.com</email></sender>" +
           "</preApproval></preApprovals>" +
           "</preApprovalSearchResult>";
  }
}
