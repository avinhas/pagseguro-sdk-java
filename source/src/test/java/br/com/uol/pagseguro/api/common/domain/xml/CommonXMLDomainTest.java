package br.com.uol.pagseguro.api.common.domain.xml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Date;

import org.junit.Test;

public class CommonXMLDomainTest {

  @Test
  public void shouldExposeApplicationData() {
    ApplicationXML application = new ApplicationXML();
    application.setId("app0001");
    application.setName("application name");
    application.setRole("SELLER");

    assertEquals("app0001", application.getId());
    assertEquals("application name", application.getName());
    assertEquals("SELLER", application.getRole());
    assertTrue(application.toString().contains("app0001"));
  }

  @Test
  public void shouldExposePermissionData() {
    Date lastUpdate = new Date(1478653200000L);
    PermissionXML permission = new PermissionXML();
    permission.setCodeId("CREATE_CHECKOUTS");
    permission.setStatus("APPROVED");
    permission.setLastUpdate(lastUpdate);

    assertEquals("CREATE_CHECKOUTS", permission.getCodeId());
    assertEquals("CREATE_CHECKOUTS", permission.getCode().getCodeId());
    assertEquals("APPROVED", permission.getStatus());
    assertEquals(lastUpdate, permission.getLastUpdate());
    assertTrue(permission.toString().contains("CREATE_CHECKOUTS"));
  }

  @Test
  public void shouldComparePermissionsByContent() {
    PermissionXML permission = new PermissionXML();
    permission.setCodeId("CREATE_CHECKOUTS");
    permission.setStatus("APPROVED");

    PermissionXML same = new PermissionXML();
    same.setCodeId("CREATE_CHECKOUTS");
    same.setStatus("APPROVED");

    PermissionXML other = new PermissionXML();
    other.setCodeId("SEARCH_TRANSACTIONS");

    assertTrue(permission.equals(permission));
    assertTrue(permission.equals(same));
    assertFalse(permission.equals(other));
    assertFalse(permission.equals("not a permission"));
  }
}
