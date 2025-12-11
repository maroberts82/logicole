import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {AssetService} from '../../services/asset.service';
import {ElementConstants} from '@lc-constants/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {AssetApiService} from '../../services/asset-api.service';
import {LcCustomFieldValuesComponent} from '../../../../../common-components/lc-custom-field-values/lc-custom-field-values.component';
import {CustomFieldValue} from '../../../../../models/custom-field-value.model';
import {UtilService} from '../../../../../services/util.service';
import {LocationComponent} from './location/location.component';

@Component({
  selector: 'lc-main',
  templateUrl: './main.component.html',
  styleUrls: []
})
export class MainComponent implements OnInit, OnDestroy {

  @ViewChild('assetCustomFieldValues') public assetCustomFieldValues: LcCustomFieldValuesComponent;
  @ViewChild('equipmentLocation') public equipmentLocation: LocationComponent;

  @Output() public locationChanged: EventEmitter<void> = new EventEmitter<void>();

  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;
  public customFieldValuesEdit: CustomFieldValue[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isCustomFieldValuesEditing: boolean = false;

  constructor(private assetRecordApiService: AssetApiService,
              public assetService: AssetService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.assetService.refreshCustomFields$,
      this.getAllCustomFieldValues.bind(this));
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getAllCustomFieldValues(): void {
    this.assetRecordApiService.getAllCustomFieldValues(this.assetService.selectedAsset.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((getAllCustomFieldValuesResults: CustomFieldValue[]) => {
        this.customFieldValuesEdit = getAllCustomFieldValuesResults;
      });
  }

  public saveCustomFieldValues(customFieldValues: CustomFieldValue[]): void {
    this.assetRecordApiService.saveCustomFieldValues(this.assetService.selectedAsset.id, customFieldValues)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isCustomFieldValuesEditing = false;
        this.assetService.editingAnyComponent = false;
      }))
      .subscribe((customFieldValueResults: CustomFieldValue[]) => {
        this.assetService.selectedAsset.customFieldValues = customFieldValueResults;
        this.notificationService.successMsg('Custom Field Values saved');
      });
  }

  public setEditing(value: boolean) {
    this.assetService.editingAnyComponent = value;
  }
}
