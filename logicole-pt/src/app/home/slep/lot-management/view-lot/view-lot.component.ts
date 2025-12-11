import {Component, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '@lc-services/*';
import {LotManagementApiService} from '../services/lot-management-api.service';
import {SlepLot} from '../../models/slep-lot';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'app-view-lot',
  templateUrl: './view-lot.component.html'
})
export class ViewLotComponent implements OnInit {

  private transitionParams: any;

  public slepLot: SlepLot = new SlepLot();

  constructor(private lotManagementApiService: LotManagementApiService,
              private stateNavigationService: StateNavigationService,
              private transition: Transition) {
  }

  public ngOnInit(): void {

    this.transitionParams = this.transition.params();
    const slepLot = this.transitionParams.slepLot;

    if (slepLot) {
      this.lotManagementApiService.getLotNumberDetails(slepLot.nsn, slepLot.lotNum).subscribe(
        result => {
          this.slepLot = result;
        }
      );
    }
  }

  public goToLotManagement(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_LOT_MANAGEMENT, null, true);
  }
}
