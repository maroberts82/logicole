import {Component, Input, OnInit} from '@angular/core';
import {LcStatusSetting} from './models/lc-status-setting.model';

@Component({
  selector: 'lc-status-bar',
  templateUrl: './lc-status-bar.component.html'
})
export class LcStatusBarComponent implements OnInit {

  private static types = [
    {value: 'info', bgClass: 'bg-info'},
    {value: 'warning', bgClass: 'bg-warning'},
    {value: 'success', bgClass: 'bg-success'},
    {value: 'danger', bgClass: 'bg-danger'},
  ];

  @Input() public statusSettings: Array<LcStatusSetting>;

  constructor() {
  }

  public ngOnInit(): void {
  }

  public getWidth(value: number) {
    if (value) {
      return value.toString() + '%';
    } else {
      return '0%';
    }
  }

  public getClass(status: LcStatusSetting) {
    let _class: string = '';
    const typeFound = LcStatusBarComponent.types.find(type => type.value === status.type);

    if (typeFound) {
      _class += typeFound.bgClass;
    }

    if (status.striped) {
      _class += ' progress-bar-striped';
    }

    if (status.animated) {
      _class += ' progress-bar-animated';
    }

    if (status.bold) {
      _class += ' bold';
    }

    return _class;
  }
}
