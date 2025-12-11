import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseReferenceDataComponent} from '../../base-reference-data/base-reference-data.component';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {PermissionService} from '../../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {MasterTrainingRecord} from '@lc-maintenance-technician-models';
import {TechnicianApiService} from '../../../../technician/services/technician-api.service';

@Component({
  selector: 'lc-master-training-records',
  templateUrl: './master-training.component.html'
})
export class MasterTrainingComponent extends BaseReferenceDataComponent<MasterTrainingRecord> implements OnInit {

  @ViewChild('masterTrainingRecordDataWrapper', {static: true})
  public masterTrainingRecordDataWrapper: LcDataWrapperComponent;
  @ViewChild('masterTrainingRecordForm')
  public masterTrainingRecordForm: NgForm;

  public dataReferenceTitle: string;
  public displayedMasterTrainingRecords: Array<MasterTrainingRecord> = [];
  public isAllowedToCreate: boolean;
  public isAllowedToEdit: boolean;
  public isAllowedToDelete: boolean;
  public editMasterTrainingRecord: MasterTrainingRecord;

  public masterTrainingRecordDataWrapperSettings: LcDataWrapperSettings = {
    id: 'masterTrainingRecordDataWrapper',
    title: 'Master Training',
    dataFields: [
      {name: 'courseNumber', label: 'Course Number', sortable: true, filterable: true, exportable: true},
      {name: 'courseTitle', label: 'Course Title', sortable: true, filterable: true, exportable: true},
      {name: 'conductedBy', label: 'Conducted By', sortable: true, filterable: true, exportable: true},
      {name: 'courseLength', label: 'Course Length', sortable: true, filterable: true, exportable: true},
      {name: 'courseLengthType', label: 'Course Length Type', sortable: true, filterable: true, exportable: true},
      {name: 'courseType', label: 'Course Type', sortable: true, filterable: true, exportable: true},
      {name: 'continuingEducationUnit', label: 'Continuing Education Unit', sortable: true, filterable: true, exportable: true},
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'masterTrainingRecords',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  constructor(private technicianApiService: TechnicianApiService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
    super();
  }

  public ngOnInit(): void {
    this.isAllowedToCreate = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_MASTER_TRAINING_CREATE);
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_MASTER_TRAINING_EDIT);
    this.isAllowedToDelete = this.permissionService.checkElements(ElementConstants.MAINTENANCE_REFERENCE_DATA_MASTER_TRAINING_DELETE);

    this.loadMasterTrainingRecords();
  }

  private loadMasterTrainingRecords(): void {
    this.technicianApiService.getMasterTrainingRecords()
      .pipe(takeUntil(this.destroy$))
      .subscribe(masterTrainingRecords => this.masterTrainingRecordDataWrapper.populateDataList(masterTrainingRecords));
  }

  public onDataDisplayUpdated(masterTrainingRecords: MasterTrainingRecord[]): void {
    this.displayedMasterTrainingRecords = masterTrainingRecords || [];
  }

  public trackMasterTrainingRecord(index: number, masterTrainingRecord: MasterTrainingRecord) {
    return masterTrainingRecord.id;
  }

  public onNewMasterTrainingRecord(): void {
    this.dataReferenceTitle = 'New Master Training';
    this.editMasterTrainingRecord = new MasterTrainingRecord();
    this.onNew();
  }

  public onSaveMasterTrainingRecord(): void {
    if (this.masterTrainingRecordForm.valid) {
      if (this.editMasterTrainingRecord.id) {
        this.onSaveEdit();
      } else {
        this.createNewMasterTrainingRecord();
      }
      this.onSaveNew();
    } else {
      this.showInvalidFormMessage();
    }
  }

  private createNewMasterTrainingRecord(): void {
    this.technicianApiService.createMasterTrainingRecord(this.editMasterTrainingRecord)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Master Training Record was successfully added');
        this.loadMasterTrainingRecords();
        this.editMasterTrainingRecord = null;
      });
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.masterTrainingRecordForm));
  }

  public onEditMasterTrainingRecord(masterTrainingRecord: MasterTrainingRecord): void {
    this.dataReferenceTitle = 'Edit Master Training';
    this.editMasterTrainingRecord = this.utilService.deepCopy(masterTrainingRecord);
    this.onEdit();
  }

  public onSaveEdit(): void {
    this.technicianApiService.updateMasterTrainingRecord(this.editMasterTrainingRecord)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Master Training Record was successfully updated');
        this.loadMasterTrainingRecords();
        this.onEditSave();
        this.editMasterTrainingRecord = null;
      });
  }

  public onRemove(): void {
    this.onEdit();
  }

  public onCancelRemove(masterTrainingRecord: MasterTrainingRecord): void {
    masterTrainingRecord['isMarkedForDelete'] = false;
    this.editMasterTrainingRecord = null;
    this.onCancelEdit();
  }

  public onCancelEditMasterTrainingRecord(): void {
    const masterTrainingRecord = this.displayedMasterTrainingRecords.find(record => record.id === this.editMasterTrainingRecord.id);
    if (masterTrainingRecord) {
      masterTrainingRecord['isMarkedForEdit'] = false;
    }
    this.editMasterTrainingRecord = null;
    this.onCancelEdit();
  }

  public onConfirmRemove(masterTrainingRecord: MasterTrainingRecord): void {
    this.technicianApiService.deleteMasterTrainingRecordById(masterTrainingRecord.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Master Training Record was successfully deleted');
        this.loadMasterTrainingRecords();
        this.onRemoveConfirm();
      });
  }

}
