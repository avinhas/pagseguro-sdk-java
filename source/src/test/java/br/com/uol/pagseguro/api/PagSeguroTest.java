package br.com.uol.pagseguro.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import br.com.uol.pagseguro.api.credential.Credential;

@RunWith(PowerMockRunner.class)
public class PagSeguroTest extends Resource4Test {

  @Test
  public void shouldExposeResourceFactories() {
    assertNotNull(pagSeguro.checkouts());
    assertNotNull(pagSeguro.transactions());
    assertNotNull(pagSeguro.authorizations());
    assertNotNull(pagSeguro.preApprovals());
    assertNotNull(pagSeguro.directPreApprovals());
    assertNotNull(pagSeguro.sessions());
    assertNotNull(pagSeguro.installments());
    assertNotNull(pagSeguro.notifications());
  }

  @Test
  public void shouldBuildSandboxInstance() {
    PagSeguro sandbox = PagSeguro.instance(loggerFactory, httpClient,
        Credential.sellerCredential("email", "token"), PagSeguroEnv.SANDBOX);

    assertTrue(sandbox instanceof PagSeguroSandboxEnv);
    assertTrue(sandbox.getHost().contains("sandbox"));
    assertTrue(sandbox.getHostRedirect().contains("sandbox"));
    assertEquals("pagseguro-sandbox-env", sandbox.toString());
  }

  @Test
  public void shouldBuildProductionInstance() {
    PagSeguro production = PagSeguro.instance(loggerFactory, httpClient,
        Credential.sellerCredential("email", "token"), PagSeguroEnv.PRODUCTION);

    assertTrue(production instanceof PagSeguroProdEnv);
    assertNotEquals(production.getHost(), production.getHostRedirect());
    assertEquals("pagseguro-production-env", production.toString());
  }

  @Test
  public void shouldExposeSellerCredential() throws Exception {
    Credential credential = Credential.sellerCredential("email", "token");

    assertEquals("email=email&token=token", credential.asMap().toUrlEncode("UTF-8"));
    assertEquals(Credential.sellerCredential("email", "token"), credential);
    assertTrue(credential.toString().contains("email"));
  }

  @Test
  public void shouldExposeApplicationCredential() throws Exception {
    Credential credential = Credential.applicationCredential("appId", "appKey");
    Credential withAuthorization =
        Credential.applicationCredential("appId", "appKey", "authorizationCode");

    assertEquals("appId=appId&appKey=appKey", credential.asMap().toUrlEncode("UTF-8"));
    assertTrue(withAuthorization.asMap().toUrlEncode("UTF-8")
        .contains("authorizationCode=authorizationCode"));
    assertNotEquals(credential, withAuthorization);
    assertEquals(Credential.applicationCredential("appId", "appKey"), credential);
    assertEquals(Credential.applicationCredential("appId", "appKey").hashCode(),
        credential.hashCode());
    assertTrue(credential.toString().contains("appId"));
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectApplicationCredentialWithoutAppKey() {
    Credential.applicationCredential("appId", null);
  }

  @Test(expected = NullPointerException.class)
  public void shouldRejectApplicationCredentialWithoutAuthorizationCode() {
    Credential.applicationCredential("appId", "appKey", null);
  }
}
