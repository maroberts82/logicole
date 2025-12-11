export class InvNote {
  public noteText: string;
  public section: string;
  public firstName: string;
  public lastName: string;
  public userId: string;
  public dateCreated: Date;

  constructor(obj?: InvNote) {
    this.noteText = obj && obj.noteText || '';
    this.section = obj && obj.section || '';
    this.firstName = obj && obj.firstName || '';
    this.lastName = obj && obj.lastName || '';
    this.userId = obj && obj.userId || '';
    this.dateCreated = obj && obj.dateCreated || new Date();
  }
}
