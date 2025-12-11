import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {SXSComponent} from './sxs.component';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {HelpCenterService} from '../help-center.service';
import {HelpCenterServiceMock} from '../help-center.service.mock';
import {PxPipe} from '../px.pipe';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SxsService} from './sxs.service';
import {SxsServiceMock} from './sxs.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {HelpResourceCacheServiceMock} from '../help-resource-cache.service.mock';

describe('SXSComponent', () => {
  let component: SXSComponent;
  let fixture: ComponentFixture<SXSComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule,
        FormsModule,
        CommonComponentsModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [SXSComponent, PxPipe],
      providers: [
        LoggerService,
        {provide: SxsService, useClass: SxsServiceMock},
        {provide: HelpResourceCacheService, useClass: HelpResourceCacheServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SXSComponent);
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
