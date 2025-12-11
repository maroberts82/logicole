import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AssetService} from '../../../services/asset.service';
import {NgForm} from '@angular/forms';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {Features} from '../../../models/features.model';
import {Asset} from '../../../models/asset.model';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {Capacity} from '../../../models/capacity.model';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-capacity',
  templateUrl: './capacity.component.html',
  styleUrls: []
})
export class CapacityComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public isCapacityEditing: boolean = false;
  public isCapacityEditable: boolean = true;
  public isCapacitiesNew: boolean = false;

  public assetCopy: Asset;
  public deleteCapacitiesList: Array<string> = [];
  public featuresInformation: Features = new Features();

  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  @ViewChild('editCapacitiesForm') public editCapacitiesForm: NgForm;

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public assetService: AssetService,
              public utilService: UtilService) { }

  public ngOnInit() {
    if (this.assetService.selectedAsset.features && this.assetService.selectedAsset.features.capacity) {
      this.assetService.selectedAsset.features.capacity =
        this.utilService.sortByName(this.assetService.selectedAsset.features.capacity, 'capacityUnit');
      this.assetService.capacitiesList = this.utilService.deepCopy(this.assetService.selectedAsset.features.capacity);
      this.assetService.capacitiesListEdit = this.utilService.deepCopy(this.assetService.selectedAsset.features.capacity);
    }

    this.assetService.loadCapacityUnits();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cancelCapacityEdit() {
    this.isCapacityEditing = false;
    this.assetService.editingAnyComponent = false;
    this.deleteCapacitiesList = [];
    this.assetService.capacitiesListEdit = this.assetService.capacitiesListCopy;
    this.assetService.capacitiesList = this.assetService.capacitiesListCopy;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public deleteCapacities() {
    this.assetService.capacitiesListEdit = this.assetService.capacitiesListEdit
      .filter(capacity => (!capacity.isMarkedForDelete && capacity.capacityUnit)) // Remove deleted or empty rows.

    for (let i = 0; i < this.assetService.capacitiesListEdit.length; i++) {
      delete this.assetService.capacitiesListEdit[i].isMarkedForDelete;
    }
  }

  public editCapacityInformation() {
    this.isCapacityEditing = true;
    this.assetService.editingAnyComponent = true;
    this.assetService.capacitiesListEdit = this.utilService.deepCopy(this.assetService.capacitiesList);
    this.assetService.capacitiesListCopy = this.utilService.deepCopy(this.assetService.capacitiesList);
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.initializeCapacityInformation();
  }

  public newCapacities() {
    const newCapacities: Capacity = new Capacity();

    delete newCapacities.isMarkedForDelete;
    this.isCapacitiesNew = true;
    this.isCapacityEditing = true;
    this.assetService.editingAnyComponent = true;
    newCapacities.capacityUnit = '';
    newCapacities.capacityValue = '';
    this.assetService.capacitiesListEdit.push(newCapacities);
  }

  public removeCapacities(index: number) {
    if (!this.utilService.isNullOrEmpty(this.assetService.capacitiesListEdit[index])) {
      this.assetService.capacitiesListEdit.splice(index, 1);
    }
  }

  public saveCapacityInformation(): void {
    if (this.isValid()) {
      this.deleteCapacities();
      if (this.hasDuplicateUom()) {
        this.notificationService.errorMsg('Cannot select duplicate Unit of Measures');
        return;
      }
      this.featuresInformation.capacity = this.assetService.capacitiesListEdit;

      this.assetService.saveCapacityInformation(this.assetService.selectedAsset.id, this.featuresInformation).pipe(takeUntil(this.destroy$)).subscribe((asset) => {
        this.assetService.selectedAsset = asset;
        this.assetService.selectedAsset.features.capacity =
          this.utilService.sortByName(this.assetService.selectedAsset.features.capacity, 'capacityUnit');
        this.assetService.capacitiesList = this.utilService.deepCopy(this.assetService.selectedAsset.features.capacity);
        this.notificationService.successMsg('Capacities information saved');
        this.isCapacityEditing = false;
        this.assetService.editingAnyComponent = false;
      });
    }
  }

  public hasDuplicateUom(): boolean {
    let hasDuplicate: boolean = false;
    const uniqueUoms = {};
    for (const specification of this.assetService.capacitiesListEdit) {
      if (uniqueUoms[specification.capacityUnit]) {
        hasDuplicate = true;
        break;
      } else {
        uniqueUoms[specification.capacityUnit] = true;
      }
    }
    return hasDuplicate;
  }

  private initializeCapacityInformation(): void {
    if (!this.assetService.selectedAsset.features) { this.assetService.selectedAsset.features = new Features(); }
  }

  private isValid(): boolean {
    let isValid = true;

    if (this.assetService.capacitiesListEdit && this.assetService.capacitiesListEdit.length > 0) {
      for (const capacity of this.assetService.capacitiesListEdit) {
        if (!capacity.isMarkedForDelete) {
          if (this.utilService.isNullOrEmpty(capacity.capacityUnit)) {
            isValid = false;
            this.notificationService.errorMsg('Unit of Measure is required');
            break;
          } else if (this.utilService.isNullOrEmpty(capacity.capacityValue)) {
            isValid = false;
            this.notificationService.errorMsg('Value is required');
            break;
          }
        }
      }
    } else {
      isValid = false;
    }

    return isValid;
  }
}
