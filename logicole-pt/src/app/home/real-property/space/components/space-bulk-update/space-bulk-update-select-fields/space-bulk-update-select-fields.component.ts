import {Component, OnInit} from '@angular/core';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {SpaceService} from '../../../../services/space.service';
import {LoggerService} from '@lc-logger-service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';

@Component({
  selector: 'lc-space-bulk-update-select-fields',
  templateUrl: './space-bulk-update-select-fields.component.html',
  styles: []
})
export class SpaceBulkUpdateSelectFieldsComponent implements OnInit {

  public DETAILS: string = 'Details';
  public ATTRIBUTES: string = 'Attributes';
  public HAZARDS: string = 'Hazards';
  public SHARED_OCCUPANCY: string = 'Shared Occupancy';
  public ROOM_LOCATION: string = 'Room Location';
  public TAGS: string = 'Tags';
  public defaultBulkUpdateType: string = this.DETAILS;
  public selectedBulkUpdateType: string = '';
  public groupName: string = 'bulkUpdateType';

  public headerText: string = 'Bulk Update - Select Type and Field(s)';
  public selectBulkUpdateTypeText: string = 'Select Bulk Update Type';
  public selectBulkUpdateFieldsText: string = 'Select Bulk Update Field(s)';

  public isRadioButtonSelected: boolean = false;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public spaceService: SpaceService,
              public spaceBulkUpdateService: SpaceBulkUpdateService) {
  }

  public ngOnInit() {
    this.chooseType(this.defaultBulkUpdateType);
  }

  public chooseType(value: string) {
    this.isRadioButtonSelected = true;
    this.spaceBulkUpdateService.clearBulkUpdates();
    this.selectedBulkUpdateType = value;
  }

  public cancel() {
    this.isRadioButtonSelected = false;
    this.spaceBulkUpdateService.clearBulkUpdates();
  }

  public goBack() {
    this.navigationService.back();
  }

  public goToSpaceBulkUpdateConfirm() {
    if (this.spaceBulkUpdateService.verifyBulkUpdatesAreValid()) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_CONFIRM);
    }
  }
}
