import {Section} from './section.model';

export class SectionComments {
  public sectionId: string = '';
  public comments: string;

  constructor(obj?: Section) {
    this.sectionId = obj && obj.id || '';
    this.comments = obj && obj.comments || '';
  }
}
