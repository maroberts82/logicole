import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
    name: 'noCommas'
})
export class NoCommasPipe implements PipeTransform {

    public transform(val: number): string {
        if (val !== undefined && val !== null) {
            // here we just remove the commas from value
            return val.toString().split(',').join('');
        } else {
            return '';
        }
    }
}
