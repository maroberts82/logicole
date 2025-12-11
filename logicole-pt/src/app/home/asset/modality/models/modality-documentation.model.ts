import {v4 as uuid} from 'uuid';

export class ModalityDocumentation {
  public docId: string;
  public name: string;
  public location: string;

  constructor(obj?: Partial<ModalityDocumentation>) {
    this.docId = obj?.docId ?? uuid();
    this.name = obj?.name ?? '';
    this.location = obj?.location ?? '';
  }

}
