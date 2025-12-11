export class EmailMessage {
  public to: string[] = [];
  public from: string;
  public cc: string[] = [];
  public bcc: string[] = [];
  public subject: string = '';
  public attachments: any[] = [];
  public body: string = '';

  constructor(obj?: EmailMessage) {
    this.to = obj && obj.to || null;
    this.from = obj && obj.from || '';
    this.cc = obj && obj.cc || null;
    this.bcc = obj && obj.bcc || null;
    this.subject = obj && obj.subject || '';
    this.attachments = obj && obj.attachments || null;
    this.body = obj && obj.body || '';
  }
}

