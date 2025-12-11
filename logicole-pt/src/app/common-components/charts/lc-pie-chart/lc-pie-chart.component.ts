import {Component, EventEmitter, Input, OnInit} from '@angular/core';

@Component({
  selector: 'lc-pie-chart-new',
  templateUrl: './lc-pie-chart.component.html'
})
export class LcPieChartComponent implements OnInit {

  public chartClicked: EventEmitter<any> = new EventEmitter();

  @Input()
  public headerLabel: string;

  @Input()
  public view: any[];

  @Input()
  public chartData: any[];

  @Input()
  public colorScheme: Array<string> = [];

  @Input()
  public useColorGradient: boolean;

  @Input()
  public showLegend: boolean;

  @Input()
  public showLabels: boolean;

  @Input()
  public explodeSlices: boolean;

  @Input()
  public displayDoughnut: boolean;

  @Input()
  public legendPosition: string;

  @Input()
  public maxLabelLength: number;

  constructor() { }

  public ngOnInit() {
  }

  public onSelectChart(data) {
    this.chartClicked.emit(data);
  }

  public explode() {
    this.explodeSlices = !this.explodeSlices;
  }
}
