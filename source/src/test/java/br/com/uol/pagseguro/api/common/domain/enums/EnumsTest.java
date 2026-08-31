package br.com.uol.pagseguro.api.common.domain.enums;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class EnumsTest {

  @Test
  public void accountTypeShouldResolveKnownAndUnknownValues() {
    for (AccountType type : AccountType.values()) {
      assertEquals(type, AccountType.fromValue(type.getValue()));
    }
    assertNull(AccountType.UNRECOGNIZED.getValue());
    assertEquals(AccountType.UNRECOGNIZED, AccountType.fromValue("unknown"));
  }

  @Test
  public void chargeShouldResolveKnownAndUnknownValues() {
    for (Charge charge : Charge.values()) {
      assertEquals(charge, Charge.fromValue(charge.getValue()));
    }
    assertEquals(Charge.UNRECOGNIZED, Charge.fromValue("unknown"));
  }

  @Test
  public void configKeyShouldResolveKnownAndUnknownValues() {
    for (ConfigKey key : ConfigKey.values()) {
      assertEquals(key, ConfigKey.fromValue(key.getValue()));
    }
    assertEquals(ConfigKey.UNRECOGNIZED, ConfigKey.fromValue("unknown"));
  }

  @Test
  public void currencyShouldResolveKnownAndUnknownNames() {
    assertEquals(Currency.BRL, Currency.fromName("brl"));
    assertEquals("BRL", Currency.BRL.getStringValue());
    assertEquals(Currency.OTHER, Currency.fromName("USD"));
    assertNull(Currency.OTHER.getStringValue());
  }

  @Test
  public void dayOfWeekShouldResolveKnownAndUnknownValues() {
    for (DayOfWeek dayOfWeek : DayOfWeek.values()) {
      assertEquals(dayOfWeek, DayOfWeek.fromValue(dayOfWeek.getValue()));
    }
    assertEquals(DayOfWeek.UNRECOGNIZED, DayOfWeek.fromValue("unknown"));
  }

  @Test
  public void directPreApprovalStatusShouldResolveKnownAndUnknownValues() {
    for (DirectPreApprovalStatus status : DirectPreApprovalStatus.values()) {
      assertEquals(status, DirectPreApprovalStatus.fromValue(status.getValue()));
    }
    assertEquals(DirectPreApprovalStatus.UNRECOGNIZED, DirectPreApprovalStatus.fromValue("unknown"));
  }

  @Test
  public void discountTypeShouldExposeItsValue() {
    assertEquals("DISCOUNT_AMOUNT", DiscountType.DISCOUNT_AMOUNT.getValue());
  }

  @Test
  public void documentTypeShouldExposeCpfAndCnpj() {
    assertEquals(DocumentType.CPF, DocumentType.valueOf("CPF"));
    assertEquals(DocumentType.CNPJ, DocumentType.valueOf("CNPJ"));
    assertEquals(2, DocumentType.values().length);
  }

  @Test
  public void paymentMethodGroupShouldResolveKnownAndUnknownValues() {
    for (PaymentMethodGroup group : PaymentMethodGroup.values()) {
      assertEquals(group, PaymentMethodGroup.fromValue(group.getValue()));
    }
    assertEquals("BOLETO", PaymentMethodGroup.BANK_SLIP.getValue());
    assertEquals(PaymentMethodGroup.UNRECOGNIZED, PaymentMethodGroup.fromValue("unknown"));
  }

  @Test
  public void paymentMethodNameShouldResolveKnownAndUnknownValues() {
    for (PaymentMethodName name : PaymentMethodName.values()) {
      assertEquals(name, PaymentMethodName.fromValue(name.getValue()));
    }
    assertEquals("DEBITO_HSBC", PaymentMethodName.DEBIT_HSCB.getValue());
    assertEquals(PaymentMethodName.UNRECOGNIZED, PaymentMethodName.fromValue("unknown"));
  }

  @Test
  public void paymentOrderStatusShouldResolveKnownAndUnknownValues() {
    for (PaymentOrderStatus status : PaymentOrderStatus.values()) {
      assertEquals(status, PaymentOrderStatus.fromValue(status.getValue()));
    }
    assertEquals(Integer.valueOf(5), PaymentOrderStatus.PAGA.getValue());
    assertEquals(PaymentOrderStatus.UNRECOGNIZED, PaymentOrderStatus.fromValue(99));
  }

  @Test
  public void periodShouldResolveKnownAndUnknownValues() {
    for (Period period : Period.values()) {
      assertEquals(period, Period.fromValue(period.getValue()));
    }
    assertEquals(Period.UNRECOGNIZED, Period.fromValue("unknown"));
  }

  @Test
  public void phoneTypeShouldResolveKnownAndUnknownValues() {
    for (PhoneType type : PhoneType.values()) {
      assertEquals(type, PhoneType.fromValue(type.getValue()));
    }
    assertEquals(PhoneType.UNRECOGNIZED, PhoneType.fromValue("unknown"));
  }

  @Test
  public void preApprovalPaymentMethodTypeShouldResolveKnownAndUnknownValues() {
    for (PreApprovalPaymentMethodType type : PreApprovalPaymentMethodType.values()) {
      assertEquals(type, PreApprovalPaymentMethodType.fromValue(type.getValue()));
    }
    assertEquals(PreApprovalPaymentMethodType.UNRECOGNIZED,
        PreApprovalPaymentMethodType.fromValue("unknown"));
  }

  @Test
  public void preApprovalStatusShouldResolveKnownAndUnknownValues() {
    for (PreApprovalStatus status : PreApprovalStatus.values()) {
      assertEquals(status, PreApprovalStatus.fromValue(status.getValue()));
    }
    assertEquals(PreApprovalStatus.UNRECOGNIZED, PreApprovalStatus.fromValue("unknown"));
  }

  @Test
  public void stateShouldExposeItsAcronym() {
    assertEquals("SP", State.SP.getStringValue());
    assertEquals("Example", State.XX.getStringValue());
  }

  @Test
  public void unitShouldResolveKnownAndUnknownValues() {
    for (Unit unit : Unit.values()) {
      assertEquals(unit, Unit.fromValue(unit.getValue()));
    }
    assertEquals(Unit.UNRECOGNIZED, Unit.fromValue("unknown"));
  }
}
