import {Component, Input, OnInit} from '@angular/core';
import {UtilService} from '../../../../../services/util.service';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {Attachment} from '@lc-app-models';

@Component({
  selector: 'lc-join-file-upload-list-picker',
  templateUrl: './join-file-upload-list-picker.component.html'
})
export class JoinFileUploadListPickerComponent implements OnInit {

  @Input()
  public fulId: string;
  @Input()
  public fulLabel: string;
  @Input()
  public fulDestinationModel: any;
  @Input()
  public fulSourceModelList: any[];
  @Input()
  public fulPropertyName: string;
  public leftList: Array<string> = [];
  public rightList: Array<string> = [];
  public leftSelectedItems: Array<string> = [];
  public rightSelectedItems: Array<string> = [];
  public showUploadControl: boolean = false;
  public maxUploadSize: number;
  public attachments: Attachment[] = [];

  constructor(private utilService: UtilService,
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
    if ((this.fulDestinationModel !== null) && (this.fulDestinationModel !== undefined)) {
      const sourceList = this.fulDestinationModel[this.fulPropertyName];
      if ((sourceList !== null) && (sourceList !== undefined)) {
        for (let i = 0; i < sourceList.length; i++) {
          const value = sourceList[i];
          if ((!this.listContainsStringValue(this.leftList, value)) &&
            (!this.listContainsStringValue(this.rightList, value)) &&
            (!this.utilService.isNullOrEmpty(value))) {
            this.leftList.push(value);
          }
        }
      }
    }
  }

  private initializeRightList() {
    this.rightList = [];
    if ((this.fulSourceModelList !== null) && (this.fulSourceModelList !== undefined)) {
      for (let i = 0; i < this.fulSourceModelList.length; i++) {
        const model = this.fulSourceModelList[i];
        const sourceList = model[this.fulPropertyName];
        if ((sourceList !== null) && (sourceList !== undefined)) {
          for (let j = 0; j < sourceList.length; j++) {
            const value = sourceList[j];
            if ((!this.listContainsStringValue(this.leftList, value)) &&
              (!this.listContainsStringValue(this.rightList, value)) &&
              (!this.utilService.isNullOrEmpty(value))) {
              this.rightList.push(value);
            }
          }
        }
      }
    }
  }

  public getPropertyText(record) {
    return record[this.fulPropertyName];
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
    this.rightList.sort((left, right) => {
      return (left.localeCompare(right));
    });
    this.updateDestinationModel();
  }

  public moveSelectedLeft(): void {
    for (let i = this.rightSelectedItems.length - 1; i >= 0; i--) {
      const listIndex = this.rightSelectedItems[i];
      this.leftList.splice(this.leftList.length, 0, this.rightList[listIndex]);
      this.rightList.splice(Number(listIndex), 1);
    }
    this.leftList.sort((left, right) => {
      return (left.localeCompare(right));
    });
    this.updateDestinationModel();
  }

  public moveAllRight(): void {
    for (let i = 0; i < this.leftList.length; i++) {
      const value = this.leftList[i];
      this.rightList.push(value);
    }
    this.leftList = [];
    this.rightList.sort((left, right) => {
      return (left.localeCompare(right));
    });
    this.updateDestinationModel();
  }

  public moveAllLeft(): void {
    for (let i = 0; i < this.rightList.length; i++) {
      const value = this.rightList[i];
      this.leftList.push(value);
    }
    this.rightList = [];
    this.leftList.sort((left, right) => {
      return (left.localeCompare(right));
    });
    this.updateDestinationModel();
  }

  private updateDestinationModel(): void {
    this.fulDestinationModel[this.fulPropertyName] = [];
    for (let i = 0; i < this.leftList.length; i++) {
      const value = this.leftList[i];
      if (!this.utilService.isNullOrEmpty(value)) {
        this.fulDestinationModel[this.fulPropertyName].push(value);
      }
    }
  }

  public onUploadImageClicked() {
    this.showUploadControl = true;
  }

  public removeAttachment(attachment) {
  }

  public saveAttachment(attachment) {
  }

  public addAttachment(response: any): void {
    const value = response.fileRef.fileId;
    this.leftList.push(value);
    this.leftList.sort((left, right) => {
      return (left.localeCompare(right));
    });
    this.updateDestinationModel();
    this.attachments.push(response);
  }

}
