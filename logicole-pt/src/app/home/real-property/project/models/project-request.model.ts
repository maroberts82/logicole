export class ProjectRequest {
  public id: string = '';
  public requesterName: string = '';
  public requesterPhoneNumber: string = '';
  public requesterEmail: string = '';
  public requesterDesignation: string = '';
  public requestDate: Date;

  constructor(obj?: ProjectRequest) {
    this.id = obj && obj.id || '';
    this.requesterName = obj && obj.requesterName || '';
    this.requesterPhoneNumber = obj && obj.requesterPhoneNumber || '';
    this.requesterEmail = obj && obj.requesterEmail || '';
    this.requesterDesignation = obj && obj.requesterDesignation || '';
    this.requestDate = obj && obj.requestDate || null;
  }
}
