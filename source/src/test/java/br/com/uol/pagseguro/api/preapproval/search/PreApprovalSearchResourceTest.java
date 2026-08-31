package br.com.uol.pagseguro.api.preapproval.search;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyMap;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Collections;
import java.util.Date;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

import br.com.uol.pagseguro.api.Resource4Test;
import br.com.uol.pagseguro.api.common.domain.DataList;
import br.com.uol.pagseguro.api.common.domain.Parameter;
import br.com.uol.pagseguro.api.common.domain.builder.DateRangeBuilder;
import br.com.uol.pagseguro.api.common.domain.PreApprovalStatus;
import br.com.uol.pagseguro.api.exception.PagSeguroLibException;
import br.com.uol.pagseguro.api.http.HttpMethod;
import br.com.uol.pagseguro.api.http.HttpRequestBody;
import br.com.uol.pagseguro.api.http.HttpResponse;

@RunWith(PowerMockRunner.class)
public class PreApprovalSearchResourceTest extends Resource4Test {

  private static final String XML_HEADER = "<?xml version=\"1.0\" encoding=\"ISO-8859-1\"?>";

  private PreApprovalSearchResource resource;

  @Before
  public void setUp() {
    resource = new PreApprovalSearchResource(pagSeguro, httpClient);
  }

  private static String preApprovalXml() {
    return XML_HEADER
        + "<preApproval>"
        + "<name>plan</name><code>PREAPPROVAL_CODE</code>"
        + "<date>2016-11-09T00:00:00.000-03:00</date>"
        + "<lastEventDate>2016-11-10T00:00:00.000-03:00</lastEventDate>"
        + "<tracker>tracker</tracker><status>ACTIVE</status>"
        + "<reference>reference</reference><charge>manual</charge>"
        + "<sender><name>Sender</name><email>sender@email.com</email></sender>"
        + "</preApproval>";
  }

  private static String searchResultXml() {
    return XML_HEADER
        + "<preApprovalSearchResult>"
        + "<date>2016-11-09T00:00:00.000-03:00</date>"
        + "<resultsInThisPage>1</resultsInThisPage><totalPages>1</totalPages>"
        + "<preApprovals><preApproval>"
        + "<name>plan</name><code>PREAPPROVAL_CODE</code>"
        + "<date>2016-11-09T00:00:00.000-03:00</date>"
        + "<lastEventDate>2016-11-10T00:00:00.000-03:00</lastEventDate>"
        + "<tracker>tracker</tracker><status>ACTIVE</status>"
        + "<reference>reference</reference><charge>manual</charge>"
        + "</preApproval></preApprovals>"
        + "</preApprovalSearchResult>";
  }

  private void respondWith(String body) throws IOException {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenReturn(new HttpResponse(200, body));
  }

  @Test
  public void shouldSearchByCode() throws Exception {
    respondWith(preApprovalXml());

    PreApprovalDetail detail = resource.byCode("PREAPPROVAL_CODE");

    assertEquals("PREAPPROVAL_CODE", detail.getCode());
    assertEquals("plan", detail.getName());
    assertEquals("tracker", detail.getTracker());
    assertEquals("reference", detail.getReference());
    assertEquals("manual", detail.getCharge());
    assertEquals("ACTIVE", detail.getStatus().getStatusId());
    assertEquals(PreApprovalStatus.Status.ACTIVE, detail.getStatus().getStatus());
    assertNotNull(detail.getDate());
    assertNotNull(detail.getLastEvent());
    assertEquals("Sender", detail.getSender().getName());
  }

  @Test
  public void shouldSearchByNotificationCode() throws Exception {
    respondWith(preApprovalXml());

    assertEquals("PREAPPROVAL_CODE", resource.byNotificationCode("NOTIFICATION").getCode());
  }

  @Test
  public void shouldSearchByIntervalAndDateRange() throws Exception {
    respondWith(searchResultXml());

    Date from = new Date(1478653200000L);
    Date to = new Date(1478739600000L);

    assertEquals(Integer.valueOf(1), resource.byInterval(30).size());
    assertEquals(Integer.valueOf(1), resource.byReference("reference").size());
    assertEquals(Integer.valueOf(1),
        resource.byDateRange(new DateRangeBuilder().between(from, to), 1, 10).size());
    assertEquals(Integer.valueOf(1), resource.byDateRange(new DateRangeBuilder().between(from, to),
        1, 10, Collections.<Parameter>emptyList()).size());
    assertEquals(Integer.valueOf(1), resource.byDateRange(new PreApprovalSearchBuilder()
        .withDateRange(new DateRangeBuilder().between(from, to))
        .withReference("reference").withPage(1).withMaxResults(10)).size());
  }

  @Test
  public void shouldExposeSummaryData() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class)))
        .thenReturn(new HttpResponse(200, searchResultXml()))
        .thenReturn(new HttpResponse(200, preApprovalXml()));

    DataList<? extends PreApprovalSummary> preApprovals = resource.byInterval(30);

    assertFalse(preApprovals.isEmpty());
    assertEquals(Integer.valueOf(1), preApprovals.getTotalPages());
    assertNotNull(preApprovals.getDate());

    PreApprovalSummary summary = preApprovals.iterator().next();
    assertEquals("PREAPPROVAL_CODE", summary.getCode());
    assertEquals("plan", summary.getName());
    assertEquals("tracker", summary.getTracker());
    assertEquals("reference", summary.getReference());
    assertEquals("manual", summary.getCharge());
    assertEquals(PreApprovalStatus.Status.ACTIVE, summary.getStatus().getStatus());
    assertNotNull(summary.getDate());
    assertNotNull(summary.getLastEvent());
    assertEquals("PREAPPROVAL_CODE", summary.getDetail().getCode());
  }

  @Test(expected = PagSeguroLibException.class)
  public void shouldWrapIOExceptionOnSearchByCode() throws Exception {
    when(httpClient.execute(any(HttpMethod.class), anyString(), anyMap(),
        any(HttpRequestBody.class))).thenThrow(new IOException("network down"));

    resource.byCode("PREAPPROVAL_CODE");
  }
}
