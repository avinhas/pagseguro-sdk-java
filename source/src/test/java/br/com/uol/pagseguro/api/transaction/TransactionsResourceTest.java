package br.com.uol.pagseguro.api.transaction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyMap;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import br.com.uol.pagseguro.api.Resource4Test;
import br.com.uol.pagseguro.api.common.domain.DataList;
import br.com.uol.pagseguro.api.common.domain.TransactionMethod;
import br.com.uol.pagseguro.api.common.domain.builder.AddressBuilder;
import br.com.uol.pagseguro.api.common.domain.BankName;
import br.com.uol.pagseguro.api.common.domain.builder.BankBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.InstallmentBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.CreditCardBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.DateRangeBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.HolderBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PaymentItemBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.SenderBuilder;
import br.com.uol.pagseguro.api.common.domain.enums.Currency;
import br.com.uol.pagseguro.api.transaction.register.DirectPaymentRegistrationBuilder;
import br.com.uol.pagseguro.api.common.domain.enums.DocumentType;
import br.com.uol.pagseguro.api.exception.PagSeguroLibException;
import br.com.uol.pagseguro.api.http.HttpMethod;
import br.com.uol.pagseguro.api.http.HttpRequestBody;
import br.com.uol.pagseguro.api.http.HttpResponse;
import br.com.uol.pagseguro.api.transaction.search.TransactionDetail;
import br.com.uol.pagseguro.api.transaction.search.TransactionSearchBuilder;
import br.com.uol.pagseguro.api.transaction.search.TransactionSummary;

@RunWith(PowerMockRunner.class)
public class TransactionsResourceTest extends Resource4Test {

  private static final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>";

  private TransactionsResource resource;

  @Before
  public void setUp() {
    resource = new TransactionsResource(pagSeguro, httpClient);
  }

  private static String transactionXml() {
    return XML_HEADER
        + "<transaction>"
        + "<date>2016-11-09T00:00:00.000-03:00</date>"
        + "<lastEventDate>2016-11-10T00:00:00.000-03:00</lastEventDate>"
        + "<code>TRANSACTION_CODE</code>"
        + "<reference>reference</reference>"
        + "<type>1</type>"
        + "<status>3</status>"
        + "<paymentMethod><type>1</type><code>101</code></paymentMethod>"
        + "<method>boleto</method>"
        + "<mode>DEFAULT</mode>"
        + "<paymentLink>http://link</paymentLink>"
        + "<escrowEndDate>2016-11-20T00:00:00.000-03:00</escrowEndDate>"
        + "<cancellationSource>INTERNAL</cancellationSource>"
        + "<grossAmount>100.00</grossAmount>"
        + "<discountAmount>10.00</discountAmount>"
        + "<feeAmount>1.00</feeAmount>"
        + "<netAmount>89.00</netAmount>"
        + "<extraAmount>0.00</extraAmount>"
        + "<creditorFees><intermediationRateAmount>0.40</intermediationRateAmount>"
        + "<intermediationFeeAmount>1.60</intermediationFeeAmount></creditorFees>"
        + "<items><item><id>1</id><description>item</description>"
        + "<quantity>2</quantity><amount>50.00</amount></item></items>"
        + "<sender><name>Sender</name><email>sender@email.com</email>"
        + "<ip>127.0.0.1</ip><hash>hash</hash><cpf>11111111111</cpf><cnpj>22222222222222</cnpj>"
        + "<phone><areaCode>11</areaCode><number>999999999</number></phone>"
        + "<documents><documentType>CPF</documentType>"
        + "<documentValue>11111111111</documentValue></documents>"
        + "<address><street>street</street><number>1</number><complement>apt</complement>"
        + "<district>district</district><city>city</city><state>SP</state>"
        + "<postalCode>01000000</postalCode><country>BRA</country></address></sender>"
        + "<shipping><type>1</type><cost>5.00</cost>"
        + "<address><street>street</street><city>city</city></address></shipping>"
        + "</transaction>";
  }

