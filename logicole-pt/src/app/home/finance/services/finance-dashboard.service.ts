import {Injectable, OnInit} from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';

@Injectable({
  providedIn: 'root'
})
export class FinanceDashboardService extends ApiService implements OnInit{
  private serviceName: string = 'Dashboard Service';
  public activeFundingSource: number = 0;
  public inactiveFundingSource: number = 0;
  public expiredFundingSource: number = 0;
  public expiringFunds: number = 0;
  public negativeTargets: number = 0;

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.USER_API, logger, http, authenticationService, loaderService);

    this.logger.debug('%s - Start', this.serviceName);
  }

  public ngOnInit() {
    this.getFinanceDashboardStats();
  }

  public getFinanceDashboardStats() {
    this.activeFundingSource = 0;
    this.inactiveFundingSource = 0;
    this.expiredFundingSource = 0;
    this.expiringFunds = 0;
    this.negativeTargets = 0;

    /*return this.get('getFinanceDashboardStats').map((response: any) => {
      this.activeFundingSource = response.data.activeFundingSource;
      this.inactiveFundingSource = response.data.inactiveFundingSource;
      this.expiredFundingSource = response.data.expiredFundingSource;
      this.expiringFunds = response.data.expiringFunds;
      this.negativeTargets = response.data.negativeTargets;
    });*/
    this.getExpiringFundCount();
    this.getNegativeTargetsCount();
  }

  public getExpiringFundCount() {
    // return this.get("getEquipmentRequestDashboard",  ApiConstants.EQUIPMENT_API).then((response: any) => {
    //   this.myRequests = response.data.myRequests;
    //   this.myOrgsRequests = response.data.myOrgsRequests;
    //   this.actionRequired = response.data.actionRequired;
    //   this.reviewMyOrg = response.data.reviewMyOrg;
    // }, (errResponse: any) => {
    //   this.$log.error("Error retrieving number of active, new, pending equipment requests");
    //   this.NotificationService.errorMsg("Unable to retrieve equipment request statistics");
    // });
    this.expiringFunds = 2;
  }

  public getNegativeTargetsCount() {
    // return this.get("getEquipmentRequestDashboard",  ApiConstants.EQUIPMENT_API).then((response: any) => {
    //   this.myRequests = response.data.myRequests;
    //   this.myOrgsRequests = response.data.myOrgsRequests;
    //   this.actionRequired = response.data.actionRequired;
    //   this.reviewMyOrg = response.data.reviewMyOrg;
    // }, (errResponse: any) => {
    //   this.$log.error("Error retrieving number of active, new, pending equipment requests");
    //   this.NotificationService.errorMsg("Unable to retrieve equipment request statistics");
    // });
    this.negativeTargets = 10;
  }
}
