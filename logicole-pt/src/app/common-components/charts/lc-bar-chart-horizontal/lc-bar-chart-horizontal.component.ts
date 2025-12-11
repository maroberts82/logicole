import {Component, OnInit} from '@angular/core';
import {LcChartBase} from '../lc-chart-base';
import {ChartData1dModel} from '../models/chart-data-1d.model';

@Component({
  selector: 'lc-bar-chart-horizontal',
  templateUrl: './lc-bar-chart-horizontal.component.html'
})
export class LcBarChartHorizontalComponent extends LcChartBase<ChartData1dModel> implements OnInit {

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
