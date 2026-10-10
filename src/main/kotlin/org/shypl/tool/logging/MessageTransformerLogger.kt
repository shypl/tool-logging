package org.shypl.tool.logging

abstract class MessageTransformerLogger(private val target: Logger) : Logger by target {
	
	// All public logging methods must be declared in this class: their frames are skipped by FQCN.
	
	override fun error(message: String) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, Level.ERROR, message, null)
	}
	
	override fun error(message: String, error: Throwable?) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, Level.ERROR, message, error)
	}
	
	override fun warn(message: String) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, Level.WARN, message, null)
	}
	
	override fun warn(message: String, error: Throwable?) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, Level.WARN, message, error)
	}
	
	override fun info(message: String) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, Level.INFO, message, null)
	}
	
	override fun info(message: String, error: Throwable?) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, Level.INFO, message, error)
	}
	
	override fun debug(message: String) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, Level.DEBUG, message, null)
	}
	
	override fun debug(message: String, error: Throwable?) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, Level.DEBUG, message, error)
	}
	
	override fun trace(message: String) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, Level.TRACE, message, null)
	}
	
	override fun trace(message: String, error: Throwable?) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, Level.TRACE, message, error)
	}
	
	override fun log(level: Level, message: String) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, level, message, null)
	}
	
	override fun log(level: Level, message: String, error: Throwable?) {
		log(MESSAGE_TRANSFORMER_LOGGER_FQCN, level, message, error)
	}
	
	// Calls the target directly, without helper functions: any frame of another class between the frames of
	// nested transformers breaks the FQCN frame sequence.
	internal fun log(fqcn: String, level: Level, message: String, error: Throwable?) {
		if (!isEnabled(level)) return
		val transformed = transform(message)
		when (target) {
			is AbstractLoggerWrapper<*> -> target.log(fqcn, level, transformed, error)
			is MessageTransformerLogger -> target.log(fqcn, level, transformed, error)
			else                        -> target.log(level, transformed, error)
		}
	}
	
	protected abstract fun transform(message: String): String
}

private val MESSAGE_TRANSFORMER_LOGGER_FQCN: String = MessageTransformerLogger::class.java.name
