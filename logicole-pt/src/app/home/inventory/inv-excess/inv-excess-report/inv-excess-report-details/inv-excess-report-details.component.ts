import {Component, OnInit} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvExcessService} from '../../../services/inv-excess.service';
import {RouteConstants} from '@lc-constants/*';
import {LoginService, NotificationService} from '@lc-services/*';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';

@Component({
  selector: 'lc-inv-excess-report-details',
  templateUrl: './inv-excess-report-details.component.html',
  styles: []
})
export class InvExcessReportDetailsComponent implements OnInit {


  private componentName: string = 'Report Excess Details Component';

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              public invExcessService: InvExcessService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
    this.logger.info(`${this.componentName} - Start`);
  }

  public ngOnInit() {
  }

  // TODO method not used, if needed reduce complexity
  // public reportExcess(): void {
  //   this.logger.debug(`reportExcess() - this.invExcessService.getSelectedPotentialExcessItem() = ${JSON.stringify(this.invExcessService.getSelectedPotentialExcessItem())}`);
  //   this.logger.debug(
  //     `reportExcess() - this.invExcessService.getInventoryRecordOfSelectedPotentialExcessItem() = ${JSON.stringify(this.invExcessService.getInventoryRecordOfSelectedPotentialExcessItem())}`);
  //
  //   this.invExcessService.reportExcess(this.invExcessService.getSelectedPotentialExcessItem()).then(result => {
  //
  //     this.logger.debug(`reportExcess() - result = ${JSON.stringify(result)}`);
  //     if (result) {
  //       this.notificationService.successMsg('Excess item reported successfully');
  //     }
  //
  //     // refresh Potential Excess Items and navigate back to the Potential Excess Items view
  //     this.invExcessService.getPotentialExcessByOrgId(this.invExcessService.getSelectedPotentialExcessItem().inventoryOwnerRef.id).then(result => {
  //
  //       // also refresh My Organization's Reported Excess and navigate back to the Excess view
  //       this.invExcessService.getExcessReportsByOrgId(this.loginService.getCurrentUserProfileNodeRefId()).then(result => {
  //       }, error => {
  //         this.logger.error(`getExcessReportsByOrgId() - error = ${error}`);
  //         this.notificationService.errorMsg('Error fetching My Organization\'s Reported Excess');
  //       });
  //
  //       this.goToExcessReport();
  //
  //     }, error => {
  //       this.logger.error(`getPotentialExcess() - error = ${error}`);
  //       this.notificationService.errorMsg('Error fetching the Potential Excess');
  //     });
  //   }, error => {
  //     this.logger.error(`reportExcess() - error = ${error}`);
  //     this.notificationService.errorMsg('Error reporting Potential Excess');
  //   });
  // }

  public goToExcessReport(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_POTENTIAL_EXCESS);
  }
}
