import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SectionService} from '../../../../services/section.service';
import {NgForm} from '@angular/forms';
import {ElementConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {Section} from '../../../models/section.model';
import {SectionPaintInformation} from '../../../models/section-paint-information.model';
import {PaintTypeRef} from '../../../../reference-data/sections-lookup/models/paint-type-ref.model';

@Component({
  selector: 'lc-section-paint-information',
  templateUrl: './section-paint-information.component.html',
  styles: []
})
export class SectionPaintInformationComponent implements OnInit, OnDestroy {
  @ViewChild('editSectionPaintInformationForm') public editSectionPaintInformationForm: NgForm;
  @Input() public newSection: boolean = false;
  public collapsed: boolean = false;
  public sectionPaintInformationEdit: SectionPaintInformation;

  public minQuantityValue: number = 0;
  public maxQuantityValue: number = 999999;

  public updateElement: string = ElementConstants.REAL_PROPERTY_SECTION_PAINT_INFORMATION_UPDATE;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public sectionService: SectionService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.sectionService.editingPaintInformation = false;
    this.sectionService.editingAnyComponent = false;

    if (this.newSection) { // if this component is being displayed on the New Section view
      this.sectionPaintInformationEdit = new SectionPaintInformation();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public editSectionPaintInformation(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.sectionPaintInformationEdit = new SectionPaintInformation(this.sectionService.selectedSection);
    // this.logger.debug(`editSectionPaintInformationInfo() this.sectionPaintInformationEdit: ${JSON.stringify(this.sectionPaintInformationEdit)}`);
    this.sectionService.editingPaintInformation = true;
    this.sectionService.editingAnyComponent = true;
  }

  public cancelEditSectionPaintInformation(): void {
    this.sectionService.editingPaintInformation = false;
    this.sectionService.editingAnyComponent = false;
  }

  public paintTypeChanged(): void {
    if (this.utilService.isNullOrEmpty(this.sectionPaintInformationEdit.paintTypeRef)) {
      this.sectionPaintInformationEdit.paintTypeRef = new PaintTypeRef();
    }
  }

  public save(): void {
    this.saveSectionPaintInformation();
  }

  public saveSectionPaintInformation(): void {
    if (this.isValid()) {

      // convert the selected paintType to a paintTypeRef - BT checks that the fields are correct per the BT model
      if (this.utilService.isNullOrEmpty(this.sectionPaintInformationEdit.paintTypeRef)) {
        this.sectionPaintInformationEdit.paintTypeRef = new PaintTypeRef();
      } else {
        this.sectionPaintInformationEdit.paintTypeRef = new PaintTypeRef(this.sectionPaintInformationEdit.paintTypeRef);
      }

      this.logger.debug(`saveSectionPaintInformationInfo() this.sectionPaintInformationEdit: ${JSON.stringify(this.sectionPaintInformationEdit)}`);
      this.sectionService.updateSectionPaintInformation(this.sectionPaintInformationEdit).pipe(takeUntil(this.destroy$)).subscribe(section => {
        this.setSectionPaintInformation(section);
        this.notificationService.successMsg('Paint Information have been updated');
        this.sectionService.editingPaintInformation = false;
        this.sectionService.editingAnyComponent = false;
      });
    }
  }

  private setSectionPaintInformation(section: Section) {
    this.sectionService.setSelectedSection(section);
  }

  public isValid(): boolean {
    let isValid: boolean = true;
    if (this.sectionPaintInformationEdit.remainingPaintLife < this.minQuantityValue || this.sectionPaintInformationEdit.remainingPaintLife > this.maxQuantityValue) {
      this.notificationService.errorMsg('Remaining Paint Life (RPL) must be between ' + this.minQuantityValue + ' and ' + this.maxQuantityValue);
      isValid = false;
    } else if ((this.sectionPaintInformationEdit.paintedInd) && (this.utilService.isNullOrEmpty(this.sectionPaintInformationEdit.paintedYear))) {
      this.notificationService.errorMsg('Paint Year required when Painted option is selected.');
      isValid = false;
    } else if (!this.utilService.isNullOrEmpty(this.sectionService.selectedSection.installYear) && (!this.utilService.isNullOrEmpty(this.sectionPaintInformationEdit.paintedYear))) {
      if (parseInt(this.sectionPaintInformationEdit.paintedYear, 10) < parseInt(this.sectionService.selectedSection.installYear, 10)) {
        this.notificationService.errorMsg('Paint year must be equal to or greater than Install year (' +
          this.sectionService.selectedSection.installYear + ').');
        isValid = false;
      }
    } else if (!this.editSectionPaintInformationForm.invalid) {
      // form is valid
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editSectionPaintInformationForm));
      isValid = false;
    }
    return isValid;
  }

  public onChange(event: Event, name: string) {
    const value = parseInt(((event.target as HTMLInputElement).value), 0);
    if (isNaN(value)) {
      switch (name) {
        case 'remainingPaintLife':
          this.sectionPaintInformationEdit.remainingPaintLife = 0;
          break;
        default:
          this.logger.error('section-paint-information.onChange - invalid field name passed: ' + name);
          break;
      }
    }
  }
}
