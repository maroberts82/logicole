import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AssetService} from '../../../services/asset.service';
import {NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';
import {Specifications} from '../../../models/specifications.model';
import {Subject} from 'rxjs';
import {Asset} from '../../../models/asset.model';
import {takeUntil} from 'rxjs/operators';
import {Features} from '../../../models/features.model';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-specifications',
  templateUrl: './specifications.component.html',
  styleUrls: []
})
export class SpecificationsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public isSpecificationsEditable: boolean = true;
  public isSpecificationsNew: boolean = false;
  public deleteSpecificationList: Array<string> = [];
  public assetCopy: Asset;
  public featuresInformation: Features = new Features();
  public isSpecificationsEditing: boolean = false;

  public editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  @ViewChild('editSpecificationsForm') public editSpecificationsForm: NgForm;

  constructor(public assetService: AssetService,
              private notificationService: NotificationService,
              public utilService: UtilService) { }

  public ngOnInit() {
    if (this.assetService.selectedAsset.features) {
      if (this.assetService.selectedAsset.features.specifications) {
        this.assetService.selectedAsset.features.specifications =
          this.utilService.sortByName(this.assetService.selectedAsset.features.specifications, 'specificationUnit');
        this.assetService.specificationsList = this.utilService.deepCopy(this.assetService.selectedAsset.features.specifications);
        this.assetService.specificationsListEdit = this.utilService.deepCopy(this.assetService.selectedAsset.features.specifications);
      }
    }

    this.assetService.loadSpecificationsUnits();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public newSpecifications() {
    const newSpecifications: Specifications = new Specifications();

    delete newSpecifications.isMarkedForDelete;
    this.isSpecificationsNew = true;
    this.isSpecificationsEditing = true;
    this.assetService.editingAnyComponent = true;
    newSpecifications.specificationUnit = '';
    newSpecifications.specificationValue = '';
    this.assetService.specificationsListEdit.push(newSpecifications);
  }

  public editSpecificationsInformation() {
    this.isSpecificationsEditing = true;
    this.assetService.editingAnyComponent = true;
    this.assetService.specificationsListEdit = this.utilService.deepCopy(this.assetService.specificationsList);
    this.assetService.specificationsListCopy = this.utilService.deepCopy(this.assetService.specificationsList);
    this.assetCopy = this.utilService.deepCopy(this.assetService.selectedAsset);
    this.initializeSpecificationsInformation();
  }

  public cancelSpecificationsEdit() {
    this.isSpecificationsEditing = false;
    this.assetService.editingAnyComponent = false;
    this.deleteSpecificationList = [];
    this.assetService.specificationsListEdit = this.assetService.specificationsListCopy;
    this.assetService.specificationsList = this.assetService.specificationsListCopy;
    this.assetService.selectedAsset = this.assetCopy;
  }

  public saveSpecificationsInformation(): void {
    if (this.isValid()) {
      this.deleteSpecifications();
      if (this.hasDuplicateUom()) {
        this.notificationService.errorMsg('Cannot select duplicate Unit of Measures');
        return;
      }

      this.assetService.saveSpecificationsInformation(this.assetService.selectedAsset.id, this.featuresInformation)
        .pipe(takeUntil(this.destroy$))
        .subscribe((asset) => {
        this.assetService.selectedAsset = asset;
        this.assetService.selectedAsset.features.specifications =
          this.utilService.sortByName(this.assetService.selectedAsset.features.specifications, 'specificationUnit');
        this.assetService.specificationsList = this.utilService.deepCopy(this.assetService.selectedAsset.features.specifications);
        this.notificationService.successMsg('Specifications information saved');
        this.isSpecificationsEditing = false;
          this.assetService.editingAnyComponent = false;
      });
    }
  }

  public deleteSpecifications() {
    this.featuresInformation.specifications = this.assetService.specificationsListEdit
      .filter(spec => (!spec.isMarkedForDelete && spec.specificationUnit)); // Remove deleted or empty rows.
  }

  public hasDuplicateUom(): boolean {
    let hasDuplicate: boolean = false;
    const uniqueUoms = {};
    for (const specification of this.featuresInformation.specifications) {
      if (uniqueUoms[specification.specificationUnit]) {
        hasDuplicate = true;
        break;
      } else {
        uniqueUoms[specification.specificationUnit] = true;
      }
    }
    return hasDuplicate;
  }

  public removeSpecifications(index: number) {
    if (!this.utilService.isNullOrEmpty(this.assetService.specificationsListEdit[index])) {
      this.assetService.specificationsListEdit.splice(index, 1);
    }
  }

  private initializeSpecificationsInformation(): void {
    if (!this.assetService.selectedAsset.features) { this.assetService.selectedAsset.features = new Features(); }
  }

  private isValid(): boolean {
    let isValid = true;

    if (this.assetService.specificationsListEdit && this.assetService.specificationsListEdit.length > 0) {
      for (const specification of this.assetService.specificationsListEdit) {
        if (!specification.isMarkedForDelete) {
          if (this.utilService.isNullOrEmpty(specification.specificationUnit)) {
            isValid = false;
            this.notificationService.errorMsg('Unit of Measure is required');
            break;
          } else if (this.utilService.isNullOrEmpty(specification.specificationValue)) {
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
