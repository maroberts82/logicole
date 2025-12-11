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
import {LoginService, NotificationService} from '@lc-services/*';
import {VaRrcImportsComponent} from './va-rrc-imports.component';
import {ItemTaskRequestApiService} from '../../services/item-task-request-api.service';
import {ItemTaskRequestApiServiceMock} from '../../services/item-task-request-api.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('VaRrcImportsComponent', () => {
  let component: VaRrcImportsComponent;
  let fixture: ComponentFixture<VaRrcImportsComponent>;
  let logger: LoggerService;

  function getElementById(id) {
    return fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientTestingModule
      ],
      declarations: [
        VaRrcImportsComponent,
        LcExpandCollapseComponent,
        LcTextInputComponent,
        LcTextAreaInputComponent,
        LcSwitchComponent],
      providers: [
        NgForm,
        LoggerService,
        LoaderService,
        UtilService,
        CurrencyPipe,
        {provide: ItemTaskRequestApiService, useClass: ItemTaskRequestApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],

      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VaRrcImportsComponent);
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
