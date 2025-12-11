import {Component, Input, OnInit} from '@angular/core';
import {Discrepancy} from '../../../../models/discrepancy.model';
import {DiscrepancyDistribution} from '../../../../models/discrepancy-distribution.model';

@Component({
  selector: 'lc-discrepancy-distributions',
  templateUrl: './discrepancy-distributions.component.html'
})
export class DiscrepancyDistributionsComponent implements OnInit {

  @Input() public distributions: Array<DiscrepancyDistribution>;
  @Input() public isEditMode: boolean;

  constructor() { }

  public ngOnInit(): void {
  }

}
