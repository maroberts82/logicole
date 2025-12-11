import {Component, OnInit} from '@angular/core';
import {Transition} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {EquipmentRecordPaginationService} from '../../services/equipment-record-pagination.service';

@Component({
  selector: 'lc-details-pagination',
  templateUrl: './details-pagination.component.html'
})
export class DetailsPaginationComponent implements OnInit {

  public maxPagingOptionsToShow: number = 5;
  public detailsStateName: string;
  public recordParams: Array<any>;
  public recordParamsToShow: Array<any>;
  public recordParamsToLeft: boolean;
  public recordParamsToRight: boolean;
  public currentIndex: number;
  public firstRecordParams: any;
  public previousRecordParams: any;
  public nextRecordParams: any;
  public lastRecordParams: any;
  public loadMoreLeftRecordParams: any;
  public loadMoreRightRecordParams: any;

  constructor(private equipmentRecordPaginationService: EquipmentRecordPaginationService, private transition: Transition) {
  }

  public ngOnInit(): void {
    this.detailsStateName = RouteConstants.EQUIPMENT_RECORD_DETAILS.name;
    this.recordParams = this.equipmentRecordPaginationService.getRecordParams();
    this.currentIndex = this.recordParams.findIndex(r => r.dodaac === this.transition.params().dodaac && r.meId === parseInt(this.transition.params().meId, 10));
    this.recordParamsToShow = this.getRecordParamsToShow();
    this.recordParamsToLeft = this.isRecordParamsToLeft();
    this.recordParamsToRight = this.isRecordParamsToRight();
    this.firstRecordParams = this.getFirstRecordParams();
    this.previousRecordParams = this.getPreviousRecordParams();
    this.nextRecordParams = this.getNextRecordParams();
    this.lastRecordParams = this.getLastRecordParams();
    this.loadMoreLeftRecordParams = this.getMoreLeftRecordParams();
    this.loadMoreRightRecordParams = this.getMoreRightRecordParams();
  }

  private getRecordParamsToShow(): Array<any> {
    let indexToStart: number = 0;
    let indexToEnd: number;
    if (this.currentIndex < this.maxPagingOptionsToShow) {
      indexToEnd = indexToStart + this.maxPagingOptionsToShow;
    } else if (this.currentIndex + this.maxPagingOptionsToShow > this.recordParams.length - 1) {
      indexToEnd = this.recordParams.length;
      indexToStart = indexToEnd - this.maxPagingOptionsToShow;
    } else {
      indexToStart = this.currentIndex - this.currentIndex % this.maxPagingOptionsToShow;
      indexToEnd = indexToStart + this.maxPagingOptionsToShow;
    }
    return this.recordParams.slice(indexToStart, indexToEnd);
  }

  private isRecordParamsToLeft(): boolean {
    return this.currentIndex >= this.maxPagingOptionsToShow;
  }

  private isRecordParamsToRight(): boolean {
    return this.currentIndex + this.maxPagingOptionsToShow < this.recordParams.length;
  }

  private getFirstRecordParams(): any {
    return this.recordParams[0];
  }

  private getPreviousRecordParams(): any {
    const previousIndex = this.currentIndex === 0 ? 0 : this.currentIndex - 1;
    return this.recordParams[previousIndex];
  }

  private getNextRecordParams(): any {
    const nextIndex = this.currentIndex === this.recordParams.length - 1 ? this.currentIndex : this.currentIndex + 1;
    return this.recordParams[nextIndex];
  }

  private getLastRecordParams(): any {
    return this.recordParams[this.recordParams.length - 1];
  }

  private getMoreLeftRecordParams(): any {
    return this.recordParams[this.currentIndex - this.maxPagingOptionsToShow];
  }

  private getMoreRightRecordParams(): any {
    return this.recordParams[this.currentIndex + this.maxPagingOptionsToShow];
  }

  public findIndex(recordParam: any): number {
    return this.recordParams.findIndex(r => r.dodaac === recordParam.dodaac && r.meId === recordParam.meId);
  }

}
