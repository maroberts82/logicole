import { Pipe, PipeTransform } from '@angular/core';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';
import { Attachment } from '../../../models/attachment.model';

@Pipe({
  name: 'sectionFilter',
  pure: false
})
export class SectionFilterPipe implements PipeTransform {
  constructor(private filterOn: FilterOnPipe){}

  public transform(input: Attachment[], section: string, doFilter: boolean): Attachment[] {
    if (!input || input.length === 0) {
      return [];
    }
    if (section == null  || section === '' || !doFilter) {
      return input;
    }
    return this.filterOn.transform(input, 'section', section);
  }

}
