import {Component, OnInit, QueryList, ViewChildren} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {PackageUnitDescriptionComponent} from '../package-unit-description/package-unit-description.component';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-packaging-details',
  templateUrl: './packaging-details.component.html'
})
export class PackagingDetailsComponent implements OnInit {

  public showDeletePackagingConfirmation: boolean = false;
  private packagingIndexToDelete: any = null;
  public showDetailedPackagingInfo: boolean = false;
  public packageUnitOptionValueList: any[];
  @ViewChildren(PackageUnitDescriptionComponent)
  public packageUnitDescrComponents: QueryList<PackageUnitDescriptionComponent>;

  constructor(private logger: LoggerService,
              private abiStagingManagementService: AbiStagingManagementApiService,
              public abiRecordNavigationService: AbiRecordNavigationService,
              public abiDropDownListsService: DropDownListsApiService,
              private abiUtilityService: AbiUtilityApiService) {
  }

  public ngOnInit(): void {
    this.abiStagingManagementService.applyIndexToPackagingEntries();
    this.packageUnitOptionValueList = this.abiDropDownListsService.packageUnitList.map(unit => {
      return {
        text: `${unit.packText} (${unit.ansiPackUnit})`,
        value: unit.ansiPackUnit
      };
    });
    this.sortPackageList(this.packageUnitOptionValueList);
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

  public onAddPackagingRowButtonClicked() {
    this.logger.error('*** onAddPackagingRowButtonClicked clicked ***');
    const newNode = {
      'index': this.abiRecordNavigationService.selectedRecord.packaging.length,
      'enterprisePackageIdentifier': null,
      'gtin': null,
      'otherPackageIdentifiers': [],
      'packageUnit': null,
      'packageQuantity': null,
      'gudidIdentifierType': null,
      'barcodes': [],
      'packageUnitText': null,
      'packageUnitDescription': null,
      'doseOrUseCount': null,
      'innerPackMultiple': null,
      'nsn': [],
    };
    this.logger.error('*** created node ***');
    this.abiRecordNavigationService.selectedRecord.packaging.push(newNode);
    this.logger.error('*** added node to list ***');
  }

  public onSetPackageUnitDescriptionsClicked() {
    this.logger.error('*** onSetPackageUnitDescriptionsClicked clicked ***');
    const packagingModel = this.abiRecordNavigationService.selectedRecord.packaging;
    this.abiUtilityService.setAllPackageUnitDescriptions(packagingModel,
      this.abiRecordNavigationService.selectedRecord.netContentQuantity,
      this.abiRecordNavigationService.selectedRecord.netContentText);
    const highestIndex = packagingModel.length - 1;
    const highestLevelEntry = packagingModel[highestIndex];
    this.abiRecordNavigationService.selectedRecord.packagingDescription = highestLevelEntry.packageUnitDescription;
  }

  public onDeletePackagingButtonClicked(index) {
    this.logger.error('*** onDeletePackagingButtonClicked clicked ***');
    this.packagingIndexToDelete = index;
    this.showDeletePackagingConfirmation = true;

    window.scroll(0, 0);
  }

  public onDeletePackagingConfirmClicked() {
    this.logger.error('*** onDeletePackagingConfirmClicked clicked ***');
    this.abiRecordNavigationService.selectedRecord.packaging.splice(this.packagingIndexToDelete, 1);
    this.packagingIndexToDelete = -1;
    this.showDeletePackagingConfirmation = false;
  }

  public onDeletePackagingCancelClicked() {
    this.logger.error('*** onDeletePackagingCancelClicked clicked ***');
    this.packagingIndexToDelete = -1;
    this.showDeletePackagingConfirmation = false;
  }

  public updatePackageUnitText(packaging, unitValue: string): void {
    packaging.packageUnitText = this.abiDropDownListsService.packageUnitList.find(unit => unit.ansiPackUnit === unitValue).packText;
  }

  public updateSuggestedPackageUnitDescrText(): void {
    this.packageUnitDescrComponents.forEach(comp => {
      comp.updateSuggestedPackageUnitDescrText();
    });
  }

}
