import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {IdData} from '../../models/id-data.model';
import {PageChangedEvent} from 'ngx-bootstrap/pagination';

@Component({
  selector: 'lc-detail-data-pager',
  templateUrl: './lc-detail-data-pager.component.html',
})
export class LcDetailDataPagerComponent<T extends IdData> implements OnInit {


  @Input() public orderedData: Map<number, T>;

  @Input() public selectedData: T;

  @Input() public pagerId: string;

  @Input() public title: string;

  @Input() public dataCount: number = 0;

  @Input() public displaySize: number = 5;

  @Output() public selectedDataChanged: EventEmitter<T> = new EventEmitter<T>();

  public currentIndex: number;



  constructor() {
  }

  public ngOnInit() {
    this.dataCount = this.orderedData.size;
    this.currentIndex = this.getCurrentKey();
  }

  public getCurrentKey() {
    const mapValue = this.selectedData;
    const currentFound = [...this.orderedData].find(([key, value]) => value.id === mapValue.id);
    let currentKey: number = 0;

    if (currentFound) {
      currentKey = currentFound[0];
    }

    return parseInt(currentKey.toString(), 10);
  }

  public pageChanged(event: PageChangedEvent): void {
    const nextItem = this.orderedData.get(event.page);
    if (nextItem) {
      this.selectedData = nextItem;
      this.currentIndex = event.page;
      this.selectedDataChanged.emit(this.selectedData);
    }
  }

}

