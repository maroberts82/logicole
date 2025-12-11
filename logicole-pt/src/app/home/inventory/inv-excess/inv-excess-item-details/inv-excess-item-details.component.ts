import {Component, Input, OnInit} from '@angular/core';
import {InvExcessService} from '../../services/inv-excess.service';
import {InvPotentialExcess} from '../../models/inv-potential-excess.model';
import {InvExcess} from '../../models/inv-excess.model';

@Component({
  selector: 'lc-inv-excess-item-details',
  templateUrl: './inv-excess-item-details.component.html',
  styles: []
})
export class InvExcessItemDetailsComponent implements OnInit {

  @Input() public excessType: string = 'DEFAULT';

  public selectedExcessItem: InvExcess;
  public selectedPotentialExcessItem: InvPotentialExcess;

  public collapseExcessReportItemDetailsIsOpen: boolean = true;

  constructor(private invExcessService: InvExcessService) {
  }

  public ngOnInit() {
    if (this.excessType === 'REPORT') {
      this.selectedPotentialExcessItem = this.invExcessService.getSelectedPotentialExcessItem();
    } else if (this.excessType === 'REQUEST') {
      this.selectedExcessItem = this.invExcessService.getSelectedExcessRequestItem();
    } else {
      this.selectedPotentialExcessItem = this.invExcessService.getSelectedPotentialExcessItem();
    }
  }
}
