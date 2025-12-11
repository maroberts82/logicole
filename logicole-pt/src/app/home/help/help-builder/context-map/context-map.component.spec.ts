import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {ContextMapComponent} from './context-map.component';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {NavigationTestModule} from '@lc-test-modules';
import {ServicesModule} from '../../../../services/services.module';
import {HelpBuilderService} from '../help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA, EventEmitter} from '@angular/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../../help-center/asset-manager-cache.service.mock';

describe('ContextMapComponent', () => {
  let component: ContextMapComponent;
  let fixture: ComponentFixture<ContextMapComponent>;
  let loggerService: LoggerService;
  let selectionChange: EventEmitter<HelpAssetFormat>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [ContextMapComponent],
      providers: [
        LoggerService,
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
    selectionChange = new EventEmitter<HelpAssetFormat>();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ContextMapComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    selectionChange = new EventEmitter<HelpAssetFormat>();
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
