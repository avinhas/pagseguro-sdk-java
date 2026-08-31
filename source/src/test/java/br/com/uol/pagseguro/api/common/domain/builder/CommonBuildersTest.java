package br.com.uol.pagseguro.api.common.domain.builder;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import br.com.uol.pagseguro.api.common.domain.AcceptedPaymentMethods;
import br.com.uol.pagseguro.api.common.domain.AccountRegisterSuggestion;
import br.com.uol.pagseguro.api.common.domain.Address;
import br.com.uol.pagseguro.api.common.domain.Bank;
import br.com.uol.pagseguro.api.common.domain.BankName;
import br.com.uol.pagseguro.api.common.domain.Company;
import br.com.uol.pagseguro.api.common.domain.Config;
import br.com.uol.pagseguro.api.common.domain.CreditCard;
import br.com.uol.pagseguro.api.common.domain.DateRange;
import br.com.uol.pagseguro.api.common.domain.Document;
import br.com.uol.pagseguro.api.common.domain.Expiration;
import br.com.uol.pagseguro.api.common.domain.Holder;
import br.com.uol.pagseguro.api.common.domain.Installment;
import br.com.uol.pagseguro.api.common.domain.Parameter;
import br.com.uol.pagseguro.api.common.domain.Partner;
import br.com.uol.pagseguro.api.common.domain.PaymentItem;
import br.com.uol.pagseguro.api.common.domain.PaymentMethod;
import br.com.uol.pagseguro.api.common.domain.PaymentMethodConfig;
import br.com.uol.pagseguro.api.common.domain.Person;
import br.com.uol.pagseguro.api.common.domain.Phone;
import br.com.uol.pagseguro.api.common.domain.PhoneAccount;
import br.com.uol.pagseguro.api.common.domain.PreApprovalCreditCard;
import br.com.uol.pagseguro.api.common.domain.PreApprovalHolder;
import br.com.uol.pagseguro.api.common.domain.PreApprovalPaymentMethod;
import br.com.uol.pagseguro.api.common.domain.PreApprovalRequest;
import br.com.uol.pagseguro.api.common.PreApprovalSenderRiskData;
import br.com.uol.pagseguro.api.common.domain.Receiver;
import br.com.uol.pagseguro.api.common.domain.Sender;
import br.com.uol.pagseguro.api.common.domain.Shipping;
import br.com.uol.pagseguro.api.common.domain.ShippingType;
import br.com.uol.pagseguro.api.common.domain.enums.AccountType;
import br.com.uol.pagseguro.api.common.domain.enums.Charge;
import br.com.uol.pagseguro.api.common.domain.enums.ConfigKey;
import br.com.uol.pagseguro.api.common.domain.enums.DayOfWeek;
import br.com.uol.pagseguro.api.common.domain.enums.DocumentType;
import br.com.uol.pagseguro.api.common.domain.enums.PaymentMethodGroup;
import br.com.uol.pagseguro.api.common.domain.enums.PaymentMethodName;
import br.com.uol.pagseguro.api.common.domain.enums.Period;
import br.com.uol.pagseguro.api.common.domain.enums.PhoneType;
import br.com.uol.pagseguro.api.common.domain.enums.PreApprovalPaymentMethodType;
import br.com.uol.pagseguro.api.common.domain.enums.State;
import br.com.uol.pagseguro.api.common.domain.enums.Unit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CommonBuildersTest {

  private final Date birthDate = new Date(0);

  private DocumentBuilder cpf() {
    return new DocumentBuilder().withType(DocumentType.CPF).withValue("00000000191");
  }

  private AddressBuilder address() {
    return new AddressBuilder()
        .withCity("city")
        .withComplement("complement")
        .withCountry("BRA")
        .withState(State.SP)
        .withPostalCode("01452002")
        .withDistrict("district")
        .withStreet("street")
        .withNumber("100");
  }

  @Test
  public void addressBuilderShouldBuildAllFields() {
    Address built = address().withState("RJ").build();

    assertEquals("city", built.getCity());
    assertEquals("complement", built.getComplement());
    assertEquals("BRA", built.getCountry());
    assertEquals("RJ", built.getState());
    assertEquals("01452002", built.getPostalCode());
    assertEquals("district", built.getDistrict());
    assertEquals("street", built.getStreet());
    assertEquals("100", built.getNumber());
  }

  @Test
  public void documentBuilderShouldBuildTypeAndValue() {
    Document built = cpf().build();

    assertEquals(DocumentType.CPF, built.getType());
    assertEquals("00000000191", built.getValue());
  }

  @Test
  public void bankBuilderShouldBuildBankName() {
    Bank built = new BankBuilder().withName(BankName.Name.ITAU).build();

    assertEquals(BankName.Name.ITAU, built.getBankName().getName());
    assertEquals("itau", built.getBankName().getStringName());
    assertEquals(BankName.Name.OTHER, new BankName("unknown").getName());
  }

  @Test
  public void shippingBuilderShouldBuildTypeCostAndAddress() {
    Shipping built = new ShippingBuilder()
        .withType(ShippingType.Type.SEDEX)
        .withCost(new BigDecimal("10.00"))
        .withAddress(address())
        .build();

    assertEquals(ShippingType.Type.SEDEX, built.getShippingType().getType());
    assertEquals(Integer.valueOf(2), built.getShippingType().getTypeId());
    assertEquals(new BigDecimal("10.00"), built.getCost());
    assertEquals("city", built.getAddress().getCity());
    assertEquals(ShippingType.Type.UNRECOGNIZED, new ShippingType(99).getType());
  }

  @Test
  public void shippingBuilderShouldAcceptAlreadyBuiltAddress() {
    Shipping built = new ShippingBuilder().withAddress(address().build()).build();

    assertEquals("street", built.getAddress().getStreet());
  }

  @Test
  public void configBuilderShouldBuildKeyAndValue() {
    Config built = new ConfigBuilder()
        .withKey(ConfigKey.DISCOUNT_PERCENT)
        .withValue(new BigDecimal("5.00"))
        .build();

    assertEquals(ConfigKey.DISCOUNT_PERCENT, built.getKey());
    assertEquals(new BigDecimal("5.00"), built.getValue());
  }

  @Test
  public void paymentMethodAndConfigBuildersShouldBuildTheirFields() {
    PaymentMethodBuilder paymentMethod = new PaymentMethodBuilder()
        .withGroup(PaymentMethodGroup.CREDIT_CARD)
        .withName(PaymentMethodName.VISA);
    Config config = new ConfigBuilder().withKey(ConfigKey.MAX_INSTALLMENTS_LIMIT)
        .withValue(new BigDecimal("6")).build();

    PaymentMethodConfig built = new PaymentMethodConfigBuilder()
        .withPaymentMethod(paymentMethod)
        .withConfig(config)
        .build();

    assertEquals(PaymentMethodGroup.CREDIT_CARD, built.getPaymentMethod().getGroup());
    assertEquals(PaymentMethodName.VISA, built.getPaymentMethod().getName());
    assertEquals(ConfigKey.MAX_INSTALLMENTS_LIMIT, built.getConfig().getKey());
  }

  @Test
  public void paymentMethodConfigBuilderShouldAcceptBuiltPaymentMethodAndConfigBuilder() {
    PaymentMethodConfig built = new PaymentMethodConfigBuilder()
        .withPaymentMethod(new PaymentMethodBuilder().withGroup(PaymentMethodGroup.BALANCE).build())
        .withConfig(new ConfigBuilder().withKey(ConfigKey.DISCOUNT_PERCENT))
        .build();

    assertEquals(PaymentMethodGroup.BALANCE, built.getPaymentMethod().getGroup());
    assertEquals(ConfigKey.DISCOUNT_PERCENT, built.getConfig().getKey());
  }

  @Test
  public void acceptedPaymentMethodsBuilderShouldAccumulateIncludesAndExcludes() {
    PaymentMethod balance = new PaymentMethodBuilder().withGroup(PaymentMethodGroup.BALANCE).build();
    PaymentMethodBuilder deposit = new PaymentMethodBuilder().withGroup(PaymentMethodGroup.DEPOSIT);

    AcceptedPaymentMethods built = new AcceptedPaymentMethodsBuilder()
        .addInclude(balance)
        .addInclude(deposit)
        .addIncludes(Arrays.asList(balance))
        .addExclude(balance)
        .addExclude(deposit)
        .addExcludes(Arrays.asList(balance))
        .build();

    assertEquals(3, built.getIncludes().size());
    assertEquals(3, built.getExcludes().size());
  }

  @Test
  public void dateRangeBuilderShouldBuildFromExplicitDates() {
    Date from = new Date(0);
    Date to = new Date(1000);

    DateRange built = new DateRangeBuilder().between(from, to).build();

    assertEquals(from, built.getFrom());
    assertEquals(to, built.getTo());
  }

  @Test
  public void dateRangeBuilderShouldBuildFromCalendarsAndDurations() {
    Calendar from = Calendar.getInstance();
    Calendar to = Calendar.getInstance();

    DateRange built = new DateRangeBuilder().from(from).to(to).build();

    assertEquals(from.getTime(), built.getFrom());
    assertEquals(to.getTime(), built.getTo());

    DateRange relative = new DateRangeBuilder()
        .from(new Date(0))
        .after(1, TimeUnit.DAYS)
        .to(new Date(TimeUnit.DAYS.toMillis(10)))
        .until(1, TimeUnit.DAYS)
        .build();

    assertTrue(relative.getFrom().before(relative.getTo()));
  }

  @Test
  public void expirationBuilderShouldBuildValueAndUnit() {
    Expiration built = new ExpirationBuilder().withValue(10).withUnit(Unit.DAYS).build();

    assertEquals(Integer.valueOf(10), built.getValue());
    assertEquals("DAYS", built.getUnit());
  }

  @Test
  public void installmentBuilderShouldBuildAllFields() {
    Installment built = new InstallmentBuilder()
        .withQuantity(3)
        .withValue(new BigDecimal("33.33"))
        .withNoInterestInstallmentQuantity(2)
        .build();

    assertEquals(Integer.valueOf(3), built.getQuantity());
    assertEquals(new BigDecimal("33.33"), built.getValue());
    assertEquals(Integer.valueOf(2), built.getNoInterestInstallmentQuantity());
  }

  @Test
  public void parameterBuilderShouldBuildNameAndValue() {
    Parameter built = new ParameterBuilder().withName("name").withValue("value").build();

    assertEquals("name", built.getName());
    assertEquals("value", built.getValue());
  }

  @Test
  public void paymentItemBuilderShouldBuildAllFields() {
    PaymentItem built = new PaymentItemBuilder()
        .withId("0001")
        .withDescription("description")
        .withAmount(new BigDecimal("9.99"))
        .withQuantity(2)
        .withWeight(500)
        .withShippingCost(new BigDecimal("1.00"))
        .build();

    assertEquals("0001", built.getId());
    assertEquals("description", built.getDescription());
    assertEquals(new BigDecimal("9.99"), built.getAmount());
    assertEquals(Integer.valueOf(2), built.getQuantity());
    assertEquals(Integer.valueOf(500), built.getWeight());
    assertEquals(new BigDecimal("1.00"), built.getShippingCost());
  }

  @Test
  public void phoneBuildersShouldBuildAreaCodeAndNumber() {
    Phone phone = new PhoneBuilder().withAreaCode("11").withNumber("999999999").build();
    PhoneAccount account = new PhoneAccountBuilder()
        .withType(PhoneType.MOBILE)
        .withAreaCode("11")
        .withNumber("999999999")
        .build();

    assertEquals("11", phone.getAreaCode());
    assertEquals("999999999", phone.getNumber());
    assertEquals("MOBILE", account.getType());
    assertEquals("11", account.getAreaCode());
    assertEquals("999999999", account.getNumber());
    assertEquals("HOME", new PhoneAccountBuilder().withType("HOME").build().getType());
  }

  @Test
  public void holderBuilderShouldBuildAllFields() {
    Holder built = new HolderBuilder()
        .withName("holder")
        .addDocument(cpf())
        .addDocument(cpf().build())
        .addDocuments(Arrays.asList(cpf().build()))
        .withBithDate(birthDate)
        .withPhone(new PhoneBuilder().withAreaCode("11").withNumber("999999999"))
        .build();

    assertEquals("holder", built.getName());
    assertEquals(3, built.getDocuments().size());
    assertEquals(birthDate, built.getBirthDate());
    assertEquals("11", built.getPhone().getAreaCode());
  }

  @Test
  public void holderBuilderShouldAcceptAlreadyBuiltPhone() {
    Holder built = new HolderBuilder()
        .withPhone(new PhoneBuilder().withNumber("111111111").build())
        .build();

    assertEquals("111111111", built.getPhone().getNumber());
  }

  @Test
  public void creditCardBuilderShouldBuildAllFields() {
    CreditCard built = new CreditCardBuilder()
        .withToken("token")
        .withHolder(new HolderBuilder().withName("holder"))
        .withInstallment(new InstallmentBuilder().withQuantity(1))
        .withBillingAddress(address())
        .build();

    assertEquals("token", built.getToken());
    assertEquals("holder", built.getHolder().getName());
    assertEquals(Integer.valueOf(1), built.getInstallment().getQuantity());
    assertEquals("city", built.getBillingAddress().getCity());
  }

  @Test
  public void creditCardBuilderShouldAcceptAlreadyBuiltValues() {
    CreditCard built = new CreditCardBuilder()
        .withHolder(new HolderBuilder().withName("holder").build())
        .withInstallment(new InstallmentBuilder().withQuantity(2).build())
        .withBillingAddress(address().build())
        .build();

    assertEquals("holder", built.getHolder().getName());
    assertEquals(Integer.valueOf(2), built.getInstallment().getQuantity());
    assertEquals("city", built.getBillingAddress().getCity());
  }

  @Test
  public void senderBuilderShouldBuildAllFields() {
    Sender built = new SenderBuilder()
        .withName("sender")
        .withEmail("sender@email.com")
        .withPhone(new PhoneBuilder().withAreaCode("11"))
        .withAddress(address())
        .withCPF("00000000191")
        .withCNPJ("00000000000191")
        .withHash("hash")
        .withIp("127.0.0.1")
        .addDocument(cpf())
        .addDocument(cpf().build())
        .addDocuments(Arrays.asList(cpf().build()))
        .build();

    assertEquals("sender", built.getName());
    assertEquals("sender@email.com", built.getEmail());
    assertEquals("11", built.getPhone().getAreaCode());
    assertEquals("city", built.getAddress().getCity());
    assertEquals("00000000191", built.getCpf());
    assertEquals("00000000000191", built.getCnpj());
    assertEquals("hash", built.getHash());
    assertEquals("127.0.0.1", built.getIp());
    assertEquals(3, built.getDocuments().size());
  }

  @Test
  public void senderBuilderShouldAcceptAlreadyBuiltPhoneAndAddress() {
    Sender built = new SenderBuilder()
        .withPhone(new PhoneBuilder().withNumber("999999999").build())
        .withAddress(address().build())
        .build();

    assertEquals("999999999", built.getPhone().getNumber());
    assertEquals("street", built.getAddress().getStreet());
  }

  @Test
  public void receiverBuilderShouldBuildEmail() {
    Receiver built = new ReceiverBuilder().withEmail("receiver@email.com").build();

    assertEquals("receiver@email.com", built.getEmail());
  }

  @Test
  public void partnerBuilderShouldBuildAllFields() {
    Partner built = new PartnerBuilder()
        .withName("partner")
        .withBirthDate("01/01/1990")
        .addDocument(cpf())
        .addDocument(cpf().build())
        .addDocuments(Arrays.asList(cpf().build()))
        .build();

    assertEquals("partner", built.getName());
    assertEquals("01/01/1990", built.getBirthDate());
    assertEquals(3, built.getDocuments().size());
  }

  @Test
  public void personBuilderShouldBuildAllFields() {
    Person built = new PersonBuilder()
        .withName("person")
        .withBirthDate("01/01/1990")
        .withAddress(address())
        .addDocument(cpf())
        .addDocument(cpf().build())
        .addDocuments(Arrays.asList(cpf().build()))
        .addPhone(new PhoneAccountBuilder().withAreaCode("11").withNumber("999999999"))
        .addPhone(new PhoneAccountBuilder().withAreaCode("21").build())
        .addPhones(Arrays.asList(new PhoneAccountBuilder().withAreaCode("31").build()))
        .build();

    assertEquals("person", built.getName());
    assertEquals("01/01/1990", built.getBirthDate());
    assertEquals("city", built.getAddress().getCity());
    assertEquals(3, built.getDocuments().size());
    assertEquals(3, built.getPhones().size());
  }

  @Test
  public void personBuilderShouldAcceptAlreadyBuiltAddress() {
    Person built = new PersonBuilder().withAddress(address().build()).build();

    assertEquals("street", built.getAddress().getStreet());
  }

  @Test
  public void companyBuilderShouldBuildAllFields() {
    Company built = new CompanyBuilder()
        .withName("company")
        .withDisplayName("display")
        .withWebsiteUrl("http://site.com")
        .withPartner(new PartnerBuilder().withName("partner"))
        .withAddress(address())
        .addDocument(cpf())
        .addDocument(cpf().build())
        .addDocuments(Arrays.asList(cpf().build()))
        .addPhone(new PhoneAccountBuilder().withAreaCode("11"))
        .addPhone(new PhoneAccountBuilder().withAreaCode("21").build())
        .addPhones(Arrays.asList(new PhoneAccountBuilder().withAreaCode("31").build()))
        .build();

    assertEquals("company", built.getName());
    assertEquals("display", built.getDisplayName());
    assertEquals("http://site.com", built.getWebsiteUrl());
    assertEquals("partner", built.getPartner().getName());
    assertEquals("city", built.getAddress().getCity());
    assertEquals(3, built.getDocuments().size());
    assertEquals(3, built.getPhones().size());
  }

  @Test
  public void companyBuilderShouldAcceptAlreadyBuiltPartnerAndAddress() {
    Company built = new CompanyBuilder()
        .withPartner(new PartnerBuilder().withName("partner").build())
        .withAddress(address().build())
        .build();

    assertEquals("partner", built.getPartner().getName());
    assertEquals("street", built.getAddress().getStreet());
  }

  @Test
  public void accountRegisterSuggestionBuilderShouldBuildAllFields() {
    AccountRegisterSuggestion built = new AccountRegisterSuggestionBuilder()
        .withEmail("account@email.com")
        .withType(AccountType.SELLER)
        .withPerson(new PersonBuilder().withName("person"))
        .withCompany(new CompanyBuilder().withName("company"))
        .build();

    assertEquals("account@email.com", built.getEmail());
    assertEquals("SELLER", built.getType());
    assertEquals("person", built.getPerson().getName());
    assertEquals("company", built.getCompany().getName());
  }

  @Test
  public void accountRegisterSuggestionBuilderShouldAcceptStringTypeAndBuiltValues() {
    AccountRegisterSuggestion built = new AccountRegisterSuggestionBuilder()
        .withType("COMPANY")
        .withPerson(new PersonBuilder().withName("person").build())
        .withCompany(new CompanyBuilder().withName("company").build())
        .build();

    assertEquals("COMPANY", built.getType());
    assertEquals("person", built.getPerson().getName());
    assertEquals("company", built.getCompany().getName());
  }

  @Test
  public void preApprovalRequestBuilderShouldBuildAllFields() {
    PreApprovalRequest built = new PreApprovalRequestBuilder()
        .withCharge(Charge.AUTO)
        .withName("plan")
        .withDetails("details")
        .withAmountPerPayment(new BigDecimal("9.99"))
        .withMaxAmountPerPayment(new BigDecimal("19.99"))
        .withMaxTotalAmount(new BigDecimal("99.99"))
        .withMaxAmountPerPeriod(new BigDecimal("29.99"))
        .withMaxPaymentsPerPeriod(2)
        .withPeriod(Period.MONTHLY)
        .withDateRange(new DateRangeBuilder().between(new Date(0), new Date(1000)))
        .withMembershipFee(new BigDecimal("1.99"))
        .withTrialPeriodDuration(7)
        .withExpiration(new ExpirationBuilder().withValue(1).withUnit(Unit.DAYS))
        .withDayOfYear("01-01")
        .withDayOfMonth(5)
        .withDayOfWeek(DayOfWeek.MONDAY)
        .withCancelURL("http://cancel.com")
        .build();

    assertEquals("AUTO", built.getCharge());
    assertEquals("plan", built.getName());
    assertEquals("details", built.getDetails());
    assertEquals(new BigDecimal("9.99"), built.getAmountPerPayment());
    assertEquals(new BigDecimal("19.99"), built.getMaxAmountPerPayment());
    assertEquals(new BigDecimal("99.99"), built.getMaxTotalAmount());
    assertEquals(new BigDecimal("29.99"), built.getMaxAmountPerPeriod());
    assertEquals(Integer.valueOf(2), built.getMaxPaymentsPerPeriod());
    assertEquals("MONTHLY", built.getPeriod());
    assertEquals(new Date(0), built.getDateRange().getFrom());
    assertEquals(new BigDecimal("1.99"), built.getMembershipFee());
    assertEquals(Integer.valueOf(7), built.getTrialPeriodDuration());
    assertEquals(Integer.valueOf(1), built.getExpiration().getValue());
    assertEquals("01-01", built.getDayOfYear());
    assertEquals(Integer.valueOf(5), built.getDayOfMonth());
    assertEquals("MONDAY", built.getDayOfWeek());
    assertEquals("http://cancel.com", built.getCancelURl());
  }

  @Test
  public void preApprovalRequestBuilderShouldAcceptStringsAndBuiltValues() {
    PreApprovalRequest built = new PreApprovalRequestBuilder()
        .withCharge("MANUAL")
        .withPeriod("WEEKLY")
        .withDateRange(new DateRangeBuilder().between(new Date(0), new Date(1000)).build())
        .withExpiration(new ExpirationBuilder().withValue(2).withUnit(Unit.MONTHS).build())
        .build();

    assertEquals("MANUAL", built.getCharge());
    assertEquals("WEEKLY", built.getPeriod());
    assertEquals(new Date(1000), built.getDateRange().getTo());
    assertEquals("MONTHS", built.getExpiration().getUnit());
    assertNull(built.getDayOfWeek());
  }

  @Test
  public void preApprovalHolderBuilderShouldBuildAllFields() {
    PreApprovalHolder built = new PreApprovalHolderBuilder()
        .withName("holder")
        .addDocument(cpf())
        .addDocument(cpf().build())
        .addDocuments(Arrays.asList(cpf().build()))
        .withBirthDate(birthDate)
        .withPhone(new PhoneBuilder().withAreaCode("11"))
        .withBillingAddress(address())
        .build();

    assertEquals("holder", built.getName());
    assertEquals(3, built.getDocuments().size());
    assertEquals(birthDate, built.getBirthDate());
    assertEquals("11", built.getPhone().getAreaCode());
    assertEquals("city", built.getBillingAddress().getCity());
  }

  @Test
  public void preApprovalHolderBuilderShouldAcceptAlreadyBuiltValues() {
    PreApprovalHolder built = new PreApprovalHolderBuilder()
        .withPhone(new PhoneBuilder().withNumber("999999999").build())
        .withBillingAddress(address().build())
        .build();

    assertEquals("999999999", built.getPhone().getNumber());
    assertEquals("street", built.getBillingAddress().getStreet());
  }

  @Test
  public void preApprovalPaymentMethodBuildersShouldBuildAllFields() {
    PreApprovalCreditCard creditCard = new PreApprovalCreditCardBuilder()
        .withToken("token")
        .withHolder(new PreApprovalHolderBuilder().withName("holder"))
        .build();

    PreApprovalPaymentMethod built = new PreApprovalPaymentMethodBuilder()
        .withType(PreApprovalPaymentMethodType.CREDITCARD)
        .withCreditCard(creditCard)
        .build();

    assertEquals("token", creditCard.getToken());
    assertEquals("holder", creditCard.getHolder().getName());
    assertEquals("CREDITCARD", built.getType());
    assertEquals("token", built.getPreApprovalCreditCard().getToken());
  }

  @Test
  public void preApprovalPaymentMethodBuilderShouldAcceptCreditCardBuilder() {
    PreApprovalPaymentMethod built = new PreApprovalPaymentMethodBuilder()
        .withCreditCard(new PreApprovalCreditCardBuilder()
            .withToken("token")
            .withHolder(new PreApprovalHolderBuilder().withName("holder").build()))
        .build();

    assertEquals("holder", built.getPreApprovalCreditCard().getHolder().getName());
  }

  @Test
  public void preApprovalSenderRiskDataBuilderShouldBuildHashAndIp() {
    PreApprovalSenderRiskData built = new PreApprovalSenderRiskDataBuilder()
        .withHash("hash")
        .withIp("127.0.0.1")
        .build();

    assertEquals("hash", built.getHash());
    assertEquals("127.0.0.1", built.getIp());
  }
}
