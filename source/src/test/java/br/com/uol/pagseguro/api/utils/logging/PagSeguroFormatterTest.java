package br.com.uol.pagseguro.api.utils.logging;

import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.logging.Level;
import java.util.logging.LogRecord;

import static org.junit.Assert.assertEquals;

public class PagSeguroFormatterTest {

  @Test
  public void shouldFormatRecordWithDateLoggerNameAndLevel() throws Exception {
    long millis = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("2016-11-09 10:20:30").getTime();
    LogRecord record = new LogRecord(Level.INFO, "message");
    record.setLoggerName("logger name");
    record.setMillis(millis);

    String formatted = new PagSeguroFormatter().format(record);

    assertEquals("09/11/2016 10:20:30 PagSeguro.logger name[INFO]: message\n", formatted);
  }
}
