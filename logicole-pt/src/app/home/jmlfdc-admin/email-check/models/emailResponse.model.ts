import {EmailMessage} from './emailMessage.model';

export class EmailResponse {
  public response: string = '';
  public emailMessage: EmailMessage;

  constructor(obj?: EmailResponse) {
    this.response = obj && obj.response || '';
    this.emailMessage = obj && obj.emailMessage || new EmailMessage();
  }
}

