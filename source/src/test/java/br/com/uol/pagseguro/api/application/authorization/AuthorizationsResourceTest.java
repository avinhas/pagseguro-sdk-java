package br.com.uol.pagseguro.api.application.authorization;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import java.io.IOException;
import java.util.Arrays;

import br.com.uol.pagseguro.api.Resource4Test;
import br.com.uol.pagseguro.api.application.authorization.search.AuthorizationDetail;
import br.com.uol.pagseguro.api.application.authorization.search.AuthorizationSearchBuilder;
import br.com.uol.pagseguro.api.application.authorization.search.AuthorizationSummary;
import br.com.uol.pagseguro.api.common.domain.DataList;
import br.com.uol.pagseguro.api.common.domain.PermissionCode;
import br.com.uol.pagseguro.api.common.domain.builder.AccountRegisterSuggestionBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.AddressBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.CompanyBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.DateRangeBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.DocumentBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PartnerBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PersonBuilder;
import br.com.uol.pagseguro.api.common.domain.builder.PhoneAccountBuilder;
import br.com.uol.pagseguro.api.common.domain.enums.AccountType;
import br.com.uol.pagseguro.api.common.domain.enums.DocumentType;
import br.com.uol.pagseguro.api.common.domain.enums.PhoneType;
import br.com.uol.pagseguro.api.common.domain.enums.State;
import br.com.uol.pagseguro.api.exception.PagSeguroLibException;
import br.com.uol.pagseguro.api.http.HttpMethod;
import br.com.uol.pagseguro.api.http.HttpRequestBody;
import br.com.uol.pagseguro.api.http.HttpResponse;
import br.com.uol.pagseguro.api.http.HttpXMLRequestBody;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyMap;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(PowerMockRunner.class)
public class AuthorizationsResourceTest extends Resource4Test {

  private static final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>";

  private AuthorizationsResource resource;

  @Before
  public void setUp() {
    resource = new AuthorizationsResource(pagSeguro, httpClient);
  }

  private AuthorizationRegistrationBuilder registration() {
    return new AuthorizationRegistrationBuilder()
        .withReference("reference")
        .withNotificationUrl("http://notification.com")
        .withRedirectURL("http://redirect.com")
        .addPermission(PermissionCode.Code.CREATE_CHECKOUTS)
        .addPermissions(Arrays.asList(PermissionCode.Code.SEARCH_TRANSACTIONS));
  }

  private AccountRegisterSuggestionBuilder account() {
    DocumentBuilder document = new DocumentBuilder()
        .withType(DocumentType.CNPJ).withValue("00000000000191");
    AddressBuilder address = new AddressBuilder()
        .withPostalCode("01452002").withStreet("street").withNumber("100")
        .withComplement("complement").withDistrict("district").withCity("city")
        .withState(State.SP).withCountry("BRA");
    PhoneAccountBuilder phone = new PhoneAccountBuilder()
        .withType(PhoneType.MOBILE).withAreaCode("11").withNumber("999999999");

    return new AccountRegisterSuggestionBuilder()
        .withEmail("account@email.com")
        .withType(AccountType.COMPANY)
        .withPerson(new PersonBuilder()
            .withName("person")
            .withBirthDate("01/01/1990")
            .addDocument(document)
            .addPhone(phone)
            .withAddress(address))
        .withCompany(new CompanyBuilder()
            .withName("company")
            .withDisplayName("display")
            .withWebsiteUrl("http://site.com")
            .addDocument(document)
            .addPhone(phone)
            .withAddress(address)
            .withPartner(new PartnerBuilder()
                .withName("partner")
                .withBirthDate("01/01/1980")
                .addDocument(document)));
  }

  @Test
  public void shouldRegisterAuthorization() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenReturn(new HttpResponse(200, XML_HEADER +
        "<authorizationRequest><code>CODE</code>" +
        "<date>2016-11-09T00:00:00.000-03:00</date></authorizationRequest>"));

    RegisteredAuthorization registered = resource.register(registration());

