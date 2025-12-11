import {CurrencyPipe} from '@angular/common';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcExpandCollapseComponent} from 'app/common-components/lc-expand-collapse/lc-expand-collapse.component';
import {LcSwitchComponent} from 'app/common-components/lc-switch/lc-switch.component';
import {Item} from 'app/home/catalog/models/item.model';
import {AuthenticationService} from 'app/services/core/authentication.service';
import {AuthenticationServiceMock} from 'app/services/core/authentication.service.mock';
import {LoaderService} from 'app/services/loader.service';
import {LoggerService} from 'app/services/logger/logger.service';
import {UtilService} from 'app/services/util.service';

import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {ItemService} from '../../../../item-management/services/item.service';
import {ItemServiceMock} from '../../../../item-management/services/item.service.mock';
import {ItemUpdateService} from '../../../../item-management/services/item-update.service';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {ChangeHistoryComponent} from './change-history.component';
import {CatalogServiceMock} from '../../../../catalog-management/services/catalog-service.mock';
import {CatalogService} from '../../../../catalog-management/services/catalog.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {ItemChangeHistoryService} from '../../../../item-management/services/item-change-history.service';
import {CatalogChangeHistoryService} from '../../../../catalog-management/services/catalog-change-history.service';
import {ExpandCollapseEditService} from '../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';

const itemMockData = {
  ehrIndicator: 'Yes',
  implant: 'Yes',
  chargeableIndicator: 'Yes',
  clinicalDescription: 'Clinical Description Value',
  hcpcsCode: 'hcpcs Code Value',
  hcpcsDescription: 'hcpcs Description Value'
};

describe('ChangeHistoryComponent', () => {
  let component: ChangeHistoryComponent;
  let fixture: ComponentFixture<ChangeHistoryComponent>;
  let logger: LoggerService;




  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientTestingModule
      ],
      declarations: [
        ChangeHistoryComponent,
        LcExpandCollapseComponent,
        LcTextInputComponent,
        LcTextAreaInputComponent,
        LcSwitchComponent],
      providers: [
        NgForm,
        LoggerService,
        LoaderService,
        {provide: UtilService, useClass: UtilServiceMock},
        ItemChangeHistoryService,
        CatalogChangeHistoryService,
        CurrencyPipe,
        ExpandCollapseEditService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],

      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ChangeHistoryComponent);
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
