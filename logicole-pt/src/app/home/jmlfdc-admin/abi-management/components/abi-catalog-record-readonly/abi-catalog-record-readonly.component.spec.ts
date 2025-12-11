import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AbiCatalogRecordReadonlyComponent} from './abi-catalog-record-readonly.component';
import {LcDateInputComponent, LcReadonlyLabelValueComponent, LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {AbiTypeaheadApiService} from '../../services/abi-typeahead-api.service';
import {TaxonomyDataService} from '../../services/taxonomy-data.service';
import {AbiTaxonomyApiService} from '../../services/abi-taxonomy-api.service';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';
import {StringListComponent} from '../string-list/string-list.component';
import {PackagingReadonlyComponent} from '../packaging-readonly/packaging-readonly.component';
import {AbiCatalogStagingRecord} from '../../models/abi-catalog-staging-record.model';
import {LoggerService} from '@lc-logger-service';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {AbiTypeaheadServiceMock} from '../../services/abi-typeahead.service.mock';
import {AbiTaxonomyApiServiceMock} from '../../services/abi-taxonomy-api.service.mock';
import {TaxonomyDataServiceMock} from '../../services/taxonomy-data.service.mock';
import {FileUploadListComponent} from '../file-upload-list/file-upload-list.component';
import {ProductDocumentationListComponent} from '../product-documentation-list/product-documentation-list.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {AuthenticationService} from '../../../../../services/core';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../services/loader.service';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {NotificationService} from '@lc-services/*';
import {EhrInternalApiServiceMock} from '../../../ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../ehr/services/ehr-internal-api.service';
import {CriticalItemCategoryRef} from '../../models/critical-item-category-record.model';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../services/abi-staging-management-api.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('AbiCatalogRecordReadonlyComponent', () => {
  let component: AbiCatalogRecordReadonlyComponent;
  let fixture: ComponentFixture<AbiCatalogRecordReadonlyComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        AbiCatalogRecordReadonlyComponent,
        StringListComponent,
        PackagingReadonlyComponent,
        FileUploadListComponent,
        ProductDocumentationListComponent,
        LcSwitchComponent,
        LcReadonlyLabelValueComponent,
        LcTextInputComponent,
        LcTextAreaInputComponent,
        LcSelectInputComponent,
        LcDateInputComponent
      ],
      providers: [
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        AbiRecordNavigationService, LoggerService,
        LoaderService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: TaxonomyDataService, useClass: TaxonomyDataServiceMock},
        {provide: AbiTaxonomyApiService, useClass: AbiTaxonomyApiServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AbiCatalogRecordReadonlyComponent);
    component = fixture.componentInstance;
    component.abiCatalogRecordModel = new AbiCatalogStagingRecord();
    component.abiCatalogRecordModel.criticalItemCategoryRef = new CriticalItemCategoryRef();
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
