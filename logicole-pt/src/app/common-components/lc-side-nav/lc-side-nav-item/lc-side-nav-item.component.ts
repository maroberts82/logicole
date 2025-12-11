import {Component, Input, OnInit} from '@angular/core';
import {SideNavItem} from '../models/side-nav-item';

@Component({
  selector: 'lc-side-nav-item',
  templateUrl: './lc-side-nav-item.component.html'
})
export class LcSideNavItemComponent implements OnInit {

  @Input()
  public navItem: SideNavItem;
  public hasChildren: boolean;
  public collapsed: boolean;

  constructor() {
  }

  public ngOnInit(): void {
    this.hasChildren = !!this.navItem.items;
    this.collapsed = this.navItem.collapsed;
  }

  public toggleCollapse(): void {
    this.collapsed = !this.collapsed;
  }

}
