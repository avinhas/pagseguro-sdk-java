package br.com.uol.pagseguro.api.direct.preapproval;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;

import br.com.uol.pagseguro.api.common.domain.TransactionStatus;

public class TransactionXMLTest {

  private TransactionXML transaction;

  @Before
  public void setUp() {
    transaction = new TransactionXML();
    transaction.setCode("TRANSACTION_CODE");
    transaction.setStatusId(3);
    transaction.setDate("2016-11-09T00:00:00.000-03:00");
  }

  @Test
  public void shouldExposeAccessors() {
    assertEquals("TRANSACTION_CODE", transaction.getCode());
    assertEquals(Integer.valueOf(3), transaction.getStatusId());
    assertEquals("2016-11-09T00:00:00.000-03:00", transaction.getDate());
  }

  @Test
  public void shouldBuildStatusFromStatusId() {
    TransactionStatus status = transaction.getStatus();

    assertEquals(3, status.getStatusId());
    assertEquals(TransactionStatus.Status.APPROVED, status.getStatus());
  }

  @Test
  public void shouldPrintFieldsOnToString() {
    assertEquals("TransactionXML{code=TRANSACTION_CODE, statusId=3, "
        + "date=2016-11-09T00:00:00.000-03:00}", transaction.toString());
  }

  @Test
  public void shouldAcceptEmptyState() {
    TransactionXML empty = new TransactionXML();

    assertNull(empty.getCode());
    assertNull(empty.getStatusId());
    assertNull(empty.getDate());
  }
}
