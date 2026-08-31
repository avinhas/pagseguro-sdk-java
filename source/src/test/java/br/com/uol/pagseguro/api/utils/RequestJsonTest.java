package br.com.uol.pagseguro.api.utils;

import org.junit.Test;

import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

import br.com.uol.pagseguro.api.common.domain.Config;
import br.com.uol.pagseguro.api.common.domain.Document;
import br.com.uol.pagseguro.api.common.domain.builder.ConfigBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.DocumentBuilder;
import br.com.uol.pagseguro.api.common.domain.enums.ConfigKey;
import br.com.uol.pagseguro.api.common.domain.enums.Currency;
import br.com.uol.pagseguro.api.common.domain.enums.DocumentType;
import br.com.uol.pagseguro.api.http.HttpJsonRequestBody;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RequestJsonTest {

  @Test
  public void shouldRenderEmptyObjectWhenNothingWasAdded() {
    assertEquals("{}", new RequestJson().toString());
  }

  @Test
  public void shouldRenderStringEntries() {
    RequestJson json = new RequestJson()
        .putString("name", "name")
        .putString("reference", "reference");

    assertEquals("{\"name\":\"name\",\"reference\":\"reference\"}", json.toString());
  }

  @Test
  public void shouldIgnoreNullAndEmptyValues() {
    RequestJson json = new RequestJson()
        .putString("nullValue", (String) null)
        .putString("emptyBuilder", new StringBuilder())
        .putString("nullBuilder", (StringBuilder) null)
        .putStringNoEscape("nullRaw", null)
        .putInteger("nullInteger", null)
        .putCurrency("nullAmount", (BigDecimal) null)
        .putCurrency("nullCurrency", (Currency) null)
        .putBoolean("nullBoolean", null)
        .putDocument("type", "value", null);

    assertEquals("{}", json.toString());
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullKey() {
    new RequestJson().putString(null, "value");
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullNestedJson() {
    new RequestJson().putJson((RequestJson) null, "node");
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullJsonList() {
    new RequestJson().putJsonList((RequestJson) null);
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullJsonArray() {
    new RequestJson().putJsonArray((RequestJson) null, "node");
  }

  @Test
  public void shouldRenderStringBuilderValue() {
    RequestJson json = new RequestJson().putString("hash", new StringBuilder("hash"));

    assertEquals("{\"hash\":\"hash\"}", json.toString());
  }

  @Test
  public void shouldRenderNumericValuesWithoutQuotes() {
    RequestJson json = new RequestJson()
        .putInteger("quantity", 3)
        .putCurrency("amount", new BigDecimal("9.999"))
        .putCurrency("currency", Currency.BRL)
        .putBoolean("enabled", Boolean.TRUE);

    assertEquals("{\"quantity\":3,\"amount\":10.00,\"currency\":BRL,\"enabled\":\"true\"}",
        json.toString());
  }

  @Test
  public void shouldRenderFormattedDate() throws Exception {
    DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    Date date = dateFormat.parse("2016-11-09");

    RequestJson json = new RequestJson().putDate("date", date, dateFormat);

    assertEquals("{\"date\":\"2016-11-09\"}", json.toString());
  }

  @Test
  public void shouldRenderDocumentAsAnObject() {
    Document document = new DocumentBuilder()
        .withType(DocumentType.CPF)
        .withValue("99999999999")
        .build();

    RequestJson json = new RequestJson().putDocument("type", "value", document);

    assertEquals("{{\"type\":\"CPF\",\"value\":\"99999999999\"}}", json.toString());
  }

  @Test
  public void shouldNestJsonUnderNodeName() {
    RequestJson sender = new RequestJson().putString("email", "email@email.com");

    RequestJson json = new RequestJson().putJson(sender, "sender");

    assertEquals("{\"sender\":{\"email\":\"email@email.com\"}}", json.toString());
  }

  @Test
  public void shouldSkipEmptyNestedJson() {
    RequestJson json = new RequestJson()
        .putString("plan", "plan")
        .putJson(new RequestJson(), "sender");

    assertEquals("{\"plan\":\"plan\"}", json.toString());
  }

  @Test
  public void shouldAppendJsonListInlineWithoutItsTrailingSeparator() {
    RequestJson parameters = new RequestJson()
        .putString("name", "name")
        .putString("value", "value");

    RequestJson json = new RequestJson().putJsonList(parameters);

    assertEquals("{\"name\":\"name\",\"value\":\"value}", json.toString());
  }

  @Test
  public void shouldNestJsonArrayUnderNodeName() {
    RequestJson items = new RequestJson().putString("id", "0001");

    RequestJson json = new RequestJson().putJsonArray(items, "items");

    assertEquals("{\"items\":[\"id\":\"0001\"]}", json.toString());
  }

  @Test
  public void shouldWrapEntriesBetweenObjectStartAndEnd() {
    RequestJson json = new RequestJson()
        .putJsonObjectStart()
        .putString("id", "0001")
        .putJsonObjectEnd();

    assertEquals("{{\"id\":\"0001\"}}", json.toString());
  }

  @Test
  public void shouldRenderConfigValueAccordingToItsKey() {
    RequestJson json = new RequestJson()
        .putConfigValue("discountPercent", config(ConfigKey.DISCOUNT_PERCENT, new BigDecimal("5.5")))
        .putConfigValue("maxInstallments", config(ConfigKey.MAX_INSTALLMENTS_LIMIT, new BigDecimal("12")))
        .putConfigValue("noInterest", config(ConfigKey.MAX_INSTALLMENTS_NO_INTEREST, new BigDecimal("6")));

    assertEquals("{\"discountPercent\":5.50,\"maxInstallments\":12,\"noInterest\":6}", json.toString());
  }

  @Test
  public void shouldIgnoreUnknownConfigKey() {
    RequestJson json = new RequestJson()
        .putConfigValue("unknown", config(ConfigKey.UNRECOGNIZED, new BigDecimal("1")));

    assertEquals("{}", json.toString());
  }

  @Test
  public void shouldBuildHttpJsonRequestBody() throws Exception {
    RequestJson json = new RequestJson().putString("plan", "plan");

    HttpJsonRequestBody body = json.toHttpJsonRequestBody(CharSet.ENCODING_ISO);

    assertEquals("application/json; charset=ISO-8859-1", body.getContentType());
    assertEquals("{\"plan\":\"plan\"}", body.getContent());
    assertEquals(CharSet.ENCODING_ISO, body.getCharset());
  }

  @Test
  public void shouldCompareByTheUnderlyingBuilderInstance() {
    StringBuilder builder = new StringBuilder();
    RequestJson json = new RequestJson(builder);

    assertTrue(json.equals(json));
    assertTrue(json.equals(new RequestJson(builder)));
    assertFalse(json.equals(new RequestJson()));
    assertFalse(json.equals("{}"));
  }

  private Config config(ConfigKey key, BigDecimal value) {
    return new ConfigBuilder().withKey(key).withValue(value).build();
  }
}
