import {Component, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAudit} from '../models/inv-audit.model';
import {RouteConstants} from '@lc-constants/*';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {LocationService} from '../../services/location.service';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';
import {InventorySystem} from '../../models/inv-system.model';

@Component({
  selector: 'lc-inv-audit-scheduled-create',
  templateUrl: './inv-audit-scheduled-create.component.html'
})
export class InvAuditScheduledCreateComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public selectedScheduledAudit: InvAudit;
  public collapseScopeSection: boolean = false;

  constructor(private invAuditsService: InvAuditsService,
              private locationService: LocationService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.selectedScheduledAudit = new InvAudit();
    this.locationService.getCurrentUserInventorySystem()
      .pipe(takeUntil(this.destroy$))
      .subscribe(system => {
      this.selectedScheduledAudit.inventoryOwnerRef = InventorySystem.getRef(system.id, system.name, system.organizationIdentifier);
    });
    this.invAuditsService.setSelectedAudit(this.selectedScheduledAudit);
    // this.logger.debug(`InvScheduledAuditInfoComponent ngOnInit() - this.scheduledAuditCopy = ${JSON.stringify(this.scheduledAuditCopy)}`);
  }

  public create() {
    this.invAuditsService.createSchedule().then((result) => {
      this.notificationService.successMsg('Physical Inventory Schedule successfully created.');
      this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_SCHEDULED_DETAILS);
    }, (error) => {});
  }

  public goBack() {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT);
  }
}

