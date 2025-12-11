import {Component, Input, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAudit} from '../models/inv-audit.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-inv-audit-poc-info',
  templateUrl: './inv-audit-poc-info.component.html',
  styles: []
})
export class InvAuditPocInfoComponent implements OnInit {

  @Input() public auditType: string = 'DEFAULT';

  public auditCopy: InvAudit;

  public collapseAuditPocIsOpen: boolean = false;
  public confirmingDelete: boolean = false;
  public isAuditPocFormEnabled: boolean = true;
  public pocSectionEditable: boolean = false;

  constructor(public invAuditsService: InvAuditsService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.auditCopy = this.utilService.deepCopy(this.invAuditsService.selectedAudit);
    if (this.auditType === 'COMPLETED' || this.auditType === 'CANCELLED') {
      this.isAuditPocFormEnabled = false;
    } else if (this.auditType === 'CREATE') {
      this.pocSectionEditable = true;
    }
    // this.logger.debug(`InvAuditPocInfoComponent ngOnInit() - this.auditCopy = ${JSON.stringify(this.auditCopy)}`);
  }

  public goToAuditPocEditMode() {
    this.auditCopy = this.utilService.deepCopy(this.invAuditsService.selectedAudit);
    this.pocSectionEditable = true;
  }

  public saveAuditPocSection() {
    if (this.auditPocFormIsValid()) {
      this.save();
      this.pocSectionEditable = false;
    }
  }

  public cancelAuditPocEdit() {
    // restore previous values
    // this.logger.debug(`InvAuditPocInfoComponent cancelAuditPocEdit() - this.auditCopy = ${JSON.stringify(this.auditCopy)}`);
    this.invAuditsService.selectedAudit.researchSupervisorPoc = this.auditCopy.researchSupervisorPoc;
    this.invAuditsService.selectedAudit.supervisorPoc = this.auditCopy.supervisorPoc;
    this.pocSectionEditable = false;
  }

  public auditPocFormIsValid() {
    return true;
  }

  public verifyAuditPocForm() {
    return true;
  }

  public save() {
    if (this.auditPocFormIsValid()) {
      this.invAuditsService.saveAuditPOCInfo().then(result => {
        this.pocSectionEditable = false;
        this.notificationService.successMsg('The Physical Inventory POC information has been saved');
      });
    } else {
      this.notificationService.warningMsg('There was an issue saving the Physical Inventory POC information');
    }
  }
}
