import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';

@Component({
  selector: 'lc-dashboard-badge',
  templateUrl: './lc-dashboard-badge.component.html',
  styleUrls: ['./lc-dashboard-badge.component.scss']
})
export class LcDashboardBadgeComponent implements OnInit {

  @Input() public textValue: string;
  @Input() public numberValue: number;
  @Input() public useLink: boolean;

  @Output() public linkClicked = new EventEmitter();

  constructor() { }

  public ngOnInit() {
  }

  public isZero(val: number){
    let returnVal: boolean = false;
    if (!val || val === 0){
      returnVal = true;
    }
    return returnVal;
  }

  public emitClick(event): void {
    event.preventDefault();
    this.linkClicked.emit();
  }

}
