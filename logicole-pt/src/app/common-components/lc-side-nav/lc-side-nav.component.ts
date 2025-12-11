import {Component, Input} from '@angular/core';
import {SideNavItem} from './models/side-nav-item';

@Component({
  selector: 'lc-side-nav',
  templateUrl: './lc-side-nav.component.html'
})
export class LcSideNavComponent {

  @Input()
  public items: SideNavItem[];
  @Input() public classes: string;

  constructor() {
  }

}
