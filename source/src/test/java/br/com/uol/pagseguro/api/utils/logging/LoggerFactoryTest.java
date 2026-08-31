package br.com.uol.pagseguro.api.utils.logging;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

public class LoggerFactoryTest {

  private RecordingLoggerFactory factory;

  @Before
  public void setUp() {
    factory = new RecordingLoggerFactory();
    LoggerFactory.configureLoggerFactory(factory);
  }

  @After
  public void tearDown() {
    LoggerFactory.configureLoggerFactory(new RecordingLoggerFactory());
  }

  @Test
  public void shouldDelegateToTheConfiguredFactory() {
    Log log = LoggerFactory.getLogger("logger name");

    assertSame(factory.log, log);
    assertEquals("logger name", factory.requestedName);
  }

  @Test
  public void shouldUseTheClassNameWhenAskedForAClassLogger() {
    LoggerFactory.getLogger(LoggerFactoryTest.class);

    assertEquals(LoggerFactoryTest.class.getName(), factory.requestedName);
  }

  @Test
  public void commonsLoggerFactoryShouldCreateCommonsLogs() {
    CommonsLoggerFactory commonsLoggerFactory = new CommonsLoggerFactory();

    assertTrue(commonsLoggerFactory.doGetLog("name") instanceof CommonsLog);
    assertTrue(commonsLoggerFactory.doGetLog(LoggerFactoryTest.class) instanceof CommonsLog);
    assertNotNull(LoggerFactory.getLogger("name"));
  }

  @Test
  public void slf4jLoggerFactoryShouldCreateSlf4jLogs() {
    Slf4jLoggerFactory slf4jLoggerFactory = new Slf4jLoggerFactory();

    assertTrue(slf4jLoggerFactory.doGetLog("name") instanceof Slf4jLog);
    assertTrue(slf4jLoggerFactory.doGetLog(LoggerFactoryTest.class) instanceof Slf4jLog);
  }

  private static class RecordingLoggerFactory extends LoggerFactory {

    private final Log log = mock(Log.class);

    private String requestedName;

    @Override
    protected Log doGetLog(String name) {
      requestedName = name;
      return log;
    }

    @Override
    protected Log doGetLog(Class<?> clazz) {
      return doGetLog(clazz.getName());
    }
  }
}
