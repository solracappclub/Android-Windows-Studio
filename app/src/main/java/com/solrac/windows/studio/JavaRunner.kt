package com.solrac.windows.studio

import bsh.Interpreter
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.io.PrintStream

/** BeanShell script runner. This is not javac and not a security sandbox. */
object JavaRunner {
    private const val MAX_CODE_CHARS = 100_000
    private const val MAX_OUTPUT_BYTES = 20_000
    private val outputLock = Any()

    fun run(source: String): String {
        if (source.length > MAX_CODE_CHARS) return "El archivo supera el límite de 100 KB para Java."
        return synchronized(outputLock) {
            val captured = LimitedOutputStream(MAX_OUTPUT_BYTES)
            val stream = PrintStream(captured, true, Charsets.UTF_8.name())
            val previousOut = System.out
            val previousErr = System.err
            try {
                System.setOut(stream)
                System.setErr(stream)
                val interpreter = Interpreter()
                interpreter.setOut(stream)
                interpreter.setErr(stream)
                interpreter.eval(source)
                stream.flush()
                captured.asText()
            } catch (error: Exception) {
                stream.flush()
                val details = error.message ?: error.javaClass.simpleName
                val output = captured.asText()
                if (output.isBlank()) "Error Java: $details" else "$output\nError Java: $details"
            } finally {
                System.setOut(previousOut)
                System.setErr(previousErr)
                stream.close()
            }
        }
    }

    private class LimitedOutputStream(private val limit: Int) : OutputStream() {
        private val buffer = ByteArrayOutputStream()
        private var truncated = false
        override fun write(value: Int) {
            if (buffer.size() < limit) buffer.write(value) else truncated = true
        }
        override fun write(bytes: ByteArray, offset: Int, length: Int) {
            val remaining = (limit - buffer.size()).coerceAtLeast(0)
            val accepted = length.coerceAtMost(remaining)
            if (accepted > 0) buffer.write(bytes, offset, accepted)
            if (accepted < length) truncated = true
        }
        fun asText(): String {
            val result = buffer.toString(Charsets.UTF_8.name())
            return if (truncated) "$result\n[Salida truncada: límite de 20 KB]" else result
        }
    }
}
