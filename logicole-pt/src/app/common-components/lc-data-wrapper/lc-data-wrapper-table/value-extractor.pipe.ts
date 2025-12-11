import {Pipe, PipeTransform} from '@angular/core';

@Pipe({
  name: 'lcValueExtractor'
})
export class ValueExtractorPipe implements PipeTransform {

  public transform(value: unknown, ...args: string[]): any {
    return ValueExtractorPipe.getValue(value, args[0]);
  }

  private static getValue(value: { [key: string]: any }, key: string): number | string {
    const newKey = ValueExtractorPipe.cleanQuestionMarks(key);
    if (value == null || typeof value !== 'object') {
      return undefined;
    }

    const keys: string[] = newKey.split('.');
    let result: any = value[keys.shift()];

    for (const key of keys) {
      if (result == null) { // check null or undefined
        return undefined;
      }

      result = result[key];
    }

    return result;
  }

  private static cleanQuestionMarks(key: string) {
    return key.replace('?', '');
  }
}
