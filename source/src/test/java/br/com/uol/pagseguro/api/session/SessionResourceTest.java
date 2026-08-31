package br.com.uol.pagseguro.api.session;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyMap;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

import java.io.IOException;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import br.com.uol.pagseguro.api.Resource4Test;
import br.com.uol.pagseguro.api.exception.PagSeguroLibException;
import br.com.uol.pagseguro.api.http.HttpMethod;
import br.com.uol.pagseguro.api.http.HttpRequestBody;
import br.com.uol.pagseguro.api.http.HttpResponse;

@RunWith(PowerMockRunner.class)
public class SessionResourceTest extends Resource4Test {

  private static final String SESSION_XML =
      "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?><session><id>SESSION_ID</id></session>";

  private SessionResource resource;

  @Before
  public void setUp() throws IOException {
    resource = new SessionResource(pagSeguro, httpClient);
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenReturn(new HttpResponse(200, SESSION_XML));
  }

  @Test
  public void shouldCreateSellerSession() {
    CreatedSession session = resource.create();

    assertEquals("SESSION_ID", session.getId());
    assertTrue(session.toString().contains("SESSION_ID"));
  }

  @Test
  public void shouldCreateApplicationSession() {
    assertEquals("SESSION_ID", resource.create("AUTHORIZATION_CODE").getId());
  }

  @Test
  public void shouldCreateDirectPreApprovalSessions() {
    assertEquals("SESSION_ID", resource.createDirectPreApproval().getId());
    assertEquals("SESSION_ID", resource.createDirectPreApproval("AUTHORIZATION_CODE").getId());
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnSellerSession() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException("network down"));

    resource.create();
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnApplicationSession() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException("network down"));

    resource.create("AUTHORIZATION_CODE");
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnDirectPreApprovalSession() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException("network down"));

    resource.createDirectPreApproval();
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnDirectPreApprovalApplicationSession() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException("network down"));

    resource.createDirectPreApproval("AUTHORIZATION_CODE");
  }
}
