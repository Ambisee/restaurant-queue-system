import { clsx } from 'clsx';
import { twMerge } from 'tailwind-merge';
import type { ClassValue } from 'clsx';
import { Logger } from './logging';

export type Nullable<T> = T | null;
export type Maybe<T> = T | undefined;
export type MaybeNullable<T> = T | null | undefined;

export function cn(...inputs: Array<ClassValue>) {
  return twMerge(clsx(inputs));
}

export async function removeCookie(name: string) {
  try {
    await cookieStore.delete(name);
    Logger.info('removeCookie', `Removed cookie: ${name}`);
  } catch (e) {
    if (e instanceof TypeError) {
      Logger.debug('removeCookie', `Cookie: ${name} has already been removed`);
    } else {
      Logger.debug('removeCookie', `Unknown error occured: ${e}`);
    }
  }
}
