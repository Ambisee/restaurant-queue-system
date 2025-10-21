type Primitive = string | number | boolean | symbol | bigint | undefined | null;
type IsPrimitive<T> = T extends Primitive ? true : false;

interface ErrorDetail<T> {
    code: string;
    message: string;
    value: T;
}

type Errors<T> = {
    [key in keyof T]?: IsPrimitive<key> extends true
        ? ErrorDetail<T[key]>
        : Errors<key>;
};

interface Validator<T> {
    validate: (arg0: T) => Errors<T> | null;
}

export type { Validator, Errors };
