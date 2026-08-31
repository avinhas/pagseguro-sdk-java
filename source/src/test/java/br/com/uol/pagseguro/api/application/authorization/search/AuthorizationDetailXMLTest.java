package br.com.uol.pagseguro.api.application.authorization.search;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.junit.Before;
import org.junit.Test;

import br.com.uol.pagseguro.api.common.domain.xml.AccountXML;
import br.com.uol.pagseguro.api.common.domain.xml.PermissionXML;

public class AuthorizationDetailXMLTest {

  private static final Date CREATION_DATE = new Date(1478653200000L);

  private AuthorizationDetailXML detail;
  private AccountXML account;
  private List<PermissionXML> permissions;

  @Before
  public void setUp() {
    account = new AccountXML();
    account.setPublicKey("PUBLIC_KEY");

    PermissionXML permission = new PermissionXML();
    permission.setCodeId("CREATE_CHECKOUTS");
    permission.setStatus("APPROVED");
    permissions = Collections.singletonList(permission);

    detail = newDetail();
  }

  private AuthorizationDetailXML newDetail() {
    AuthorizationDetailXML created = new AuthorizationDetailXML();
    created.setCode("AUTHORIZATION_CODE");
    created.setAuthorizerEmail("seller@pagseguro.com.br");
    created.setCreationDate(CREATION_DATE);
    created.setReference("REFERENCE");
    created.setAccountXML(account);
    created.setPermissions(permissions);
    return created;
  }

  @Test
  public void shouldExposeAccessors() {
    assertEquals("AUTHORIZATION_CODE", detail.getCode());
    assertEquals("seller@pagseguro.com.br", detail.getAuthorizerEmail());
    assertEquals(CREATION_DATE, detail.getCreationDate());
    assertEquals("REFERENCE", detail.getReference());
    assertEquals("PUBLIC_KEY", detail.getAccount().getPublicKey());
    assertEquals(permissions, detail.getPermissions());
  }

  @Test
  public void shouldPrintFieldsOnToString() {
    assertTrue(detail.toString().startsWith("AuthorizationDetailXML{code='AUTHORIZATION_CODE'"));
    assertTrue(detail.toString().contains("account=Account{publicKey='PUBLIC_KEY'}"));
  }

  @Test
  public void shouldCompareByContent() {
    assertTrue(detail.equals(detail));
    assertTrue(detail.equals(newDetail()));
    assertFalse(detail.equals("other type"));

    AuthorizationDetailXML other = newDetail();
    other.setCode("OTHER_CODE");
    assertFalse(detail.equals(other));

    other = newDetail();
    other.setAuthorizerEmail("other@pagseguro.com.br");
    assertFalse(detail.equals(other));

    other = newDetail();
    other.setCreationDate(new Date(0L));
    assertFalse(detail.equals(other));

    other = newDetail();
    other.setReference("OTHER_REFERENCE");
    assertFalse(detail.equals(other));

    other = newDetail();
    other.setAccountXML(new AccountXML());
    assertFalse(detail.equals(other));

    other = newDetail();
    other.setPermissions(Collections.<PermissionXML>emptyList());
    assertFalse(detail.equals(other));
  }
}
