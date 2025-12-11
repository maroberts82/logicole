import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { MaterielManagementArchiveDataComponent } from './materiel-management-archive-data.component';
import {LoggerService} from '@lc-logger-service';
import { CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import { FormsModule } from '@angular/forms';
import {HttpTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import {LegacyDmlssHistoryService} from '../../services/legacy-dmlss-history.service';
import {LegacyDmlssHistoryServiceMock} from '../../services/legacy-dmlss-history.service.mock';
import {WindowService} from '../../../../../services/window.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';

describe('MaterielManagementArchiveDataComponent', () => {
  let component: MaterielManagementArchiveDataComponent;
  let fixture: ComponentFixture<MaterielManagementArchiveDataComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ MaterielManagementArchiveDataComponent ],
      imports: [
        HttpTestModule,
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        FormsModule],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, WindowService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationService},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LegacyDmlssHistoryService, useClass: LegacyDmlssHistoryServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        SearchUtilityService,
        SidePanelService
        ]
    });
    loggerService = TestBed.inject(LoggerService);

  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MaterielManagementArchiveDataComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
