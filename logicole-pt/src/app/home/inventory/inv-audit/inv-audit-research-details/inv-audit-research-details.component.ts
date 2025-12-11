import {Component, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {InvAudit} from '../models/inv-audit.model';
import {InvAuditCount} from '../models/inv-audit-count.model';

@Component({
  selector: 'inv-audit-research-details',
  templateUrl: './inv-audit-research-details.component.html',
  styles: []
})
export class InvAuditResearchDetailsComponent implements OnInit {

  private componentName: string = 'Inventory Audit Research Component';

  public isICNReadyToFinalize: boolean = false;
  public invAudit: InvAudit;

  public message: string = '';

  constructor(private logger: LoggerService,
              public invAuditsService: InvAuditsService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public sidePanelService: SidePanelService) {
    this.logger.info('%s - Start', this.componentName);
  }

  public ngOnInit() {
    this.invAuditsService.refreshResearchList();
  }

  public readyToSubmit() {
    this.isICNReadyToFinalize = true;

    for (const count of this.invAuditsService.selectedCountList) {
      if (count.researchQuantity === null || count.researchComments === null ||
          count.researchQuantity < 0 || count.researchComments.length === 0) {
        this.isICNReadyToFinalize = false;
      }
    }
    return this.isICNReadyToFinalize;
  }

  public submit() {
    if (this.verifyInventoryResearchForm()) {
      this.invAuditsService.saveResearchListByAudit(this.invAuditsService.selectedCountList).then(result => {
        this.invAuditsService.submitResearchListByAudit(result).then(result => {
          this.notificationService.successMsg('Physical Inventory Research List has been successfully submitted');
          this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_FINALIZE_DETAILS);
        });
      });
    }
  }

  public verifyInventoryResearchForm() {
    let isValid: boolean = true;
    if (!this.inventoryResearchFormIsValid()) {
      isValid = false;
      this.notificationService.warningMsg(this.message);
    }
    return isValid;
  }

  public inventoryResearchFormIsValid() {
    let valid: boolean = true;

    this.message = 'Research quantity and text are required for each item entered';
    for (const count of this.invAuditsService.selectedCountList) {
      if (count.researchQuantity || count.researchComments) {
        if (count.researchQuantity === null || count.researchQuantity === undefined) {
          valid = false;
          break;
        } else if (!count.researchComments || count.researchComments.length === 0) {
          valid = false;
          break;
        } else if (count.researchQuantity < 0) {
          this.message = 'All research quantities must be positive';
          valid = false;
          break;
        } else if (this.requireSupervisorConcur(count) && !count.supervisorConcur) {
          this.message = 'Inventory Supervisor must concur for discrepancy values greater than $5000';
          valid = false;
          break;
        }
      }
    }

    return valid;
  }

  public requireSupervisorConcur(count: InvAuditCount) {
    return Math.abs(count.researchQuantity - count.onHandQty) * count.unitOfInventoryPrice > 5000;
  }

  public printResearchList() {
    // todo
  }

  public saveChanges() {
    if (this.verifyInventoryResearchForm()) {
      this.invAuditsService.saveResearchListByAudit(this.invAuditsService.selectedCountList).then(result => {
        this.notificationService.successMsg('Physical Inventory Research List has been saved');
        this.invAuditsService.refreshResearchList();
      });
    }
  }

  public goBack() {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT);
  }
}
