import {Component, Input, OnInit} from '@angular/core';

@Component({
  selector: 'lc-expand-collapse',
  templateUrl: './lc-expand-collapse.component.html',
  styleUrls: ['lc-expand-collapse.component.scss']
})
export class LcExpandCollapseComponent implements OnInit {

  @Input() public collapsed: boolean = false;
  @Input() public headerTitle: string;
  @Input() public id: string;
  @Input() public isPrimaryHeader: boolean = true;
  @Input() public isSideNav: boolean;
  @Input() public _classes: string;

  constructor() { }

  public ngOnInit() {
  }

}
