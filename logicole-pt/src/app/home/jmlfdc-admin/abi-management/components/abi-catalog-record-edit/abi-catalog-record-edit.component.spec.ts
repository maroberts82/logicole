import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AbiCatalogRecordEditComponent} from './abi-catalog-record-edit.component';
import {LoggerService} from '@lc-logger-service';
import {LcDateInputComponent, LcNumberInputComponent, LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent, LcTypeaheadComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {AbiTypeaheadApiService} from '../../services/abi-typeahead-api.service';
import {TaxonomyDataService} from '../../services/taxonomy-data.service';
import {FileUploadListComponent} from '../file-upload-list/file-upload-list.component';
import {ProductDocumentationListComponent} from '../product-documentation-list/product-documentation-list.component';
import {StringListComponent} from '../string-list/string-list.component';
import {TaxonomyControlComponent} from '../taxonomy-control/taxonomy-control.component';
import {PackagingControlComponent} from '../packaging-control/packaging-control.component';
import {ProductIdentifierListComponent} from '../product-identifier-list/product-identifier-list.component';
import {AbiTaxonomyApiService} from '../../services/abi-taxonomy-api.service';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {AbiCatalogStagingRecord} from '../../models/abi-catalog-staging-record.model';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {AbiTypeaheadServiceMock} from '../../services/abi-typeahead.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AbiTaxonomyApiServiceMock} from '../../services/abi-taxonomy-api.service.mock';
import {TaxonomyDataServiceMock} from '../../services/taxonomy-data.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {AuthenticationService, NotificationService, ProfileApiService} from '../../../../../services/core';
import {ProfileApiServiceMock} from '../../../../../services/core/profile-api.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {EhrInternalApiServiceMock} from '../../../ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../ehr/services/ehr-internal-api.service';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';
import {LoaderService} from '../../../../../services/loader.service';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';
import {AbiStagingManagementApiServiceMock} from '../../services/abi-staging-management-api.service.mock';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('AbiCatalogRecordEditComponent', () => {
  let component: AbiCatalogRecordEditComponent;
  let fixture: ComponentFixture<AbiCatalogRecordEditComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        AbiCatalogRecordEditComponent,
        FileUploadListComponent,
        ProductDocumentationListComponent,
        StringListComponent,
        TaxonomyControlComponent,
        PackagingControlComponent,
        ProductIdentifierListComponent,
        LcSwitchComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcTypeaheadComponent,
        LcTextAreaInputComponent,
        LcNumberInputComponent,
        LcDateInputComponent
      ],
      providers: [
        LoggerService,
        LoaderService,
        UtilService,
        CurrencyPipe,
        AbiUtilityApiService, AbiRecordNavigationService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: TaxonomyDataService, useClass: TaxonomyDataServiceMock},
        {provide: AbiTaxonomyApiService, useClass: AbiTaxonomyApiServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AbiCatalogRecordEditComponent);
    component = fixture.componentInstance;
    component.abiCatalogRecordModel = new AbiCatalogStagingRecord();
    fixture.detectChanges();
  });

  // Kept timing out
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
