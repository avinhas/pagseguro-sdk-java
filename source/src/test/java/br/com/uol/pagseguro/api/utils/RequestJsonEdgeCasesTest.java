package br.com.uol.pagseguro.api.utils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.junit.Test;

public class RequestJsonEdgeCasesTest {

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullJsonBuilder() {
    new RequestJson().putJson((StringBuilder) null, "node");
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullJsonListBuilder() {
    new RequestJson().putJsonList((StringBuilder) null);
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullJsonArrayBuilder() {
    new RequestJson().putJsonArray((StringBuilder) null, "node");
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullRequestJson() {
    new RequestJson().putJson((RequestJson) null, "node");
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullRequestJsonList() {
    new RequestJson().putJsonList((RequestJson) null);
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullRequestJsonArray() {
    new RequestJson().putJsonArray((RequestJson) null, "node");
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullStringKey() {
    new RequestJson().putString(null, "value");
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullStringBuilderKey() {
    new RequestJson().putString(null, new StringBuilder("value"));
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullNoEscapeKey() {
    new RequestJson().putStringNoEscape(null, "value");
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullIntegerKey() {
    new RequestJson().putInteger(null, 1);
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullCurrencyKey() {
    new RequestJson().putCurrency(null, new BigDecimal("1.00"));
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullDateKey() {
    new RequestJson().putDate(null, new Date(0L), new SimpleDateFormat("yyyy-MM-dd"));
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullBooleanKey() {
    new RequestJson().putBoolean(null, Boolean.TRUE);
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullDocumentKeys() {
    new RequestJson().putDocument(null, null, null);
  }
}
