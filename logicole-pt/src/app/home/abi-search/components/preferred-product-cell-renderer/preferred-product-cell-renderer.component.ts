import {Component, EventEmitter, Input, Output} from '@angular/core';
import {AbiProduct} from '../../models/abi-product';

@Component({
  selector: 'lc-preferred-product-cell-renderer',
  templateUrl: './preferred-product-cell-renderer.component.html'
})
export class PreferredProductCellRendererComponent {

  @Input()
  public index: number;
  @Input()
  public record: AbiProduct;
  @Output()
  public viewPreferredProductClicked: EventEmitter<AbiProduct> = new EventEmitter<AbiProduct>();

  constructor() {
  }

  public viewPreferredProduct(): void {
    this.viewPreferredProductClicked.emit(this.record);
  }
}
