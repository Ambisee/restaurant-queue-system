class Logger {
  public debug(tag: string, message: string) {
    if (!import.meta.env.DEV) return;
    console.debug(`${tag} - ${message}`);
  }

  public info(tag: string, message: string) {
    console.info(`${tag} - ${message}`);
  }

  public error(tag: string, message: string) {
    console.error(`${tag} - ${message}`);
  }

  public warn(tag: string, message: string) {
    console.warn(`${tag} - ${message}`);
  }
}

const logger = new Logger();
export { logger as Logger };
