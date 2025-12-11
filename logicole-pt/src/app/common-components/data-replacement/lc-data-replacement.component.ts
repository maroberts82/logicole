import { Component, Input } from '@angular/core';

@Component({
  selector: 'lc-data-replacement',
  templateUrl: './lc-data-replacement.component.html'
})
export class LcDataReplacementComponent {

  @Input() public isVisible: boolean = true;
  @Input() public popoverText: string = '';
  @Input() public label: string = '';

  constructor() { }

}
