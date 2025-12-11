import {v4 as uuid} from 'uuid';

export class Tasks {
  public id: string;
  public description: string;
  public isMarkedForDelete: boolean = false;
  public isMarkedForEdit: boolean = false;

  constructor(obj?: any) {
    this.id = obj?.id || uuid();
    this.description = obj?.description || '';
    this.isMarkedForDelete = obj?.isMarkedForDelete || false;
    this.isMarkedForEdit = obj?.isMarkedForEdit || false;
  }
}
