import { Component, OnInit } from '@angular/core';
import {LoginService, NotificationService} from '@lc-services/*';
import {EmailCheckService} from '../../email-check/services/email-check.service';
import {EmailResponse} from '../models/emailResponse.model';

@Component({
  selector: 'email-check',
  templateUrl: './email-check.component.html',
})
export class EmailCheckComponent implements OnInit {

  public email: string;
  public defaultEmail: string;
  public emailValid: boolean;
  public showJson: boolean = false;
  public emailResponse: EmailResponse;
  public respnseJson: string = '';

  constructor(private loginService: LoginService,
              private notificationService: NotificationService,
              private emailCheckService: EmailCheckService) {
  }

  public ngOnInit() {
    this.defaultEmail = this.loginService.getCurrentUserEmail();
  }


  public sendEmailButtonClicked(): void {
    if (this.isValid()){
      this.showJson = true;
      this.emailCheckService.getResponseByEmailId(this.email).subscribe(emailResponse => {
        this.emailResponse = emailResponse;
        this.respnseJson = JSON.stringify(this.emailResponse, null, 4);
        this.notificationService.successMsg('The Email has been sent successfully');
      });
    }
  }
  private isValid(): boolean {
    let allValid: boolean = true;
    if  (this.email != null){
      if (this.emailValid === false){this.showJson = false;
        this.notificationService.errorMsg('The email format is not valid.');
        allValid = false;
      }
    } else {
      // this.email = this.loginService.getCurrentUser().profile.email;
        this.email = this.defaultEmail;
    }
    return allValid;
  }

}
