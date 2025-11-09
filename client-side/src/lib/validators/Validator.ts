type Primitive = string | number | boolean | symbol | bigint | undefined | null;
type IsPrimitive<T> = T extends Primitive ? true : false;

interface ErrorDetail<T> {
  code: string;
  message: string;
  value: T;
}

type Errors<T> = {
  [key in keyof T]?: IsPrimitive<T[key]> extends true
    ? ErrorDetail<T[key]>
    : Errors<T[key]>;
};

interface Validator<T> {
  validate: (arg0: T) => Errors<T> | null;
}

class ValidatorError<T> extends Error {
  public validatorErrors: Errors<T>;

  constructor(message: string, validatorErrors: Errors<T>) {
    super(message);
    this.validatorErrors = validatorErrors;
  }
}

export type { Validator, Errors };
export { ValidatorError };
