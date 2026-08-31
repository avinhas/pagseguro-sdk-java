package br.com.uol.pagseguro.api.application.authorization;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Date;

import org.junit.Before;
import org.junit.Test;

import br.com.uol.pagseguro.api.PagSeguro;

public class RegisteredAuthorizationResponseXMLTest {

  private static final Date DATE = new Date(1478653200000L);

  private PagSeguro pagSeguro;
  private RegisteredAuthorizationResponseXML response;

  @Before
  public void setUp() {
    pagSeguro = mock(PagSeguro.class);
    when(pagSeguro.getHostRedirect()).thenReturn("https://sandbox.pagseguro.uol.com.br");
    response = newResponse();
  }

  private RegisteredAuthorizationResponseXML newResponse() {
    RegisteredAuthorizationResponseXML created = new RegisteredAuthorizationResponseXML();
    created.setCode("AUTHORIZATION_CODE");
    created.setDate(DATE);
    return created;
  }

  @Test
  public void shouldBuildRedirectUrlFromPagSeguroHost() {
    response.setPagSeguro(pagSeguro);

    assertSame(pagSeguro, response.getPagSeguro());
    assertEquals("https://sandbox.pagseguro.uol.com.br/v2/authorization/request.jhtml"
        + "?code=AUTHORIZATION_CODE", response.getRedirectURL());
  }

  @Test
  public void shouldStoreRedirectUrlOnUnmarshal() {
    response.onUnmarshal(pagSeguro, "<authorizationRequest/>");

    assertSame(pagSeguro, response.getPagSeguro());
    assertTrue(response.toString().contains(
        "redirectURL='https://sandbox.pagseguro.uol.com.br/v2/authorization/request.jhtml"
            + "?code=AUTHORIZATION_CODE'"));
  }

  @Test
  public void shouldExposeAccessors() {
    response.setRedirectURL("https://redirect");

    assertEquals("AUTHORIZATION_CODE", response.getCode());
    assertEquals(DATE, response.getDate());
    assertTrue(response.toString().contains("redirectURL='https://redirect'"));
  }

  @Test
  public void shouldCompareByCodeAndDate() {
    assertTrue(response.equals(response));
    assertTrue(response.equals(newResponse()));
    assertFalse(response.equals("other type"));

    RegisteredAuthorizationResponseXML other = newResponse();
    other.setCode("OTHER_CODE");
    assertFalse(response.equals(other));

    other = newResponse();
    other.setDate(new Date(0L));
    assertFalse(response.equals(other));
  }
}
