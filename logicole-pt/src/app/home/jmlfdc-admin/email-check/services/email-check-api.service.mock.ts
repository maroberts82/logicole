import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {EmailResponse} from '../models/emailResponse.model';


@Injectable()
export class EmailCheckApiServiceMock {

  private serviceName: string = 'EmailCheckApiServiceMock';

  constructor() {
  }

  public getResponseByEmailId(emailId): Observable<EmailResponse> {
    return of(new EmailResponse());
  }
}
