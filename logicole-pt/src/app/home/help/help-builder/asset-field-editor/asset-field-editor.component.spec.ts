import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { AssetFieldEditorComponent } from './asset-field-editor.component';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {MainNavService} from '../../../main-nav/main-nav.service';
import {MainNavServiceMock} from '../../../main-nav/main-nav.service.mock';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../../help-center/asset-manager-cache.service.mock';
import {HelpBuilderService} from '../help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';

describe('AssetFieldEditorComponent', () => {
  let component: AssetFieldEditorComponent;
  let fixture: ComponentFixture<AssetFieldEditorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ AssetFieldEditorComponent ],
      providers: [
        LoggerService,
        {provide: MainNavService, useClass: MainNavServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetFieldEditorComponent);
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
