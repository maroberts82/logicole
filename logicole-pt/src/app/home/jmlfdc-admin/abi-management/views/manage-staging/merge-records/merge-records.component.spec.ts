import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MergeRecordsComponent} from './merge-records.component';
import {LoggerService} from '@lc-logger-service';
import {
  LcAttachmentsComponent,
  LcButtonComponent,
  LcDateInputComponent,
  LcLoadingIconComponent,
  LcReadonlyLabelValueComponent,
  LcSelectInputComponent,
  LcTextAreaInputComponent,
  LcTextInputComponent,
  LcTypeaheadComponent
} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {JoinDatePickerComponent} from '../../../components/join-date-picker/join-date-picker.component';
import {JoinDropDownListPickerComponent} from '../../../components/join-drop-down-list-picker/join-drop-down-list-picker.component';
import {JoinFileUploadListPickerComponent} from '../../../components/join-file-upload-list-picker/join-file-upload-list-picker.component';
import {JoinObjectPickerComponent} from '../../../components/join-object-picker/join-object-picker.component';
import {JoinPackagingDetailGridComponent} from '../../../components/join-packaging-detail-grid/join-packaging-detail-grid.component';
import {JoinPackagingListPickerComponent} from '../../../components/join-packaging-list-picker/join-packaging-list-picker.component';
import {JoinProductDocumentationListPickerComponent} from '../../../components/join-product-documentation-list-picker/join-product-documentation-list-picker.component';
import {JoinProductIdentifierListPickerComponent} from '../../../components/join-product-identifier-list-picker/join-product-identifier-list-picker.component';
import {JoinStringListPickerComponent} from '../../../components/join-string-list-picker/join-string-list-picker.component';
import {JoinStringPickerComponent} from '../../../components/join-string-picker/join-string-picker.component';
import {JoinTextAreaPickerComponent} from '../../../components/join-text-area-picker/join-text-area-picker.component';
import {JoinTypeaheadPickerComponent} from '../../../components/join-typeahead-picker/join-typeahead-picker.component';
import {AbiTypeaheadApiService} from '../../../services/abi-typeahead-api.service';
import {TaxonomyDataService} from '../../../services/taxonomy-data.service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {AbiStagingJoinManagementApiService} from '../../../services/abi-staging-join-management-api.service';
import {TaxonomyControlComponent} from '../../../components/taxonomy-control/taxonomy-control.component';
import {TaxonomyExplorerControlComponent} from '../../../components/taxonomy-control/taxonomy-explorer-control/taxonomy-explorer-control.component';
import {TaxonomySearchControlComponent} from '../../../components/taxonomy-control/taxonomy-search-control/taxonomy-search-control.component';
import {FileManagerService} from '../../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../../services/file-manager.service.mock';
import {AbiTypeaheadServiceMock} from '../../../services/abi-typeahead.service.mock';
import {TaxonomyDataServiceMock} from '../../../services/taxonomy-data.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {AttachmentFilterPipe} from '../../../../../../common-components/file-management/lc-attachments/lc-attachment-filter.pipe';
import {SectionFilterPipe} from '../../../../../../common-components/file-management/lc-attachments/lc-section-filter.pipe';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {EhrInternalApiServiceMock} from '../../../../ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../../ehr/services/ehr-internal-api.service';
import {OfferApiService} from '../../../../ehr/ehr-item-sync/services/offer-api.service';
import {OfferApiServiceMock} from '../../../../ehr/ehr-item-sync/services/offer-api.service.mock';
import {NgxUploaderModule} from 'ngx-uploader';
import {AbiStagingJoinManagementApiServiceMock} from '../../../services/abi-staging-join-management-api.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../../services/abi-staging-management-api.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('MergeRecordsComponent', () => {
  let component: MergeRecordsComponent;
  let fixture: ComponentFixture<MergeRecordsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxUploaderModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        MergeRecordsComponent,
        JoinDatePickerComponent,
        JoinDropDownListPickerComponent,
        JoinFileUploadListPickerComponent,
        JoinObjectPickerComponent,
        JoinPackagingDetailGridComponent,
        JoinPackagingListPickerComponent,
        JoinProductDocumentationListPickerComponent,
        JoinProductIdentifierListPickerComponent,
        JoinStringListPickerComponent,
        JoinStringPickerComponent,
        JoinTextAreaPickerComponent,
        JoinTypeaheadPickerComponent,
        TaxonomyControlComponent,
        TaxonomyExplorerControlComponent,
        TaxonomySearchControlComponent,
        LcButtonComponent,
        LcTextInputComponent,
        LcDateInputComponent,
        LcSelectInputComponent,
        LcAttachmentsComponent,
        LcReadonlyLabelValueComponent,
        LcTextAreaInputComponent,
        LcTypeaheadComponent,
        LcLoadingIconComponent,
        AttachmentFilterPipe,
        SectionFilterPipe
      ],
      providers: [
        LoggerService,
        AbiRecordNavigationService,
        AbiSelectedRowsService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: AbiStagingJoinManagementApiService, useClass: AbiStagingJoinManagementApiServiceMock},

        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: TaxonomyDataService, useClass: TaxonomyDataServiceMock},
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: OfferApiService, useClass: OfferApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiStagingJoinManagementService = TestBed.inject(AbiStagingJoinManagementApiService);
    abiStagingJoinManagementService.joinStagingRecordsState = {
      masterRecord: {recordIdentifier: 'A'},
      joinCandidates: [{recordIdentifier: 'A'}, {recordIdentifier: 'B'}]
    };
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MergeRecordsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
