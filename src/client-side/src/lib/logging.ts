class Logger {
    public debug(...data: unknown[]) {
        if (!import.meta.env.DEV) return;
        console.debug(data);
    }

    public info(...data: unknown[]) {
        console.info(data);
    }

    public error(...data: unknown[]) {
        console.error(data);
    }

    public warn(...data: unknown[]) {
        console.warn(data);
    }
}

const logger = new Logger();
export { logger as Logger };
