import {Component, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvAuditsService} from '../services/inv-audits.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-audit-scheduled-details',
  templateUrl: './inv-audit-scheduled-details.component.html',
  styles: []
})
export class InvAuditScheduledDetailsComponent implements OnInit {

  public cancelReason: string = '';
  public collapseScopeSection: boolean = false;

  constructor(private navigationService: StateNavigationService,
              public invAuditsService: InvAuditsService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
  }

  public beginInventory(): void {
    this.invAuditsService.beginInventory().then(result => {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_INPROGRESS_DETAILS);
      this.notificationService.successMsg('Physical Inventory successfully started');
    }, (error) => {});
  }

  public goToInventoryAudit(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT);
  }

  public cancel(): void {
    if (this.cancelReason.length > 0) {
      this.invAuditsService.selectedAudit.cancelledReason = this.cancelReason;
      this.invAuditsService.cancelSchedule().then((result) => {
        this.notificationService.successMsg('Physical Inventory successfully canceled');
        this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_CANCELLED_DETAILS);
      }, (error) => {});
    } else {
      this.notificationService.warningMsg('Please enter the reason for cancelling');
    }
  }
}
