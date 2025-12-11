import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { AssetListComponent } from './asset-list.component';
import {LoggerService} from '@lc-logger-service';
import {HelpBuilderService} from '../help-builder.service';
import {HelpBuilderServiceMock} from '../help-builder.service.mock';
import {HelpCenterService} from '../../help-center/help-center.service';
import {HelpCenterServiceMock} from '../../help-center/help-center.service.mock';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {AssetManagerCacheServiceMock} from '../../help-center/asset-manager-cache.service.mock';
import {runA11yTests} from '../../../../spec-helper/a11y-tests.spec';

describe('AssetListComponent', () => {
  let component: AssetListComponent;
  let fixture: ComponentFixture<AssetListComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ AssetListComponent ],
      providers: [
        {provide: LoggerService, useClass: LoggerService},
        {provide: HelpCenterService, useClass: HelpCenterServiceMock},
        {provide: AssetManagerCacheService, useClass: AssetManagerCacheServiceMock},
        {provide: HelpBuilderService, useClass: HelpBuilderServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetListComponent);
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
