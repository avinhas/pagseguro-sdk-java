package br.com.uol.pagseguro.api.application.authorization;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

import br.com.uol.pagseguro.api.common.domain.PermissionCode;
import br.com.uol.pagseguro.api.common.domain.builder.AccountRegisterSuggestionBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.AddressBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.CompanyBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.DocumentBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PartnerBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PersonBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PhoneAccountBuilder;
import br.com.uol.pagseguro.api.common.domain.converterXML.AddressV2XMLConverter;
import br.com.uol.pagseguro.api.common.domain.converterXML.DocumentV2XMLConverter;
import br.com.uol.pagseguro.api.common.domain.converterXML.DocumentsV2XMLConverter;
import br.com.uol.pagseguro.api.common.domain.converterXML.PhoneV2XMLConverter;
import br.com.uol.pagseguro.api.common.domain.converterXML.PhonesV2XMLConverter;
import br.com.uol.pagseguro.api.common.domain.enums.AccountType;
import br.com.uol.pagseguro.api.common.domain.enums.DocumentType;
import br.com.uol.pagseguro.api.common.domain.enums.PhoneType;
import br.com.uol.pagseguro.api.common.domain.enums.State;
import br.com.uol.pagseguro.api.utils.RequestXML;

public class AuthorizationV2XMLConvertersTest {

  private static AddressBuilder address() {
    return new AddressBuilder()
        .withPostalCode("01000000")
        .withStreet("street")
        .withNumber("1")
        .withComplement("apt")
        .withDistrict("district")
        .withCity("city")
        .withState(State.SP)
        .withCountry("BRA");
  }

  private static DocumentBuilder document() {
    return new DocumentBuilder().withType(DocumentType.CPF).withValue("11111111111");
  }

  private static PhoneAccountBuilder phone() {
    return new PhoneAccountBuilder().withType(PhoneType.MOBILE).withAreaCode("11")
        .withNumber("999999999");
  }

  private static PersonBuilder person() {
    return new PersonBuilder()
        .withName("Person")
        .withBirthDate("1985-01-01")
        .withAddress(address())
        .addDocument(document())
        .addPhone(phone());
  }

  private static CompanyBuilder company() {
    return new CompanyBuilder()
        .withName("Company")
        .withDisplayName("Display")
        .withWebsiteUrl("http://company")
        .withAddress(address())
        .addDocument(document())
        .addPhone(phone())
        .withPartner(new PartnerBuilder().withName("Partner").withBirthDate("1970-01-01")
            .addDocument(document()));
  }

  private static AuthorizationRegistration registration() {
    return new AuthorizationRegistrationBuilder()
        .withReference("reference")
        .withNotificationUrl("http://notification")
        .withRedirectURL("http://redirect")
        .addPermission(PermissionCode.Code.CREATE_CHECKOUTS)
        .addPermissions(Arrays.asList(PermissionCode.Code.SEARCH_TRANSACTIONS))
        .withAccount(new AccountRegisterSuggestionBuilder()
            .withEmail("account@email.com")
            .withType(AccountType.SELLER)
            .withPerson(person())
            .withCompany(company()))
        .build();
  }

  @Test
  public void shouldConvertRegistrationToXml() throws Exception {
    RequestXML xml = new AuthorizationRegistrationV2XMLConverter().convert(registration());

    String body = xml.toString();
    assertTrue(body.contains("<reference>reference</reference>"));
    assertTrue(body.contains("<redirectURL>http://redirect</redirectURL>"));
    assertTrue(body.contains("<notificationURL>http://notification</notificationURL>"));
    assertTrue(body.contains("<code>CREATE_CHECKOUTS</code>"));
    assertTrue(body.contains("<code>SEARCH_TRANSACTIONS</code>"));
    assertTrue(body.contains("<email>account@email.com</email>"));
    assertTrue(body.contains("<type>SELLER</type>"));
    assertTrue(body.contains("<name>Person</name>"));
    assertTrue(body.contains("<name>Company</name>"));
    assertTrue(body.contains("<displayName>Display</displayName>"));
    assertTrue(body.contains("<websiteURL>http://company</websiteURL>"));
    assertTrue(body.contains("<name>Partner</name>"));
    assertTrue(body.contains("<postalCode>01000000</postalCode>"));
    assertTrue(body.contains("<areaCode>11</areaCode>"));
    assertTrue(body.contains("<value>11111111111</value>"));
  }

  @Test
  public void shouldConvertAccountAndKeepAccessors() {
    AccountV2XMLConverter account =
        new AccountV2XMLConverter().convert(registration().getAccount());

    assertEquals("account@email.com", account.getEmail());
    assertEquals("SELLER", account.getType());

    PersonV2XMLConverter person = account.getPerson();
    assertEquals("Person", person.getName());
    assertEquals("1985-01-01", person.getBirthDate());
    assertEquals("street", person.getAddressn().getStreet());
    assertEquals("CPF", person.getDocuments().getDocument().get(0).getType());
    assertEquals("MOBILE", person.getPhones().getPhone().get(0).getType());

    CompanyV2XMLConverter company = account.getCompany();
    assertEquals("Company", company.getName());
    assertEquals("Display", company.getDisplayName());
    assertEquals("http://company", company.getWebsiteURL());
    assertEquals("city", company.getAddressn().getCity());
    assertEquals("11111111111", company.getDocuments().getDocument().get(0).getValue());
    assertEquals("999999999", company.getPhones().getPhone().get(0).getNumber());
    assertEquals("Partner", company.getPartner().getName());
    assertEquals("1970-01-01", company.getPartner().getBirthDate());
    assertEquals("CPF", company.getPartner().getDocuments().getDocument().get(0).getType());
  }

