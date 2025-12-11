import {Injectable} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {Observable} from 'rxjs';
import {EmailCheckApiService} from '../services/email-check-api.service';
import {EmailResponse} from '../models/emailResponse.model';


@Injectable()
export class EmailCheckService {

  private serviceName: string = 'Email Check Service';

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private emailCheckApiService: EmailCheckApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getResponseByEmailId(emailId): Observable<EmailResponse> {
    return this.emailCheckApiService.getResponseByEmailId(emailId);
  }
}
