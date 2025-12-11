export class EhrTaskHistoryRecord {
  public id: string = '';
  public category: string = '';
  public logLevel: string = '';
  public entryDate: Date;
  public message: string = '';
  public userPkiDn: string = '';
  public exceptionText: string = '';

  // PT Display fields
  public entryDateFormatted: string = '';
}