  @Test
  public void shouldReturnNullWhenSourceIsNull() {
    assertNull(new AccountV2XMLConverter().convert(null));
    assertNull(new PersonV2XMLConverter().convert(null));
    assertNull(new CompanyV2XMLConverter().convert(null));
    assertNull(new PartnerV2XMLConverter().convert(null));
    assertNull(new AddressV2XMLConverter().convert(null));
  }

  @Test
  public void shouldExposeConverterAccessors() {
    AccountV2XMLConverter account = new AccountV2XMLConverter("email", "SELLER",
        new PersonV2XMLConverter(), new CompanyV2XMLConverter());
    account.setEmail("other@email.com");
    account.setType("BUYER");
    account.setPerson(new PersonV2XMLConverter("Person", new DocumentsV2XMLConverter(),
        "1985-01-01", new PhonesV2XMLConverter(), new AddressV2XMLConverter()));
    account.setCompany(new CompanyV2XMLConverter("Company", new DocumentsV2XMLConverter(),
        "Display", "http://company", new PhonesV2XMLConverter(), new PartnerV2XMLConverter(),
        new AddressV2XMLConverter()));

    assertEquals("other@email.com", account.getEmail());
    assertEquals("BUYER", account.getType());
    assertEquals("Person", account.getPerson().getName());
    assertEquals("Company", account.getCompany().getName());

    PersonV2XMLConverter person = account.getPerson();
    person.setName("New person");
    person.setBirthDate("1990-01-01");
    person.setDocuments(new DocumentsV2XMLConverter());
    person.setPhones(new PhonesV2XMLConverter());
    person.setAddress(new AddressV2XMLConverter("01000000", "street", "1", "apt", "district",
        "city", "SP", "BRA"));
    assertEquals("New person", person.getName());
    assertEquals("1990-01-01", person.getBirthDate());
    assertTrue(person.getDocuments().getDocument().isEmpty());
    assertTrue(person.getPhones().getPhone().isEmpty());
    assertEquals("BRA", person.getAddressn().getCountry());

    CompanyV2XMLConverter company = account.getCompany();
    company.setName("New company");
    company.setDisplayName("New display");
    company.setWebsiteURL("http://new");
    company.setDocuments(new DocumentsV2XMLConverter());
    company.setPhones(new PhonesV2XMLConverter());
    company.setPartner(new PartnerV2XMLConverter("Partner", new DocumentsV2XMLConverter(),
        "1970-01-01"));
    company.setAddress(new AddressV2XMLConverter());
    assertEquals("New company", company.getName());
    assertEquals("New display", company.getDisplayName());
    assertEquals("http://new", company.getWebsiteURL());
    assertEquals("Partner", company.getPartner().getName());
    assertNull(company.getAddressn().getStreet());
  }

  @Test
  public void shouldExposeLeafConverterAccessors() {
    AddressV2XMLConverter addressConverter = new AddressV2XMLConverter()
        .setPostalCode("01000000").setStreet("street").setNumber("1").setComplement("apt")
        .setDistrict("district").setCity("city").setState("SP").setCountry("BRA");
    assertEquals("01000000", addressConverter.getPostalCode());
    assertEquals("street", addressConverter.getStreet());
    assertEquals("1", addressConverter.getNumber());
    assertEquals("apt", addressConverter.getComplement());
    assertEquals("district", addressConverter.getDistrict());
    assertEquals("city", addressConverter.getCity());
    assertEquals("SP", addressConverter.getState());
    assertEquals("BRA", addressConverter.getCountry());

    PhoneV2XMLConverter phoneConverter =
        new PhoneV2XMLConverter().setType("MOBILE").setAreaCode("11").setNumber("999999999");
    assertEquals("MOBILE", phoneConverter.getType());
    assertEquals("11", phoneConverter.getAreaCode());
    assertEquals("999999999", phoneConverter.getNumber());

    DocumentV2XMLConverter documentConverter = new DocumentV2XMLConverter();
    documentConverter.setType("CPF");
    documentConverter.setValue("11111111111");
    assertEquals("CPF", documentConverter.getType());
    assertEquals("11111111111", documentConverter.getValue());

    DocumentsV2XMLConverter documents = new DocumentsV2XMLConverter();
    documents.setDocument(new java.util.ArrayList<DocumentV2XMLConverter>(
        Arrays.asList(documentConverter)));
    assertEquals(1, documents.getDocument().size());

    PhonesV2XMLConverter phones = new PhonesV2XMLConverter();
    phones.setPhone(new java.util.ArrayList<PhoneV2XMLConverter>(Arrays.asList(phoneConverter)));
    assertEquals(1, phones.getPhone().size());

    CodeV2XMLConverter code = new CodeV2XMLConverter();
    code.setCode("CREATE_CHECKOUTS");
    assertEquals("CREATE_CHECKOUTS", code.getCode());

    PermissionsV2XMLConverter permissions = new PermissionsV2XMLConverter();
    permissions.setCode(new java.util.ArrayList<String>(Arrays.asList("CREATE_CHECKOUTS")));
    assertEquals(1, permissions.getCode().size());

    AuthorizationRequestV2XMLConverter request = new AuthorizationRequestV2XMLConverter();
    request.setReference("reference");
    request.setRedirectURL("http://redirect");
    request.setNotificationURL("http://notification");
    request.setPermissions(permissions);
    request.setAccount(new AccountV2XMLConverter());
    assertEquals("reference", request.getReference());
    assertEquals("http://redirect", request.getRedirectURL());
    assertEquals("http://notification", request.getNotificationURL());
    assertEquals(1, request.getPermissions().getCode().size());
    assertNull(request.getAccount().getEmail());
  }
}
