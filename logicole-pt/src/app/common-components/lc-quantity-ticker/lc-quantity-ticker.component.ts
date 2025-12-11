import {
  Component,
  EventEmitter,
  Input,
  OnInit,
  Output,
  OnChanges,
} from '@angular/core';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-quantity-ticker',
  templateUrl: 'lc-quantity-ticker.component.html',
  styleUrls: ['lc-quantity-ticker.component.scss']
})

export class LcQuantityTickerComponent implements OnInit, OnChanges {

  @Input() public index: string;
  @Input() public quantity: number;
  @Input() public customMax: number;
  @Input() public customMin: number;
  @Input() public idPrefix?: string;
  @Input() public ariaLabel: string;
  @Output() public quantityChange = new EventEmitter<number>();

  public data: number;
  public prefix?: string;
  public i: string;
  public min: number = 1;
  public max: number = 99999;

  constructor(private notificationService: NotificationService) { }

  public ngOnInit() {

    this.data = this.quantity;
    this.i = this.index;
    this.prefix = this.idPrefix === undefined ? this.i + '' : this.idPrefix.trim() + this.i;

    // if (this.customMax != null){
    //   this.max = this.customMax;
    // }
    //
    // if (this.customMin != null){
    //   this.min = this.customMin;
    // }
  }

  // This will update any changes to the min and max
  public ngOnChanges(changes) {
    if (changes.customMin && this.customMin !== this.min) {
      this.min = this.customMin;
    }
    if (changes.customMax && this.customMax !== this.max) {
      this.max = this.customMax;
    }
  }

  public emitChange() {
    if (this.quantity <= this.max && this.quantity >= this.min) {
      this.quantityChange.emit(this.quantity);
    } else {
      this.notificationService.errorMsg('Value must be between ' + this.min + ' and ' + this.max, 'Invalid Value');
    }
  }

  public addQuantity() {
    if (this.quantity < this.max) {
      this.quantity = this.quantity + 1;
      this.emitChange();
    }
  }

  public subtractQuantity(){
    if (this.quantity > this.min) {
      this.quantity = this.quantity - 1;
      this.emitChange();
    }
  }
}
