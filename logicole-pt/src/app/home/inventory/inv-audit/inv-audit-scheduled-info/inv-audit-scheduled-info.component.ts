import {Component, Input, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAudit} from '../models/inv-audit.model';
import {InvAuditTypeRef} from '../models/inv-audit-type-ref.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Component({
  selector: 'lc-inv-audit-scheduled-info',
  templateUrl: './inv-audit-scheduled-info.component.html',
  styles: []
})
export class InvAuditScheduledInfoComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public auditType: string = 'DEFAULT';

  public auditCopy: InvAudit;

  public collapseScheduledAuditInfoIsOpen: boolean = false;
  public confirmingDelete: boolean = false;
  public isScheduledAuditInfoFormEnabled: boolean = true;
  public informationSectionEditable: boolean = false;

  public minDate: Date = new Date(2000, 1, 1);
  public maxDate: Date = new Date(2040, 12, 31);

  public acceptedInventoryTypes: InvAuditTypeRef[] = [];

  public countOptions: string[] = [
    'Manual',
    'Mobile',
    'Third Party'
  ];

  constructor(public invAuditsService: InvAuditsService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.auditCopy = this.utilService.deepCopy(this.invAuditsService.selectedAudit);

    if (this.auditType === 'COMPLETED' || this.auditType === 'CANCELLED') {
      this.isScheduledAuditInfoFormEnabled = false;
    } else if (this.auditType === 'CREATE') {
      this.informationSectionEditable = true;
    }

    this.invAuditsService.getInventoryAuditTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
      for (let i = 0; i < result.length; i++) {
        this.acceptedInventoryTypes.push(result[i]);
      }
    });

  }

  public goToInformationEditMode() {
    if (!this.invAuditsService.selectedAudit.scheduledStartDate) {
      this.invAuditsService.selectedAudit.scheduledStartDate = new Date();
    } else {
      this.invAuditsService.selectedAudit.scheduledStartDate = new Date(this.invAuditsService.selectedAudit.scheduledStartDate);
    }
    this.auditCopy = this.utilService.deepCopy(this.invAuditsService.selectedAudit);
    this.informationSectionEditable = true;
  }

  public cancelInformationEdit() {
    // restore previous values
    // this.logger.debug(`InvScheduledAuditInfoComponent cancelInformationEdit() - this.scheduledAuditCopy = ${JSON.stringify(this.scheduledAuditCopy)}`);
    this.invAuditsService.selectedAudit.auditTypeRef = this.auditCopy.auditTypeRef;
    this.invAuditsService.selectedAudit.scheduledStartDate = this.auditCopy.scheduledStartDate;
    this.invAuditsService.selectedAudit.countMethod = this.auditCopy.countMethod;
    this.invAuditsService.selectedAudit.isOfficial = this.auditCopy.isOfficial;
    this.informationSectionEditable = false;
  }

  public scheduledAuditInformationFormIsValid() {
    let isValid: boolean = true;
    if (!this.verifyScheduledAuditInformationForm()) {
      isValid = false;
      this.notificationService.warningMsg('Please fill out all required physical inventory information');
    }
    return isValid;
  }

  public verifyScheduledAuditInformationForm() {
    let complete: boolean = true;

    if (this.invAuditsService.selectedAudit.auditTypeRef.name &&
        this.invAuditsService.selectedAudit.auditTypeRef.name.length === 0 ||
        this.invAuditsService.selectedAudit.countMethod.length === 0) {
      complete = false;
    }

    return complete;
  }

  public compareAuditTypeById(a1: InvAuditTypeRef, a2: InvAuditTypeRef) {
    return a1 && a2 ? a1.id === a2.id : a1 === a2;
  }

  public save() {
    if (this.scheduledAuditInformationFormIsValid()) {
      this.invAuditsService.saveAuditScheduleInfo().then(result => {
        this.informationSectionEditable = false;
        this.notificationService.successMsg('The Scheduled Physical Inventory Information has been saved');
      });
    } else {
      this.notificationService.warningMsg('There was an issue saving the Scheduled Physical Inventory Information');
    }
  }
}
