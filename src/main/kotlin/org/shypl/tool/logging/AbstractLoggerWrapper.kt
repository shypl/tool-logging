package org.shypl.tool.logging

import org.slf4j.Logger as Slf4jLogger

internal abstract class AbstractLoggerWrapper<L : Slf4jLogger>(protected val logger: L) : Logger {
	
	override val name: String
		get() = logger.name
	
	override val errorEnabled: Boolean
		get() = logger.isErrorEnabled
	
	override val warnEnabled: Boolean
		get() = logger.isWarnEnabled
	
	override val infoEnabled: Boolean
		get() = logger.isInfoEnabled
	
	override val debugEnabled: Boolean
		get() = logger.isDebugEnabled
	
	override val traceEnabled: Boolean
		get() = logger.isTraceEnabled
	
	override fun isEnabled(level: Level): Boolean {
		return when (level) {
			Level.ERROR -> errorEnabled
			Level.WARN  -> warnEnabled
			Level.INFO  -> infoEnabled
			Level.DEBUG -> debugEnabled
			Level.TRACE -> traceEnabled
		}
	}
	
	// All public logging methods must be declared in this class: their frames are skipped by FQCN.
	
	override fun error(message: String) {
		log(LOGGER_WRAPPER_FQCN, Level.ERROR, message, null)
	}
	
	override fun error(message: String, error: Throwable?) {
		log(LOGGER_WRAPPER_FQCN, Level.ERROR, message, error)
	}
	
	override fun warn(message: String) {
		log(LOGGER_WRAPPER_FQCN, Level.WARN, message, null)
	}
	
	override fun warn(message: String, error: Throwable?) {
		log(LOGGER_WRAPPER_FQCN, Level.WARN, message, error)
	}
	
	override fun info(message: String) {
		log(LOGGER_WRAPPER_FQCN, Level.INFO, message, null)
	}
	
	override fun info(message: String, error: Throwable?) {
		log(LOGGER_WRAPPER_FQCN, Level.INFO, message, error)
	}
	
	override fun debug(message: String) {
		log(LOGGER_WRAPPER_FQCN, Level.DEBUG, message, null)
	}
	
	override fun debug(message: String, error: Throwable?) {
		log(LOGGER_WRAPPER_FQCN, Level.DEBUG, message, error)
	}
	
	override fun trace(message: String) {
		log(LOGGER_WRAPPER_FQCN, Level.TRACE, message, null)
	}
	
	override fun trace(message: String, error: Throwable?) {
		log(LOGGER_WRAPPER_FQCN, Level.TRACE, message, error)
	}
	
	override fun log(level: Level, message: String) {
		log(LOGGER_WRAPPER_FQCN, level, message, null)
	}
	
	override fun log(level: Level, message: String, error: Throwable?) {
		log(LOGGER_WRAPPER_FQCN, level, message, error)
	}
	
	abstract fun log(fqcn: String, level: Level, message: String, error: Throwable?)
	
	override fun equals(other: Any?): Boolean {
		if (this === other) return true
		if (javaClass != other?.javaClass) return false
		
		other as AbstractLoggerWrapper<*>
		
		return logger == other.logger
	}
	
	override fun hashCode(): Int {
		return logger.hashCode()
	}
}

private val LOGGER_WRAPPER_FQCN: String = AbstractLoggerWrapper::class.java.name
