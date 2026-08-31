package br.com.uol.pagseguro.api.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.junit.Test;

import br.com.uol.pagseguro.api.common.domain.Config;
import br.com.uol.pagseguro.api.common.domain.builder.ConfigBuilder;
import br.com.uol.pagseguro.api.common.domain.enums.ConfigKey;
import br.com.uol.pagseguro.api.common.domain.enums.Currency;

public class RequestMapEdgeCasesTest {

  private static Config config(ConfigKey key, String value) {
    return new ConfigBuilder().withKey(key).withValue(new BigDecimal(value)).build();
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullRequestMap() {
    new RequestMap().putMap((RequestMap) null);
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullMap() {
    new RequestMap().putMap((Map<String, String>) null);
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullStringKey() {
    new RequestMap().putString(null, "value");
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectNullStringBuilderKey() {
    new RequestMap().putString(null, new StringBuilder("value"));
  }

  @Test
  public void shouldCopyValuesFromAnotherRequestMap() throws Exception {
    RequestMap source = new RequestMap().putString("key", "value");
    RequestMap target = new RequestMap().putMap(source);

    assertEquals("key=value", target.toUrlEncode("UTF-8"));
  }

  @Test
  public void shouldIgnoreEmptyMap() throws Exception {
    assertEquals("", new RequestMap().putMap(new HashMap<String, String>()).toUrlEncode("UTF-8"));
  }

  @Test
  public void shouldFormatDateAndCurrency() throws Exception {
    RequestMap map = new RequestMap()
        .putDate("date", new Date(1478653200000L), new SimpleDateFormat("yyyy-MM-dd"))
        .putDate("nullDate", null, new SimpleDateFormat("yyyy-MM-dd"))
        .putCurrency("amount", new BigDecimal("10.005"))
        .putCurrency("currency", Currency.BRL)
        .putCurrency("nullCurrency", (Currency) null)
        .putInteger("nullInteger", null);

    String encoded = map.toUrlEncode("UTF-8");
    assertTrue(encoded.contains("date=2016-11-08"));
    assertTrue(encoded.contains("amount=10.00"));
    assertTrue(encoded.contains("currency=BRL"));
    assertFalse(encoded.contains("nullDate"));
    assertFalse(encoded.contains("nullCurrency"));
    assertFalse(encoded.contains("nullInteger"));
  }

  @Test
  public void shouldPutConfigValuesByKey() throws Exception {
    RequestMap map = new RequestMap()
        .putConfigValue("discount", config(ConfigKey.DISCOUNT_PERCENT, "5.5"))
        .putConfigValue("limit", config(ConfigKey.MAX_INSTALLMENTS_LIMIT, "12"))
        .putConfigValue("noInterest", config(ConfigKey.MAX_INSTALLMENTS_NO_INTEREST, "6"))
        .putConfigValue("unknown", config(ConfigKey.UNRECOGNIZED, "1"));

    String encoded = map.toUrlEncode("UTF-8");
    assertTrue(encoded.contains("discount=5.50"));
    assertTrue(encoded.contains("limit=12"));
    assertTrue(encoded.contains("noInterest=6"));
    assertFalse(encoded.contains("unknown"));
  }

  @Test
  public void shouldCompareByUnderlyingMap() {
    RequestMap map = new RequestMap().putString("key", "value");

    assertTrue(map.equals(map));
    assertTrue(map.equals(new RequestMap().putString("key", "value")));
    assertFalse(map.equals(new RequestMap()));
    assertFalse(map.equals("not a request map"));
    assertTrue(map.toString().contains("key=value"));
  }
}
