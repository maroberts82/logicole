import {Component} from '@angular/core';
import {CollectionValidationResult} from '../../../models/collection-validation-result.model';
import {LoggerService} from '@lc-logger-service';
import {AbiCollectionManagerApiService} from '../../../services/abi-collection-manager-api.service';
import {NotificationService, StateNavigationService} from '../../../../../../services/core';

@Component({
  selector: 'lc-data-collection',
  templateUrl: './data-collection.component.html'
})
export class DataCollectionComponent {

  public validationResult: CollectionValidationResult = null;

  constructor(private logger: LoggerService,
              public abiCollectionManagerService: AbiCollectionManagerApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
  }

  public getCollectionRowPropertiesToEdit(): Array<string> {
    const propertyList: Array<string> = [];
    for (let i = 0; i < this.abiCollectionManagerService.selectedCollectionInfo.columns.length; i++) {
      const propname = this.abiCollectionManagerService.selectedCollectionInfo.columns[i].columnName;
      propertyList.push(propname);
    }
    return propertyList;
  }

  public isReadonlyProperty(propertyName: string): boolean {
    let isReadOnlyProperty: boolean = false;
    switch (propertyName) {
      case 'id':
      case 'allowDelete':
        isReadOnlyProperty = true;
        break;
      default:
        isReadOnlyProperty = false;
        break;
    }
    return isReadOnlyProperty;
  }

  public onCollectionEditSaveClicked(): void {
    this.abiCollectionManagerService.validateBeforeUpsert(this.abiCollectionManagerService.selectedCollectionName,
      this.abiCollectionManagerService.collectionRowBeingEdited).subscribe(response => {
      this.validationResult = response;
      if (this.isValid()) {
        this.upsertRecord();
      }
    });
  }

  private upsertRecord(): void {
    this.abiCollectionManagerService.upsertCollectionRecord(this.abiCollectionManagerService.selectedCollectionName, this.abiCollectionManagerService.collectionRowBeingEdited).subscribe(() => {
      this.abiCollectionManagerService.refreshDataCollections = true;
      this.notificationService.successMsg('Changes were saved successfully.');
      this.navigationService.back();
    });
  }

  public onCollectionEditGoBackClicked(): void {
    this.navigationService.back();
  }

  public showValidationErrors(): boolean {
    return this.validationResult !== null && this.isValid() === false;
  }

  private isValid(): boolean {

      if ( this.validationResult.validationMessages === null || ! (this.validationResult.validationMessages.length === 0)  ) {
        return false;
      } else {
        return true;
      }
  }


}
