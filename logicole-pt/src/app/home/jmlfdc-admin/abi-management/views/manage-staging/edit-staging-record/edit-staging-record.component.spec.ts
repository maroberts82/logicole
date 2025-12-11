import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EditStagingRecordComponent} from './edit-staging-record.component';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {AbiCatalogRecordEditComponent} from '../../../components/abi-catalog-record-edit/abi-catalog-record-edit.component';
import {AbiCatalogRecordReadonlyComponent} from '../../../components/abi-catalog-record-readonly/abi-catalog-record-readonly.component';
import {PackagingDetailsComponent} from '../../../components/packaging-details/packaging-details.component';
import {PackagingDetailsReadonlyComponent} from '../../../components/packaging-details-readonly/packaging-details-readonly.component';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {AbiTypeaheadApiService} from '../../../services/abi-typeahead-api.service';
import {TaxonomyDataService} from '../../../services/taxonomy-data.service';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {AbiStagingWorkflowGraphComponent} from '../../../components/abi-staging-workflow-graph/abi-staging-workflow-graph.component';
import {AbiStagingMoveRecordsApiService} from '../../../services/abi-staging-move-records-api.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AbiCatalogStagingRecord} from '../../../models/abi-catalog-staging-record.model';
import {AbiTypeaheadServiceMock} from '../../../services/abi-typeahead.service.mock';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {TaxonomyDataServiceMock} from '../../../services/taxonomy-data.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AuthenticationService, LoginService, NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {EhrInternalApiServiceMock} from '../../../../ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../../ehr/services/ehr-internal-api.service';
import {AbiUtilityApiServiceMock} from '../../../services/abi-utility-api.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../../services/abi-staging-management-api.service.mock';
import {AbiStagingMoveRecordsApiServiceMock} from '../../../services/abi-staging-move-records-api.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {EhrItemWarningComponent} from '../../../components/ehr-item-warning/ehr-item-warning.component';
import { AuthenticationServiceMock } from 'app/services/core/authentication.service.mock';
import { LoaderService } from 'app/services/loader.service';
import { ProfileApiServiceMock } from 'app/services/core/profile-api.service.mock';
import { LoginServiceMock } from 'app/services/core/login.service.mock';
import { PermissionService } from 'app/services/permission.service';
import { PermissionServiceMock } from 'app/services/permission.service.mock';
import {DropDownListsApiServiceMock} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

describe('EditStagingRecordComponent', () => {
  let component: EditStagingRecordComponent;
  let fixture: ComponentFixture<EditStagingRecordComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        HttpClientTestingModule
      ],
      declarations: [
        EditStagingRecordComponent,
        AbiCatalogRecordEditComponent,
        AbiCatalogRecordReadonlyComponent,
        PackagingDetailsComponent,
        PackagingDetailsReadonlyComponent,
        AbiStagingWorkflowGraphComponent,
        EhrItemWarningComponent
      ],
      providers: [
        LoggerService,
        AbiRecordNavigationService,
        LoaderService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: AbiStagingMoveRecordsApiService, useClass: AbiStagingMoveRecordsApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: TaxonomyDataService, useClass: TaxonomyDataServiceMock},
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const abiRecordNavigationService = TestBed.inject(AbiRecordNavigationService);
    abiRecordNavigationService.selectedRecord = new AbiCatalogStagingRecord();
    abiRecordNavigationService.selectedRecord.preferredProductIndicator = 'N';
    abiRecordNavigationService.selectedRecord.recordStatus = 'test';
    abiRecordNavigationService.selectedRecord.catalogSource = 'N';
    abiRecordNavigationService.selectedRecord.familyTitle = 'test';
    abiRecordNavigationService.selectedRecord.commodityTitle = 'test';
    abiRecordNavigationService.selectedRecord.segmentTitle = 'test';
    abiRecordNavigationService.selectedRecord.classTitle = 'test';
    spyOn(abiRecordNavigationService, 'getProductsData').and.returnValue([abiRecordNavigationService.selectedRecord]);
  }));

  beforeEach(waitForAsync(() => {
    fixture = TestBed.createComponent(EditStagingRecordComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  }));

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
