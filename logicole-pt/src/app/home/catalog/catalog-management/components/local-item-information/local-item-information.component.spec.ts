import {CurrencyPipe} from '@angular/common';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcExpandCollapseComponent} from 'app/common-components/lc-expand-collapse/lc-expand-collapse.component';
import {LcSwitchComponent} from 'app/common-components/lc-switch/lc-switch.component';
import {Item} from 'app/home/catalog/models/item.model';
import {AuthenticationService} from 'app/services/core/authentication.service';
import {AuthenticationServiceMock} from 'app/services/core/authentication.service.mock';
import {LoaderService} from 'app/services/loader.service';
import {LoggerService} from 'app/services/logger/logger.service';
import {UtilService} from 'app/services/util.service';

import {LocalItemInformationComponent} from './local-item-information.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {ItemService} from '../../../item-management/services/item.service';
import {ItemServiceMock} from '../../../item-management/services/item.service.mock';
import {ItemUpdateService} from '../../../item-management/services/item-update.service';
import {Catalog} from '../../../models/catalog.model';
import {CatalogUpdateService} from '../../services/catalog-update.service';
import {CustomAttribute} from '../../../models/custom-attribute.model';
import {FinanceAdminService} from '../../../../finance/services/finance-admin.service';
import {FinanceAdminServiceMock} from '../../../../finance/services/finance-admin.service.mock';
import {CatalogService} from '../../services/catalog.service';
import {CatalogServiceMock} from '../../services/catalog-service.mock';
import {CommodityCodeRef} from '../../../models/commodity-code-ref.model';
import {CatalogItem} from '../../../models/catalog-item.model';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {LcDropdownComponent} from '../../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';



describe('LocalItemInformationComponent', () => {
  let component: LocalItemInformationComponent;
  let fixture: ComponentFixture<LocalItemInformationComponent>;
  let logger: LoggerService;

  function getElementById(id) {
    return fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

  function itemData() {
    fixture.detectChanges();
  }

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientTestingModule
      ],
      declarations: [
        LocalItemInformationComponent,
        LcExpandCollapseComponent,
        LcTextInputComponent,
        LcTextAreaInputComponent,
        LcSelectInputComponent,
        LcDropdownComponent,
        LcSwitchComponent],
      providers: [
        NgForm,
        LoggerService,
        LoaderService,
        UtilService,
        CurrencyPipe,
        {provide: CatalogService, useClass: CatalogServiceMock},
        CatalogUpdateService,
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: ItemService, useClass: ItemServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        ItemUpdateService,
      ],

      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LocalItemInformationComponent);
    component = fixture.componentInstance;
    component.catalogItemRecord = new CatalogItem();
    component.catalogItemRecord.customAttributes = [];
    component.catalogItemRecord.customAttributes[0] = new CustomAttribute();
    component.catalogItemRecord.customAttributes[0].name = 'testname';
    component.catalogItemRecord.customAttributes[0].value = 'testvalue';
    component.catalogItemRecord.commodityCodeRef = new CommodityCodeRef();

    component.isReadOnly = false;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  // it('should have form fields', () => {
  //   expect(getElementById('catalogItemIdentifier')).toBeTruthy();
  //   expect(getElementById('isActive')).toBeTruthy();
  //   expect(getElementById('isStandardized')).toBeTruthy();
  //   expect(getElementById('shortDescription')).toBeTruthy();
  //   expect(getElementById('longDescription')).toBeTruthy();
  // });
  //
  // it('should display read only fields with values', () => {
  //   component.isReadOnly = true;
  //   fixture.detectChanges();
  //   itemData();
  // });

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
