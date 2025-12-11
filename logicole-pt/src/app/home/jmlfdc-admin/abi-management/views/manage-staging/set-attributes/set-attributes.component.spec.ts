import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {SetAttributesComponent} from './set-attributes.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcNumberInputComponent, LcSelectInputComponent, LcTextInputComponent, LcTypeaheadComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiSelectedRowsService} from '../../../services/abi-selected-rows.service';
import {FileUploadListComponent} from '../../../components/file-upload-list/file-upload-list.component';
import {ProductDocumentationListComponent} from '../../../components/product-documentation-list/product-documentation-list.component';
import {StringListComponent} from '../../../components/string-list/string-list.component';
import {AbiTypeaheadApiService} from '../../../services/abi-typeahead-api.service';
import {AbiTypeaheadServiceMock} from '../../../services/abi-typeahead.service.mock';
import {FileManagerService} from '../../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../../services/file-manager.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {ProfileApiServiceMock} from '../../../../../../services/core/profile-api.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../../services/abi-staging-management-api.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('SetAttributesComponent', () => {
  let component: SetAttributesComponent;
  let fixture: ComponentFixture<SetAttributesComponent>;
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
        SetAttributesComponent,
        FileUploadListComponent,
        ProductDocumentationListComponent,
        StringListComponent,
        LcTypeaheadComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcNumberInputComponent,
        LcButtonComponent
      ],
      providers: [
        LoggerService,
        AbiSelectedRowsService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiTypeaheadApiService, useClass: AbiTypeaheadServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SetAttributesComponent);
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
