import {Component, OnInit} from '@angular/core';
import {InvExcessService} from '../../../services/inv-excess.service';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {InvExcess} from '../../../models/inv-excess.model';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';

@Component({
  selector: 'lc-inv-my-excess-reports-details',
  templateUrl: './inv-my-excess-reports-details.component.html',
  styles: []
})
export class InvMyExcessReportsDetailsComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  private componentName: string = 'My Excess Reports Details Component';

  private selectedExcessReportItem: InvExcess;

  public collapseMyExcessReportDetailsIsOpen: boolean = true;

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              public invExcessService: InvExcessService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
    this.logger.info(`${this.componentName} - Start`);
  }

  public ngOnInit() {
  }

  public cancelExcessReport(): void {
    this.logger.debug(`cancelExcessReport() - this.invExcessService.getSelectedExcessReportItem() = ${JSON.stringify(this.invExcessService.getSelectedExcessReportItem())}`);
    this.selectedExcessReportItem = this.invExcessService.getSelectedExcessReportItem();
    this.logger.debug(`cancelExcessReport() - this.selectedExcessReportItem = ${JSON.stringify(this.selectedExcessReportItem)}`);
    this.selectedExcessReportItem.reportedQty = 0;
    this.invExcessService.setSelectedExcessReportItem(this.selectedExcessReportItem);
    this.logger.debug(`cancelExcessReport() - this.invExcessService.getSelectedExcessReportItem() = ${JSON.stringify(this.invExcessService.getSelectedExcessReportItem())}`);

    this.invExcessService.adjustExcessQty(this.invExcessService.getSelectedExcessReportItem()).then(result => {
      this.logger.debug(`adjustExcessQty() - result = ${JSON.stringify(result)}`);
      this.notificationService.successMsg('The reported excess item has been cancelled from Enterprise Excess Management successfully');

      // refresh My Organization's Reported Excess and navigate back to the Excess view
      this.invExcessService.getExcessReportsByOrgId(this.loginService.getCurrentUserProfileNodeRefId())
        .pipe(takeUntil(this.destroy$))
        .subscribe( () => {
        this.goToExcessReport();
      }, error => {
        this.logger.error(`getExcessReportsByOrgId() - error = ${error}`);
        this.notificationService.errorMsg('Error fetching My Organization\'s Reported Excess');
      });

    }, error => {
      this.logger.error(`adjustExcessQty() - error = ${error}`);
      this.notificationService.errorMsg('Error cancelling the reported excess item from Enterprise Excess Management');
    });
  }

  public goToExcessReport(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_POTENTIAL_EXCESS);
  }

  public sendToDrmo(): void {
    this.logger.debug(`sendToDrmo() - this.invExcessService.getSelectedExcessReportItem() = ${JSON.stringify(this.invExcessService.getSelectedExcessReportItem())}`);

    this.invExcessService.returnToDRMO(this.invExcessService.getSelectedExcessReportItem()).then(result => {
      this.logger.debug(`sendToDrmo() - result = ${JSON.stringify(result)}`);
      this.notificationService.successMsg('The reported excess item has been sent to DRMO successfully');

      // refresh My Organization's Reported Excess and navigate back to the Excess view
      this.invExcessService.getExcessReportsByOrgId(this.loginService.getCurrentUserProfileNodeRefId())
        .pipe(takeUntil(this.destroy$))
        .subscribe( () => {
        this.goToExcessReport();
      }, error => {
        this.logger.error(`getExcessReportsByOrgId() - error = ${error}`);
        this.notificationService.errorMsg('Error fetching My Organization\'s Reported Excess');
      });

    }, error => {
      this.logger.error(`sendToDrmo() - error = ${error}`);
      this.notificationService.errorMsg('Error sending the reported excess item to DRMO');
    });
  }
}
