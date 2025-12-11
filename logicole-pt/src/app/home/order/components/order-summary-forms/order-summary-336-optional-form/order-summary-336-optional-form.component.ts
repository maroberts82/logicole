import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {OrderItemsRecordForm} from '../../../models/order-items-record-form-model';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-order-summary-three-thirty-six-optional-form',
  templateUrl: './order-summary-336-optional-form.component.html',
  styleUrls: ['./order-summary-336-optional-form.component.scss']
})
export class OrderSummary336OptionalFormComponent implements OnInit {
  @Output()
  public loadComplete: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public totalNumberOfPages: number;
  @Input()
  public reportData: OrderItemsRecordForm[];
  public isLoadComplete: boolean;
  public readonly FONT_SIZE = 8;

  constructor(private utilService: UtilService) { }

  ngOnInit(): void {
    this.getItemDetailSectionHeight();
    this.loadForm();
  }

  private loadForm(): void {
    this.loadComplete.emit(true);
    this.isLoadComplete = true;
  }

  private getItemDetailSectionHeight(){
    if (!this.utilService.isNullOrUndefined(this.reportData)) {
      for (let i = 0; i < this.reportData.length; i++) {
        const numerOfItems = this.reportData[i].orderItems.length;
        const defaultHeight = 90;
        let reportItemSectionHeight = 900;
        switch (numerOfItems) {
          case 1:
            this.reportData[i].height = reportItemSectionHeight;
            break;
          case 2:
            this.reportData[i].height = reportItemSectionHeight - defaultHeight;
            break;
          case 3:
            this.reportData[i].height = reportItemSectionHeight - (defaultHeight*2);
            break;
          case 4:
            this.reportData[i].height = reportItemSectionHeight - (defaultHeight*3);
            break;
          case 5:
            this.reportData[i].height = reportItemSectionHeight - (defaultHeight*4);
            break;
          case 6:
            this.reportData[i].height = reportItemSectionHeight - (defaultHeight*5);
            break;
          case 7:
            this.reportData[i].height = reportItemSectionHeight - (defaultHeight*6);
            break;
          case 8:
            this.reportData[i].height = reportItemSectionHeight - (defaultHeight*7);
            break;
          case 9:
            this.reportData[i].height = reportItemSectionHeight - (defaultHeight*8);
            break;
          default:
            this.reportData[i].height = 80;
        }
      }
    }
  }
}