  private static String searchResultXml() {
    return XML_HEADER
        + "<transactionSearchResult>"
        + "<date>2016-11-09T00:00:00.000-03:00</date>"
        + "<currentPage>1</currentPage>"
        + "<resultsInThisPage>1</resultsInThisPage>"
        + "<totalPages>1</totalPages>"
        + "<transactions><transaction>"
        + "<date>2016-11-09T00:00:00.000-03:00</date>"
        + "<lastEventDate>2016-11-10T00:00:00.000-03:00</lastEventDate>"
        + "<code>TRANSACTION_CODE</code><reference>reference</reference>"
        + "<type>1</type><status>3</status>"
        + "<paymentMethod><type>1</type></paymentMethod>"
        + "<grossAmount>100.00</grossAmount><discountAmount>10.00</discountAmount>"
        + "<feeAmount>1.00</feeAmount><netAmount>89.00</netAmount>"
        + "<extraAmount>0.00</extraAmount>"
        + "</transaction></transactions>"
        + "</transactionSearchResult>";
  }

  private void respondWith(String body) throws IOException {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenReturn(new HttpResponse(200, body));
  }

  private void failWithIOException() throws IOException {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException("network down"));
  }

  @Test
  public void shouldCancelTransaction() throws Exception {
    respondWith(XML_HEADER + "<result>OK</result>");

    resource.cancel(new TransactionIdentifyBuilder().withCode("CODE"));
    resource.cancel(new TransactionIdentifyBuilder().withCode("CODE").build());
    resource.cancelByCode("CODE");
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnCancel() throws Exception {
    failWithIOException();

    resource.cancelByCode("CODE");
  }

  @Test
  public void shouldRefundTransaction() throws Exception {
    respondWith(XML_HEADER + "<result>OK</result>");

    resource.refund(new TransactionIdentifyBuilder().withCode("CODE").build(),
        new BigDecimal("10.00"));
    resource.refund(new TransactionIdentifyBuilder().withCode("CODE").build());
    resource.refund(new TransactionIdentifyBuilder().withCode("CODE"), new BigDecimal("10.00"));
    resource.refund(new TransactionIdentifyBuilder().withCode("CODE"));
    resource.refundByCode("CODE");
    resource.refundByCode("CODE", new BigDecimal("10.00"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnRefund() throws Exception {
    failWithIOException();

    resource.refundByCode("CODE");
  }

  @Test
  public void shouldSearchTransactionByCode() throws Exception {
    respondWith(transactionXml());

    TransactionDetail detail = resource.search().byCode("TRANSACTION_CODE");

    assertEquals("TRANSACTION_CODE", detail.getCode());
    assertEquals("reference", detail.getReference());
    assertNotNull(detail.getDate());
    assertNotNull(detail.getLastEvent());
    assertNotNull(detail.getEscrowEndDate());
    assertEquals("INTERNAL", detail.getCancellationSource());
    assertEquals("DEFAULT", detail.getMode());
    assertEquals("http://link", detail.getPaymentLink());
    assertNotNull(detail.getType());
    assertNotNull(detail.getStatus());
    assertNull(detail.getParameters());
    assertEquals(new BigDecimal("100.00"), detail.getGrossAmount());
    assertEquals(new BigDecimal("10.00"), detail.getDiscountAmount());
    assertEquals(new BigDecimal("1.00"), detail.getFeeAmount());
    assertEquals(new BigDecimal("89.00"), detail.getNetAmount());
    assertEquals(new BigDecimal("0.00"), detail.getExtraAmount());
    assertEquals(new BigDecimal("0.40"),
        detail.getCreditorFees().getIntermediationRateAmount());
    assertEquals(new BigDecimal("1.60"),
        detail.getCreditorFees().getIntermediationFeeAmount());

    TransactionMethod method = detail.getMethod();
    assertEquals("boleto", method.getDescription());
    assertEquals(TransactionMethod.PaymentMethod.BANK_SLIP, method.getPaymentMethod());

    assertNotNull(detail.getPaymentMethod().getType());
    assertNotNull(detail.getPaymentMethod().getCode());

    assertEquals(1, detail.getItems().size());
    assertEquals("1", detail.getItems().get(0).getId());
    assertEquals("item", detail.getItems().get(0).getDescription());
    assertEquals(Integer.valueOf(2), detail.getItems().get(0).getQuantity());
    assertEquals(new BigDecimal("50.00"), detail.getItems().get(0).getAmount());
    assertNull(detail.getItems().get(0).getWeight());
    assertNull(detail.getItems().get(0).getShippingCost());

    assertEquals("Sender", detail.getSender().getName());
    assertEquals("sender@email.com", detail.getSender().getEmail());
    assertEquals("127.0.0.1", detail.getSender().getIp());
    assertEquals("hash", detail.getSender().getHash());
    assertEquals("11111111111", detail.getSender().getCpf());
    assertEquals("22222222222222", detail.getSender().getCnpj());
    assertEquals("11", detail.getSender().getPhone().getAreaCode());
    assertEquals("999999999", detail.getSender().getPhone().getNumber());
    assertEquals(1, detail.getSender().getDocuments().size());
    assertEquals(DocumentType.CPF, detail.getSender().getDocuments().get(0).getType());
    assertEquals("11111111111", detail.getSender().getDocuments().get(0).getValue());
    assertEquals("street", detail.getSender().getAddress().getStreet());
    assertEquals("1", detail.getSender().getAddress().getNumber());
    assertEquals("apt", detail.getSender().getAddress().getComplement());
    assertEquals("district", detail.getSender().getAddress().getDistrict());
    assertEquals("city", detail.getSender().getAddress().getCity());
    assertEquals("SP", detail.getSender().getAddress().getState());
    assertEquals("01000000", detail.getSender().getAddress().getPostalCode());
    assertEquals("BRA", detail.getSender().getAddress().getCountry());

    assertNotNull(detail.getShipping().getShippingType());
    assertEquals(new BigDecimal("5.00"), detail.getShipping().getCost());
    assertEquals("city", detail.getShipping().getAddress().getCity());

    assertTrue(detail.toString().contains("TRANSACTION_CODE"));
    assertTrue(detail.getSender().toString().contains("Sender"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnSearchByCode() throws Exception {
    failWithIOException();

    resource.search().byCode("TRANSACTION_CODE");
  }

  @Test
  public void shouldSearchTransactionByNotificationCode() throws Exception {
    respondWith(transactionXml());

    assertEquals("TRANSACTION_CODE", resource.search().byNotificationCode("NOTIF").getCode());
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnSearchByNotificationCode() throws Exception {
    failWithIOException();

    resource.search().byNotificationCode("NOTIF");
  }

  @Test
  public void shouldSearchTransactionsByDateRange() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class)))
        .thenReturn(new HttpResponse(200, searchResultXml()))
        .thenReturn(new HttpResponse(200, transactionXml()));

    Date from = new Date(1478653200000L);
    Date to = new Date(1478739600000L);
    DataList<? extends TransactionSummary> transactions =
        resource.search().byDateRange(new DateRangeBuilder().between(from, to), 1, 10);

    assertEquals(Integer.valueOf(1), transactions.size());
    assertFalse(transactions.isEmpty());
    assertNull(transactions.getCurrentPage());
    assertNull(transactions.getDate());
    assertEquals(Integer.valueOf(1), transactions.getTotalPages());

    TransactionSummary summary = transactions.iterator().next();
    assertEquals("TRANSACTION_CODE", summary.getCode());
    assertEquals("reference", summary.getReference());
    assertNotNull(summary.getDate());
    assertNotNull(summary.getLastEvent());
    assertNotNull(summary.getType());
    assertNotNull(summary.getStatus());
    assertTrue(summary.getParameters().isEmpty());
    assertEquals(new BigDecimal("100.00"), summary.getGrossAmount());
    assertEquals(new BigDecimal("10.00"), summary.getDiscountAmount());
    assertEquals(new BigDecimal("1.00"), summary.getFeeAmount());
    assertEquals(new BigDecimal("89.00"), summary.getNetAmount());
    assertEquals(new BigDecimal("0.00"), summary.getExtraAmount());
    assertNotNull(summary.getPaymentMethod().getType());
    assertEquals("TRANSACTION_CODE", summary.getDetail().getCode());
    assertTrue(summary.toString().contains("TRANSACTION_CODE"));
  }

  @Test
  public void shouldSearchTransactionsWithOtherOverloads() throws Exception {
    respondWith(searchResultXml());

    Date from = new Date(1478653200000L);
    Date to = new Date(1478739600000L);

    assertEquals(Integer.valueOf(1), resource.search().byReference("reference").size());
    assertEquals(Integer.valueOf(1), resource.search()
        .byDateRange(new DateRangeBuilder().between(from, to), "reference", 1, 10).size());
    assertEquals(Integer.valueOf(1), resource.search().byDateRange(
        new TransactionSearchBuilder().withDateRange(new DateRangeBuilder().between(from, to))
            .withPage(1).withMaxResults(10)).size());
    assertEquals(Integer.valueOf(1), resource.search()
        .abandoned(new DateRangeBuilder().between(from, to), 1, 10).size());
    assertEquals(Integer.valueOf(1), resource.search().abandoned(
        new TransactionSearchBuilder().withDateRange(new DateRangeBuilder().between(from, to))
            .withPage(1).withMaxResults(10)).size());
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnSearchByDateRange() throws Exception {
    failWithIOException();

    resource.search().byReference("reference");
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnSearchAbandoned() throws Exception {
    failWithIOException();

    resource.search().abandoned(new TransactionSearchBuilder().withPage(1).withMaxResults(10));
  }

  @Test
  public void shouldRegisterDirectPayment() throws Exception {
    respondWith(transactionXml());

    DirectPaymentRegistrationBuilder registration = new DirectPaymentRegistrationBuilder()
        .withReference("reference")
        .withCurrency(Currency.BRL)
        .withNotificationURL("http://notification")
        .withReceiverEmail("receiver@email.com")
        .withExtraAmount(new BigDecimal("1.00"))
        .withPaymentMode("DEFAULT")
        .addItem(new PaymentItemBuilder().withId("1").withDescription("item")
            .withQuantity(1).withAmount(new BigDecimal("100.00")))
        .withSender(new SenderBuilder().withName("Sender").withEmail("sender@email.com"));

    assertEquals("TRANSACTION_CODE",
        resource.register(registration).withBankSlip().getCode());
    assertEquals("TRANSACTION_CODE", resource.register(registration.build())
        .withOnlineDebit(new BankBuilder().withName(BankName.Name.ITAU)).getCode());
    assertEquals("TRANSACTION_CODE", resource.register(registration)
        .withOnlineDebit(new BankBuilder().withName(BankName.Name.ITAU).build()).getCode());
    assertEquals("TRANSACTION_CODE", resource.register(registration)
        .withCreditCard(creditCard()).getCode());
    assertEquals("TRANSACTION_CODE", resource.register(registration)
        .withCreditCard(creditCard().build()).getCode());
  }

  private static CreditCardBuilder creditCard() {
    return new CreditCardBuilder()
        .withToken("token")
        .withInstallment(new InstallmentBuilder().withQuantity(1)
            .withValue(new BigDecimal("100.00")))
        .withBillingAddress(new AddressBuilder().withCity("city"))
        .withHolder(new HolderBuilder().withName("Holder"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnDirectPaymentRegister() throws Exception {
    failWithIOException();

    resource.register(new DirectPaymentRegistrationBuilder().withReference("reference"))
        .withBankSlip();
  }
}
