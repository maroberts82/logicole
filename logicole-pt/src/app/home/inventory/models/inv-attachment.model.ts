import {InvAttachedFile} from './inv-attached-file.model';

export class InvAttachment {
  public description: string;
  public attachedFile: InvAttachedFile;
  public section: string;

  constructor(obj?: InvAttachment) {
    this.description = obj && obj.description || '';
    this.attachedFile = obj && obj.attachedFile || new InvAttachedFile();
    this.section = obj && obj.section || '';
  }
}
