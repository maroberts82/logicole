import {Component, Input, OnInit} from '@angular/core';
import {UtilService} from '../../../../../services/util.service';
import {Attachment} from '@lc-app-models';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-join-product-documentation-list-picker',
  templateUrl: './join-product-documentation-list-picker.component.html'
})
export class JoinProductDocumentationListPickerComponent implements OnInit {

  @Input()
  public pdlpId: string;
  @Input()
  public pdlpLabel: string;
  @Input()
  public pdlpDestinationModel: any;
  @Input()
  public pdlpSourceModelList: any[];
  @Input()
  public pdlpPropertyName: string;
  public leftList: Array<any> = [];
  public rightList: Array<any> = [];
  public leftSelectedItems: Array<string> = [];
  public rightSelectedItems: Array<string> = [];
  public valueToAdd: string;
  public displayMode: string = null;
  public productDocument: any = null;
  public attachments: Attachment[] = [];
  public maxUploadSize: number;

  constructor(public abiDropDownListsService: DropDownListsApiService,
              private utilService: UtilService,
              private fileManagerService: FileManagerService) {
  }

  public ngOnInit(): void {
    this.initializeLeftList();
    this.initializeRightList();
    this.fileManagerService.getMaxPostSize().subscribe((result) => {
      this.maxUploadSize = result;
    });
  }

  private initializeLeftList() {
    this.leftList = [];
    if ((this.pdlpDestinationModel !== null) && (this.pdlpDestinationModel !== undefined)) {
      const sourceList = this.pdlpDestinationModel[this.pdlpPropertyName];
      if ((sourceList !== null) && (sourceList !== undefined)) {
        for (let i = 0; i < sourceList.length; i++) {
          const value = sourceList[i];
          if ((!this.listContainsStringValue(this.leftList, value)) &&
            (!this.listContainsStringValue(this.rightList, value)) &&
            (!this.isObjectNotNullOrUndefined(value))) {
            this.leftList.push(value);
          }
        }
      }
    }
  }

  private initializeRightList() {
    this.rightList = [];
    if ((this.pdlpSourceModelList !== null) && (this.pdlpSourceModelList !== undefined)) {
      for (let i = 0; i < this.pdlpSourceModelList.length; i++) {
        const model = this.pdlpSourceModelList[i];
        const sourceList = model[this.pdlpPropertyName];
        if ((sourceList !== null) && (sourceList !== undefined)) {
          for (let j = 0; j < sourceList.length; j++) {
            const value = sourceList[j];
            if ((!this.listContainsStringValue(this.leftList, value)) &&
              (!this.listContainsStringValue(this.rightList, value)) &&
              (!this.isObjectNotNullOrUndefined(value))) {
              this.rightList.push(value);
            }
          }
        }
      }
    }
  }

  public getPropertyText(record) {
    return record[this.pdlpPropertyName];
  }

  private listContainsStringValue(list: Array<string>, stringValue: string): boolean {
    let listContainsStringValue: boolean = false;
    for (let i = 0; i < list.length; i++) {
      if (list[i] === stringValue) {
        listContainsStringValue = true;
        break;
      }
    }
    return listContainsStringValue;
  }

  public moveSelectedRight(): void {
    for (let i = this.leftSelectedItems.length - 1; i >= 0; i--) {
      const listIndex = this.leftSelectedItems[i];
      this.rightList.splice(this.rightList.length, 0, this.leftList[listIndex]);
      this.leftList.splice(Number(listIndex), 1);
    }
    this.sort(this.rightList);
    this.updateDestinationModel();
  }

  public moveSelectedLeft(): void {
    for (let i = this.rightSelectedItems.length - 1; i >= 0; i--) {
      const listIndex = this.rightSelectedItems[i];
      this.leftList.splice(this.leftList.length, 0, this.rightList[listIndex]);
      this.rightList.splice(Number(listIndex), 1);
    }
    this.sort(this.leftList);
    this.updateDestinationModel();
  }

  public moveAllRight(): void {
    for (let i = 0; i < this.leftList.length; i++) {
      const value = this.leftList[i];
      this.rightList.push(value);
    }
    this.leftList = [];
    this.sort(this.rightList);
    this.updateDestinationModel();
  }

  public moveAllLeft(): void {
    for (let i = 0; i < this.rightList.length; i++) {
      const value = this.rightList[i];
      this.leftList.push(value);
    }
    this.rightList = [];
    this.sort(this.leftList);
    this.updateDestinationModel();
  }

  private sort(listObject: Array<any>) {
    listObject.sort((left, right) => {
      return (left.fileName.localeCompare(right.fileName));
    });
  }

  private updateDestinationModel(): void {
    this.pdlpDestinationModel[this.pdlpPropertyName] = [];
    for (let i = 0; i < this.leftList.length; i++) {
      const value = this.leftList[i];
      if (!this.isObjectNotNullOrUndefined(value)) {
        this.pdlpDestinationModel[this.pdlpPropertyName].push(value);
      }
    }
  }

  private isObjectNotNullOrUndefined(value: any): boolean {
    let isObjectNotNullOrUndefined: boolean = false;
    if ((value === null) || (value === undefined) || (value === 'undefined')) {
      isObjectNotNullOrUndefined = true;
    }
    return isObjectNotNullOrUndefined;
  }

  public addValueToLeftList() {
    this.displayMode = 'add';
  }

  public editSelectedLeftListValue() {
    this.displayMode = 'update';
    const selectedItem = this.leftList[this.leftSelectedItems[0]];
    this.productDocument = {
      'documentType': selectedItem.documentType,
      'documentName': selectedItem.documentName,
      'fileName': selectedItem.fileName,
      'documentURL': selectedItem.documentURL,
    };
  }

  public onConfirmUpdateButtonClicked() {
    this.displayMode = null;
    const selectedItem = this.leftList[this.leftSelectedItems[0]];
    selectedItem.documentType = this.productDocument.documentType;
    selectedItem.documentName = this.productDocument.documentName;
    selectedItem.fileName = this.productDocument.fileName;
    selectedItem.documentURL = this.productDocument.documentURL;
    this.productDocument = null;
    this.sort(this.leftList);
    this.updateDestinationModel();
  }

  public onCancelUpdateButtonClicked() {
    this.displayMode = null;
  }

  public getListBoxText(piObject) {
    let result = piObject.documentName;
    if (!this.utilService.isNullOrEmpty(piObject.documentType)) {
      result = result + ' (' + piObject.documentType + ')';
    }
    return result;
  }

  public onUploadCompleted(response: any): void {
    const uploadedFile = response.fileRef;
    const newItem = {
      'documentName': uploadedFile.uploadedFileName,
      'fileName': uploadedFile.uploadedFileName,
      'documentType': '',
      'documentURL': uploadedFile.fileId,
    };
    this.leftList.push(newItem);
    this.sort(this.leftList);
    this.updateDestinationModel();
  }

}
