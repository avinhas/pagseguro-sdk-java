package br.com.uol.pagseguro.api.installment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyMap;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Arrays;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import br.com.uol.pagseguro.api.Resource4Test;
import br.com.uol.pagseguro.api.common.domain.DataList;
import br.com.uol.pagseguro.api.common.domain.builder.ParameterBuilder;
import br.com.uol.pagseguro.api.exception.PagSeguroLibException;
import br.com.uol.pagseguro.api.http.HttpMethod;
import br.com.uol.pagseguro.api.http.HttpRequestBody;
import br.com.uol.pagseguro.api.http.HttpResponse;

@RunWith(PowerMockRunner.class)
public class InstallmentsListResourceTest extends Resource4Test {

  private static final String INSTALLMENTS_XML =
      "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>"
          + "<installments><installment>"
          + "<cardBrand>visa</cardBrand><quantity>2</quantity>"
          + "<installmentAmount>50.00</installmentAmount><totalAmount>100.00</totalAmount>"
          + "<interestFree>true</interestFree>"
          + "</installment></installments>";

  private InstallmentsListResource resource;

  @Before
  public void setUp() throws IOException {
    resource = new InstallmentsListResource(pagSeguro, httpClient);
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenReturn(new HttpResponse(200, INSTALLMENTS_XML));
  }

  @Test
  public void shouldListInstallmentsFromBuilder() {
    DataList<? extends InstallmentDetail> installments = resource.list(new InstallmentListingBuilder()
        .withCardBrand("visa")
        .withAmount(new BigDecimal("100.00"))
        .withMaxInstallmentNoInterest(2)
        .addParameter(new ParameterBuilder().withName("key").withValue("value").build())
        .addParamenter(new ParameterBuilder().withName("other").withValue("value"))
        .addParameters(Arrays.asList(
            new ParameterBuilder().withName("third").withValue("value").build())));

    assertFalse(installments.isEmpty());
    assertEquals(Integer.valueOf(1), installments.size());
    assertEquals(Integer.valueOf(1), installments.getTotalPages());
    assertNull(installments.getCurrentPage());
    assertNull(installments.getDate());
    assertTrue(installments.toString().contains("InstallmentListingResponseXML"));

    InstallmentDetail installment = installments.iterator().next();
    assertEquals("visa", installment.getCardBrand());
    assertEquals(Integer.valueOf(2), installment.getQuantity());
    assertEquals(new BigDecimal("100.00"), installment.getTotalAmount());
    assertEquals(Boolean.TRUE, installment.getInterestFree());
    assertTrue(installment.toString().contains("visa"));
  }

  @Test
  public void shouldListInstallmentsFromRequest() {
    InstallmentRequest request = new InstallmentListingBuilder().withCardBrand("visa")
        .withAmount(new BigDecimal("100.00")).build();

    assertEquals(Integer.valueOf(1), resource.list(request).size());
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOException() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException("network down"));

    resource.list(new InstallmentListingBuilder().withCardBrand("visa"));
  }
}
