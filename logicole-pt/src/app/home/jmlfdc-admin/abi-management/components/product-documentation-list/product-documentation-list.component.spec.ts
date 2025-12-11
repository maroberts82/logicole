import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProductDocumentationListComponent} from './product-documentation-list.component';
import {LoggerService} from '@lc-logger-service';
import {LcAttachmentsComponent, LcButtonComponent, LcReadonlyLabelValueComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AttachmentFilterPipe} from '../../../../../common-components/file-management/lc-attachments/lc-attachment-filter.pipe';
import {SectionFilterPipe} from '../../../../../common-components/file-management/lc-attachments/lc-section-filter.pipe';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {NgxUploaderModule} from 'ngx-uploader';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {AbiStagingManagementApiServiceMock} from '../../services/abi-staging-management-api.service.mock';
import {AuthenticationService, LoginService, NotificationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('ProductDocumentationListComponent', () => {
  let component: ProductDocumentationListComponent;
  let fixture: ComponentFixture<ProductDocumentationListComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NgxUploaderModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        ProductDocumentationListComponent,
        AttachmentFilterPipe,
        SectionFilterPipe,
        LcReadonlyLabelValueComponent,
        LcButtonComponent,
        LcAttachmentsComponent,
        LcTextInputComponent,
        LcSelectInputComponent
      ],
      providers: [
        LoggerService, UtilService, CurrencyPipe,
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProductDocumentationListComponent);
    component = fixture.componentInstance;
    component.pdlId = 'test';
    component.pdlModel = [];
    component.pdlDisabled = false;
    component.pdlLabel = 'test';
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
