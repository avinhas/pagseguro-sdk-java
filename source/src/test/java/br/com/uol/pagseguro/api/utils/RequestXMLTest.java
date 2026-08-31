package br.com.uol.pagseguro.api.utils;

import org.junit.Test;

import br.com.uol.pagseguro.api.http.HttpXMLRequestBody;

import static org.junit.Assert.assertEquals;

public class RequestXMLTest {

  @Test
  public void shouldStartWithAnEmptyBody() {
    assertEquals("", new RequestXML().getXmlBody());
  }

  @Test
  public void shouldKeepTheBodyGivenOnConstruction() {
    assertEquals("<xml/>", new RequestXML("<xml/>").getXmlBody());
  }

  @Test
  public void shouldReplaceTheBody() {
    RequestXML requestXML = new RequestXML().setXmlBody("<xml/>");

    assertEquals("<xml/>", requestXML.getXmlBody());
    assertEquals("RequestXML{xmlBody='<xml/>'}", requestXML.toString());
  }

  @Test
  public void shouldBuildHttpXMLRequestBody() throws Exception {
    HttpXMLRequestBody body = new RequestXML("<xml/>").toHttpXMLRequestBody(CharSet.ENCODING_ISO);

    assertEquals("application/xml; charset=ISO-8859-1", body.getContentType());
    assertEquals("<xml/>", body.getContent());
    assertEquals(CharSet.ENCODING_ISO, body.getCharset());
  }
}
