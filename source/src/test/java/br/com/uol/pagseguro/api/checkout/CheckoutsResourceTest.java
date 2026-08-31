package br.com.uol.pagseguro.api.checkout;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyMap;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import br.com.uol.pagseguro.api.Resource4Test;
import br.com.uol.pagseguro.api.common.domain.builder.AcceptedPaymentMethodsBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.AddressBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.ConfigBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.DateRangeBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.ParameterBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PaymentItemBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PaymentMethodBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PaymentMethodConfigBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PhoneBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PreApprovalRequestBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.SenderBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.ShippingBuilder;
import br.com.uol.pagseguro.api.common.domain.enums.Charge;
import br.com.uol.pagseguro.api.common.domain.enums.Currency;
import br.com.uol.pagseguro.api.common.domain.ShippingType;
import br.com.uol.pagseguro.api.common.domain.enums.ConfigKey;
import br.com.uol.pagseguro.api.common.domain.enums.PaymentMethodGroup;
import br.com.uol.pagseguro.api.common.domain.enums.Period;
import br.com.uol.pagseguro.api.exception.PagSeguroLibException;
import br.com.uol.pagseguro.api.http.HttpMethod;
import br.com.uol.pagseguro.api.http.HttpRequestBody;
import br.com.uol.pagseguro.api.http.HttpResponse;

@RunWith(PowerMockRunner.class)
public class CheckoutsResourceTest extends Resource4Test {

  private static final String CHECKOUT_XML = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>"
      + "<checkout><code>CHECKOUT_CODE</code>"
      + "<date>2016-11-09T00:00:00.000-03:00</date></checkout>";

  private CheckoutsResource resource;

  @Before
  public void setUp() throws IOException {
    resource = new CheckoutsResource(pagSeguro, httpClient);
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenReturn(new HttpResponse(200, CHECKOUT_XML));
  }

  private static CheckoutRegistrationBuilder fullRegistration() {
    Date from = new Date(1478653200000L);
    Date to = new Date(1478739600000L);

    return new CheckoutRegistrationBuilder()
        .withReference("reference")
        .withCurrency(Currency.BRL)
        .withExtraAmount(new BigDecimal("1.00"))
        .withSender(new SenderBuilder()
            .withName("Sender")
            .withEmail("sender@email.com")
            .withCPF("11111111111")
            .withHash("hash")
            .withIp("127.0.0.1")
            .withPhone(new PhoneBuilder().withAreaCode("11").withNumber("999999999"))
            .withAddress(new AddressBuilder().withCity("city").withStreet("street")))
        .withShipping(new ShippingBuilder()
            .withType(ShippingType.Type.SEDEX)
            .withCost(new BigDecimal("5.00"))
            .withAddress(new AddressBuilder().withCity("city").withStreet("street")))
        .addItem(new PaymentItemBuilder().withId("1").withDescription("item")
            .withAmount(new BigDecimal("50.00")).withQuantity(2).withWeight(100)
            .withShippingCost(new BigDecimal("2.00")))
        .addItems(Arrays.asList(new PaymentItemBuilder().withId("2").withDescription("other")
            .withAmount(new BigDecimal("10.00")).withQuantity(1).build()))
        .addParameter(new ParameterBuilder().withName("key").withValue("value"))
        .addParameters(Arrays.asList(
            new ParameterBuilder().withName("other").withValue("value").build()))
        .withPreApproval(new PreApprovalRequestBuilder()
            .withName("plan")
            .withCharge(Charge.MANUAL)
            .withDetails("details")
            .withPeriod(Period.MONTHLY)
            .withAmountPerPayment(new BigDecimal("10.00"))
            .withDateRange(new DateRangeBuilder().between(from, to)))
        .withAcceptedPaymentMethods(new AcceptedPaymentMethodsBuilder()
            .addInclude(new PaymentMethodBuilder().withGroup(PaymentMethodGroup.CREDIT_CARD))
            .addExclude(new PaymentMethodBuilder().withGroup(PaymentMethodGroup.BANK_SLIP)))
        .addPaymentMethodConfig(new PaymentMethodConfigBuilder()
            .withPaymentMethod(new PaymentMethodBuilder().withGroup(PaymentMethodGroup.CREDIT_CARD))
            .withConfig(new ConfigBuilder()
                .withKey(ConfigKey.MAX_INSTALLMENTS_LIMIT)
                .withValue(new BigDecimal("12"))));
  }

  @Test
  public void shouldRegisterCheckoutFromBuilder() {
    RegisteredCheckout checkout = resource.register(fullRegistration());

    assertEquals("CHECKOUT_CODE", checkout.getCheckoutCode());
    assertTrue(checkout.getRedirectURL().contains("CHECKOUT_CODE"));
    assertTrue(checkout.toString().contains("CHECKOUT_CODE"));
  }

  @Test
  public void shouldRegisterCheckoutFromRegistration() {
    CheckoutRegistration registration = fullRegistration().build();

    assertEquals("CHECKOUT_CODE", resource.register(registration).getCheckoutCode());
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOException() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException("network down"));

    resource.register(new CheckoutRegistrationBuilder().withReference("reference"));
  }
}
