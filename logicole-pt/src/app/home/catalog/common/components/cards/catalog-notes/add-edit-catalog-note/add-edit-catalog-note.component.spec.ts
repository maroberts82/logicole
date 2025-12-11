import {CurrencyPipe} from '@angular/common';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcExpandCollapseComponent} from 'app/common-components/lc-expand-collapse/lc-expand-collapse.component';
import {LcSwitchComponent} from 'app/common-components/lc-switch/lc-switch.component';
import {AuthenticationService} from 'app/services/core/authentication.service';
import {AuthenticationServiceMock} from 'app/services/core/authentication.service.mock';
import {LoaderService} from 'app/services/loader.service';
import {LoggerService} from 'app/services/logger/logger.service';
import {UtilService} from 'app/services/util.service';

import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoginService, NotificationService} from '@lc-services/*';
import {CatalogService} from '../../../../../catalog-management/services/catalog.service';
import {CatalogUpdateService} from '../../../../../catalog-management/services/catalog-update.service';
import {CatalogServiceMock} from '../../../../../catalog-management/services/catalog-service.mock';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../../services/permission.service.mock';
import {ItemService} from '../../../../../item-management/services/item.service';
import {ItemServiceMock} from '../../../../../item-management/services/item.service.mock';
import {NotificationServiceMock} from '../../../../../../../services/core/notification.service.mock';
import {ItemUpdateService} from '../../../../../item-management/services/item-update.service';
import {AddEditCatalogNoteComponent} from './add-edit-catalog-note.component';
import {LoginServiceMock} from '../../../../../../../services/core/login.service.mock';
import {CatalogNote} from '../../../../../models/catalog-note.model';

describe('LocalItemInformationComponent', () => {
  let component: AddEditCatalogNoteComponent;
  let fixture: ComponentFixture<AddEditCatalogNoteComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientTestingModule
      ],
      declarations: [
        AddEditCatalogNoteComponent,
        LcExpandCollapseComponent,
        LcTextInputComponent,
        LcTextAreaInputComponent,
        LcSelectInputComponent,
        LcSwitchComponent],
      providers: [
        NgForm,
        LoggerService,
        LoaderService,
        UtilService,
        CurrencyPipe,
        {provide: CatalogService, useClass: CatalogServiceMock},
        CatalogUpdateService,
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
    fixture = TestBed.createComponent(AddEditCatalogNoteComponent);
    component = fixture.componentInstance;
    component.note = new CatalogNote();
    component.isReadOnly = false;
    component.associatedRecordId = 'foo';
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
