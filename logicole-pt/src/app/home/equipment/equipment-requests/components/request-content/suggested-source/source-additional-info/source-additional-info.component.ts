import {Component, Input} from '@angular/core';
import {SuggestedSourceItem} from '../../../../models/suggested-source-item.model';

@Component({
  selector: 'lc-source-additional-info',
  templateUrl: './source-additional-info.component.html'
})
export class SourceAdditionalInfoComponent {

  @Input() public source: SuggestedSourceItem;
  @Input() public index: number;

  public collapsed = true;
  public minDate: Date = new Date();

  constructor() {
    this.minDate.setDate(this.minDate.getDate() + 1);
  }

}
