import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { AssetFormatListComponent } from './asset-format-list.component';
import {LoggerService} from '@lc-logger-service';
import {HelpBuilderService} from '../help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder.service.mock';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../../help-center/asset-manager-cache.service.mock';

describe('AssetFormatListComponent', () => {
  let component: AssetFormatListComponent;
  let fixture: ComponentFixture<AssetFormatListComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ AssetFormatListComponent ],
      providers: [
        LoggerService,
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetFormatListComponent);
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
