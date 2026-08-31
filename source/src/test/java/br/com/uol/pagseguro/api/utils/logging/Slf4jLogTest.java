package br.com.uol.pagseguro.api.utils.logging;

import org.junit.Before;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class Slf4jLogTest {

  private static final Marker FATAL = MarkerFactory.getMarker("FATAL");

  private Logger logger;

  private Slf4jLog log;

  private Throwable throwable;

  @Before
  public void setUp() {
    logger = mock(Logger.class);
    log = new Slf4jLog(logger);
    throwable = new IllegalStateException("error");
  }

  @Test
  public void shouldWriteFatalMessagesWithFatalMarker() {
    log.fatal("fatal");
    log.fatal("fatal", throwable);

    verify(logger).error(FATAL, "fatal");
    verify(logger).error(FATAL, "fatal", throwable);
  }

  @Test
  public void shouldWriteErrorMessages() {
    log.error("error");
    log.error("error", throwable);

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
    when(logger.isErrorEnabled(FATAL)).thenReturn(true);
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
