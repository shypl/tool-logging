package org.shypl.tool.logging

import org.slf4j.spi.LocationAwareLogger

internal class AwareLoggerWrapper(logger: LocationAwareLogger) : AbstractLoggerWrapper<LocationAwareLogger>(logger) {
	override fun log(fqcn: String, level: Level, message: String, error: Throwable?) {
		logger.log(null, fqcn, level.locationAwareInt, message, null, error)
	}
}

internal val Level.locationAwareInt: Int
	get() = when (this) {
		Level.ERROR -> LocationAwareLogger.ERROR_INT
		Level.WARN  -> LocationAwareLogger.WARN_INT
		Level.INFO  -> LocationAwareLogger.INFO_INT
		Level.DEBUG -> LocationAwareLogger.DEBUG_INT
		Level.TRACE -> LocationAwareLogger.TRACE_INT
	}
