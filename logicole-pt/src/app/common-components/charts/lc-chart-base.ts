import {Directive, EventEmitter, Input, Output} from '@angular/core';

@Directive()
export abstract class LcChartBase<T> {


  // Chart Types
  // --------------
  // area-chart
  // bar-chart
  // bubble-chart
  // force-directed-graph
  // gauge
  // heat-map
  // line-chart
  // number-card
  // pie-chart
  // polar-chart
  // tree-map

  // ngx Chart Built In Color Sets
// assign to color scheme as a single quoted string value
// Ordinal
  // vivid
  // natural
  // cool
  // fire
  // flame
  // ocean
  // forest
  // horizon
  // neons
  // picnic
  // night
  // nightLights

// Continuous
//   solar
//   air
//   aqua


  @Output() public chartClicked: EventEmitter<T> = new EventEmitter();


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
  public showXAxis: boolean;

  @Input()
  public showYAxis: boolean;

  @Input()
  public showLegend: boolean;

  @Input()
  public showXAxisLabel: boolean;

  @Input()
  public showYAxisLabel: boolean;

  @Input()
  public xAxisLabel: string;

  @Input()
  public yAxisLabel: string;

  @Input()
  public autoScale: boolean;

  @Input()
  public legendPosition: string;

  @Input()
  public showGridLines: boolean;

  @Input()
  public legendTitle: string;


}
