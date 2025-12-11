import {Component, EventEmitter, Input, OnInit} from '@angular/core';
import {ChartData2dModel} from '../models/chart-data-2d.model';
import {LcChartBase} from '../lc-chart-base';

@Component({
  selector: 'lc-bar-chart-horizontal-2d',
  templateUrl: './lc-bar-chart-horizontal-2d.component.html',
})
export class LcBarChartHorizontal2dComponent extends LcChartBase<ChartData2dModel> implements OnInit {


  constructor() {
    super();
  }

  public ngOnInit() {
  }

  public onSelectChart(data) {
    this.chartClicked.emit(data);

  }

  public axisNumericFormatting(val) {
    if (val && val % 1 === 0) {
      return val.toLocaleString();
    } else {
      return 0;
    }
  }


}
