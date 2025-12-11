import { Pipe, PipeTransform } from '@angular/core';
import {Attachment} from '../../../models/attachment.model';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';


@Pipe({
  name: 'attachmentFilter',
  pure: false
})
export class AttachmentFilterPipe implements PipeTransform {

  constructor(private datePipe: DmlesDatePipe){}

  public transform(input: Attachment[], searchText:  string): Attachment[] {
    if (!input || input.length === 0) {
      return [];
    }
    if (searchText == null  || searchText === '') {
      return input;
    }
    searchText = searchText.toLowerCase();
    return input.filter(attachment => {
      let found = false;
      if (attachment.description && attachment.description.toLowerCase().includes(searchText)) {
        found = true;
      }
      if (attachment.section && attachment.section.toLowerCase().includes(searchText)) {
        found = true;
      }
      if (attachment.fileRef.uploadedFileName && attachment.fileRef.uploadedFileName.toLowerCase().includes(searchText)) {
        found = true;
      }
      if (attachment.fileRef.uploadedByName && attachment.fileRef.uploadedByName.toLowerCase().includes(searchText)) {
        found = true;
      }
      if (attachment.category && attachment.category.toLowerCase().includes(searchText)) {
        found = true;
      }
      const attachmentDate = this.datePipe.transform(attachment.fileRef.uploadDateTime.toString());
      if (attachmentDate.includes(searchText) ) {
        found = true;
      }
      return found;
    });
  }

}
