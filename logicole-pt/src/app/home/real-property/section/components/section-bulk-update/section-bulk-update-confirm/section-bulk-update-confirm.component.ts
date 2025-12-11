import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {SectionService} from '../../../../services/section.service';
import {SectionBulkUpdateService} from '../../../../services/section-bulk-update.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-section-bulk-update-confirm',
  templateUrl: './section-bulk-update-confirm.component.html',
  styles: []
})
export class SectionBulkUpdateConfirmComponent implements OnInit {
  @ViewChild('fieldsWrapper', {static: true})
  public fieldsWrapperComponent: LcDataWrapperComponent;
  public fieldsWrapperSettings: LcDataWrapperSettings = {
    id: 'fieldsWrapper',
    title: 'Selected Fields for Bulk Update',
    showRefresh: false,
    isInnerObject: true
  };

  @ViewChild('sectionsWrapper', {static: true})
  public sectionsWrapperComponent: LcDataWrapperComponent;
  public sectionsWrapperSettings: LcDataWrapperSettings = {
    id: 'sectionsWrapper',
    title: 'Selected Sections for Bulk Update',
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: false,
    isInnerObject: true
  };

  public sectionsPagingSelections: Array<number> = [25, 50, 100, 200, 500];


  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public sectionService: SectionService,
              public sectionBulkUpdateService: SectionBulkUpdateService,
              private permissionService: PermissionService) { }

  public ngOnInit() {
    if (!this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_BULK_UPDATE_CONFIRM)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SECTION_MANAGEMENT);
    } else {
      this.sectionBulkUpdateService.setSectionBulkUpdateConfirmHeaderText();
    }
  }

  public goBack() {
    this.navigationService.back();
  }
}
