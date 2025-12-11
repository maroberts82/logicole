import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {BusinessContactsApiService} from '../../services/business-contacts-api-service';

class SelectionWrapper {
  public text?: string;
}

@Component({
  selector: 'lc-new-business-contact-information',
  templateUrl: './new-business-contact-information.component.html',
  styles: []
})
export class NewBusinessContactInformationComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  @ViewChild('identificationForm') public identificationForm: NgForm;

  public loadingContactTypes: boolean = false;
  public contactTypesOptions: SelectionWrapper[] = [];
  public managedBy: string = '';

  @Output() public saveBusinessContactInformationClicked: EventEmitter<string> = new EventEmitter();

  constructor(public businessContactsService: BusinessContactsService,
              public businessContactsApiService: BusinessContactsApiService) { }

  public ngOnInit() {
    this.loadContactTypes();
    this.managedBy = this.businessContactsService.getCurrentUserNodeRefName();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public isInformationFormValid(): boolean {
    return this.identificationForm.valid;
  }

  public isInformationFormDirty(): boolean {
    if (this.identificationForm) {
      return this.identificationForm.dirty;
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
        const a: string = 'a';
      });
    contactTypesSubscription.add(() => this.loadingContactTypes = false);
  }

  public onContactTypeChange(): void {
    this.businessContactsService.updateQualityRules();
    if (!this.businessContactsService.selectedTypeOptions.some(type => this.businessContactsService.shopContactTypes.includes(type.text))) {
      this.businessContactsService.canUpdateQualityAssuranceOrganization = false;

      if (this.businessContactsService.contactEdit.isQualityAssuranceOrganization) {
        this.businessContactsService.contactEdit.isQualityAssuranceOrganization = false;
        this.onQualityAssuranceOrganizationChange();
      }
    }
  }

  public onQualityAssuranceOrganizationChange(): void {
    if (this.businessContactsService.contactEdit.isQualityAssuranceOrganization) {
      this.businessContactsService.contactEdit.qualityAssurancePercent = null;
    }
  }
}
