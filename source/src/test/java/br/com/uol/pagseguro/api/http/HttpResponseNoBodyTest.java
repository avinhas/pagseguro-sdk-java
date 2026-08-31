package br.com.uol.pagseguro.api.http;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.modules.junit4.PowerMockRunner;

import br.com.uol.pagseguro.api.PagSeguro;
import br.com.uol.pagseguro.api.exception.PagSeguroBadRequestException;
import br.com.uol.pagseguro.api.exception.PagSeguroForbiddenException;
import br.com.uol.pagseguro.api.exception.PagSeguroInternalServerException;
import br.com.uol.pagseguro.api.exception.PagSeguroLibException;
import br.com.uol.pagseguro.api.exception.PagSeguroServiceUnavailableException;
import br.com.uol.pagseguro.api.exception.PagSeguroUnauthorizedException;
import br.com.uol.pagseguro.api.exception.ServerErrors;

@RunWith(PowerMockRunner.class)
public class HttpResponseNoBodyTest {

  private static final String ERRORS_XML = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>"
      + "<errors><error><code>11004</code><message>Currency is required.</message></error>"
      + "<error><code>11005</code><message>Currency invalid value.</message></error></errors>";

  @Mock
  private PagSeguro pagSeguro;

  @Test
  public void shouldReturnNullWhenSuccessfulAndNoBody() {
    assertNull(new HttpResponse(204, "").<Object>parseXMLContentNoBody(pagSeguro));
  }

  @Test
  public void shouldExposeServerErrorsOnBadRequest() {
    try {
      new HttpResponse(400, ERRORS_XML).parseXMLContentNoBody(pagSeguro);
      fail("expected PagSeguroBadRequestException");
    } catch (PagSeguroBadRequestException e) {
      ServerErrors errors = e.getErrors();
      assertEquals(2, errors.size());
      assertTrue(errors.contains(11004));
      assertFalse(errors.contains(99999));
      assertEquals("Currency is required.", errors.getError(11004).getMessage());
      assertNull(errors.getError(99999));
      assertTrue(errors.toString().contains("11004"));
      assertTrue(errors.getErrors().iterator().next().toString()
          .contains("Currency is required."));
    }
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapMalformedErrorPayload() {
    new HttpResponse(400, "not xml at all").parseXMLContentNoBody(pagSeguro);
  }

  @Test(expected = PagSeguroUnauthorizedException.class)
  public void shouldFailOnUnauthorized() {
    new HttpResponse(401, "").parseXMLContentNoBody(pagSeguro);
  }

  @Test(expected = PagSeguroForbiddenException.class)
  public void shouldFailOnForbidden() {
    new HttpResponse(403, "").parseXMLContentNoBody(pagSeguro);
  }

  @Test(expected = PagSeguroServiceUnavailableException.class)
  public void shouldFailOnServiceUnavailable() {
    new HttpResponse(503, "").parseXMLContentNoBody(pagSeguro);
  }

  @Test(expected = PagSeguroInternalServerException.class)
  public void shouldFailOnInternalServerError() {
    new HttpResponse(500, "").parseXMLContentNoBody(pagSeguro);
  }

  @Test
  public void shouldCompareByStatusAndBody() {
    HttpResponse response = new HttpResponse(200, "body");

    assertTrue(response.equals(response));
    assertTrue(response.equals(new HttpResponse(200, "body")));
    assertFalse(response.equals(new HttpResponse(200, "other")));
    assertFalse(response.equals(new HttpResponse(500, "body")));
    assertFalse(response.equals("not a response"));
    assertEquals(HttpStatusFamily.SUCCESSFUL, response.getStatusFamily());
    assertTrue(response.toString().contains("status=200"));
  }
}
