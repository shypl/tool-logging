package org.shypl.tool.logging

import ch.qos.logback.classic.Level
import org.slf4j.helpers.SubstituteLogger
import kotlin.test.Test
import kotlin.test.assertEquals

class LoggerExecutionTest : LogbackTest() {
	
	@Test
	fun testLevels() {
		val logger = Logging.getLogger("test.levels")
		
		logger.error("error message")
		logger.warn("warn message")
		logger.info("info message")
		logger.debug("debug message")
		logger.trace("trace message")
		
		assertEquals(5, listAppender.list.size)
		assertEquals(Level.ERROR, listAppender.list[0].level)
		assertEquals("error message", listAppender.list[0].message)
		assertEquals(Level.WARN, listAppender.list[1].level)
		assertEquals("warn message", listAppender.list[1].message)
		assertEquals(Level.INFO, listAppender.list[2].level)
		assertEquals("info message", listAppender.list[2].message)
		assertEquals(Level.DEBUG, listAppender.list[3].level)
		assertEquals("debug message", listAppender.list[3].message)
		assertEquals(Level.TRACE, listAppender.list[4].level)
		assertEquals("trace message", listAppender.list[4].message)
	}
	
	@Test
	fun testLazyMessages() {
		val logger = Logging.getLogger("test.lazy")
		var counter = 0
		
		logger.debug {
			counter++
			"lazy message"
		}
		
		assertEquals(1, listAppender.list.size)
		assertEquals(1, counter)
		assertEquals("lazy message", listAppender.list[0].message)
	}
	
	@Test
	fun testWrappers() {
		val baseLogger = Logging.getLogger("test.wrapper")
		val prefixedLogger = baseLogger.wrap("[PREFIX] ")
		
		prefixedLogger.info("message")
		
		assertEquals(1, listAppender.list.size)
		assertEquals("[PREFIX] message", listAppender.list[0].message)
		
		val customLogger = baseLogger.wrap { "transformed: $it" }
		customLogger.info("msg")
		assertEquals(2, listAppender.list.size)
		assertEquals("transformed: msg", listAppender.list[1].message)
	}
	
	@Test
	fun testLocationAwareness() {
		val logger = Logging.getLogger(LoggerExecutionTest::class)
		val wrapped = logger.wrap("[P] ")
		val doubleWrapped = wrapped.wrap { "<$it>" }
		val error = RuntimeException()
		
		logger.error("direct")
		logger.error("direct with throwable", error)
		logger.log(org.shypl.tool.logging.Level.INFO, "log")
		logger.info { "lazy" }
		logger.info(error) { "lazy with throwable" }
		wrapped.info("wrapped")
		wrapped.log(org.shypl.tool.logging.Level.INFO, "wrapped log", error)
		wrapped.debug { "wrapped lazy" }
		doubleWrapped.warn("double wrapped")
		
		assertEquals(9, listAppender.list.size)
		listAppender.list.forEach {
			val caller = it.callerData.first()
			assertEquals(LoggerExecutionTest::class.java.name, caller.className, it.message)
			assertEquals("testLocationAwareness", caller.methodName, it.message)
		}
	}
	
	@Test
	fun testLocationAwarenessOfSubstituteLogger() {
		val substitute = SubstituteLogger("test.substitute", null, false)
		substitute.setDelegate(loggerContext.getLogger("test.substitute"))
		val logger = DefaultLoggerWrapper(substitute)
		
		logger.info("substitute")
		
		assertEquals(1, listAppender.list.size)
		assertEquals("substitute", listAppender.list[0].message)
		assertEquals("testLocationAwarenessOfSubstituteLogger", listAppender.list[0].callerData.first().methodName)
	}
	
	@Test
	fun testErrorWithThrowable() {
		val logger = Logging.getLogger("test.error")
		val exception = RuntimeException("test exception")
		
		logger.error("error with exception", exception)
		
		assertEquals(1, listAppender.list.size)
		assertEquals("error with exception", listAppender.list[0].message)
		assertEquals("test exception", listAppender.list[0].throwableProxy.message)
	}
	
