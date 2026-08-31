package br.com.uol.pagseguro.api.http;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class HttpRequestBodiesTest {

  @Test
  public void jsonBodyShouldExposeContentTypeAndCharset() {
    HttpJsonRequestBody body = new HttpJsonRequestBody("application/json", "{}", "ISO-8859-1");

    assertEquals("application/json", body.getContentType());
    assertEquals("{}", body.getContent());
    assertEquals("ISO-8859-1", body.getCharset());
    assertEquals("application/json; charset=ISO-8859-1", body.getContentTypeWithCharset());
  }

  @Test(expected = IllegalArgumentException.class)
  public void jsonBodyShouldRejectNullContent() {
    new HttpJsonRequestBody("application/json", null, "ISO-8859-1");
  }

  @Test
  public void jsonBodyShouldCompareByContentTypeContentAndCharset() {
    HttpJsonRequestBody body = new HttpJsonRequestBody("application/json", "{}", "ISO-8859-1");

    assertTrue(body.equals(body));
    assertTrue(body.equals(new HttpJsonRequestBody("application/json", "{}", "ISO-8859-1")));
    assertFalse(body.equals(new HttpJsonRequestBody("application/json", "{\"a\":1}", "ISO-8859-1")));
    assertFalse(body.equals(new HttpJsonRequestBody("application/json", "{}", "UTF-8")));
    assertFalse(body.equals(new HttpJsonRequestBody("application/xml", "{}", "ISO-8859-1")));
    assertFalse(body.equals("{}"));
  }

  @Test
  public void xmlBodyShouldExposeContentTypeAndCharset() {
    HttpXMLRequestBody body = new HttpXMLRequestBody("application/xml", "<xml/>", "ISO-8859-1");

    assertEquals("application/xml", body.getContentType());
    assertEquals("<xml/>", body.getContent());
    assertEquals("ISO-8859-1", body.getCharset());
    assertEquals("application/xml; charset=ISO-8859-1", body.getContentTypeWithCharset());
  }

  @Test(expected = IllegalArgumentException.class)
  public void xmlBodyShouldRejectNullCharset() {
    new HttpXMLRequestBody("application/xml", "<xml/>", null);
  }

  @Test
  public void xmlBodyShouldCompareByContentTypeContentAndCharset() {
    HttpXMLRequestBody body = new HttpXMLRequestBody("application/xml", "<xml/>", "ISO-8859-1");

    assertTrue(body.equals(body));
    assertTrue(body.equals(new HttpXMLRequestBody("application/xml", "<xml/>", "ISO-8859-1")));
    assertFalse(body.equals(new HttpXMLRequestBody("application/xml", "<other/>", "ISO-8859-1")));
    assertFalse(body.equals(new HttpXMLRequestBody("application/xml", "<xml/>", "UTF-8")));
    assertFalse(body.equals(new HttpXMLRequestBody("text/xml", "<xml/>", "ISO-8859-1")));
    assertFalse(body.equals("<xml/>"));
  }

  @Test
  public void shouldResolveStatusFamilyFromStatusCode() {
    assertEquals(HttpStatusFamily.INFORMATIONAL, HttpStatusFamily.fromStatus(100));
    assertEquals(HttpStatusFamily.SUCCESSFUL, HttpStatusFamily.fromStatus(200));
    assertEquals(HttpStatusFamily.REDIRECTION, HttpStatusFamily.fromStatus(301));
    assertEquals(HttpStatusFamily.CLIENT_ERROR, HttpStatusFamily.fromStatus(404));
    assertEquals(HttpStatusFamily.SERVER_ERROR, HttpStatusFamily.fromStatus(500));
    assertEquals(HttpStatusFamily.OTHER, HttpStatusFamily.fromStatus(999));
  }
}
