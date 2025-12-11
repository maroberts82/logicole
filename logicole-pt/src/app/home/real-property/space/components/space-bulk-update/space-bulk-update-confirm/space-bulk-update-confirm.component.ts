import {Component, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {LoggerService} from '@lc-logger-service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {SpaceService} from '../../../../services/space.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-space-bulk-update-confirm',
  templateUrl: './space-bulk-update-confirm.component.html',
  styles: []
})
export class SpaceBulkUpdateConfirmComponent implements OnInit {
  @ViewChild('fieldsWrapper', {static: true})
  public fieldsWrapperComponent: LcDataWrapperComponent;
  public fieldsWrapperSettings: LcDataWrapperSettings = {
    id: 'fieldsWrapper',
    title: 'Selected Fields for Bulk Update',
    showRefresh: false,
    isInnerObject: true
  };

  @ViewChild('roomsWrapper', {static: true})
  public roomsWrapperComponent: LcDataWrapperComponent;
  public roomsWrapperSettings: LcDataWrapperSettings = {
    id: 'roomsWrapper',
    title: 'Selected Rooms for Bulk Update',
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: false,
    isInnerObject: true
  };

  public roomsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public spaceService: SpaceService,
              public spaceBulkUpdateService: SpaceBulkUpdateService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    if (!this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_CONFIRM)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT);
    } else {
      this.spaceBulkUpdateService.setSpaceBulkUpdateConfirmHeaderText();
      this.spaceBulkUpdateService.reorderSelectedRooms();
    }
  }

  public goBack() {
    this.navigationService.back();
  }
}
