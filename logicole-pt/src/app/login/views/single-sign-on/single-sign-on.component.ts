import {Component, OnInit} from '@angular/core';
import {BusinessIntelligenceService} from '../../../services/business-intelligence.service';
import {SsoJmarApiService} from '../../../services/sso-jmar-api.service';
import {SsoSapTewlsApiService} from '../../../services/sso-sap-tewls-api.service';

@Component({
  selector: 'lc-single-sign-on',
  templateUrl: './single-sign-on.component.html'
})
export class SingleSignOnComponent implements OnInit {

  public loginMessage: string;

  constructor(private businessIntelligenceService: BusinessIntelligenceService,
              public ssoSapTewlsApiService: SsoSapTewlsApiService,
              public ssoJmarApiService: SsoJmarApiService) {
  }

  public ngOnInit(): void {
    this.setLoginMessage();
  }

  public loginToJmar(): void {
    window.document.location.href = this.businessIntelligenceService.jmarHomePageURL;
  }

  public loginToTewls(): void {
    window.document.location.href = this.ssoSapTewlsApiService.tewlsUrl;
  }

  private setLoginMessage() {
    if (this.ssoSapTewlsApiService.hasTewlsUrl() && this.ssoJmarApiService.jmarUser){
      this.loginMessage = 'Select an option below to access Reporting & Analytics or DML-ES - SAP (TEWLS LEGACY).';
    } else if (this.ssoJmarApiService.jmarUser) {
      this.loginMessage = 'Click the icon below to access Reporting & Analytics.';
    } else if (this.ssoSapTewlsApiService.hasTewlsUrl()) {
      this.loginMessage = 'Click the icon below to access DML-ES - SAP (TEWLS LEGACY).';
    }
  }
}
