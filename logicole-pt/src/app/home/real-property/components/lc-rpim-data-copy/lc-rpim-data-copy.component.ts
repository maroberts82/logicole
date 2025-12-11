import { Component, Input } from '@angular/core';

@Component({
  selector: 'lc-rpim-data-copy',
  templateUrl: './lc-rpim-data-copy.component.html'
})
export class LcRpimDataCopyComponent {

  @Input() public popoverText: string = '';
  @Input() public element: string = '';

  constructor() { }

}
