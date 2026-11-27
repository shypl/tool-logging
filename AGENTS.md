# tool-logging

Kotlin wrapper over SLF4J. Tests: `./gradlew test` (Logback in test scope).

## Caller location (the main pitfall)

The wrappers pass an FQCN to `LocationAwareLogger.log`. The backend (Logback, Log4j2, JUL) takes as the caller the first stack frame after a **contiguous** run of frames of exactly that class. Any extra frame between the user code and that run breaks `%class/%method/%line`:

- No default arguments in `Logger`: the `Logger.xxx$default` bridge becomes the reported caller. Use overloads.
- All public logging methods of the wrappers must be declared in `AbstractLoggerWrapper` / `MessageTransformerLogger` themselves, not in subclasses or helper functions.
- `MessageTransformerLogger` forwards its FQCN down through `internal log(fqcn, ...)` and calls the target directly. A top-level or extension helper in between breaks nested `wrap`.
- Don't add a `companion object` to `MessageTransformerLogger`: inside `object : MessageTransformerLogger(this)` in `_ext.kt`, `this` resolves to the companion. FQCN constants are private top-level vals.
- Removing or changing public `Logger` methods breaks binary compatibility, so it needs a major release.

## Tests

- Logback computes `ILoggingEvent.callerData` lazily from the **current** stack. Read it inside `append()`, as `LogbackTest` does; after the call it is empty.
- Logback test classes extend `LogbackTest`. It restores the root level and resets the levels of all other loggers after each test.
