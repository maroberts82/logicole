import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {TocEditorComponent} from './toc-editor.component';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {HelpCenterServiceMock} from '../help-center/help-center.service.mock';
import {HelpCenterService} from '../help-center/help-center.service';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {AssetManagerCacheService} from '../help-center/asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../help-center/asset-manager-cache.service.mock';
import {HelpBuilderService} from '../help-builder/help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder/help-builder.service.mock';
import {HelpCenterInitServiceMock} from '../help-center/help-center-init.service.mock';
import {HelpCenterInitService} from '../help-center/help-center-init.service';

describe('TocEditorComponent', () => {
  let component: TocEditorComponent;
  let fixture: ComponentFixture<TocEditorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ TocEditorComponent ],
      providers: [
        LoggerService,
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
        {provide: HelpCenterInitService, useClass: HelpCenterInitServiceMock},
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(TocEditorComponent);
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
