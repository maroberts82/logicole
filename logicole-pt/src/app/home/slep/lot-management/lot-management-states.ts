import {RouteConstants} from '@lc-constants/*';
import {Ng2StateDeclaration} from '@uirouter/angular';
import {LotManagementComponent} from './lot-management.component';
import {AddLotComponent} from './add-lot/add-lot.component';
import {EditLotComponent} from './edit-lot/edit-lot.component';
import {ViewLotComponent} from './view-lot/view-lot.component';
import {ApproveDisapproveLotComponent} from './approve-disapprove-lot/approve-disapprove-lot.component';
import {BulkUpdateLotComponent} from './bulk-update-lot/bulk-update-lot.component';

export class LotManagementStates {

  public static SLEP_LOT_MANAGEMENT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_LOT_MANAGEMENT.url,
    name: RouteConstants.SLEP_LOT_MANAGEMENT.name,
    component: LotManagementComponent,
    data: {'route': RouteConstants.SLEP_LOT_MANAGEMENT}
  };
  public static SLEP_ADD_LOT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_ADD_LOT.url,
    name: RouteConstants.SLEP_ADD_LOT.name,
    component: AddLotComponent,
    data: {'route': RouteConstants.SLEP_ADD_LOT}
  };
  public static SLEP_EDIT_LOT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_EDIT_LOT.url,
    name: RouteConstants.SLEP_EDIT_LOT.name,
    component: EditLotComponent,
    data: {'route': RouteConstants.SLEP_EDIT_LOT},
    params: {
      'slepLot': null
    }
  };
  public static SLEP_VIEW_LOT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_VIEW_LOT.url,
    name: RouteConstants.SLEP_VIEW_LOT.name,
    component: ViewLotComponent,
    data: {'route': RouteConstants.SLEP_VIEW_LOT},
    params: {
      'slepLot': null
    }
  };
  public static SLEP_APPROVE_DISAPPROVE_LOT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_APPROVE_DISAPPROVE_LOT.url,
    name: RouteConstants.SLEP_APPROVE_DISAPPROVE_LOT.name,
    component: ApproveDisapproveLotComponent,
    data: {'route': RouteConstants.SLEP_APPROVE_DISAPPROVE_LOT},
    params: {
      'slepLot': null
    }
  };
  public static SLEP_BULK_UPDATE_LOT: Ng2StateDeclaration = {
    url: RouteConstants.SLEP_BULK_UPDATE_LOT.url,
    name: RouteConstants.SLEP_BULK_UPDATE_LOT.name,
    component: BulkUpdateLotComponent,
    data: {'route': RouteConstants.SLEP_BULK_UPDATE_LOT}
  };
}
