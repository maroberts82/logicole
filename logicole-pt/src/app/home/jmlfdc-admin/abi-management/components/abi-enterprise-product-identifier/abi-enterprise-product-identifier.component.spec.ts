import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {AbiEnterpriseProductIdentifierComponent} from './abi-enterprise-product-identifier.component';
import {FormsModule, NgForm} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiUtilityApiServiceMock} from '../../../../jmlfdc-admin/abi-management/services/abi-utility-api.service.mock';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcExpandCollapseComponent} from '../../../../../common-components/lc-expand-collapse/lc-expand-collapse.component';
import {LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent, LcTypeaheadComponent} from '@lc-common-components';
import {ProductIdentifierListComponent} from '../../../../jmlfdc-admin/abi-management/components/product-identifier-list/product-identifier-list.component';
import {FileUploadListComponent} from '../../../../jmlfdc-admin/abi-management/components/file-upload-list/file-upload-list.component';
import {LoaderService} from '../../../../../services/loader.service';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {NotificationService} from '@lc-services/*';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {ItemService} from '../../../../catalog/item-management/services/item.service';
import {AbiCatalogRecord} from '../../../ehr/ehr-item-sync/models/abi-catalog-record.model';



describe('EnterpriseProductIdentifierComponent', () => {
  let component: AbiEnterpriseProductIdentifierComponent;
  let fixture: ComponentFixture<AbiEnterpriseProductIdentifierComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        AbiEnterpriseProductIdentifierComponent,
        LcExpandCollapseComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcTypeaheadComponent,
        ProductIdentifierListComponent,
        FileUploadListComponent,
        LcTextAreaInputComponent,
      ],
      providers: [
        NgForm,
        LoggerService,
        LoaderService,
        UtilService,
        CurrencyPipe,
        {provide: ItemService, useClass: AbiUtilityApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock },
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AbiEnterpriseProductIdentifierComponent);
    component = fixture.componentInstance;
    // component.text = 'test';
    component.enterpriseProductIdentifierId = 'test';
    component.abiCatalogRecordModel = new AbiCatalogRecord();
    component.isRequired = true;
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
