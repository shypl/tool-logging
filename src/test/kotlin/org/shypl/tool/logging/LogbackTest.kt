package org.shypl.tool.logging

import ch.qos.logback.classic.Level
import ch.qos.logback.classic.LoggerContext
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import org.slf4j.LoggerFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

abstract class LogbackTest {
	protected val loggerContext = LoggerFactory.getILoggerFactory() as LoggerContext
	protected val rootLogger = loggerContext.getLogger(org.slf4j.Logger.ROOT_LOGGER_NAME)
	protected val listAppender = object : ListAppender<ILoggingEvent>() {
		override fun append(event: ILoggingEvent) {
			// Logback computes caller data lazily from the current stack, so it must be captured during the call
			event.callerData
			super.append(event)
		}
	}
	private var rootLevel: Level? = null
	
	@BeforeTest
	fun setupLogback() {
		rootLevel = rootLogger.level
		rootLogger.level = Level.TRACE
		listAppender.start()
		rootLogger.addAppender(listAppender)
	}
	
	@AfterTest
	fun tearDownLogback() {
		rootLogger.detachAppender(listAppender)
		listAppender.list.clear()
		loggerContext.loggerList.forEach { if (it !== rootLogger) it.level = null }
		rootLogger.level = rootLevel
	}
}
