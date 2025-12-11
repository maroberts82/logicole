import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {DatePipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {SectionService} from '../../../../services/section.service';
import {SectionAudit} from '../../../models/section-audit.model';
import {Section} from '../../../models/section.model';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-section-audit',
  templateUrl: './section-audit.component.html',
  styles: []
})
export class SectionAuditComponent implements OnInit, OnDestroy {
  @ViewChild('editSectionAuditForm') public editSectionAuditForm: NgForm;
  @Input() public newSection: boolean = false;
  public collapsed: boolean = false;
  public sectionAuditEdit: SectionAudit;

  public maxDate: Date = new Date();

  public updateElement: string = ElementConstants.REAL_PROPERTY_SECTION_AUDIT_UPDATE;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private datePipe: DatePipe,
              public sectionService: SectionService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.sectionService.editingAudit = false;
    this.sectionService.editingAnyComponent = false;

    if (this.newSection) { // if this component is being displayed on the New Section view
      this.sectionAuditEdit = new SectionAudit();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getSectionAuditEdit() {
    return this.sectionAuditEdit;
  }

  public editSectionAuditInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.sectionAuditEdit = new SectionAudit(this.sectionService.selectedSection);
    // this.logger.debug(`editSectionAuditInfo() this.sectionAuditEdit: ${JSON.stringify(this.sectionAuditEdit)}`);
    this.sectionService.editingAudit = true;
    this.sectionService.editingAnyComponent = true;
  }

  public cancelEditSectionAuditInfo(): void {
    this.sectionService.editingAudit = false;
    this.sectionService.editingAnyComponent = false;
  }

  public save(): void {
    this.saveSectionAuditInfo();
  }

  public saveSectionAuditInfo(): void {
    if (this.isValid()) {
      this.sectionService.updateSectionAudit(this.sectionAuditEdit).pipe(takeUntil(this.destroy$)).subscribe(section => {
        this.setSectionAudit(section);
        this.notificationService.successMsg('Audit Information has been updated');
        this.sectionService.editingAudit = false;
        this.sectionService.editingAnyComponent = false;
      });
    }
  }

  private isDateValid(dateValue?): boolean {
    const date = dateValue;
    return date && date.toString() !== 'Invalid Date';
  }

  public setLastAuditDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.sectionAuditEdit.lastAuditDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.sectionAuditEdit.lastAuditDate = null;
    }
  }

  private setSectionAudit(section: Section) {
    this.sectionService.setSelectedSection(section);
  }

  public isValid(): boolean {
    let isValid: boolean = true;

    if (this.sectionAuditEdit.lastAuditDate === null && this.utilService.isNullOrEmpty(this.sectionAuditEdit.lastAuditBy) || !this.editSectionAuditForm.invalid) {
      // both date and by are null/empty OR form is valid
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editSectionAuditForm));
      isValid = false;
    }

    return isValid;
  }
}
