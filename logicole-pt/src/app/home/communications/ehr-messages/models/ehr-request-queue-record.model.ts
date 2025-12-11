export class EhrRequestQueueRecord {
  public id: string = '';
  public requestId: string = '';
  public requestType: string = '';
  public requestDate: Date;
  public status: string = '';
  public notes: string = '';
  public argumentList: Array<string>;

  // PT Display fields
  public requestDateFormatted: string = '';
}
