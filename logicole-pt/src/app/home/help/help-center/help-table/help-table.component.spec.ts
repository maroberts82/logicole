import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { HelpTableComponent } from './help-table.component';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterService} from '../help-center.service';
import {HelpCenterServiceMock} from '../help-center.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {AssetManagerCacheService} from '../asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../asset-manager-cache.service.mock';

describe('HelpTableComponent', () => {
  let component: HelpTableComponent;
  let fixture: ComponentFixture<HelpTableComponent>;
  let loggerService: LoggerService;


  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ HelpTableComponent ],
      providers: [
        LoggerService,
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
      ]
    })
    .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(HelpTableComponent);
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
