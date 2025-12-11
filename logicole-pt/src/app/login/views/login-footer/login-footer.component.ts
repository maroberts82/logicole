import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'lc-login-footer',
  templateUrl: './login-footer.component.html',
  styleUrls: ['./login-footer.component.scss']
})
export class LoginFooterComponent implements OnInit {

  public logiColeAnimation: string = 'slideInUp';

  public disclaimerText: string  =
    'This automated information system is not designed or intended to contain Protected Health Information (PHI).\n'
    + 'PHI is health information and individually identifiable information. '
    + 'Disclosure of an individual\'s identity and health care information may result in violation of Health Insurance Portability and Accountability Act of 1996 (HIPAA). '
    + 'Use of the LogiCole application to record PHI is strictly prohibited.\n';


  constructor() { }

  public ngOnInit() {
  }

  public hidePIIDisclaimer() {
    this.logiColeAnimation = 'slideOutDown';
  }


}
