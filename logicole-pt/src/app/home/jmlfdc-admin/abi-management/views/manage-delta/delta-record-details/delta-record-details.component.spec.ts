import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DeltaRecordDetailsComponent} from './delta-record-details.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {AbiTypeaheadApiService} from '../../../services/abi-typeahead-api.service';
import {AbiTypeaheadServiceMock} from '../../../services/abi-typeahead.service.mock';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiDeltaManagementApiService} from '../../../services/abi-delta-management-api.service';
import {DeltaUpdatePackagingDetailsTableComponent} from '../../../components/delta-update-packaging-details-table/delta-update-packaging-details-table.component';
import {DeltaUpdateNumberComponent} from '../../../components/delta-update-number/delta-update-number.component';
import {DeltaUpdateObjectComponent} from '../../../components/delta-update-object/delta-update-object.component';
import {DeltaUpdateOverriddenFieldsComponent} from '../../../components/delta-update-overridden-fields/delta-update-overridden-fields.component';
import {DeltaUpdatePackagingComponent} from '../../../components/delta-update-packaging/delta-update-packaging.component';
import {DeltaUpdateStringComponent} from '../../../components/delta-update-string/delta-update-string.component';
import {DeltaUpdateStringListComponent} from '../../../components/delta-update-string-list/delta-update-string-list.component';
import {AbiCatalogStagingRecord} from '../../../models/abi-catalog-staging-record.model';
import {EhrItemWarningComponent} from '../../../components/ehr-item-warning/ehr-item-warning.component';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {EhrInternalApiService} from '../../../../ehr/services/ehr-internal-api.service';
import {EhrInternalApiServiceMock} from '../../../../ehr/services/ehr-internal-api-service.mock';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {AbiDeltaManagementApiServiceMock} from '../../../services/abi-delta-management-api.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../../services/abi-staging-management-api.service.mock';
import {AbiUtilityApiServiceMock} from '../../../services/abi-utility-api.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('DeltaRecordDetailsComponent', () => {
  let component: DeltaRecordDetailsComponent;
  let fixture: ComponentFixture<DeltaRecordDetailsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        DeltaRecordDetailsComponent,
        DeltaUpdatePackagingDetailsTableComponent,
        DeltaUpdateNumberComponent,
        DeltaUpdateObjectComponent,
        DeltaUpdateOverriddenFieldsComponent,
        DeltaUpdatePackagingComponent,
        DeltaUpdateStringComponent,
        DeltaUpdateStringListComponent,
        EhrItemWarningComponent
      ],
      providers: [
        AbiRecordNavigationService,
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AbiDeltaManagementApiService, useClass: AbiDeltaManagementApiServiceMock},
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
    const abiRecordNavigationService = TestBed.inject(AbiRecordNavigationService);
    abiRecordNavigationService.selectedRecord = new AbiCatalogStagingRecord();

    const abiDeltaManagementService = TestBed.inject(AbiDeltaManagementApiService);
    abiDeltaManagementService.deltaUpdateInformation = {
      stagingRecord: new AbiCatalogStagingRecord()
    };
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeltaRecordDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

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
