import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {EmailResponse} from '../models/emailResponse.model';

@Injectable()
export class EmailCheckServiceMock {

  private serviceName: string = 'Email Check Service Mock';

  constructor() {
  }

  public getResponseByEmailId(emailId): Observable<EmailResponse> {
    return of(new EmailResponse());
  }
}
