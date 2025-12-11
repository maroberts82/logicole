import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { EquipmentArchiveDataComponent } from './equipment-archive-data.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {HttpTestModule} from '@lc-test-modules';
import {CommonComponentsModule} from '@lc-common-components';
import {WindowService} from '../../../../../services/window.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {LegacyDmlssHistoryService} from '../../services/legacy-dmlss-history.service';
import {LegacyDmlssHistoryServiceMock} from '../../services/legacy-dmlss-history.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { FormsModule } from '@angular/forms';
import { CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';

describe('EquipmentArchiveDataComponent', () => {
  let component: EquipmentArchiveDataComponent;
  let fixture: ComponentFixture<EquipmentArchiveDataComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ EquipmentArchiveDataComponent ],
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
    fixture = TestBed.createComponent(EquipmentArchiveDataComponent);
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
