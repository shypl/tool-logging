package org.shypl.tool.logging

class StubClass {
	val logger = Logging.getLogger(this::class)
	
	object Nested
	
	companion object {
		val companionLogger = ownLogger()
	}
}
