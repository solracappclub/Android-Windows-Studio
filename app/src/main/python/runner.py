import contextlib
import io
import traceback

MAX_OUTPUT_CHARS = 20000

class LimitedOutput(io.StringIO):
    def write(self, value):
        remaining = MAX_OUTPUT_CHARS - self.tell()
        if remaining > 0:
            super().write(value[:remaining])
        return len(value)

def run_code(source):
    """Run a user Python script and return its console output."""
    if len(source) > 100000:
        return "Error: el código supera el límite de 100 KB."

    stdout = LimitedOutput()
    stderr = LimitedOutput()
    namespace = {"__name__": "__main__"}

    try:
        with contextlib.redirect_stdout(stdout), contextlib.redirect_stderr(stderr):
            exec(compile(source, "<archivo_actual>", "exec"), namespace, namespace)
    except BaseException:
        traceback.print_exc(file=stderr)

    output = stdout.getvalue()
    errors = stderr.getvalue()
    result = output
    if errors:
        if result and not result.endswith("\n"):
            result += "\n"
        result += errors
    if not result:
        result = "Ejecución finalizada sin salida."
    if len(result) >= MAX_OUTPUT_CHARS:
        result = result[:MAX_OUTPUT_CHARS] + "\n\n[Salida recortada por superar el límite.]"
    return result
