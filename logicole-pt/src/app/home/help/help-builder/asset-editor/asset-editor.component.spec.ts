import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { AssetEditorComponent } from './asset-editor.component';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';
import {HelpCenterService} from '../../help-center/help-center.service';
import {MainNavService} from '../../../main-nav/main-nav.service';
import {MainNavServiceMock} from '../../../main-nav/main-nav.service.mock';
import {HelpBuilderService} from '../help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NavigationTestModule} from '@lc-test-modules';
import {ServicesModule} from '../../../../services/services.module';
import {HttpClient, HttpClientModule} from '@angular/common/http';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('AssetEditorComponent', () => {
  let component: AssetEditorComponent;
  let fixture: ComponentFixture<AssetEditorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpClientModule,
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [ AssetEditorComponent ],
      providers: [
        HttpClient,
        {provide: LoggerService, useClass: LoggerService},
        {provide: MainNavService, useClass: MainNavServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetEditorComponent);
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
