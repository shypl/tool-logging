package org.shypl.tool.logging

import org.slf4j.Logger
import org.slf4j.helpers.SubstituteLogger
import org.slf4j.spi.LocationAwareLogger

internal class DefaultLoggerWrapper(logger: Logger) : AbstractLoggerWrapper<Logger>(logger) {
	override fun log(fqcn: String, level: Level, message: String, error: Throwable?) {
		// A logger obtained during SLF4J initialization is a SubstituteLogger that gets its real delegate later
		val target = (logger as? SubstituteLogger)?.delegate()
		if (target is LocationAwareLogger) {
			target.log(null, fqcn, level.locationAwareInt, message, null, error)
			return
		}
		when (level) {
			Level.ERROR -> logger.error(message, error)
			Level.WARN  -> logger.warn(message, error)
			Level.INFO  -> logger.info(message, error)
			Level.DEBUG -> logger.debug(message, error)
			Level.TRACE -> logger.trace(message, error)
		}
	}
}
