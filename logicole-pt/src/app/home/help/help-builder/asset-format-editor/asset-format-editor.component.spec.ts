import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { AssetFormatEditorComponent } from './asset-format-editor.component';
import {LoggerService} from '@lc-logger-service';
import {HelpBuilderService} from '../help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../../help-center/asset-manager-cache.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';

describe('AssetFormatEditorComponent', () => {
  let component: AssetFormatEditorComponent;
  let fixture: ComponentFixture<AssetFormatEditorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ AssetFormatEditorComponent ],
      providers: [
        {provide: LoggerService, useClass: LoggerService},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetFormatEditorComponent);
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
