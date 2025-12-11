import {Component, Input, OnInit} from '@angular/core';
import {Floor} from 'app/home/real-property/space/models/floor.model';
import {FileManagerService} from '../../../services/file-manager.service';

@Component({
  selector: 'lc-floor-plan-information',
  templateUrl: './lc-floor-plan-information.component.html'
})
export class LcFloorPlanInformationComponent implements OnInit {

  @Input() public floor: Floor;

  constructor(public fileManagerService: FileManagerService) {
  }

  public ngOnInit() {
  }

  public getDrawingFileName(): string {
    let name: string = '';
    if (this.floor && this.floor.drawing && this.floor.drawing.fileRef) {
      name = this.floor.drawing.fileRef.uploadedFileName;
    }
    return name;
  }

  public getDrawingDescription(): string {
    let desc: string = '';
    if (this.floor && this.floor.drawing) {
      desc = this.floor.drawing.description;
    }
    return desc;
  }

  public getDrawingFileSize(): string {
    let size: string = '';
    if (this.floor && this.floor.drawing && this.floor.drawing.fileRef) {
      size = this.fileManagerService.formatBytes(this.floor.drawing.fileRef.fileSize);
    }
    return size;
  }

  public getUploadedDateTime(): Date {
    let dt: Date = null;
    if (this.floor && this.floor.drawing && this.floor.drawing.fileRef) {
      dt = this.floor.drawing.fileRef.uploadDateTime;
    }
    return dt;
  }

  public getUploadedByName(): string {
    let str: string = '';
    if (this.floor && this.floor.drawing && this.floor.drawing.fileRef) {
      str = this.floor.drawing.fileRef.uploadedByName;
    }
    return str;
  }

  public getUnitOfMeasure(): string {
    let str: string = '';
    if (this.floor) {
      str = this.floor.unitOfMeasure;
    }
    return str;
  }

  public showFloorPlanData(): boolean {
    let show: boolean = false;
    if (this.floor && this.floor.drawing) {
      show = true;
    }
    return show;
  }
}
