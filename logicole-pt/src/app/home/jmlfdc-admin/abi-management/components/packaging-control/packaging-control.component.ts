import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {PackageUnitDescriptionComponent} from '../package-unit-description/package-unit-description.component';
import {UtilService} from '../../../../../services/util.service';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-packaging-control',
  templateUrl: './packaging-control.component.html'
})
export class PackagingControlComponent implements OnInit {

  @Input()
  public abiCatalogRecordModel: any;
  public displayMode: string = '';
  public addEditRecord: any = null;
  private selectedRow: number = -1;
  public packageUnitOptionValueList: any[];
  @ViewChild('addEditPackageUnitDescr')
  public addEditPackageUnitDescr: PackageUnitDescriptionComponent;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              public abiDropDownListsService: DropDownListsApiService,
              private abiUtilityService: AbiUtilityApiService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.abiDropDownListsService.loadDropDownLists();
    this.abiUtilityService.sortPackagingModel(this.abiCatalogRecordModel.packaging);
    this.packageUnitOptionValueList = this.abiDropDownListsService.packageUnitList.map(unit => {
      return {
        text: `${unit.packText} (${unit.ansiPackUnit})`,
        value: unit.ansiPackUnit
      };
    });
    this.sortPackageList(this.packageUnitOptionValueList);
  }

  public onAddButtonClicked() {
    this.displayMode = 'add';
    this.addEditRecord = {
      'enterprisePackageIdentifier': null,
      'gtin': null,
      'packageUnit': null,
      'packageQuantity': null,
      'gudidIdentifierType': null,
      'packageUnitText': null,
      'packageUnitDescription': null,
      'doseOrUseCount': null,
      'innerPackMultiple': null,
      'otherPackageIdentifiers': [],
      'barcodes': [],
      'nsn': [],
    };
  }

  public onEditButtonClicked(rowIndex: number) {
    this.selectedRow = rowIndex;
    this.addEditRecord = this.utilService.deepCopy(this.abiCatalogRecordModel.packaging[rowIndex]);
    this.displayMode = 'edit';
  }

  public onDeleteButtonClicked(rowIndex: any) {
    this.selectedRow = rowIndex;
    this.displayMode = 'delete';
  }

  public onAddEditConfirmClicked() {
    if (this.displayMode === 'add') {
      const newObj = this.addEditRecord;
      this.abiCatalogRecordModel.packaging.push(newObj);
    } else {
      const index = this.selectedRow;
      const editObj = this.abiCatalogRecordModel.packaging[index];

      editObj.enterprisePackageIdentifier = this.addEditRecord.enterprisePackageIdentifier;
      editObj.gtin = this.addEditRecord.gtin;
      editObj.packageUnit = this.addEditRecord.packageUnit;
      editObj.packageQuantity = this.addEditRecord.packageQuantity;
      editObj.gudidIdentifierType = this.addEditRecord.gudidIdentifierType;
      editObj.packageUnitText = this.addEditRecord.packageUnitText;
      editObj.packageUnitDescription = this.addEditRecord.packageUnitDescription;
      editObj.doseOrUseCount = this.addEditRecord.doseOrUseCount;
      editObj.innerPackMultiple = this.addEditRecord.innerPackMultiple;
      editObj.otherPackageIdentifiers = this.addEditRecord.otherPackageIdentifiers;
      editObj.barcodes = this.addEditRecord.barcodes;
      editObj.nsn = this.addEditRecord.nsn;
    }
    this.abiUtilityService.sortPackagingModel(this.abiCatalogRecordModel.packaging);
    this.displayMode = '';
    this.selectedRow = -1;
  }

  public onAddEditCancelClicked() {
    this.displayMode = '';
    this.selectedRow = -1;
  }

  public onDeleteConfirmClicked() {
    const index = this.selectedRow;
    this.abiCatalogRecordModel.packaging.splice(index, 1);
    this.displayMode = '';
    this.selectedRow = -1;
    this.abiUtilityService.sortPackagingModel(this.abiCatalogRecordModel.packaging);
  }

  public onDeleteCancelClicked() {
    this.displayMode = '';
    this.selectedRow = -1;
  }

  public onSetPackageUnitDescriptionsClicked() {
    this.abiUtilityService.setAllPackageUnitDescriptions(this.abiCatalogRecordModel.packaging, this.abiCatalogRecordModel.netContentQuantity, this.abiCatalogRecordModel.netContentText);
    const highestIndex = this.abiCatalogRecordModel.packaging.length - 1;
    const highestLevelEntry = this.abiCatalogRecordModel.packaging[highestIndex];
    this.abiCatalogRecordModel.packagingDescription = highestLevelEntry.packageUnitDescription;
  }

  public updatePackageUnitText(unitValue: string): void {
    this.addEditRecord.packageUnitText = this.abiDropDownListsService.packageUnitList.find(unit => unit.ansiPackUnit === unitValue).packText;
  }

  private sortPackageList(listObject: Array<any>) {
    listObject.sort((left, right) => {
      if (left.text === null) {
        return 1;
      } else if (right.text === null) {
        return -1;
      } else {
        return (left.text.localeCompare(right.text));
      }
    });
  }

  public updateSuggestedPackageUnitDescrText(): void {
    this.addEditPackageUnitDescr.updateSuggestedPackageUnitDescrText();
  }

}
