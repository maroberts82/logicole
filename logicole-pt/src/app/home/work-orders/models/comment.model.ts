export class Comment {
  public id: string;
  public text: string;
  public created: Date;
  public firstName: string;
  public lastName: string;
  public step: string;
  public action: string;
  public userId: string;
  public followUpDate: Date;

  // PT only
  public isMarkedForDelete: boolean = false;
  public isQualityComment: boolean = false;

  constructor(obj?: Comment) {
    this.id = obj && obj.id;
    this.text = obj && obj.text;
    this.followUpDate = obj && obj.followUpDate;
    this.created = obj && obj.created || null;
    this.firstName = obj && obj.firstName || '';
    this.lastName = obj && obj.lastName || '';
    this.step = obj && obj.step || '';
    this.action = obj && obj.action || '';
    this.userId = obj && obj.userId || '';
  }

}
