import {SpaceCode} from './space-code.model';

export class SpaceType {
  public id: string;
  public name: string;
  public subtypes: SpaceCode[] = [];

  constructor(obj?: SpaceType) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;

    if (obj && obj.subtypes) {
      this.subtypes = [];
      for (let i = 0; i < obj.subtypes.length; i++) {
        this.subtypes.push(obj.subtypes[i]);
      }
    } else {
      this.subtypes = [];
    }
  }
}
