import {Component, EventEmitter, Input, Output} from '@angular/core';
import {AbiProduct} from '../../models/abi-product';

@Component({
  selector: 'lc-related-sites-cell-renderer',
  templateUrl: './related-sites-cell-renderer.component.html'
})
export class RelatedSitesCellRendererComponent {

  @Input()
  public index: number;
  @Input()
  public record: AbiProduct;
  @Output()
  public viewRelatedSiteRecordsClicked: EventEmitter<AbiProduct> = new EventEmitter<AbiProduct>();

  constructor() {
  }

  public viewRelatedSiteRecords(): void {
    this.viewRelatedSiteRecordsClicked.emit(this.record);
  }

}
