import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {OrganizationConstants} from '../../../constants';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {UtilService} from '../../../services/util.service';
import {CustomField} from '../../../models/custom-field.model';
import {MessageBoxConfiguration} from '@lc-app-models';
import {NgForm} from '@angular/forms';
import {LoginService, NotificationService} from '../../../services/core';
import {CustomFieldApiService} from './services/custom-field-api.service';
import {PermissionService} from '../../../services/permission.service';
import {CustomizableType} from '../../../models/customizable-type.model';
import {ElementUtilitiesConstants} from '../constants/element-utilities.constants';

@Component({
  selector: 'lc-custom-fields',
  templateUrl: './custom-fields.component.html'
})
export class CustomFieldsComponent implements OnInit, OnDestroy {

  @ViewChild('customFieldForm') public customFieldForm: NgForm;

  @ViewChild('customFieldsDataWrapper')
  public customFieldsDataWrapper: LcDataWrapperComponent;
  public customFieldsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'customFieldsDataWrapper',
    title: 'Custom Fields',
    titleIcon: 'fas fa-keyboard',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 10},
    dataFields: [
      {name: 'label', label: 'Label', sortable: true, filterable: true, exportable: true},
      {name: 'fieldType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Label', fieldName: 'label'},
        {header: 'Type', fieldName: 'fieldType'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      fileName: 'CustomFields',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  @ViewChild('deleteMessageBox', {static: true})
  public deleteMessageBox: LcMessageBoxComponent;
  public deleteMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('changeFieldTypeMessageBox', {static: true})
  public changeFieldTypeMessageBox: LcMessageBoxComponent;
  public changeFieldTypeMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  public manageElement: string = ElementUtilitiesConstants.CUSTOM_FIELDS_MANAGE;
  public hasManagePermission: boolean = false;
  public currentNodeId: string;
  public devNodeId = OrganizationConstants.DEV_ID;

  public isSearchLoading: boolean = false;
  public showCustomFieldCard: boolean = false;
  public customizableTypeOptions: CustomizableType[];
  public selectedCustomizableType: CustomizableType;
  public customFieldTypeOptions: string[];
  public customFieldsSearchResults: CustomField[] = [];
  public customFieldCopy: CustomField = new CustomField();
  private customFieldToDelete: CustomField = null;
  public newCustomField: boolean = false;
  public title: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private customFieldApiService: CustomFieldApiService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.getCustomizableTypeOptions();
    this.getCustomFieldTypeOptions();
    this.getCurrentNodeId();
    this.hasManagePermission = this.permissionService.checkElements(this.manageElement);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public trackCustomFields(index: number, customField: CustomField) {
    return customField.id;
  }

  private getCurrentNodeId() {
    this.currentNodeId = this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }

  public onSelectedCustomizableTypeChanged(): void {
    if (this.selectedCustomizableType) {
      this.customFieldsDataWrapperSettings.title = this.selectedCustomizableType.displayName + ' Custom Fields';
      this.loadCustomFields();
    }
  }

  public getCustomFieldTypeOptions(): void {
    this.customFieldApiService.getCustomFieldTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((customFieldTypes: string[]) => {
        this.customFieldTypeOptions = customFieldTypes;
      });
  }

  public getCustomizableTypeOptions(): void {
    this.customFieldApiService.getCustomizableTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((customizableTypes: CustomizableType[]) => {
        this.customizableTypeOptions = customizableTypes;
      });
  }

  public loadCustomFields() {
    this.isSearchLoading = true;
    this.customFieldApiService.getAllCustomFields(this.selectedCustomizableType.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isSearchLoading = false;
      }))
      .subscribe((customFields: CustomField[]) => {
        this.customFieldsSearchResults = customFields;
        this.checkIfUserHasEditScope();
        this.customFieldsDataWrapper.populateDataList(this.customFieldsSearchResults);
      });
  }

  private checkIfUserHasEditScope(): void {
    if (!this.utilService.isArrayNullOrEmpty(this.customFieldsSearchResults)) {
      this.customFieldsSearchResults.forEach((customField: CustomField) => {
        if (this.hasManagePermission &&
          (this.currentNodeId === this.devNodeId ||
            (!this.utilService.isNullOrEmpty(customField.managedByNodeRef.ancestry) && customField.managedByNodeRef.ancestry.indexOf(this.currentNodeId) > -1))) {
          customField.userHasEditScope = true;
        }
      });
    }
  }

  public initiateNewCustomField() {
    this.newCustomField = true;
    this.title = 'New Custom Field';
    this.customFieldCopy = new CustomField();
    this.showCustomFieldCard = true;
  }

  public cancel(): void {
    this.showCustomFieldCard = false;
  }

  public saveConfirm(): void {
    for (const customField of this.customFieldsSearchResults) {
      if (customField.id === this.customFieldCopy.id
        && customField.fieldType !== this.customFieldCopy.fieldType) {
        this.checkIfCustomFieldValuesExist(customField, 'save');
        return;
      }
    }
    this.save();
  }

  public confirmChangeFieldType(value): void {
    if (value === 'Yes') {
      this.save();
    }
  }

  public save(): void {
    if (this.customFieldForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.customFieldForm));
    } else {
      if (this.newCustomField) {
        this.addCustomField(this.customFieldCopy);
      } else {
        this.updateCustomField(this.customFieldCopy);
      }
    }
  }

  private addCustomField(customField: CustomField): void {
    this.customFieldApiService.checkDuplicateLabel(this.selectedCustomizableType.id, customField.label).subscribe((labelExists: boolean) => {
      if (!labelExists) {
        this.customFieldApiService.addCustomField(this.selectedCustomizableType.id, customField)
          .subscribe(() => {
            this.showCustomFieldCard = false;
            this.loadCustomFields();
            this.notificationService.successMsg('Custom Field was successfully created.');
          });
      } else {
        this.notificationService.errorMsg('There is already a Custom Field with this Label');
      }
    });
  }

  private updateCustomField(updatedCustomField: CustomField): void {
    let persistedCustomField: CustomField;
    for (const customField of this.customFieldsSearchResults) {
      if (customField.id === this.customFieldCopy.id) {
        persistedCustomField = customField;
      }
    }

    this.customFieldApiService.checkDuplicateLabel(this.selectedCustomizableType.id, updatedCustomField.label).subscribe((labelExists: boolean) => {
      if (!labelExists || updatedCustomField.label === persistedCustomField.label) {
        this.customFieldApiService.updateCustomField(this.selectedCustomizableType.id, updatedCustomField)
          .subscribe(() => {
            this.showCustomFieldCard = false;
            this.loadCustomFields();
            this.notificationService.successMsg('Custom Field was successfully saved.');
          });
      } else {
        this.notificationService.errorMsg('There is already a Custom Field with this Label');
      }
    });
  }

  public onCancelRemove(customField: CustomField): void {
    customField.isMarkedForDelete = false;
    this.customFieldToDelete = null;
  }

  public onConfirmRemove(customField: CustomField): void {
    this.customFieldToDelete = customField;
    this.deleteCustomField('Yes');
  }

  public checkIfCustomFieldValuesExist(customField: CustomField, action: string) {
    this.customFieldApiService.checkIfCustomFieldValuesExist(this.selectedCustomizableType.id, customField.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((customFieldValuesExist: boolean) => {
        if (action === 'save') {
          if (customFieldValuesExist) {
            this.changeFieldTypeMessageBox.showDialog();
          } else {
            this.save();
          }
        } else if (action === 'delete') {
          this.customFieldToDelete = customField;
          if (customFieldValuesExist) {
            this.deleteMessageBox.showDialog();
          } else {
            customField.isMarkedForDelete = true;
          }
        }
      });
  }

  public viewCustomFieldDetails(customField: CustomField) {
    this.newCustomField = false;
    this.customFieldCopy = this.utilService.deepCopy(customField);
    this.title = 'Edit Custom Field';
    this.showCustomFieldCard = true;
  }

  public deleteCustomField(value): void {
    if (value === 'Yes') {
      this.customFieldApiService.deleteCustomField(this.selectedCustomizableType.id, this.customFieldToDelete)
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          this.loadCustomFields();
          this.customFieldToDelete = null;
          this.notificationService.successMsg('Custom Field was successfully deleted.');
        });
    }
  }

}