    assertEquals("CODE", registered.getCode());
    assertTrue(registered.getRedirectURL().endsWith("CODE"));
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnRegister() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException());

    resource.register(registration().build());
  }

  @Test
  public void shouldRegisterAuthorizationWithAccountSuggestion() throws Exception {
    when(httpClient.executeXML(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpXMLRequestBody.class))).thenReturn(new HttpResponse(200, XML_HEADER +
        "<authorizationRequest><code>CODE</code>" +
        "<date>2016-11-09T00:00:00.000-03:00</date></authorizationRequest>"));

    RegisteredAuthorization registered =
        resource.registerWithSuggestion(registration().withAccount(account()).build());

    assertEquals("CODE", registered.getCode());
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnRegisterWithSuggestion() throws Exception {
    when(httpClient.executeXML(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpXMLRequestBody.class))).thenThrow(new IOException());

    resource.registerWithSuggestion(registration().withAccount(account().build()).build());
  }

  @Test
  public void shouldSearchAuthorizationByCode() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenReturn(new HttpResponse(200, authorizationXml()));

    AuthorizationDetail detail = resource.search().byCode("CODE");

    assertEquals("CODE", detail.getCode());
    assertEquals("reference", detail.getReference());
    assertEquals("authorizer@email.com", detail.getAuthorizerEmail());
    assertEquals("publicKey", detail.getAccount().getPublicKey());
    assertEquals(1, detail.getPermissions().size());
    assertEquals(PermissionCode.Code.CREATE_CHECKOUTS,
        detail.getPermissions().get(0).getCode().getCode());
    assertEquals("CREATE_CHECKOUTS", detail.getPermissions().get(0).getCode().getCodeId());
    assertEquals("APPROVED", detail.getPermissions().get(0).getStatus());
    assertTrue(detail.toString().contains("CODE"));
  }

  @Test
  public void shouldSearchAuthorizationByNotificationCode() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenReturn(new HttpResponse(200, authorizationXml()));

    AuthorizationDetail detail = resource.search().byNotificationCode("NOTIFICATION");

    assertEquals("CODE", detail.getCode());
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnSearchByCode() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException());

    resource.search().byCode("CODE");
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnSearchByNotificationCode() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException());

    resource.search().byNotificationCode("NOTIFICATION");
  }

  @Test
  public void shouldSearchAuthorizationsByReference() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class)))
        .thenReturn(new HttpResponse(200, searchResultXml()))
        .thenReturn(new HttpResponse(200, authorizationXml()));

    DataList<? extends AuthorizationSummary> authorizations = resource.search().byReference("reference");

    assertEquals(Integer.valueOf(1), authorizations.size());
    assertFalse(authorizations.isEmpty());
    AuthorizationSummary summary = authorizations.iterator().next();
    assertEquals("CODE", summary.getCode());
    assertEquals("reference", summary.getReference());
    assertEquals("authorizer@email.com", summary.getAuthorizerEmail());
    assertEquals("CODE", summary.getDetail().getCode());
    assertTrue(authorizations.toString().contains("CODE"));
  }

  @Test
  public void shouldSearchAuthorizationsByDateRange() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenReturn(new HttpResponse(200, searchResultXml()));

    DateRangeBuilder dateRange = new DateRangeBuilder()
        .between(new java.util.Date(0), new java.util.Date(1000));

    assertEquals(Integer.valueOf(1), resource.search().byDateRange(dateRange, 1, 10).size());
    assertEquals(Integer.valueOf(1),
        resource.search().byDateRange(dateRange, "reference", 1, 10).size());
    assertEquals(Integer.valueOf(1), resource.search().byDateRange(
        new AuthorizationSearchBuilder().withDateRange(dateRange).withPage(1).withMaxResults(10))
        .size());
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIoErrorOnSearchByDateRange() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException());

    resource.search().byReference("reference");
  }

  private String authorizationXml() {
    return XML_HEADER +
           "<authorization>" +
           "<code>CODE</code>" +
           "<creationDate>2016-11-09T00:00:00.000-03:00</creationDate>" +
           "<reference>reference</reference>" +
           "<account><publicKey>publicKey</publicKey></account>" +
           "<permissions><permission><code>CREATE_CHECKOUTS</code><status>APPROVED</status>" +
           "<lastUpdate>2016-11-09T00:00:00.000-03:00</lastUpdate></permission></permissions>" +
           "<authorizerEmail>authorizer@email.com</authorizerEmail>" +
           "</authorization>";
  }

  private String searchResultXml() {
    return XML_HEADER +
           "<authorizationSearchResult>" +
           "<date>2016-11-09T00:00:00.000-03:00</date>" +
           "<currentPage>1</currentPage>" +
           "<resultsInThisPage>1</resultsInThisPage>" +
           "<totalPages>1</totalPages>" +
           "<authorizations><authorization>" +
           "<code>CODE</code>" +
           "<creationDate>2016-11-09T00:00:00.000-03:00</creationDate>" +
           "<reference>reference</reference>" +
           "<account><publicKey>publicKey</publicKey></account>" +
           "<permissions><permission><code>CREATE_CHECKOUTS</code><status>APPROVED</status>" +
           "<lastUpdate>2016-11-09T00:00:00.000-03:00</lastUpdate></permission></permissions>" +
           "<authorizerEmail>authorizer@email.com</authorizerEmail>" +
           "</authorization></authorizations>" +
           "</authorizationSearchResult>";
  }
}
