import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {RequirementLookupApiService} from '../../../../services/requirements-lookup-api.service';
import {RequirementWorkMethod} from '../../../../requirements/models/requirement-work-method.model';
import {MessageBoxConfiguration, OrganizationRef} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {ElementConstants} from '../../../../../../constants';

@Component( {
  selector: 'lc-requirement-work-method',
  templateUrl: './requirement-work-method.component.html',
  styles: []
})

export class RequirementWorkMethodComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public lookupTypeText = 'Requirement Work Method';
  public loadingData: boolean = false;
  public lookups: Array<RequirementWorkMethod>;
  public editLookups: Array<RequirementWorkMethod>;
  public editRow: RequirementWorkMethod = null;
  public lookup: RequirementWorkMethod = null;
  public lookupForDeletion: RequirementWorkMethod = new RequirementWorkMethod();
  public lookupTitleText = `Add ${this.lookupTypeText}`;
  public requirementWorkMethodPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public editElement: string = ElementConstants.REAL_PROPERTY_REFERENCE_DATA_REQUIREMENTS_UPDATE;

  @ViewChild('messageBox', { static: true })
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('requirementWorkMethodLookupWrapper', { static: true })
  public lookupWrapperComponent: LcDataWrapperComponent;

  public wrapperSettings: LcDataWrapperSettings = {
    id: 'lookupWrapper',
    title: 'Requirement Work Method',
    dataFields: [
      {name: 'code', label: 'Code', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Code', fieldName: 'code'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'requirementWorkMethodLookups',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(private requirementLookupApiService: RequirementLookupApiService, private loginService: LoginService) { }

   public ngOnInit() {
     this.getAllLookups();
   }

   public populateDataWrapper() {
     this.lookupWrapperComponent.populateDataList(this.lookups);
   }

   public dataDisplayUpdated(data: RequirementWorkMethod[]): void {
     this.lookups = data || [];
   }

   public trackLookups(index: number, record: RequirementWorkMethod) {
     return record.id;
   }

   public isEditingThisRow(record: RequirementWorkMethod): boolean {
     return this.editRow && this.editRow.id === record.id;
   }

   public isEditingAnyRow(): boolean {
     return this.editRow !== null;
   }

   public editClicked(record: RequirementWorkMethod): void {
     this.editRow = record;
     this.editLookups = this.lookups.map(obj => new RequirementWorkMethod(obj));
   }

   public saveClicked(lookup: RequirementWorkMethod): void {
     this.saveLookup(lookup);
   }

   public cancelClicked(): void {
    this.lookups = this.editLookups;
    this.editRow = null;
   }

   public getAllLookups(): void {
     this.loadingData = true;
     this.requirementLookupApiService.getAllRequirementWorkMethods()
       .pipe(takeUntil(this.destroy$))
       .subscribe(lookups => {
         this.lookups = lookups;
         this.checkManagedByNulls();
         this.populateDataWrapper();
         this.loadingData = false;
       });
   }

   public saveLookup(lookup: RequirementWorkMethod): void {
     this.loadingData = true;
     this.requirementLookupApiService.updateRequirementWorkMethod(lookup)
       .pipe(takeUntil(this.destroy$))
       .subscribe((val) => {
         this.editRow = null;
         this.editLookups = null;
         this.loadingData = false;
       });
   }

   public setDeletionLookup(lookup: RequirementWorkMethod) {
     this.lookupForDeletion = lookup;
     this.messageBox.showDialog();
   }

   public confirmDeletion(value){
    if (value === 'Yes') {
       this.deleteLookup(this.lookupForDeletion);
     } else {
       this.lookupForDeletion = new RequirementWorkMethod();
     }
   }

   public deleteLookup(record: RequirementWorkMethod) {
     this.loadingData = true;
     this.requirementLookupApiService.deleteRequirementWorkMethod(record.id)
       .pipe(takeUntil(this.destroy$))
       .subscribe((val) => {
         this.getAllLookups();
         this.loadingData = false;
       });
   }

   public ngOnDestroy(): void {
     this.destroy$.next(true);
     this.destroy$.complete();
   }

   public addLookup(){
     this.lookup = new RequirementWorkMethod();
   }

   public addingLookup(): boolean {
     return this.lookup === null;
   }

   public saveNewLookup() {
     this.loadingData = true;
     this.requirementLookupApiService.createRequirementWorkMethod(this.lookup)
       .pipe(takeUntil(this.destroy$))
       .subscribe( (val) => {
         this.lookup = null;
         this.getAllLookups();
         this.loadingData = false;
       });
   }

   public cancelSaveNewLookup() {
     this.lookup = null;
   }

   public getDeletionConfirmationMessage(): string {
     return `Are you sure you want to delete ${this.lookupForDeletion.code}`;
   }

  public hasManagePermission(managedByNodeRef: OrganizationRef): boolean {
    return managedByNodeRef && managedByNodeRef.id === this.loginService.getCurrentUserProfileNodeRefId();
  }

  private checkManagedByNulls() {
    if (this.lookups != null) {}
      this.lookups.forEach((lookup) => {
        if (lookup.managedByNodeRef === null) {
          lookup.managedByNodeRef = new OrganizationRef();
        }
      });
  }
}