	@Test
	fun testLazyWarnMessages() {
		val logger = Logging.getLogger("test.lazy.warn")
		var counter = 0
		
		logger.warn {
			counter++
			"lazy warn message"
		}
		
		assertEquals(1, listAppender.list.size)
		assertEquals(1, counter)
		assertEquals("lazy warn message", listAppender.list[0].message)
		assertEquals(Level.WARN, listAppender.list[0].level)
	}
	
	@Test
	fun testLazyWarnMessagesWithThrowable() {
		val logger = Logging.getLogger("test.lazy.warn.throwable")
		val exception = RuntimeException("warn exception")
		var counter = 0
		
		logger.warn(exception) {
			counter++
			"lazy warn with throwable"
		}
		
		assertEquals(1, listAppender.list.size)
		assertEquals(1, counter)
		assertEquals("lazy warn with throwable", listAppender.list[0].message)
		assertEquals(Level.WARN, listAppender.list[0].level)
		assertEquals("warn exception", listAppender.list[0].throwableProxy.message)
	}
	
	@Test
	fun testLazyErrorMessagesWithThrowable() {
		val logger = Logging.getLogger("test.lazy.error.throwable")
		val exception = RuntimeException("error exception")
		var counter = 0
		
		logger.error(exception) {
			counter++
			"lazy error with throwable"
		}
		
		assertEquals(1, listAppender.list.size)
		assertEquals(1, counter)
		assertEquals("lazy error with throwable", listAppender.list[0].message)
		assertEquals(Level.ERROR, listAppender.list[0].level)
		assertEquals("error exception", listAppender.list[0].throwableProxy.message)
	}
	
	@Test
	fun testLazyTraceMessages() {
		val logger = Logging.getLogger("test.lazy.trace")
		var counter = 0
		
		logger.trace {
			counter++
			"lazy trace message"
		}
		
		assertEquals(1, listAppender.list.size)
		assertEquals(1, counter)
		assertEquals("lazy trace message", listAppender.list[0].message)
		assertEquals(Level.TRACE, listAppender.list[0].level)
	}
	
	@Test
	fun testLazyTraceMessagesWithThrowable() {
		val logger = Logging.getLogger("test.lazy.trace.throwable")
		val exception = RuntimeException("trace exception")
		var counter = 0
		
		logger.trace(exception) {
			counter++
			"lazy trace with throwable"
		}
		
		assertEquals(1, listAppender.list.size)
		assertEquals(1, counter)
		assertEquals("lazy trace with throwable", listAppender.list[0].message)
		assertEquals(Level.TRACE, listAppender.list[0].level)
		assertEquals("trace exception", listAppender.list[0].throwableProxy.message)
	}
	
	@Test
	fun testLazyInfoMessagesWithThrowable() {
		val logger = Logging.getLogger("test.lazy.info.throwable")
		val exception = RuntimeException("info exception")
		var counter = 0
		
		logger.info(exception) {
			counter++
			"lazy info with throwable"
		}
		
		assertEquals(1, listAppender.list.size)
		assertEquals(1, counter)
		assertEquals("lazy info with throwable", listAppender.list[0].message)
		assertEquals(Level.INFO, listAppender.list[0].level)
		assertEquals("info exception", listAppender.list[0].throwableProxy.message)
	}
	
	@Test
	fun testLazyDebugMessagesWithThrowable() {
		val logger = Logging.getLogger("test.lazy.debug.throwable")
		val exception = RuntimeException("debug exception")
		var counter = 0
		
		logger.debug(exception) {
			counter++
			"lazy debug with throwable"
		}
		
		assertEquals(1, listAppender.list.size)
		assertEquals(1, counter)
		assertEquals("lazy debug with throwable", listAppender.list[0].message)
		assertEquals(Level.DEBUG, listAppender.list[0].level)
		assertEquals("debug exception", listAppender.list[0].throwableProxy.message)
	}
	
	@Test
	fun testWrapperWithPhraseTransformer() {
		val logger = Logging.getLogger("test.wrap.phrase")
		val wrappedLogger = logger.wrap("CONTEXT") { phrase, message ->
			"[$phrase] $message"
		}
		
		wrappedLogger.info("test info")
		
		assertEquals(1, listAppender.list.size)
		assertEquals("[CONTEXT] test info", listAppender.list[0].message)
	}
}
