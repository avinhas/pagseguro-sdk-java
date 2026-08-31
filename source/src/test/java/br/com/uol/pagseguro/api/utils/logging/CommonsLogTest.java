package br.com.uol.pagseguro.api.utils.logging;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CommonsLogTest {

  private org.apache.commons.logging.Log logger;

  private CommonsLog log;

  private Throwable throwable;

  @Before
  public void setUp() {
    logger = mock(org.apache.commons.logging.Log.class);
    log = new CommonsLog(logger);
    throwable = new IllegalStateException("error");
  }

  @Test
  public void shouldWriteFatalAndErrorMessages() {
    log.fatal("fatal");
    log.fatal("fatal", throwable);
    log.error("error");
    log.error("error", throwable);

    verify(logger).fatal("fatal");
    verify(logger).fatal("fatal", throwable);
    verify(logger).error("error");
    verify(logger).error("error", throwable);
  }

  @Test
  public void shouldWriteWarnAndInfoMessagesAtWarnLevel() {
    log.warn("message");
    log.warn("message", throwable);
    log.info("message");
    log.info("message", throwable);

    verify(logger, times(2)).warn("message");
    verify(logger, times(2)).warn("message", throwable);
  }

  @Test
  public void shouldWriteDebugAndTraceMessages() {
    log.debug("debug");
    log.debug("debug", throwable);
    log.trace("trace");
    log.trace("trace", throwable);

    verify(logger).debug("debug");
    verify(logger).debug("debug", throwable);
    verify(logger).trace("trace");
    verify(logger).trace("trace", throwable);
  }

  @Test
  public void shouldReportEnabledLevelsFromTheUnderlyingLogger() {
    when(logger.isFatalEnabled()).thenReturn(true);
    when(logger.isErrorEnabled()).thenReturn(true);
    when(logger.isWarnEnabled()).thenReturn(true);
    when(logger.isInfoEnabled()).thenReturn(true);
    when(logger.isDebugEnabled()).thenReturn(true);
    when(logger.isTraceEnabled()).thenReturn(true);

    assertTrue(log.isFatalEnabled());
    assertTrue(log.isErrorEnabled());
    assertTrue(log.isWarnEnabled());
    assertTrue(log.isInfoEnabled());
    assertTrue(log.isDebugEnabled());
    assertTrue(log.isTraceEnabled());
  }
}
