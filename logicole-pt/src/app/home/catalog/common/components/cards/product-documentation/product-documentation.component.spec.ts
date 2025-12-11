import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProductDocumentationComponent } from './product-documentation.component';
import {LoggerService} from '@lc-logger-service';
import {LcAttachmentsComponent, LcButtonComponent, LcReadonlyLabelValueComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FileManagerService} from '../../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../../services/file-manager.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {AttachmentFilterPipe} from '../../../../../../common-components/file-management/lc-attachments/lc-attachment-filter.pipe';
import {SectionFilterPipe} from '../../../../../../common-components/file-management/lc-attachments/lc-section-filter.pipe';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {NgxUploaderModule} from 'ngx-uploader';
import {AuthenticationService, LoginService, NotificationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {AbiStagingManagementApiService} from '../../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service';
import {AbiStagingManagementApiServiceMock} from '../../../../../jmlfdc-admin/abi-management/services/abi-staging-management-api.service.mock';
import {Item} from '../../../../models/item.model';
import {DropDownListsApiService} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../services/drop-down-lists-api/drop-down-lists-api.service.mock';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LoaderService} from '../../../../../../services/loader.service';
import {ItemServiceMock} from '../../../../item-management/services/item.service.mock';
import {ItemService} from '../../../../item-management/services/item.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';

describe('ProductDocumentationComponent', () => {
  let component: ProductDocumentationComponent;
  let fixture: ComponentFixture<ProductDocumentationComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxUploaderModule,
        BrowserAnimationsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        ProductDocumentationComponent,
        AttachmentFilterPipe,
        SectionFilterPipe,
        LcReadonlyLabelValueComponent,
        LcButtonComponent,
        LcAttachmentsComponent,
        LcTextInputComponent,
        LcSelectInputComponent
      ],
      providers: [
        LoaderService,
        LoggerService,
        UtilService,
        CurrencyPipe,
        {provide: ItemService, useClass: ItemServiceMock },
        {provide: UtilService, useClass: UtilServiceMock },
        ItemUpdateService,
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
    fixture = TestBed.createComponent(ProductDocumentationComponent);
    component = fixture.componentInstance;
    component.inputId = 'test';
    component.item = new Item();
    component.disabled = false;
    component.label = 'test';
    component.itemDropDownListsService = DropDownListsApiService;
    component.itemManagementService = AbiStagingManagementApiService;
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
