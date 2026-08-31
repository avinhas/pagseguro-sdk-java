package br.com.uol.pagseguro.api.utils.logging;

import org.junit.Before;
import org.junit.Test;

import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SimpleLogTest {

  private Logger logger;

  private SimpleLog log;

  private Throwable throwable;

  @Before
  public void setUp() {
    logger = mock(Logger.class);
    log = new SimpleLog(logger);
    throwable = new IllegalStateException("error");
  }

  @Test
  public void shouldWriteFatalAndErrorMessagesAsSevere() {
    log.fatal("fatal");
    log.fatal("fatal", throwable);
    log.error("error");
    log.error("error", throwable);

    verify(logger).log(Level.SEVERE, "fatal");
    verify(logger).log(Level.SEVERE, "fatal", throwable);
    verify(logger).log(Level.SEVERE, "error");
    verify(logger).log(Level.SEVERE, "error", throwable);
  }

  @Test
  public void shouldWriteWarnAndInfoMessages() {
    log.warn("warn");
    log.warn("warn", throwable);
    log.info("info");
    log.info("info", throwable);

    verify(logger).log(Level.WARNING, "warn");
    verify(logger).log(Level.WARNING, "warn", throwable);
    verify(logger).log(Level.INFO, "info");
    verify(logger).log(Level.INFO, "info", throwable);
  }

  @Test
  public void shouldWriteDebugAndTraceMessages() {
    log.debug("debug");
    log.debug("debug", throwable);
    log.trace("trace");
    log.trace("trace", throwable);

    verify(logger).log(Level.FINE, "debug");
    verify(logger).log(Level.FINE, "debug", throwable);
    verify(logger).log(Level.FINER, "trace");
    verify(logger).log(Level.FINER, "trace", throwable);
  }

  @Test
  public void shouldWriteNullMessageAsNullLiteral() {
    log.info(null);

    verify(logger).log(Level.INFO, "null");
  }

  @Test
  public void shouldReportEnabledLevelsFromTheUnderlyingLogger() {
    when(logger.isLoggable(Level.SEVERE)).thenReturn(true);
    when(logger.isLoggable(Level.WARNING)).thenReturn(true);
    when(logger.isLoggable(Level.INFO)).thenReturn(true);
    when(logger.isLoggable(Level.FINE)).thenReturn(true);
    when(logger.isLoggable(Level.FINER)).thenReturn(true);

    assertTrue(log.isFatalEnabled());
    assertTrue(log.isErrorEnabled());
    assertTrue(log.isWarnEnabled());
    assertTrue(log.isInfoEnabled());
    assertTrue(log.isDebugEnabled());
    assertTrue(log.isTraceEnabled());
  }
}
