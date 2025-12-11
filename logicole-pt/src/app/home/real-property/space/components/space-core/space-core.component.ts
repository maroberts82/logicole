import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SpaceClassificationComponent} from './space-classification/space-classification.component';
import {SpaceOccupancyComponent} from './space-occupancy/space-occupancy.component';
import {SpaceMeasurementComponent} from './space-measurement/space-measurement.component';
import {SpaceAdditionalComponent} from './space-additional/space-additional.component';
import {SpaceCleaningRequirementsComponent} from './space-cleaning-requirements/space-cleaning-requirements.component';
import {SpaceRecordAuditComponent} from './space-record-audit/space-record-audit.component';
import {SpaceService} from '../../../services/space.service';
import {LcCustomFieldValuesComponent} from '../../../../../common-components/lc-custom-field-values/lc-custom-field-values.component';
import {ElementConstants} from '../../../../../constants';
import {PermissionService} from '../../../../../services/permission.service';
import {CustomFieldValue} from '../../../../../models/custom-field-value.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {SpaceApiService} from '../../../services/space-api.service';
import {NotificationService} from '../../../../../services/core';

@Component({
  selector: 'lc-space-core',
  templateUrl: './space-core.component.html',
  styles: []
})
export class SpaceCoreComponent implements OnInit, OnDestroy {

  @Input() public newRoom: boolean = false;

  @ViewChild('spaceClassification', {static: true}) public spaceClassification: SpaceClassificationComponent;
  @ViewChild('spaceAdditional', {static: true}) public spaceAdditional: SpaceAdditionalComponent;
  @ViewChild('spaceCustomFieldValues') public spaceCustomFieldValues: LcCustomFieldValuesComponent;
  @ViewChild('spaceMeasurement', {static: true}) public spaceMeasurement: SpaceMeasurementComponent;
  @ViewChild('spaceOccupancy', {static: true}) public spaceOccupancy: SpaceOccupancyComponent;
  @ViewChild('spaceCleaningRequirements', {static: true}) public spaceCleaningRequirements: SpaceCleaningRequirementsComponent;
  @ViewChild('spaceRecordAudit', {static: true}) public spaceRecordAudit: SpaceRecordAuditComponent;

  public editSpaceCustomFieldsElement: string = ElementConstants.REAL_PROPERTY_SPACE_CUSTOM_FIELDS_UPDATE;
  public customFieldValuesEdit: CustomFieldValue[] = [];
  public editingCustomFieldValues: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private notificationService: NotificationService, private permissionService: PermissionService,
              private spaceApiService: SpaceApiService, public spaceService: SpaceService) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.spaceService.editingAnyRoomComponent = value;
  }

  public getAllCustomFieldValues(): void {
    this.spaceApiService.getAllCustomFieldValues(this.spaceService.selectedRoom.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((getAllCustomFieldValuesResults: CustomFieldValue[]) => {
        this.customFieldValuesEdit = getAllCustomFieldValuesResults;
      });
  }

  public saveCustomFieldValues(customFieldValues: CustomFieldValue[]): void {
    this.spaceApiService.saveCustomFieldValues(this.spaceService.selectedRoom.id, customFieldValues)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.editingCustomFieldValues = false;
        this.setEditing(false); }))
      .subscribe((customFieldValueResults: CustomFieldValue[]) => {
        this.spaceService.selectedRoom.customFieldValues = customFieldValueResults;
        this.notificationService.successMsg('Custom Field Values saved');
      });
  }

}
