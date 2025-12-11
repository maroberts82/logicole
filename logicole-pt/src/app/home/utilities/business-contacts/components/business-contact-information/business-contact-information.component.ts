import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {DmlesTitleCasePipe} from '../../../../../pipes/dmles-title-case.pipe';
import {BusinessContact} from '../../models/business-contact.model';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {BusinessContactsApiService} from '../../services/business-contacts-api-service';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../services/permission.service';
import {Service} from '../../models/service.model';
import {ElementUtilitiesConstants} from '../../../constants/element-utilities.constants';

class SelectionWrapper {
  public text?: string;
}

@Component({
  selector: 'business-contact-information',
  templateUrl: './business-contact-information.component.html',
  styles: []
})
export class BusinessContactInformationComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('editIdentificationForm') public editIdentificationForm: NgForm;

  public loadingContactTypes: boolean = false;
  public contactTypesOptions: SelectionWrapper[] = [];
  public editElement: string = ElementUtilitiesConstants.BUSINESS_CONTACT_EDIT;
  public managedBy: string = '';
  public canUpdateStatus: boolean;
  public canEdit: boolean;

  @Output() public save: EventEmitter<BusinessContact> = new EventEmitter();

  constructor(private dmlesTitleCasePipe: DmlesTitleCasePipe,
              public businessContactsService: BusinessContactsService,
              public businessContactsApiService: BusinessContactsApiService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public utilService: UtilService) { }

  public ngOnInit() {
    this.canEdit = this.businessContactsService.canEditByManagedByNode();

    if (this.canEdit) {
      this.canUpdateStatus = this.permissionService.checkElements(ElementUtilitiesConstants.BUSINESS_CONTACT_STATUS);
    }

    this.loadContactTypes();
    this.businessContactsService.loadPreSelectedTypes();
    this.managedBy = this.businessContactsService.getCurrentContactNodeRefName();
    this.businessContactsService.canEditActiveFlag = this.permissionService.checkElements(ElementUtilitiesConstants.BUSINESS_CONTACT_EDIT);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public editIdentificationInformation() {
    this.businessContactsService.initializeContactEdit();
    this.businessContactsService.loadPreSelectedTypes();
    this.businessContactsService.editingIdentification = true;
  }

  public saveIdentification(): void {
    if (this.isFormValid(this.editIdentificationForm) && this.businessContactsService.typesSelectedValid()) {
      this.businessContactsService.saveBusinessContactInformation().pipe(takeUntil(this.destroy$)).subscribe(contact => {
        this.businessContactsService.editingIdentification = false;
        this.businessContactsService.contactEdit = new BusinessContact(this.businessContactsService.currentBusinessContact);
        this.businessContactsService.editingIdentification = false;
        this.editIdentificationForm.form.markAsPristine();
        this.save.emit(contact);
      });
    }
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  public cancelIdentificationEdit() {
    this.businessContactsService.editingIdentification = false;
    this.editIdentificationForm.form.markAsPristine();
  }

  public isInformationFormDirty(): boolean {
    if (this.editIdentificationForm) {
      return this.editIdentificationForm.dirty;
    } else {
      return false;
    }
  }
  private loadContactTypes() {
    this.loadingContactTypes = true;
    const contactTypesSubscription = this.businessContactsApiService.getBusinessContactTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((contactTypes: string[]) => {
        contactTypes.sort();
        this.contactTypesOptions = contactTypes.map(val => ({text: val}));
      });
    contactTypesSubscription.add(() => this.loadingContactTypes = false);
  }

  public onContactTypeChange(): void {
    this.businessContactsService.updateQualityRules();

    if (!this.businessContactsService.selectedTypeOptions.some(type => this.businessContactsService.shopContactTypes.includes(type.text))) {
      this.businessContactsService.canUpdateQualityAssuranceOrganization = false;

      if ( this.businessContactsService.contactEdit.isQualityAssuranceOrganization ) {
        this.businessContactsService.contactEdit.isQualityAssuranceOrganization = false;
        this.onQualityAssuranceOrganizationChange();
      }

      let hasQcInspector: boolean = false;

      for (let i: number = 0; i < this.businessContactsService.contactEdit.contacts.length; i++){
        if (this.businessContactsService.contactEdit.contacts[i].isQualityControlInspector === true) {
          hasQcInspector = true;
          this.businessContactsService.contactEdit.contacts[i].isQualityControlInspector = false;
        }
      }

      for (let i: number = 0; i < this.businessContactsService.contactEdit.services.length; i++) {
        const service: Service = this.businessContactsService.contactEdit.services[i];
        for (let j: number = 0; j < service.personnel.length; j++) {
          if (service.personnel[j].contact.isQualityControlInspector === true) {
            hasQcInspector = true;
            service.personnel[j].contact.isQualityControlInspector = false;
          }
        }
      }

      if (hasQcInspector) {
        this.notificationService.infoMsg('All Contacts will be removed from Quality Control Inspector');
      }
    }
  }

  public onQualityAssuranceOrganizationChange(): void {
    let hasQaEvaluator: boolean = false;
    if (this.businessContactsService.contactEdit.isQualityAssuranceOrganization) {
      this.businessContactsService.contactEdit.qualityAssurancePercent = null;

      for (const contact of this.businessContactsService.contactEdit.contacts){
        if (contact.isQualityAssuranceEvaluator === true) {
          hasQaEvaluator = true;
        }
      }
      if (!hasQaEvaluator && this.businessContactsService?.contactEdit?.contacts[0]) {
        this.businessContactsService.contactEdit.contacts[0].isQualityAssuranceEvaluator = true;
        this.notificationService.infoMsg('First Contact set as a Quality Assurance Evaluator to satisfy requirement for Government Agency');
      }
    } else {
      for (let i: number = 0; i < this.businessContactsService.contactEdit.contacts.length; i++) {
        if (this.businessContactsService.contactEdit.contacts[i].isQualityAssuranceEvaluator === true) {
          hasQaEvaluator = true;
          this.businessContactsService.contactEdit.contacts[i].isQualityAssuranceEvaluator = false;
        }
      }

      for (let i: number = 0; i < this.businessContactsService.contactEdit.services.length; i++) {
        const service: Service = this.businessContactsService.contactEdit.services[i];
        for (let j: number = 0; j < service.personnel.length; j++) {
          if (service.personnel[j].contact.isQualityAssuranceEvaluator === true) {
            hasQaEvaluator = true;
            service.personnel[j].contact.isQualityAssuranceEvaluator = false;
          }
        }
      }

      if (hasQaEvaluator) {
        this.notificationService.infoMsg('All Contacts will be removed from Quality Assurance Evaluator to satisfy requirement for non Government Agency');
      }
    }
  }

}
